// Accuracy runner for the keyless rules engine.
// Usage: dotnet run --project tests/AwaazKavach.Eval [-- --markdown docs/ACCURACY.md]
// Exit code 1 if any real scam is marked LIKELY_SAFE, or if extractor self-checks fail.
using System.Text;
using AwaazKavach.Core;

Console.OutputEncoding = Encoding.UTF8;

var engine = new RulesEngine();
var report = TestSet.Run(engine);

Console.WriteLine($"Awaaz Kavach rules engine: {report.Passed}/{report.Total} correct ({report.Accuracy:P0})");
foreach (var (lang, passed, total) in report.ByLanguage())
    Console.WriteLine($"  {lang}: {passed}/{total}");
Console.WriteLine($"  Scams marked LIKELY_SAFE: {report.DangerousMisses} (target 0)");
Console.WriteLine();

foreach (var r in report.Results.Where(r => !r.Pass))
{
    Console.WriteLine($"FAIL {r.Case.Id}: expected {r.Case.Expected}, got {r.Actual} [{string.Join(",", r.Judgement.FiredRules)}]");
    Console.WriteLine($"     {r.Case.Text}");
}

// Extractor and yes/no self-checks: small, fixed examples with known answers.
var today = new DateTime(2026, 11, 28);
int checkFailures = 0;
void Expect(string name, string? actual, string expected)
{
    if (actual == expected) return;
    checkFailures++;
    Console.WriteLine($"FAIL check {name}: expected '{expected}', got '{actual}'");
}

var d1 = ReportExtractor.Extract("Yesterday evening at 5 pm someone called from 98765 43210 and I lost 25,000 rupees", "CRED_REQUEST", today);
Expect("phone", d1.SuspectNumber, "+91 98765 43210");
Expect("amount", d1.AmountLost, "₹25,000");
Expect("when", d1.WhenText, "Yesterday (27 Nov 2026), evening, about 5 pm");
Expect("how", d1.HowContacted, "Phone call");

var d2 = ReportExtractor.Extract("నిన్న వాట్సాప్ లో 9876543210 నుండి కాల్ వచ్చింది, 2 లక్షలు పోయాయి", "CRED_REQUEST", today);
Expect("te phone", d2.SuspectNumber, "+91 98765 43210");
Expect("te amount", d2.AmountLost, "₹2,00,000");
Expect("te how", d2.HowContacted, "WhatsApp");

var d3 = ReportExtractor.Extract("आज सुबह वीडियो कॉल पर 15 हज़ार रुपये भेजे", "POLICE_VIDEO", today);
Expect("hi amount", d3.AmountLost, "₹15,000");
Expect("hi how", d3.HowContacted, "Video call");
Expect("hi when", d3.WhenText, "Today (28 Nov 2026), morning");

var d4 = ReportExtractor.Extract("ninna saayantram 5 gantalaki 98765 43210 nundi WhatsApp call vachindi, OTP cheppanu, 25 vela rupaayalu poyayi", "CRED_REQUEST", today);
Expect("roman te amount", d4.AmountLost, "₹25,000");
Expect("roman te when", d4.WhenText, "Yesterday (27 Nov 2026), evening, about 5");
Expect("roman te how", d4.HowContacted, "WhatsApp");

var d5 = ReportExtractor.Extract("యాభై వేల రూపాయలు పోయాయి", "CRED_REQUEST", today);
Expect("te words amount", d5.AmountLost, "₹50,000");
var d6 = ReportExtractor.Extract("मेरे पचास हज़ार रुपये चले गए", "CRED_REQUEST", today);
Expect("hi words amount", d6.AmountLost, "₹50,000");
var d7 = ReportExtractor.Extract("I lost two lakh rupees", "CRED_REQUEST", today);
Expect("en words amount", d7.AmountLost, "₹2,00,000");

Expect("family number te", ReportExtractor.FindPhoneInSpeech("నంబర్ 98765 43210"), "+91 98765 43210");
Expect("family number words", ReportExtractor.FindPhoneInSpeech("nine eight seven six five four three two one zero"), "+91 98765 43210");

Expect("yes te", YesNo.Parse("అవునండి").ToString(), "Yes");
Expect("yes hi", YesNo.Parse("हाँ जी").ToString(), "Yes");
Expect("no hi", YesNo.Parse("nahi").ToString(), "No");
Expect("no te", YesNo.Parse("కాదు").ToString(), "No");
Expect("unknown", YesNo.Parse("hmm").ToString(), "Unknown");

// Call Guard: the rolling window and the scripted sample calls.
var t0 = new DateTime(2026, 12, 8, 10, 0, 0);
var win = new CallWindow(engine);
win.AddFinal("I am calling from your bank", t0);
win.SetInterim("please tell me the");
Expect("window interim joins", win.Text(t0.AddSeconds(2)), "I am calling from your bank please tell me the");
win.AddFinal("please tell me the OTP", t0.AddSeconds(3));
Expect("window scam", win.Judge(t0.AddSeconds(3))?.Verdict.ToString(), "Scam");
Expect("window drops old words", win.Text(t0.AddSeconds(31)), "please tell me the OTP");
Expect("window keeps full transcript", win.Heard.Count.ToString(), "2");
Expect("window empty not judged", (new CallWindow(engine).Judge(t0) is null).ToString(), "True");

