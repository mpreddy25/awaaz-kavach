using AwaazKavach.Spam;
using AwaazKavach.Spam.Functions;
using Microsoft.Extensions.Time.Testing;
using Xunit;

namespace AwaazKavach.Spam.Tests;

public class NumberTests
{
    [Theory]
    [InlineData("+91 98765 43210", "+919876543210")]
    [InlineData("98765-43210", "+919876543210")]
    [InlineData("09876543210", "+919876543210")]
    [InlineData("919876543210", "+919876543210")]
    [InlineData("00919876543210", "+919876543210")]
    [InlineData("+1 (202) 555-0147", "+12025550147")]
    [InlineData("0044 20 7946 0958", "+442079460958")]
    [InlineData("1600123456", "+911600123456")]
    public void Normalises(string raw, string expected) => Assert.Equal(expected, Numbers.Normalize(raw));

    [Theory]
    [InlineData(null)]
    [InlineData("")]
    [InlineData("12345")]
    [InlineData("9999999999")]
    [InlineData("0123456789")]
    [InlineData("call me 9876543210")]
    [InlineData("+0 1234 5678")]
    public void RejectsNonNumbers(string? raw) => Assert.Null(Numbers.Normalize(raw));

    [Fact]
    public void TraiSeriesAreProtected()
    {
        Assert.True(Numbers.IsProtectedSeries(Numbers.Normalize("1600 123 456")!));
        Assert.True(Numbers.IsProtectedSeries(Numbers.Normalize("1401234567")!));
        Assert.False(Numbers.IsProtectedSeries(Numbers.Normalize("9876543210")!));
    }
}

public class PolicyTests
{
    [Theory]
    [InlineData(0, "none")]
    [InlineData(1, "caution")]
    [InlineData(2, "caution")]
    [InlineData(3, "likely_spam")]
    [InlineData(40, "likely_spam")]
    public void Thresholds(int reporters, string verdict) => Assert.Equal(verdict, Policy.Verdict(reporters));

    [Fact]
    public void NoteDropsCodesAndAccountNumbers()
    {
        var n = Policy.CleanNote("He asked for OTP 482913 and my account 1234 5678 9012, mail me at a@b.in");
        Assert.DoesNotContain("482913", n);
        Assert.DoesNotContain("9012", n);
        Assert.DoesNotContain("a@b.in", n);
        Assert.True(Policy.CleanNote(new string('x', 500)).Length <= Policy.NoteMax);
    }

    [Fact]
    public void HashesAreSaltedAndNeverTheNumber()
    {
        var a = new Hasher("salt-one-0123456789").Hash("number", "+919876543210");
        var b = new Hasher("salt-two-0123456789").Hash("number", "+919876543210");
        Assert.NotEqual(a, b);
        Assert.DoesNotContain("9876543210", a);
        Assert.Throws<ArgumentException>(() => new Hasher("short"));
    }
}

public class ServiceTests
{
    private static (SpamService svc, FakeTimeProvider clock) Make()
    {
        var clock = new FakeTimeProvider(new DateTimeOffset(2026, 12, 10, 9, 0, 0, TimeSpan.Zero));
        return (new SpamService(new MemoryStore(), new Hasher("test-salt-0123456789abcdef"), clock), clock);
    }
    private static ReportRequest R(string device, string reason = "otp_bank", string number = "9876543210") =>
        new(number, reason, "", "te", device.PadRight(20, '0'));

    [Fact]
    public async Task ThreeDevicesMakeLikelySpam()
    {
        var (svc, _) = Make();
        Assert.Equal(ReportOutcome.Accepted, (await svc.ReportAsync(R("a"))).Outcome);
        Assert.Equal("caution", (await svc.LookupAsync("+91 98765 43210"))!.Verdict);
        await svc.ReportAsync(R("b", "digital_arrest"));
        await svc.ReportAsync(R("c"));
        var l = (await svc.LookupAsync("09876543210"))!;
        Assert.Equal("likely_spam", l.Verdict);
        Assert.Equal(3, l.DistinctReporters);
        Assert.Equal("otp_bank", l.TopReasons[0].Reason);
        Assert.Equal(2, l.TopReasons[0].Count);
    }

    [Fact]
    public async Task OneDeviceCannotOutvoteOthers()
    {
        var (svc, clock) = Make();
        for (var d = 0; d < 5; d++) { await svc.ReportAsync(R("same")); clock.Advance(TimeSpan.FromDays(1)); }
        var l = (await svc.LookupAsync("9876543210"))!;
        Assert.Equal(1, l.DistinctReporters);
        Assert.Equal("caution", l.Verdict);
    }

    [Fact]
    public async Task OncePerDevicePerNumberPerDay()
    {
        var (svc, _) = Make();
        Assert.Equal(ReportOutcome.Accepted, (await svc.ReportAsync(R("a"))).Outcome);
        Assert.Equal(ReportOutcome.Duplicate, (await svc.ReportAsync(R("a"))).Outcome);
    }

    [Fact]
    public async Task RateLimitPerDevice()
    {
        var (svc, _) = Make();
        var outcomes = new List<ReportOutcome>();
        for (var i = 0; i < 12; i++) outcomes.Add((await svc.ReportAsync(R("spammer", number: "98765432" + (10 + i)))).Outcome);
        Assert.Equal(Policy.MaxReportsPerDevicePerHour, outcomes.Count(o => o == ReportOutcome.Accepted));
        Assert.Equal(ReportOutcome.RateLimited, outcomes[^1]);
    }

