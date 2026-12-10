using System.Net;
using System.Text.Json;
using AwaazKavach.Spam;
using Microsoft.Azure.Functions.Worker;
using Microsoft.Azure.Functions.Worker.Http;

namespace AwaazKavach.Spam.Functions;

/// <summary>
/// Anonymous HTTP endpoints (no keys in the app). Abuse is limited by the per-device rate limit,
/// one report per device per number per day, and "likely spam" only from 3 different devices.
/// </summary>
public sealed class SpamFunctions(Holder holder)
{
    private static readonly JsonSerializerOptions Json = new(JsonSerializerDefaults.Web);

    [Function("report")]
    public async Task<HttpResponseData> Report([HttpTrigger(AuthorizationLevel.Anonymous, "post", Route = "report")] HttpRequestData req)
    {
        if (holder.Service is null) return await Reply(req, HttpStatusCode.ServiceUnavailable, new { error = "not set up" });
        if (req.Body.CanSeek && req.Body.Length > 4096) return await Reply(req, HttpStatusCode.RequestEntityTooLarge, new { error = "too large" });
        ReportRequest? body;
        try { body = await JsonSerializer.DeserializeAsync<ReportRequest>(req.Body, Json); }
        catch (JsonException) { body = null; }
        if (body is null) return await Reply(req, HttpStatusCode.BadRequest, new { error = "bad json" });
        var (outcome, message) = await holder.Service.ReportAsync(body);
        var code = outcome switch
        {
            ReportOutcome.Accepted => HttpStatusCode.Created,
            ReportOutcome.Duplicate => HttpStatusCode.OK,
            ReportOutcome.RateLimited => HttpStatusCode.TooManyRequests,
            _ => HttpStatusCode.BadRequest,
        };
        return await Reply(req, code, new { outcome = outcome.ToString().ToLowerInvariant(), message });
    }

    [Function("lookup")]
    public async Task<HttpResponseData> Lookup([HttpTrigger(AuthorizationLevel.Anonymous, "get", Route = "lookup")] HttpRequestData req)
    {
        if (holder.Service is null) return await Reply(req, HttpStatusCode.ServiceUnavailable, new { error = "not set up" });
        var number = System.Web.HttpUtility.ParseQueryString(req.Url.Query)["number"];
        var result = await holder.Service.LookupAsync(number);
        if (result is null) return await Reply(req, HttpStatusCode.BadRequest, new { error = "not a phone number" });
        return await Reply(req, HttpStatusCode.OK, new
        {
            reports = result.Reports, distinctReporters = result.DistinctReporters,
            topReasons = result.TopReasons.Select(r => new { reason = r.Reason, kind = Reasons.Kind(r.Reason), count = r.Count }),
            kind = result.Kind,
            firstReported = result.FirstReported?.ToString("O"), lastReported = result.LastReported?.ToString("O"),
            verdict = result.Verdict, protectedSeries = result.ProtectedSeries,
        });
    }

    /// <summary>
    /// The shared spam list for the phones' offline copy: lines changed since `since` (an ISO time the
    /// previous reply gave as `updated`), each [hash, reason, reporters, verdict]. Compact on purpose.
    /// </summary>
    [Function("spamlist")]
    public async Task<HttpResponseData> SpamList([HttpTrigger(AuthorizationLevel.Anonymous, "get", Route = "spamlist")] HttpRequestData req)
    {
        if (holder.Service is null) return await Reply(req, HttpStatusCode.ServiceUnavailable, new { error = "not set up" });
        var since = System.Web.HttpUtility.ParseQueryString(req.Url.Query)["since"];
        var (entries, mark) = await holder.Service.ListAsync(since);
        return await Reply(req, HttpStatusCode.OK, new
        {
            updated = mark,
            entries = entries.Select(e => new object[] { e.Hash, e.Reason, e.Reporters, e.Verdict }),
        });
    }

    [Function("health")]
    public Task<HttpResponseData> Health([HttpTrigger(AuthorizationLevel.Anonymous, "get", Route = "health")] HttpRequestData req) =>
        Reply(req, HttpStatusCode.OK, new { ok = holder.Service is not null });

    private static async Task<HttpResponseData> Reply(HttpRequestData req, HttpStatusCode code, object body)
    {
        var res = req.CreateResponse(code);
        res.Headers.Add("Cache-Control", "no-store");
        res.Headers.Add("Content-Type", "application/json; charset=utf-8");
        await res.WriteStringAsync(JsonSerializer.Serialize(body, Json));
        return res;
    }
}
