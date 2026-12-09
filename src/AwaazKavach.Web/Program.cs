using Microsoft.AspNetCore.Components.Web;
using Microsoft.AspNetCore.Components.WebAssembly.Hosting;
using AwaazKavach.Core;
using AwaazKavach.Web;
using AwaazKavach.Web.Services;

var builder = WebAssemblyHostBuilder.CreateDefault(args);
builder.RootComponents.Add<App>("#app");
builder.RootComponents.Add<HeadOutlet>("head::after");

// Everything runs in the browser: no keys, no server state. The only optional server is the
// community spam-report lookup (wwwroot/appsettings.json "SpamApi"; empty = off).
builder.Services.AddSingleton<RulesEngine>();
builder.Services.AddScoped<VoiceService>();
builder.Services.AddScoped<CheckHistory>();
builder.Services.AddScoped(_ => new HttpClient());
builder.Services.AddScoped<CommunityReports>();

await builder.Build().RunAsync();
