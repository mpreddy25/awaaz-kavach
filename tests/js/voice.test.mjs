// Tests for wwwroot/js/voice.js: the browser-support check and the Call Guard restart loop.
// No packages needed: node --test tests/js
// voice.js runs inside a fake window with a fake clock and a fake SpeechRecognition.
import { test } from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import vm from "node:vm";

const source = readFileSync(new URL("../../src/AwaazKavach.Web/wwwroot/js/voice.js", import.meta.url), "utf8");

const UA = {
  androidChrome: "Mozilla/5.0 (Linux; Android 14; SM-A146B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36",
  androidWebView: "Mozilla/5.0 (Linux; Android 14; SM-A146B Build/UP1A; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/131.0.0.0 Mobile Safari/537.36",
  facebook: "Mozilla/5.0 (Linux; Android 14; SM-A146B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 [FBAN/EMA;FBLC/en_US;FBAV/400.0.0.0]",
  desktopChrome: "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
  iphoneSafari: "Mozilla/5.0 (iPhone; CPU iPhone OS 18_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Mobile/15E148 Safari/604.1",
};

/** Loads voice.js in a fresh fake browser. SR: the constructor to expose, or null. */
function load({ ua, SR = null, prefixed = true, native = null }) {
  const clock = { now: 0, timers: [] };
  const win = {
    navigator: { userAgent: ua, maxTouchPoints: 0 },
    isSecureContext: true,
    matchMedia: () => ({ matches: false }),
    addEventListener() { }, removeEventListener() { },
    Date: { now: () => clock.now },
    setTimeout: (fn, ms) => { clock.timers.push({ at: clock.now + ms, fn }); return clock.timers.length; },
    clearTimeout() { },
    Promise, Math, JSON, URL, Object, Array, String, RegExp, Error,
  };
  if (SR) win[prefixed ? "webkitSpeechRecognition" : "SpeechRecognition"] = SR;
  if (native) win.KavachNative = native;
  win.window = win;
  vm.createContext(win);
  vm.runInContext(source, win);
  // Run due timers in time order, moving the clock forward.
  clock.advance = (ms) => {
    const end = clock.now + ms;
    for (; ;) {
      clock.timers.sort((a, b) => a.at - b.at);
      const next = clock.timers[0];
      if (!next || next.at > end) break;
      clock.timers.shift();
      clock.now = next.at;
      next.fn();
    }
    clock.now = end;
  };
  return { awaaz: win.awaaz, clock, win };
}

class FakeSR {
  static all = [];
  constructor() { FakeSR.all.push(this); }
  start() { }
  stop() { }
  abort() { }
}

test("Chrome on Android, with webkitSpeechRecognition, is supported", () => {
  const s = load({ ua: UA.androidChrome, SR: FakeSR }).awaaz.supported();
  assert.equal(s.recognition, true);
  assert.equal(s.mobile, true);
  assert.equal(s.inApp, false);
});

test("an unprefixed SpeechRecognition counts too", () => {
  assert.equal(load({ ua: UA.androidChrome, SR: FakeSR, prefixed: false }).awaaz.supported().recognition, true);
});

test("Android WebView and Facebook's browser are flagged as in-app", () => {
  assert.equal(load({ ua: UA.androidWebView }).awaaz.supported().inApp, true);
  assert.equal(load({ ua: UA.facebook }).awaaz.supported().inApp, true);
});

test("desktop is not mobile; iPhone is", () => {
  assert.equal(load({ ua: UA.desktopChrome, SR: FakeSR }).awaaz.supported().mobile, false);
  assert.equal(load({ ua: UA.iphoneSafari }).awaaz.supported().mobile, true);
});

test("only a quick end with no result counts as a failure", () => {
  const { awaaz } = load({ ua: UA.androidChrome, SR: FakeSR });
  assert.equal(awaaz.isQuickFailure(200, false), true);
  assert.equal(awaaz.isQuickFailure(200, true), false);
  assert.equal(awaaz.isQuickFailure(4000, false), false);
});

