// Awaaz Kavach voice layer: browser speech recognition in, speech synthesis out.
// Blazor calls these through JS interop. Every path degrades to text: no exception
// here should ever leave the elder with a silent, stuck screen.
(() => {
  "use strict";

  const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
  let rec = null;          // active SpeechRecognition
  let session = 0;         // increments on every start, so stale events are ignored
  let timers = [];
  let clipManifest = null; // optional pre-recorded prompts: audio/manifest.json
  let currentAudio = null;

  const clearTimers = () => { timers.forEach(clearTimeout); timers = []; };

  function supported() {
    return {
      recognition: !!SR,
      synthesis: "speechSynthesis" in window,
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
    cancelSpeech();
    if (!text) return "off";

    if (clipKey) {
      const m = await loadManifest();
      const code = lang.split("-")[0];
      const file = m && m[code] && m[code][clipKey];
      if (file && await playClip("audio/" + file)) return "clip";
    }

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

  function cancelSpeech() {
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

  window.awaaz = { supported, listen, stopListening, speak, cancelSpeech, hasVoice, getPref, setPref, copyText, print, focus, setLang };
})();
