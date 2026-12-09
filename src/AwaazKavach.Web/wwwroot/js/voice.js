// Awaaz Kavach voice layer: browser speech recognition in, speech synthesis out.
// Blazor calls these through JS interop. Every path degrades to text: no exception
// here should ever leave the elder with a silent, stuck screen.
(() => {
  "use strict";

  // Inside the Awaaz Kavach Android app the page runs in a WebView, where the Web Speech API
  // is missing or unreliable. The app then exposes window.KavachNative (Android's own speech
  // recogniser and text-to-speech), and NativeRecognition below gives it the same shape as
  // SpeechRecognition, so the rest of this file does not change.
  const native = window.KavachNative || null;
  const nativeSessions = {};
  const speakWaiters = {};
  let nativeSeq = 0;

  class NativeRecognition {
    constructor() {
      this.lang = "en-IN"; this.continuous = false; this.interimResults = true; this.maxAlternatives = 1;
      this.onresult = null; this.onerror = null; this.onend = null; this.onstart = null;
      this._id = "r" + (++nativeSeq);
    }
    start() {
      nativeSessions[this._id] = this;
      native.startListening(this._id, this.lang, !!this.continuous);
    }
    stop() { native.stopListening(this._id); }
    abort() { native.abortListening(this._id); }
  }

  // Called by the app: KavachBridge.event(id, type, json). type: start | result | error | end | spoken.
  window.KavachBridge = {
    event(id, type, json) {
      if (type === "spoken") { const done = speakWaiters[id]; delete speakWaiters[id]; if (done) done("tts"); return; }
      const r = nativeSessions[id];
      if (!r) return;
      const data = json ? JSON.parse(json) : {};
      if (type === "start") { if (r.onstart) r.onstart({}); }
      else if (type === "result") {
        const results = (data.results || []).map((x) => Object.assign([{ transcript: x.transcript, confidence: x.confidence || 0 }], { isFinal: !!x.isFinal }));
        if (r.onresult) r.onresult({ results, resultIndex: 0 });
      } else if (type === "error") { if (r.onerror) r.onerror({ error: data.error || "error" }); }
      else if (type === "end") { delete nativeSessions[id]; if (r.onend) r.onend({}); }
    },
  };

  const SR = native ? NativeRecognition : (window.SpeechRecognition || window.webkitSpeechRecognition);
  let rec = null;          // active SpeechRecognition
  let session = 0;         // increments on every start, so stale events are ignored
  let timers = [];
  let clipManifest = null; // optional pre-recorded prompts: audio/manifest.json
  let currentAudio = null;

  const clearTimers = () => { timers.forEach(clearTimeout); timers = []; };

  // mobile: a phone or tablet, where the call itself is on this device.
  // inApp: an in-app browser (Android WebView, Facebook, Instagram...). These usually have no
  // speech recognition even on Android, so the elder is told to open the page in Chrome.
  function supported() {
    const ua = navigator.userAgent || "";
    return {
      recognition: !!SR,
      mobile: /Android|iPhone|iPad|iPod|Mobile/i.test(ua) || (navigator.maxTouchPoints > 1 && /Macintosh/.test(ua)),
      inApp: !native && /; wv\)|FBAN|FBAV|Instagram|Line\//.test(ua),
      synthesis: !!native || "speechSynthesis" in window,
      nativeApp: !!native,
      secure: window.isSecureContext === true,
      reducedMotion: window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches,
    };
  }

  // ---------- listening ----------

  // opts: { silenceMs, noSpeechMs, maxMs }
  // Calls dotnet.OnInterim(text), then exactly one dotnet.OnDone(text, confidence, error).
  // confidence is -1 when the recogniser does not report one (Chrome often reports 0).
  function listen(dotnet, lang, opts) {
    stopListening(true);
    cancelSpeech();
    const my = ++session;
    const o = Object.assign({ silenceMs: 2000, noSpeechMs: 6000, maxMs: 25000 }, opts || {});

    if (!SR) { dotnet.invokeMethodAsync("OnDone", "", -1, "unsupported"); return; }

    let finalText = "";
    let interimText = "";
    let confSum = 0, confCount = 0;
    let heardAnything = false;
    let error = "";
    let finished = false;

    const finish = () => {
      if (finished || my !== session) return;
      finished = true;
      clearTimers();
      const text = (finalText + " " + interimText).replace(/\s+/g, " ").trim();
      const conf = confCount > 0 ? confSum / confCount : -1;
      dotnet.invokeMethodAsync("OnDone", text, conf > 0 ? conf : -1, text ? "" : error);
    };

    try {
      rec = new SR();
      rec.lang = lang;
      rec.continuous = true;
      rec.interimResults = true;
      rec.maxAlternatives = 1;
    } catch (e) {
      dotnet.invokeMethodAsync("OnDone", "", -1, "unsupported");
      return;
    }

    const armSilence = () => {
      clearTimers();
      timers.push(setTimeout(() => { try { rec && rec.stop(); } catch { } }, o.silenceMs));
      timers.push(setTimeout(() => { try { rec && rec.stop(); } catch { } }, o.maxMs));
    };

    rec.onresult = (ev) => {
      if (my !== session) return;
      heardAnything = true;
      let fin = "", inter = "";
      for (let i = 0; i < ev.results.length; i++) {
        const r = ev.results[i];
        if (r.isFinal) {
          fin += r[0].transcript + " ";
          if (typeof r[0].confidence === "number" && r[0].confidence > 0) { confSum += r[0].confidence; confCount++; }
        } else {
          inter += r[0].transcript + " ";
        }
      }
      finalText = fin.trim();
      interimText = inter.trim();
      dotnet.invokeMethodAsync("OnInterim", (finalText + " " + interimText).trim());
      armSilence();
    };

    rec.onerror = (ev) => {
      if (my !== session) return;
      const map = {
        "not-allowed": "denied",
        "service-not-allowed": "denied",
        "audio-capture": "nomic",
        "network": "network",
        "no-speech": "silence",
        "aborted": "aborted",
        "language-not-supported": "language",
      };
      error = map[ev.error] || ev.error || "error";
    };

    rec.onend = () => finish();

    // Nothing heard at all within noSpeechMs: stop and report silence.
    timers.push(setTimeout(() => {
      if (!heardAnything) { error = error || "silence"; try { rec && rec.stop(); } catch { } }
    }, o.noSpeechMs));
    timers.push(setTimeout(() => { try { rec && rec.stop(); } catch { } }, o.maxMs));

    // A previous session may still be shutting down; Chrome then throws InvalidStateError. Retry once.
    const tryStart = (retry) => {
      if (my !== session) return;
      try {
        rec.start();
      } catch (e) {
        if (retry) { setTimeout(() => tryStart(false), 250); return; }
        error = "error";
        finish();
      }
    };
    tryStart(true);
  }

  // Stop listening. If abort is true the pending result is thrown away.
  function stopListening(abort) {
    clearTimers();
    if (!rec) return;
    const r = rec;
    rec = null;
    if (abort) session++;
    try { abort ? r.abort() : r.stop(); } catch { }
  }

  // ---------- Call Guard: continuous listening to a call on speaker ----------
  // Chrome ends a continuous session after silence, about a minute of audio, or a network
  // blip; Chrome on Android often ignores continuous=true and ends after every phrase.
  // While the guard is on we reopen it. Only a session that ended within QUICK_END_MS with
  // no result counts as a failure; more than MAX_RESTARTS of those inside RESTART_WINDOW_MS
  // stop the guard and report "loop" (or "network"). Normal phrase-by-phrase endings never do.
  // While the app itself speaks, the guard is paused so it never judges its own voice.
  const MAX_RESTARTS = 5, RESTART_WINDOW_MS = 15000, QUICK_END_MS = 1000;
  const guard = { on: false, paused: false, dotnet: null, lang: "", rec: null, gen: 0, restarts: [], wake: null };

  async function wakeLock(on) {
    try {
      if (on && !guard.wake && navigator.wakeLock) guard.wake = await navigator.wakeLock.request("screen");
      if (!on && guard.wake) { await guard.wake.release(); guard.wake = null; }
    } catch { guard.wake = null; } // not supported or refused: the guard still works
  }

  function guardNotify(method, ...args) {
    try { guard.dotnet && guard.dotnet.invokeMethodAsync(method, ...args); } catch { }
  }

  function guardOpen() {
    if (!guard.on || guard.paused) return;
    const my = ++guard.gen;
    guard.lastError = ""; // judge each session on its own errors, not an older one's
    let r;
    try {
      r = new SR();
      r.lang = guard.lang;
      r.continuous = true;
      r.interimResults = true;
      r.maxAlternatives = 1;
    } catch { guardHalt("unsupported"); return; }
    guard.rec = r;
    let sent = 0;        // results already passed on as final
    let heard = false;   // any result in this session
    let started = Date.now();

    r.onresult = (ev) => {
      if (my !== guard.gen) return;
      heard = true;
      let interim = "";
      for (let i = sent; i < ev.results.length; i++) {
        const res = ev.results[i];
        if (res.isFinal) { guardNotify("OnGuardFinal", res[0].transcript); sent = i + 1; }
        else interim += res[0].transcript + " ";
      }
      guardNotify("OnGuardInterim", interim.trim());
    };

    r.onerror = (ev) => {
      if (my !== guard.gen) return;
      if (ev.error === "not-allowed" || ev.error === "service-not-allowed") guardHalt("denied");
      else if (ev.error === "audio-capture") guardHalt("nomic");
      else if (ev.error === "language-not-supported") guardHalt("language");
      else guard.lastError = ev.error; // "no-speech", "network", "aborted": onend decides whether to restart
    };

    r.onend = () => {
      if (my !== guard.gen) return;
      guard.rec = null;
      if (!guard.on || guard.paused) return;
      const now = Date.now();
      guard.restarts = guard.restarts.filter((t) => now - t < RESTART_WINDOW_MS);
      if (isQuickFailure(now - started, heard)) guard.restarts.push(now);
      if (guard.restarts.length > MAX_RESTARTS) { guardHalt(guard.lastError === "network" ? "network" : "loop"); return; }
      guardNotify("OnGuardRestart");
      setTimeout(guardOpen, 600); // Chrome needs a moment to release the microphone before start() works again
    };

    try { r.start(); }
    catch { setTimeout(() => { if (my === guard.gen) { started = Date.now(); try { r.start(); } catch { guardHalt("error"); } } }, 700); }
  }

  // A session that ended almost at once and heard nothing is a failure; anything longer, or
  // one that heard words, is Chrome's normal end of a phrase or a silence.
  function isQuickFailure(ms, heard) { return !heard && ms < QUICK_END_MS; }

  function guardClose() {
    guard.gen++;
    const r = guard.rec;
    guard.rec = null;
    try { r && r.abort(); } catch { }
  }

  // Stop for good and tell .NET why ("" when the user stopped it).
  // keepAwake: the takeover keeps the screen on until the elder dismisses it.
  function guardHalt(reason, keepAwake) {
    const was = guard.on;
    guard.on = false;
    guard.paused = false;
    guardClose();
    if (!keepAwake) wakeLock(false);
    if (was && reason) guardNotify("OnGuardStopped", reason);
  }

  function guardStart(dotnet, lang) {
    stopListening(true);
    if (!SR) { dotnet.invokeMethodAsync("OnGuardStopped", "unsupported"); return; }
    guardClose();
    Object.assign(guard, { on: true, paused: false, dotnet, lang, restarts: [], lastError: "" });
    wakeLock(true);
    guardOpen();
  }

  function guardStop(keepAwake) { guardHalt("", !!keepAwake); }

  function guardPause() { if (guard.on && !guard.paused) { guard.paused = true; guardClose(); } }
  function guardResume() {
    if (guard.on && guard.paused) { guard.paused = false; setTimeout(guardOpen, 400); } // let the speaker go quiet first
  }

  // ---------- speaking ----------

  function voicesReady() {
    return new Promise((resolve) => {
      if (!("speechSynthesis" in window)) return resolve([]);
      const v = speechSynthesis.getVoices();
      if (v.length) return resolve(v);
      let done = false;
      const t = setTimeout(() => { if (!done) { done = true; resolve(speechSynthesis.getVoices()); } }, 1200);
      speechSynthesis.onvoiceschanged = () => {
        if (!done) { done = true; clearTimeout(t); resolve(speechSynthesis.getVoices()); }
      };
    });
  }

  function pickVoice(voices, lang) {
    const want = lang.toLowerCase();
    const base = want.split("-")[0];
    const norm = (v) => (v.lang || "").replace("_", "-").toLowerCase();
    return voices.find((v) => norm(v) === want && /google|online|natural/i.test(v.name))
      || voices.find((v) => norm(v) === want)
      || voices.find((v) => norm(v).startsWith(base + "-"))
      || voices.find((v) => norm(v) === base)
      || null;
  }

  async function hasVoice(lang) {
    if (native) return !!native.canSpeak(lang);
    const voices = await voicesReady();
    return !!pickVoice(voices, lang);
  }

  async function loadManifest() {
    if (clipManifest !== null) return clipManifest;
    try {
      const res = await fetch("audio/manifest.json", { cache: "no-cache" });
      clipManifest = res.ok ? await res.json() : {};
    } catch { clipManifest = {}; }
    return clipManifest;
  }

  function playClip(url) {
    return new Promise((resolve) => {
      try {
        currentAudio = new Audio(url);
        currentAudio.onended = () => resolve(true);
        currentAudio.onerror = () => resolve(false);
        currentAudio.play().catch(() => resolve(false));
      } catch { resolve(false); }
    });
  }

  // Speak text. Prefers a bundled recording (clipKey) if one exists for this language,
  // then the browser voice. Resolves to "clip", "tts", "novoice" or "off" when finished.
  async function speak(lang, text, clipKey, rate) {
    // Never let Call Guard hear the app's own voice.
    const resumeGuard = guard.on && !guard.paused;
    if (resumeGuard) guardPause();
    try { return await speakInner(lang, text, clipKey, rate); }
    finally { if (resumeGuard) guardResume(); }
  }

  async function speakInner(lang, text, clipKey, rate) {
    cancelSpeech();
    if (!text) return "off";

    if (clipKey) {
      const m = await loadManifest();
      const code = lang.split("-")[0];
      const file = m && m[code] && m[code][clipKey];
      if (file && await playClip("audio/" + file)) return "clip";
    }

    if (native) return speakNative(lang, text, rate);
    if (!("speechSynthesis" in window)) return "off";
    const voices = await voicesReady();
    const voice = pickVoice(voices, lang);
    if (!voice) return "novoice";

    // Android Chrome can go permanently silent if speak() follows cancel() immediately.
    await new Promise((r) => setTimeout(r, 60));

    return new Promise((resolve) => {
      const u = new SpeechSynthesisUtterance(text);
      u.voice = voice;
      u.lang = voice.lang;
      u.rate = rate || 0.92;
      u.pitch = 1;
      let settled = false;
      const done = (r) => { if (!settled) { settled = true; clearTimeout(guard); resolve(r); } };
      // Chrome sometimes never fires onend; never hang the flow on it.
      const guard = setTimeout(() => done("tts"), Math.min(20000, 2500 + text.length * 110));
      u.onend = () => done("tts");
      u.onerror = () => done("tts");
      speechSynthesis.speak(u);
    });
  }

  // Android's text-to-speech, inside the app. Resolves when the app says it has finished.
  function speakNative(lang, text, rate) {
    if (!native.canSpeak(lang)) return Promise.resolve("novoice");
    const id = "s" + (++nativeSeq);
    return new Promise((resolve) => {
      const timer = setTimeout(() => { delete speakWaiters[id]; resolve("tts"); }, Math.min(20000, 2500 + text.length * 110));
      speakWaiters[id] = (r) => { clearTimeout(timer); resolve(r); };
      native.speak(id, lang, text, rate || 0.92);
    });
  }

  function cancelSpeech() {
    try { if (native) native.stopSpeaking(); } catch { }
    try { if ("speechSynthesis" in window) speechSynthesis.cancel(); } catch { }
    try { if (currentAudio) { currentAudio.pause(); currentAudio = null; } } catch { }
  }

  // ---------- small helpers ----------

  function getPref(key) { try { return localStorage.getItem(key); } catch { return null; } }
  function setPref(key, value) { try { localStorage.setItem(key, value); } catch { } }
  async function copyText(text) {
    try { await navigator.clipboard.writeText(text); return true; } catch { return false; }
  }
  function print() { window.print(); }
  function focus(id) { const el = document.getElementById(id); if (el) el.focus(); }
  function setLang(code) { document.documentElement.lang = code; }

  // ---------- installable app (PWA) and connectivity ----------

  let installEvent = null;
  window.addEventListener("beforeinstallprompt", (e) => { e.preventDefault(); installEvent = e; });
  window.addEventListener("appinstalled", () => { installEvent = null; });

  function installState() {
    const standalone = (window.matchMedia && window.matchMedia("(display-mode: standalone)").matches) || navigator.standalone === true;
    return standalone ? "installed" : installEvent ? "prompt" : "manual";
  }

  async function install() {
    if (!installEvent) return installState();
    const e = installEvent;
    installEvent = null;
    try { e.prompt(); const choice = await e.userChoice; return choice && choice.outcome === "accepted" ? "installed" : "manual"; }
    catch { return "manual"; }
  }

  // Calls dotnet.OnConnectivity(online) now and whenever it changes. Returns an id for unwatch.
  const watchers = new Map();
  let watchId = 0;
  function watchOnline(dotnet) {
    const id = ++watchId;
    const send = () => { try { dotnet.invokeMethodAsync("OnConnectivity", navigator.onLine !== false); } catch { } };
    window.addEventListener("online", send);
    window.addEventListener("offline", send);
    watchers.set(id, send);
    send();
    return id;
  }
  function unwatchOnline(id) {
    const send = watchers.get(id);
    if (!send) return;
    window.removeEventListener("online", send);
    window.removeEventListener("offline", send);
    watchers.delete(id);
  }

  // The service worker caches the app shell so screens open offline. It is registered relative
  // to the page's base href, so it also works under the GitHub Pages sub-path.
  if ("serviceWorker" in navigator && window.isSecureContext) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register(new URL("service-worker.js", document.baseURI), { updateViaCache: "none" }).catch(() => { });
    });
  }

  window.awaaz = {
    supported, listen, stopListening, speak, cancelSpeech, hasVoice, getPref, setPref, copyText, print, focus, setLang,
    guardStart, guardStop, guardPause, guardResume, isQuickFailure,
    installState, install, watchOnline, unwatchOnline,
  };
})();
