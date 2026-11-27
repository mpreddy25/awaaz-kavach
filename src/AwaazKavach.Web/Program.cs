using Microsoft.AspNetCore.Components.Web;
using Microsoft.AspNetCore.Components.WebAssembly.Hosting;
using AwaazKavach.Core;
using AwaazKavach.Web;
using AwaazKavach.Web.Services;

var builder = WebAssemblyHostBuilder.CreateDefault(args);
builder.RootComponents.Add<App>("#app");
builder.RootComponents.Add<HeadOutlet>("head::after");

// Everything runs in the browser: no API, no keys, no server state.
builder.Services.AddSingleton<RulesEngine>();
builder.Services.AddScoped<VoiceService>();
builder.Services.AddScoped<CheckHistory>();

await builder.Build().RunAsync();
