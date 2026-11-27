# Awaaz Kavach: one container, static Blazor WebAssembly app served by nginx.
# No secrets, no database, no .NET runtime needed at run time.

# ---- build ----
FROM mcr.microsoft.com/dotnet/sdk:10.0 AS build
WORKDIR /src
ENV DOTNET_CLI_TELEMETRY_OPTOUT=1 DOTNET_NOLOGO=1

# Restore first so Docker caches packages between builds.
COPY src/AwaazKavach.Core/AwaazKavach.Core.csproj src/AwaazKavach.Core/
COPY src/AwaazKavach.Web/AwaazKavach.Web.csproj src/AwaazKavach.Web/
RUN dotnet restore src/AwaazKavach.Web/AwaazKavach.Web.csproj

COPY src/ src/
RUN dotnet publish src/AwaazKavach.Web/AwaazKavach.Web.csproj -c Release -o /app/publish --no-restore

# ---- serve ----
FROM nginx:1.27-alpine
COPY deploy/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/publish/wwwroot /usr/share/nginx/html
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s CMD wget -qO- http://127.0.0.1:8080/healthz || exit 1