/** Starts the guard and returns a log of what it told .NET. */
function startGuard(ua) {
  FakeSR.all = [];
  const { awaaz, clock } = load({ ua, SR: FakeSR });
  const calls = [];
  const dotnet = { invokeMethodAsync: (m, ...a) => { calls.push([m, ...a]); return Promise.resolve(); } };
  awaaz.guardStart(dotnet, "te-IN");
  return { calls, clock, current: () => FakeSR.all.at(-1) };
}

const phrase = (text) => ({ results: Object.assign([Object.assign([{ transcript: text }], { isFinal: true })], {}) });

test("Android phrase-by-phrase endings never stop the guard", () => {
  const { calls, clock, current } = startGuard(UA.androidChrome);
  for (let i = 0; i < 40; i++) {           // 40 phrases, one session each, about 2 s apart
    const r = current();
    clock.advance(1500);
    r.onresult(phrase("hello " + i));
    r.onend();
    clock.advance(700);                    // the 600 ms reopen
  }
  assert.equal(calls.filter(([m]) => m === "OnGuardStopped").length, 0);
  assert.equal(calls.filter(([m]) => m === "OnGuardFinal").length, 40);
  assert.equal(FakeSR.all.length, 41);
});

test("silent sessions that last a few seconds keep going", () => {
  const { calls, clock, current } = startGuard(UA.androidChrome);
  for (let i = 0; i < 20; i++) {
    const r = current();
    clock.advance(5000);                   // "no-speech" after about 5 s
    r.onerror({ error: "no-speech" });
    r.onend();
    clock.advance(700);
  }
  assert.equal(calls.filter(([m]) => m === "OnGuardStopped").length, 0);
});

test("instant failures stop the guard instead of looping", () => {
  const { calls, clock, current } = startGuard(UA.androidChrome);
  for (let i = 0; i < 10; i++) {
    const r = current();
    clock.advance(100);
    r.onerror({ error: "network" });
    r.onend();
    clock.advance(700);
  }
  assert.deepEqual(calls.filter(([m]) => m === "OnGuardStopped"), [["OnGuardStopped", "network"]]);
});

/** A fake Android app bridge that records calls. */
function fakeNative() {
  const calls = [];
  return {
    calls,
    startListening: (id, lang, cont) => calls.push(["start", id, lang, cont]),
    stopListening: (id) => calls.push(["stop", id]),
    abortListening: (id) => calls.push(["abort", id]),
    canSpeak: (lang) => lang !== "xx-IN",
    speak: (id, lang, text) => calls.push(["speak", id, lang, text]),
    stopSpeaking: () => calls.push(["stopSpeaking"]),
  };
}

test("inside the Android app (WebView) the native bridge is used and nothing says open in Chrome", () => {
  const { awaaz } = load({ ua: UA.androidWebView, native: fakeNative() });
  const s = awaaz.supported();
  assert.equal(s.recognition, true);
  assert.equal(s.inApp, false);
  assert.equal(s.nativeApp, true);
  assert.equal(s.synthesis, true);
});

test("Call Guard runs on the native recogniser and gets its words", () => {
  const native = fakeNative();
  const { awaaz, win } = load({ ua: UA.androidWebView, native });
  const got = [];
  const dotnet = { invokeMethodAsync: (m, ...a) => { got.push([m, ...a]); return Promise.resolve(); } };
  awaaz.guardStart(dotnet, "te-IN");
  const start = native.calls.find((c) => c[0] === "start");
  assert.deepEqual(start.slice(2), ["te-IN", true]);
  win.KavachBridge.event(start[1], "result", JSON.stringify({ results: [{ transcript: "tell me the OTP", isFinal: true }] }));
  assert.deepEqual(got.find(([m]) => m === "OnGuardFinal"), ["OnGuardFinal", "tell me the OTP"]);
});

test("speech goes to the app's text-to-speech and resolves when the app says it finished", async () => {
  const native = fakeNative();
  const { awaaz, win } = load({ ua: UA.androidWebView, native });
  const p = awaaz.speak("hi-IN", "नमस्ते");
  for (let i = 0; i < 5; i++) await new Promise((r) => setImmediate(r));
  const sp = native.calls.find((c) => c[0] === "speak");
  assert.ok(sp, "speak was called");
  win.KavachBridge.event(sp[1], "spoken", "");
  assert.equal(await p, "tts");
  assert.equal(await awaaz.speak("xx-IN", "x"), "novoice");
});
