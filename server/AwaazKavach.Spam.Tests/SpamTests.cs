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
    }
}
