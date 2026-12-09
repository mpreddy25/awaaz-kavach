using System.Net.Http.Json;
using Microsoft.Extensions.Configuration;

namespace AwaazKavach.Web.Services;

/// <summary>
/// Optional community spam reports from the Awaaz Kavach server (Azure Functions). The address
/// comes from wwwroot/appsettings.json ("SpamApi"); empty means off and nothing is sent. Lookups
/// send only the number being checked. Any failure is silent: the rules engine still answers.
/// </summary>
public sealed class CommunityReports(HttpClient http, IConfiguration config)
{
    private readonly string _base = (config["SpamApi"] ?? "").Trim().TrimEnd('/');
    private readonly Dictionary<string, Result?> _cache = [];

    public bool On => _base.Length > 0;

    public sealed record Reason(string reason, int count);
    public sealed record Result(int reports, int distinctReporters, List<Reason>? topReasons, string? lastReported, string verdict, bool protectedSeries);

    public async Task<Result?> LookupAsync(string? number)
    {
        if (!On || string.IsNullOrWhiteSpace(number)) return null;
        var key = new string(number.Where(c => char.IsAsciiDigit(c) || c == '+').ToArray());
        if (key.Length < 8) return null;
        if (_cache.TryGetValue(key, out var hit)) return hit;
        Result? r = null;
        try
        {
            using var cts = new CancellationTokenSource(TimeSpan.FromSeconds(5));
            r = await http.GetFromJsonAsync<Result>($"{_base}/api/lookup?number={Uri.EscapeDataString(key)}", cts.Token);
        }
        catch { r = null; }
        _cache[key] = r;
        return r;
    }
}