foreach (var lang in LangInfo.All)
{
    var w = new CallWindow(engine);
    var lines = GuardCopy.SampleCall(lang);
    Verdict? before = null;
    for (int i = 0; i < lines.Count; i++)
    {
        w.AddFinal(lines[i], t0.AddSeconds(4 * i));
        if (i == lines.Count - 2) before = w.Judge(t0.AddSeconds(4 * i))?.Verdict;
    }
    // The sample builds up: not SCAM until the caller asks for the code in the last line.
    Expect($"sample call {lang} not scam early", (before != Verdict.Scam).ToString(), "True");
    Expect($"sample call {lang} ends scam", w.Judge(t0.AddSeconds(4 * lines.Count))?.Verdict.ToString(), "Scam");

    // Streamed word by word with interim text, as Call Guard sees it: the first SCAM must be the OTP request.
    var s = new CallWindow(engine);
    string? firstRule = null;
    for (int i = 0; i < lines.Count && firstRule is null; i++)
    {
        var words = lines[i].Split(' ', StringSplitOptions.RemoveEmptyEntries);
        for (int k = 1; k <= words.Length && firstRule is null; k++)
        {
            s.SetInterim(string.Join(' ', words.Take(k)));
            var j = s.Judge(t0.AddSeconds(4 * i));
            if (j?.Verdict == Verdict.Scam) firstRule = j.PrimaryRule;
        }
        s.AddFinal(lines[i], t0.AddSeconds(4 * i));
    }
    Expect($"sample call {lang} streamed fires on", firstRule, "CRED_REQUEST");
}

Console.WriteLine(checkFailures == 0 ? "Extractor, yes/no and Call Guard checks: all passed" : $"Extractor, yes/no and Call Guard checks: {checkFailures} failed");

// Optional markdown report for the docs
var mdIndex = Array.IndexOf(args, "--markdown");
if (mdIndex >= 0 && mdIndex + 1 < args.Length)
{
    var sb = new StringBuilder();
    sb.AppendLine("# Rules engine accuracy report");
    sb.AppendLine();
    sb.AppendLine("Generated by `dotnet run --project tests/AwaazKavach.Eval -- --markdown docs/ACCURACY.md`.");
    sb.AppendLine();
    sb.AppendLine($"**{report.Passed}/{report.Total} correct ({report.Accuracy:P0}). Scams marked LIKELY_SAFE: {report.DangerousMisses}.**");
    sb.AppendLine();
    sb.AppendLine("| Language | Correct |");
    sb.AppendLine("|---|---|");
    foreach (var (lang, passed, total) in report.ByLanguage()) sb.AppendLine($"| {lang} | {passed}/{total} |");
    sb.AppendLine();
    sb.AppendLine("| Id | Expected | Got | Rules fired | Utterance |");
    sb.AppendLine("|---|---|---|---|---|");
    foreach (var r in report.Results)
        sb.AppendLine($"| {r.Case.Id} | {r.Case.Expected} | {(r.Pass ? r.Actual : "**" + r.Actual + "**")} | {string.Join(", ", r.Judgement.FiredRules)} | {r.Case.Text.Replace("|", "/")} |");
    File.WriteAllText(args[mdIndex + 1], sb.ToString(), new UTF8Encoding(false));
    Console.WriteLine($"Wrote {args[mdIndex + 1]}");
}

// Export the rules for the Android app, so it judges a live call with the same words and rules.
// Usage: dotnet run --project tests/AwaazKavach.Eval -- --export-android android/app/src
var exIndex = Array.IndexOf(args, "--export-android");
if (exIndex >= 0 && exIndex + 1 < args.Length)
{
    var root = args[exIndex + 1];
    var allRules = RulesEngine.Rules.Select(r => r.Id).Append(RulesEngine.UnsureRule).ToList();
    object TriObj(Tri t) => new { te = t.Te, hi = t.Hi, en = t.En };
    var export = new
    {
        about = "Generated from src/AwaazKavach.Core by tests/AwaazKavach.Eval --export-android. Do not edit by hand.",
        groups = Lexicon.Groups.ToDictionary(g => g.Key,
            g => g.Value.Select(TextNormalizer.NormalizePattern).Where(p => p.Length > 0).Distinct().ToArray()),
        rules = RulesEngine.Rules.Select(r => new { id = r.Id, strength = r.Strength.ToString().ToLowerInvariant(), slots = r.Slots }),
        headlines = new
        {
            SCAM = TriObj(Copy.Headline(Verdict.Scam)),
            BE_CAREFUL = TriObj(Copy.Headline(Verdict.BeCareful)),
            LIKELY_SAFE = TriObj(Copy.Headline(Verdict.LikelySafe)),
        },
        texts = allRules.ToDictionary(id => id, id => new { reason = TriObj(Copy.Reason(id)), action = TriObj(Copy.Action(id)), why = TriObj(Copy.Why(id)) }),
    };
    var opts = new System.Text.Json.JsonSerializerOptions { WriteIndented = true, Encoder = System.Text.Encodings.Web.JavaScriptEncoder.UnsafeRelaxedJsonEscaping };
    var assets = Path.Combine(root, "main", "assets");
    Directory.CreateDirectory(assets);
    File.WriteAllText(Path.Combine(assets, "rules.json"), System.Text.Json.JsonSerializer.Serialize(export, opts), new UTF8Encoding(false));

    // The test set with the C# engine's own verdict, for the Android parity test.
    var parity = new
    {
        about = "The shared test set with the C# engine's verdict and primary rule. The Kotlin engine must give the same.",
        cases = report.Results.Select(r => new { id = r.Case.Id, text = r.Case.Text, expected = r.Case.Expected, verdict = r.Actual, rule = r.Judgement.PrimaryRule }),
    };
    var testRes = Path.Combine(root, "test", "resources");
    Directory.CreateDirectory(testRes);
    File.WriteAllText(Path.Combine(testRes, "parity.json"), System.Text.Json.JsonSerializer.Serialize(parity, opts), new UTF8Encoding(false));
    Console.WriteLine($"Wrote rules.json and parity.json under {root}");
}

return report.DangerousMisses == 0 && checkFailures == 0 ? 0 : 1;