    [Fact]
    public async Task RefusesTraiSeriesBadReasonsAndJunk()
    {
        var (svc, _) = Make();
        Assert.Equal(ReportOutcome.ProtectedSeries, (await svc.ReportAsync(R("a", number: "1600123456"))).Outcome);
        Assert.Equal(ReportOutcome.ProtectedSeries, (await svc.ReportAsync(R("a", number: "1401234567"))).Outcome);
        Assert.Equal(ReportOutcome.Invalid, (await svc.ReportAsync(R("a", reason: "hate"))).Outcome);
        Assert.Equal(ReportOutcome.Invalid, (await svc.ReportAsync(R("a", number: "hello"))).Outcome);
        Assert.Equal(ReportOutcome.Invalid, (await svc.ReportAsync(new ReportRequest("9876543210", "other", "", "en", "short"))).Outcome);
        Assert.True((await svc.LookupAsync("1600123456"))!.ProtectedSeries);
        Assert.Null(await svc.LookupAsync("not a number"));
    }
}

public class SpamListTests
{
    [Fact]
    public void HashMatchesTheApp() =>
        // The Android test PureLogicTest.spamListHashMatchesTheServer checks the same value.
        Assert.Equal("7be9d9007fed5743", PublicList.Hash("+919876543210"));

    [Theory]
    [InlineData("real_estate", "ad")]
    [InlineData("shopping", "ad")]
    [InlineData("loan_offer", "ad")]
    [InlineData("ai_voice", "robot")]
    [InlineData("otp_bank", "fraud")]
    [InlineData("loan_investment", "fraud")]
    [InlineData("other", "other")]
    public void KindsOfCall(string reason, string kind) { Assert.True(Reasons.IsValid(reason)); Assert.Equal(kind, Reasons.Kind(reason)); }

    [Fact]
    public async Task ReportsFillTheSharedListAndSyncSendsOnlyChanges()
    {
        var clock = new FakeTimeProvider(new DateTimeOffset(2026, 12, 10, 9, 0, 0, TimeSpan.Zero));
        var svc = new SpamService(new MemoryStore(), new Hasher("test-salt-0123456789abcdef"), clock);
        await svc.ReportAsync(new ReportRequest("9876543210", "real_estate", "", "te", "device-a".PadRight(20, '0')));
        await svc.ReportAsync(new ReportRequest("9876543210", "real_estate", "", "te", "device-b".PadRight(20, '0')));
        var (all, mark) = await svc.ListAsync(null);
        var e = Assert.Single(all);
        Assert.Equal(PublicList.Hash("+919876543210"), e.Hash);
        Assert.Equal(("real_estate", 2, "caution"), (e.Reason, e.Reporters, e.Verdict));
        Assert.Equal("ad", (await svc.LookupAsync("9876543210"))!.Kind);

        clock.Advance(TimeSpan.FromHours(1));
        mark = (await svc.ListAsync(mark)).Mark;                          // a sync re-sends the last 5 minutes, then moves on
        Assert.Empty((await svc.ListAsync(mark)).Entries);              // nothing new since the last sync
        await svc.ReportAsync(new ReportRequest("9123456780", "otp_bank", "", "hi", "device-c".PadRight(20, '0')));
        var (changed, _) = await svc.ListAsync(mark);
        Assert.Equal(PublicList.Hash("+919123456780"), Assert.Single(changed).Hash);
    }
}

/// <summary>Runs against Azurite (local Table Storage in Docker) when AZURITE_TABLES is set.</summary>
public class AzuriteTests
{
    [Fact]
    public async Task TableStoreRoundTrip()
    {
        var conn = Environment.GetEnvironmentVariable("AZURITE_TABLES");
        if (string.IsNullOrEmpty(conn)) return; // not running Azurite: skipped
        var svc = new SpamService(new TableStore(conn), new Hasher("azurite-salt-" + Guid.NewGuid().ToString("N")));
        var number = "98" + Random.Shared.Next(10000000, 99999999);
        foreach (var d in new[] { "dev-a", "dev-b", "dev-c" })
            Assert.Equal(ReportOutcome.Accepted, (await svc.ReportAsync(new ReportRequest(number, "parcel", "", "hi", d.PadRight(24, 'x')))).Outcome);
        Assert.Equal(ReportOutcome.Duplicate, (await svc.ReportAsync(new ReportRequest(number, "parcel", "", "hi", "dev-a".PadRight(24, 'x')))).Outcome);
        var l = (await svc.LookupAsync(number))!;
        Assert.Equal(3, l.DistinctReporters);
        Assert.Equal("likely_spam", l.Verdict);
        // The shared list: the number is in it, and the date filter works on real Table Storage.
        var (entries, mark) = await svc.ListAsync(DateTimeOffset.UtcNow.AddMinutes(-10).ToString("O"));
        var line = Assert.Single(entries, e => e.Hash == PublicList.Hash(Numbers.Normalize(number)!));
        Assert.Equal(("parcel", 3, "likely_spam"), (line.Reason, line.Reporters, line.Verdict));
        Assert.DoesNotContain((await svc.ListAsync(DateTimeOffset.UtcNow.AddMinutes(10).ToString("O"))).Entries, e => e.Hash == line.Hash);
    }
}
