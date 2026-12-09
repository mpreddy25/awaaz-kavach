using AwaazKavach.Spam;
using AwaazKavach.Spam.Functions;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;

// Settings (Function App configuration, never in git): SPAM_STORAGE (Table Storage connection),
// SPAM_SALT (random, made by deploy.ps1). Without them the functions answer 503 "not set up".
var host = new HostBuilder()
    .ConfigureFunctionsWorkerDefaults()
    .ConfigureServices(s => s.AddSingleton(_ =>
    {
        var conn = Environment.GetEnvironmentVariable("SPAM_STORAGE") ?? Environment.GetEnvironmentVariable("AzureWebJobsStorage");
        var salt = Environment.GetEnvironmentVariable("SPAM_SALT");
        if (string.IsNullOrWhiteSpace(conn) || string.IsNullOrWhiteSpace(salt)) return new Holder(null);
        return new Holder(new SpamService(new TableStore(conn), new Hasher(salt)));
    }))
    .Build();
host.Run();

public sealed record Holder(SpamService? Service);
