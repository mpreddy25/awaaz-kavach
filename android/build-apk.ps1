# Builds the debug APK inside Docker and copies it to android\dist\. Needs only Docker Desktop.
# Usage, from the repo folder:  powershell -ExecutionPolicy Bypass -File android\build-apk.ps1
# Running it means you accept the Android SDK License Agreement for the build image.
$ErrorActionPreference = "Stop"
$here = Split-Path -Parent $MyInvocation.MyCommand.Path

docker build -t awaaz-android-build -f "$here\Dockerfile.build" --build-arg ACCEPT_ANDROID_SDK_LICENSE=yes $here
if ($LASTEXITCODE -ne 0) { throw "Build image failed" }

# Gradle's cache and the debug signing key live in Docker volumes, so rebuilds are fast and an
# update installs over the previous APK (same debug key). The key never enters the repo.
docker run --rm -v "${here}:/work" -v ak-gradle:/root/.gradle -v ak-android-debugkey:/root/.android `
    awaaz-android-build gradle --no-daemon -q assembleStandardDebug assembleHelperDebug
if ($LASTEXITCODE -ne 0) { throw "APK build failed" }

New-Item -ItemType Directory -Force "$here\dist" | Out-Null
$std = "$here\app\build\outputs\apk\standard\debug\app-standard-debug.apk"
$hlp = "$here\app\build\outputs\apk\helper\debug\app-helper-debug.apk"
Copy-Item $std "$here\dist\awaaz-kavach-companion-debug.apk" -Force
# The helper edition (call helper / accessibility) is only for installing over USB with adb.
Copy-Item $hlp "$here\dist\awaaz-kavach-companion-helper-debug.apk" -Force
# The website's "Get the Android app" download (goes live only when main is pushed).
$web = Join-Path (Split-Path -Parent $here) "src\AwaazKavach.Web\wwwroot\downloads"
New-Item -ItemType Directory -Force $web | Out-Null
Copy-Item $std "$web\awaaz-kavach.apk" -Force
Write-Host "APK: $here\dist\awaaz-kavach-companion-debug.apk (also $web\awaaz-kavach.apk) and the helper edition $here\dist\awaaz-kavach-companion-helper-debug.apk"
