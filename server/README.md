# Awaaz Kavach community spam reports (Azure, optional)

A small server that lets every Awaaz Kavach user see what others reported about a number, for example: "Reported by 12 people: OTP/bank (9), digital arrest (3). Last report 2 hours ago."

The server is **optional**. When it is not set up, the web app and the Android app still work as before: the rules engine runs on the device, and the Android app shows its own local signs (numbers you blocked, numbers you reported, 1600/140 series, international numbers).

**Status:** the code is written and tested locally: 29 unit tests, plus a Table Storage test against Azurite in Docker. The Bicep template compiles. **It has not been deployed.** Deploying is the owner's step (below).

## What it stores, and what it never stores

| Stored | Never stored |
|---|---|
| A **keyed hash** (HMAC-SHA-256) of the reported number, normalised to E.164 | The phone number in clear |
| A keyed hash of a random id the app makes on first use | The reporter's name, phone number, contacts or location |
| The report type: fraud (OTP/bank, digital arrest/police, parcel/courier, prize/lottery, investment), ad call (loan or card offer, flat or plot sale, shopping, other sales), AI or recorded voice, other | Call audio or transcripts |
| The language (te/hi/en) and the date and time | Anything about the person who received the call |
| An optional note of up to 140 characters, with digit runs (OTPs, PINs, account numbers) and email addresses removed | |

The hash key (the "salt") is random. `deploy.ps1` makes it at deploy time and keeps it only as a Function App setting. It is never printed and never in git.

## Rules against abuse and false reports

- A device can report a number **once a day**. A device counts **once** however often it reports, so one person cannot make a number look like spam.
- Rate limit: 5 reports an hour and 20 a day per device.
- Verdict: **caution** from 1 reporter, **likely spam** from 3 different reporters. Apps show the counts and reasons in words, never just a colour.
- Numbers in the **1600** series (banks, financial and government service calls) and the **140** series (promotional calls) are refused and never labelled. TRAI's clarification of 10 July 2026 says apps may not tag, block or filter 1600 calls, nor tag or filter 140 calls (those are handled through the DND registry).
- Invalid numbers and unknown reasons are rejected. The endpoints are anonymous, so the apps hold no key. CORS allows only the live site and `localhost:8080`.
- The apps never block a call because of community reports. Only the elder's own block list blocks calls.

## Endpoints

- `POST /api/report` with body `{ "number", "reason", "note", "language", "deviceId" }`. Returns 201 accepted, 200 duplicate, 400 invalid or protected series, 429 rate limited.
- `GET /api/lookup?number=+919876543210` returns `{ reports, distinctReporters, topReasons:[{reason,count}], firstReported, lastReported, verdict: none|caution|likely_spam, protectedSeries }`.
- `GET /api/spamlist?since=<time>` returns `{ updated, entries: [[hash, reason, reporters, verdict], ...] }`: the shared list phones keep for offline checks, only lines changed since `since` (send back `updated` next time). `hash` is the first 16 hex characters of SHA-256 of `awaaz-kavach/spamlist/v1:` + the E.164 number. It has no secret, so anyone can test a number against the list; it holds no reporter data. Lookups also return `kind` (fraud, ad, robot, other).
- `GET /api/health` returns `{ ok }`.

## Code

| Folder | What |
|---|---|
| `AwaazKavach.Spam/` | The rules with no Azure dependency: number normalisation, hashing, note cleaning, thresholds, rate limits, `SpamService` |
| `AwaazKavach.Spam.Functions/` | Azure Functions (.NET 10 isolated worker): the HTTP endpoints, plus `TableStore` (Azure Table Storage) |
| `AwaazKavach.Spam.Tests/` | xUnit tests; `AzuriteTests` runs against Azurite when `AZURITE_TABLES` is set |
| `main.bicep` | Storage account, Windows Consumption plan, Function App, CORS, settings, and a monthly budget alert |
| `deploy.ps1` | The owner's one-command deploy (after `az login`) |
| `docker-compose.azurite.yml` | Local Table Storage test |

Run the tests (needs only Docker), from the repo folder:

```powershell
docker run --rm -v "${PWD}\server:/src:ro" -v ak-nuget:/root/.nuget/packages mcr.microsoft.com/dotnet/sdk:10.0 sh -c "cp -r /src /tmp/s && cd /tmp/s && dotnet test AwaazKavach.Spam.Tests"
```

```powershell
docker compose -f server/docker-compose.azurite.yml up --abort-on-container-exit --exit-code-from tests
```

## Deploy (owner only)

1. Create the Azure account yourself at https://azure.microsoft.com/free. It needs a card for identity, and you get a free credit for the first 30 days.
2. Install the Azure CLI if `az` is missing: `winget install --exact --id Microsoft.AzureCLI`, then open a new PowerShell window.
3. Sign in: `az login`.
4. From the repo folder: `powershell -ExecutionPolicy Bypass -File server\deploy.ps1`. It shows the subscription and asks you to type `yes`, then asks for the email address for the budget alert. It creates the resource group `awaaz-kavach-rg` in Central India, then builds and uploads the code in Docker. At the end it prints the Function App address.
5. Open `<address>api/health`: it should say `"ok":true`. Send that address to Claude (it is not a secret). Claude then puts it in `android/spam-api.txt` and in `src/AwaazKavach.Web/wwwroot/appsettings.json` (`"SpamApi"`), and rebuilds.

To remove everything: `az group delete --name awaaz-kavach-rg`.

## Expected cost at demo scale

- **Functions (Consumption plan):** Microsoft's pricing page lists a monthly free grant of 1 million requests and 400,000 GB-s per subscription. A demo uses a few hundred requests. Source: https://azure.microsoft.com/pricing/details/functions/. That grant is described for pay-as-you-go subscriptions; during the free account's first 30 days the free credit covers usage instead (one Microsoft Q&A answer says trial subscriptions do not get the grant: https://learn.microsoft.com/en-gb/answers/questions/789037/azure-function-app-price).
- **Storage account** (the Functions runtime and the report tables): not covered by the Functions grant (https://learn.microsoft.com/azure/azure-functions/functions-consumption-costs). Table Storage is charged per GB and per 10,000 transactions (https://azure.microsoft.com/pricing/details/storage/tables/). Microsoft's page did not show prices in our check. A third-party summary lists about $0.045 per GB-month and $0.00036 per 10,000 transactions (LRS, West US 2), so demo use should come to a few rupees at most.
- **Budget alert:** ₹100 a month by default, emailed at 50% actual spend and at 100% forecast. It only alerts; it does not stop anything. The amount is in your billing currency.

**Not verified:** a real deployment. The Consumption plan's .NET 10 support is per Microsoft's notice that .NET 10 isolated runs on every hosting plan except Linux Consumption, so the template uses the Windows Consumption plan.
