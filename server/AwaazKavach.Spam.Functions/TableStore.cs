using Azure;
using Azure.Data.Tables;

namespace AwaazKavach.Spam.Functions;

/// <summary>
/// Reports in Azure Table Storage. Table "reports": PartitionKey = number hash, RowKey = day +
/// device hash, so one device can report a number once a day (a second insert conflicts).
/// Table "devicecounts": PartitionKey = device hash, RowKey = hour or day, for the rate limit.
/// </summary>
public sealed class TableStore : ISpamStore
{
    private readonly TableClient _reports;
    private readonly TableClient _counts;
    private readonly TableClient _list;

    public TableStore(string connectionString)
    {
        var svc = new TableServiceClient(connectionString);
        _reports = svc.GetTableClient("reports");
        _counts = svc.GetTableClient("devicecounts");
        _list = svc.GetTableClient("spamlist");
        _reports.CreateIfNotExists();
        _counts.CreateIfNotExists();
        _list.CreateIfNotExists();
    }

    public async Task<bool> TryAddAsync(StoredReport r, CancellationToken ct = default)
    {
        var e = new TableEntity(r.NumberHash, Policy.Day(r.At) + "_" + r.DeviceHash)
        {
            ["Device"] = r.DeviceHash, ["Reason"] = r.Reason, ["Language"] = r.Language, ["Note"] = r.Note, ["At"] = r.At,
        };
        try { await _reports.AddEntityAsync(e, ct); return true; }
        catch (RequestFailedException ex) when (ex.Status == 409) { return false; }
    }

    public async Task<IReadOnlyCollection<StoredReport>> ForNumberAsync(string numberHash, CancellationToken ct = default)
    {
        var list = new List<StoredReport>();
        await foreach (var e in _reports.QueryAsync<TableEntity>(x => x.PartitionKey == numberHash, maxPerPage: 500, cancellationToken: ct))
        {
            list.Add(new StoredReport(numberHash, e.GetString("Device") ?? "", e.GetString("Reason") ?? "other",
                e.GetString("Language") ?? "en", e.GetString("Note") ?? "", e.GetDateTimeOffset("At") ?? e.Timestamp ?? DateTimeOffset.UtcNow));
            if (list.Count >= 2000) break;
        }
        return list;
    }

    public async Task<(int Hour, int Day)> CountDeviceAsync(string deviceHash, DateTimeOffset at, CancellationToken ct = default) =>
        (await Bump(deviceHash, "h" + Policy.Hour(at), ct), await Bump(deviceHash, "d" + Policy.Day(at), ct));

    // The shared spam list: one partition ("v1"), RowKey = the public hash of the number.
    public Task UpsertListAsync(ListEntry e, CancellationToken ct = default) =>
        _list.UpsertEntityAsync(new TableEntity("v1", e.Hash)
        {
            ["Reason"] = e.Reason, ["Reporters"] = e.Reporters, ["Verdict"] = e.Verdict, ["Updated"] = e.Updated,
        }, TableUpdateMode.Replace, ct);

    public async Task<IReadOnlyList<ListEntry>> ListSinceAsync(DateTimeOffset since, int max, CancellationToken ct = default)
    {
        var list = new List<ListEntry>();
        var from = since < new DateTimeOffset(2000, 1, 1, 0, 0, 0, TimeSpan.Zero) ? new DateTimeOffset(2000, 1, 1, 0, 0, 0, TimeSpan.Zero) : since;
        var filter = TableClient.CreateQueryFilter($"PartitionKey eq 'v1' and Updated ge {from}");
        await foreach (var e in _list.QueryAsync<TableEntity>(filter, maxPerPage: 1000, cancellationToken: ct))
        {
            list.Add(new ListEntry(e.RowKey, e.GetString("Reason") ?? "other", e.GetInt32("Reporters") ?? 0,
                e.GetString("Verdict") ?? "none", e.GetDateTimeOffset("Updated") ?? e.Timestamp ?? DateTimeOffset.UtcNow));
            if (list.Count >= max) break;
        }
        return list.OrderBy(x => x.Updated).ToList();
    }

    // Optimistic concurrency: retry when two requests race on the same counter.
    private async Task<int> Bump(string pk, string rk, CancellationToken ct)
    {
        for (var i = 0; i < 5; i++)
        {
            try
            {
                var got = await _counts.GetEntityIfExistsAsync<TableEntity>(pk, rk, cancellationToken: ct);
                if (!got.HasValue)
                {
                    await _counts.AddEntityAsync(new TableEntity(pk, rk) { ["Count"] = 1 }, ct);
                    return 1;
                }
                var e = got.Value!;
                var n = (e.GetInt32("Count") ?? 0) + 1;
                e["Count"] = n;
                await _counts.UpdateEntityAsync(e, e.ETag, TableUpdateMode.Replace, ct);
                return n;
            }
            catch (RequestFailedException ex) when (ex.Status is 409 or 412) { }
        }
        return int.MaxValue; // could not count: treat as limited
    }
}
