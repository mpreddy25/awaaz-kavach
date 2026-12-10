# Deploys the Awaaz Kavach community spam-report server to the OWNER's Azure account.
# Before running: create the Azure free account yourself (azure.microsoft.com/free), install the
# Azure CLI, and sign in with  az login . This script never creates an account and never asks for
# payment details. Needs Docker Desktop (it builds the code inside the .NET SDK image).
#
# Usage, from the repo folder:
#   powershell -ExecutionPolicy Bypass -File server\deploy.ps1
# Optional: -ResourceGroup awaaz-kavach-rg -Location centralindia -BudgetInr 100
param(
    [string]$ResourceGroup = "awaaz-kavach-rg",
    [string]$Location = "centralindia",
    [int]$BudgetInr = 100
)
$ErrorActionPreference = "Stop"
$here = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not (Get-Command az -ErrorAction SilentlyContinue)) {
    Write-Host "The Azure CLI is not installed. Install it with:" -ForegroundColor Yellow
    Write-Host "  winget install --exact --id Microsoft.AzureCLI"
    Write-Host "then open a new PowerShell window, run  az login , and run this script again."
    exit 1
}
$account = az account show --output json 2>$null | ConvertFrom-Json
if (-not $account) {
    Write-Host "You are not signed in to Azure. Run  az login  yourself, then run this script again." -ForegroundColor Yellow
    exit 1
}
# Docker builds the code (step 3). Check it first, so nothing is half-deployed when it is not running.
function Test-Docker { $ErrorActionPreference = "Continue"; docker info --format "{{.ServerVersion}}" *> $null; return $LASTEXITCODE -eq 0 }
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) { Write-Host "Docker Desktop is not installed. Install it, start it, and run this script again." -ForegroundColor Yellow; exit 1 }
if (-not (Test-Docker)) {
    $dd = Join-Path $env:ProgramFiles "Docker\Docker\Docker Desktop.exe"
    if (Test-Path $dd) { Write-Host "Starting Docker Desktop (up to 3 minutes)..."; Start-Process $dd }
    for ($i = 0; $i -lt 36 -and -not (Test-Docker); $i++) { Start-Sleep -Seconds 5 }
    if (-not (Test-Docker)) { Write-Host "Docker Desktop is not running. Open it, wait until it says 'Engine running', and run this script again." -ForegroundColor Yellow; exit 1 }
}

Write-Host "Azure subscription: $($account.name) ($($account.id))"
$ok = Read-Host "Deploy the spam-report server into this subscription, resource group '$ResourceGroup' in ${Location}? (yes/no)"
if ($ok -ne "yes") { Write-Host "Nothing deployed."; exit 0 }

$email = Read-Host "Email address for the budget alert (Rs $BudgetInr a month; alert only)"
if ($email -notmatch "^[^@\s]+@[^@\s]+\.[^@\s]+$") { throw "That does not look like an email address." }

# The salt: kept from an earlier deploy (a new one would orphan every stored report), else a new
# random one. Stored only as a Function App setting; never printed, never in git.
$salt = $null
$existing = az functionapp list --resource-group $ResourceGroup --query "[0].name" --output tsv 2>$null
if ($existing) { $salt = az functionapp config appsettings list --resource-group $ResourceGroup --name $existing --query "[?name=='SPAM_SALT'].value | [0]" --output tsv 2>$null }
if (-not $salt) {
    $bytes = New-Object byte[] 32
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $salt = [Convert]::ToBase64String($bytes)
}

Write-Host "1/4 Resource group..."
az group create --name $ResourceGroup --location $Location --output none

Write-Host "2/4 Storage, Function App and budget alert (Bicep)..."
$start = (Get-Date -Day 1).ToString("yyyy-MM-01")
$out = az deployment group create --resource-group $ResourceGroup --template-file "$here\main.bicep" `
    --parameters spamSalt=$salt alertEmail=$email budgetInr=$BudgetInr budgetStart=$start `
    --query properties.outputs --output json | ConvertFrom-Json
$appName = $out.functionAppName.value
$url = $out.functionAppUrl.value

Write-Host "3/4 Building the functions in Docker..."
$pub = Join-Path $env:TEMP "awaaz-kavach-spam-publish"
if (Test-Path $pub) { Remove-Item -Recurse -Force $pub }
New-Item -ItemType Directory -Force $pub | Out-Null
docker run --rm -v "${here}:/src:ro" -v "${pub}:/out" -v ak-nuget:/root/.nuget/packages mcr.microsoft.com/dotnet/sdk:10.0 `
    sh -c "cp -r /src /tmp/s && cd /tmp/s && DOTNET_NOLOGO=1 dotnet publish AwaazKavach.Spam.Functions -c Release -o /out"
if ($LASTEXITCODE -ne 0) { throw "Build failed" }
$zip = "$pub.zip"
if (Test-Path $zip) { Remove-Item $zip }
Compress-Archive -Path "$pub\*" -DestinationPath $zip

Write-Host "4/4 Uploading to $appName..."
az functionapp deployment source config-zip --resource-group $ResourceGroup --name $appName --src $zip --output none

Write-Host ""
Write-Host "Done. Check it:  $($url)api/health  (should say ok: true)" -ForegroundColor Green
Write-Host "Send Claude this address (it is not a secret): $url"
Write-Host "To remove everything later:  az group delete --name $ResourceGroup"
