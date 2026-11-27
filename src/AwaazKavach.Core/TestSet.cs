using System.Reflection;
using System.Text.Json;
using System.Text.Json.Serialization;

namespace AwaazKavach.Core;

public sealed class TestCase
{
    [JsonPropertyName("id")] public string Id { get; set; } = "";
    [JsonPropertyName("lang")] public string Lang { get; set; } = "";
    [JsonPropertyName("expected")] public string Expected { get; set; } = "";
    [JsonPropertyName("source")] public string Source { get; set; } = "";
    [JsonPropertyName("text")] public string Text { get; set; } = "";
}

public sealed class TestFile
{
    [JsonPropertyName("about")] public string About { get; set; } = "";
    [JsonPropertyName("cases")] public List<TestCase> Cases { get; set; } = [];
}

public sealed record TestResult(TestCase Case, Judgement Judgement)
{
    public string Actual => Copy.VerdictCode(Judgement.Verdict);
    public bool Pass => Actual == Case.Expected;
    /// <summary>The one failure that must never happen: a real scam called safe.</summary>
    public bool DangerousMiss => Case.Expected == "SCAM" && Judgement.Verdict == Verdict.LikelySafe;
}

public sealed record TestReport(IReadOnlyList<TestResult> Results)
{
    public int Total => Results.Count;
    public int Passed => Results.Count(r => r.Pass);
    public int DangerousMisses => Results.Count(r => r.DangerousMiss);
    public double Accuracy => Total == 0 ? 0 : (double)Passed / Total;

    public IEnumerable<(string Lang, int Passed, int Total)> ByLanguage() =>
        Results.GroupBy(r => r.Case.Lang)
               .OrderBy(g => g.Key)
               .Select(g => (g.Key, g.Count(r => r.Pass), g.Count()));
}

public static class TestSet
{
    /// <summary>Loads the bundled test set (an embedded resource, so it also works inside the browser).</summary>
    public static TestFile Load()
    {
        using var stream = Assembly.GetExecutingAssembly().GetManifestResourceStream("AwaazKavach.Core.testset.json")
            ?? throw new InvalidOperationException("testset.json is not embedded");
        return JsonSerializer.Deserialize(stream, CoreJsonContext.Default.TestFile) ?? new TestFile();
    }

    public static TestReport Run(RulesEngine engine, TestFile? file = null)
    {
        file ??= Load();
        return new TestReport(file.Cases.Select(c => new TestResult(c, engine.Judge(c.Text))).ToList());
    }
}

[JsonSerializable(typeof(TestFile))]
internal partial class CoreJsonContext : JsonSerializerContext;
