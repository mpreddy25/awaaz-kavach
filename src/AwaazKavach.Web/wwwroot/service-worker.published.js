// Awaaz Kavach offline app shell. Caches the published static files so every screen opens
// with no connection. Speech recognition still needs the internet; the app says so.
// Paths are resolved against the worker's scope, not "/", so the same file works at the
// Docker root and under the GitHub Pages sub-path (/awaaz-kavach/).
self.importScripts("./service-worker-assets.js");

const CACHE_PREFIX = "awaaz-kavach-";
const CACHE = CACHE_PREFIX + self.assetsManifest.version;
const scope = new URL(self.registration.scope);
const include = [/\.dll$/, /\.wasm$/, /\.html$/, /\.js$/, /\.json$/, /\.css$/, /\.woff2?$/, /\.png$/, /\.svg$/, /\.ico$/, /\.dat$/, /\.webmanifest$/, /\.mp3$/];
const exclude = [/^service-worker\.js$/, /\.pdb$/];

self.addEventListener("install", (event) => event.waitUntil(onInstall()));
self.addEventListener("activate", (event) => event.waitUntil(onActivate()));
self.addEventListener("fetch", (event) => {
    if (event.request.method !== "GET") return;
    event.respondWith(onFetch(event.request));
});

async function onInstall() {
    const cache = await caches.open(CACHE);
    const assets = self.assetsManifest.assets
        .filter((a) => include.some((p) => p.test(a.url)) && !exclude.some((p) => p.test(a.url)));
    await Promise.all(assets.map(async (a) => {
        const url = new URL(a.url, scope).href;
        // index.html is edited after publish (base href on GitHub Pages), so it skips the integrity check.
        const opts = a.url.endsWith(".html") ? { cache: "no-cache" } : { integrity: a.hash, cache: "no-cache" };
        try {
            const res = await fetch(new Request(url, opts));
            if (res.ok) await cache.put(url, res);
        } catch { /* one missing file must not block the rest of the offline cache */ }
    }));
    self.skipWaiting();
}

async function onActivate() {
    const keys = await caches.keys();
    await Promise.all(keys.filter((k) => k.startsWith(CACHE_PREFIX) && k !== CACHE).map((k) => caches.delete(k)));
    await self.clients.claim();
}

async function onFetch(request) {
    const url = new URL(request.url);
    if (url.origin !== scope.origin) return fetch(request);
    // Screens (/, /guard, /about ...) are all index.html.
    const isPage = request.mode === "navigate";
    const key = isPage ? new URL("index.html", scope).href : request.url;
    const cache = await caches.open(CACHE);
    if (isPage) {
        // Network first for the page so a new build is picked up; cache when offline.
        try {
            const res = await fetch(request);
            if (res.ok) return res;
        } catch { }
        return (await cache.match(key)) || fetch(request);
    }
    if (isOwnScript(url)) {
        // js/voice.js and css/app.css keep the same name in every build. Cache-first would hand a
        // new build the old file from the previous worker's cache (a new Call Guard page then found
        // no awaaz.guardStart and said "this browser cannot listen"). Network first, no HTTP cache;
        // the cached copy only when offline.
        try {
            const res = await fetch(request, { cache: "no-cache" });
            if (res.ok) { cache.put(key, res.clone()); return res; }
        } catch { }
        return (await cache.match(key)) || fetch(request);
    }
    return (await cache.match(key)) || fetch(request);
}

// Our own unfingerprinted files. Everything under _framework/ has a content hash in its name.
function isOwnScript(url) {
    const path = url.pathname.slice(scope.pathname.length);
    return /^(js|css)\/[^/]+\.(js|css)$/.test(path);
}
