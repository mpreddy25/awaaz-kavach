// Awaaz Kavach community spam reports: one Function App (Windows Consumption plan, .NET 10
// isolated) and one storage account (the Functions runtime and the report tables), plus a monthly
// budget alert on the resource group. Deploy with deploy.ps1; never run by Claude.

@description('Azure region. Central India by default.')
param location string = resourceGroup().location

@description('Short lowercase name used for the resources, e.g. awaazkavach.')
@minLength(3)
@maxLength(14)
param baseName string = 'awaazkavach'

@secure()
@description('Random salt for hashing numbers and device ids. deploy.ps1 makes one; never in git.')
param spamSalt string

@description('Monthly budget in INR for the alert (an alert only: it does not stop anything).')
param budgetInr int = 100

@description('Email address for the budget alert, entered when deploy.ps1 runs.')
param alertEmail string

@description('First day of the budget, yyyy-MM-01 (deploy.ps1 sets the current month).')
param budgetStart string

@description('Websites allowed to call the API from a browser.')
param allowedOrigins array = [
  'https://mpreddy25.github.io'
  'http://localhost:8080'
]

var suffix = uniqueString(resourceGroup().id)
var storageName = toLower(take('${baseName}${suffix}', 24))
var appName = '${baseName}-spam-${take(suffix, 6)}'

resource storage 'Microsoft.Storage/storageAccounts@2023-05-01' = {
  name: storageName
  location: location
  sku: { name: 'Standard_LRS' }
  kind: 'StorageV2'
  properties: {
    minimumTlsVersion: 'TLS1_2'
    allowBlobPublicAccess: false
    supportsHttpsTrafficOnly: true
  }
}

resource plan 'Microsoft.Web/serverfarms@2023-12-01' = {
  name: '${appName}-plan'
  location: location
  sku: { name: 'Y1', tier: 'Dynamic' }
  properties: {}
}

var storageConn = 'DefaultEndpointsProtocol=https;AccountName=${storage.name};EndpointSuffix=${environment().suffixes.storage};AccountKey=${storage.listKeys().keys[0].value}'

resource app 'Microsoft.Web/sites@2023-12-01' = {
  name: appName
  location: location
  kind: 'functionapp'
  properties: {
    serverFarmId: plan.id
    httpsOnly: true
    siteConfig: {
      netFrameworkVersion: 'v10.0'
      use32BitWorkerProcess: false
      minTlsVersion: '1.2'
      ftpsState: 'Disabled'
      cors: { allowedOrigins: allowedOrigins }
      appSettings: [
        { name: 'AzureWebJobsStorage', value: storageConn }
        { name: 'WEBSITE_CONTENTAZUREFILECONNECTIONSTRING', value: storageConn }
        { name: 'WEBSITE_CONTENTSHARE', value: toLower(appName) }
        { name: 'FUNCTIONS_EXTENSION_VERSION', value: '~4' }
        { name: 'FUNCTIONS_WORKER_RUNTIME', value: 'dotnet-isolated' }
        { name: 'SPAM_STORAGE', value: storageConn }
        { name: 'SPAM_SALT', value: spamSalt }
      ]
    }
  }
}

resource budget 'Microsoft.Consumption/budgets@2023-11-01' = {
  name: '${baseName}-budget'
  properties: {
    category: 'Cost'
    amount: budgetInr
    timeGrain: 'Monthly'
    timePeriod: { startDate: budgetStart }
    notifications: {
      actual50: {
        enabled: true
        operator: 'GreaterThanOrEqualTo'
        threshold: 50
        thresholdType: 'Actual'
        contactEmails: [ alertEmail ]
      }
      forecast100: {
        enabled: true
        operator: 'GreaterThanOrEqualTo'
        threshold: 100
        thresholdType: 'Forecasted'
        contactEmails: [ alertEmail ]
      }
    }
  }
}

output functionAppUrl string = 'https://${app.properties.defaultHostName}/'
output functionAppName string = app.name
