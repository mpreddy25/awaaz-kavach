# Server route for hearing the live caller (scope)

Status: scoping only, nothing built. Written 11 Dec 2026 after the on-device
speaker-mic path was proven unable to hear the caller (the phone's own call-path
echo canceller strips the far-end before any app sees it; see
`docs/DECISIONS.md` and the call-ear work). This is the only setup-light way left
to hear the live caller on an ordinary, unrooted phone.

All prices below are INDICATIVE and must be confirmed with the vendors before
anyone relies on them. The owner handles accounts, quotes and any spend.

## The idea

Route the elder's calls through a Kavach cloud number. The platform bridges the
call back to the elder's phone and, in parallel, streams the audio to speech-to-
text and the existing rules engine. On a scam pattern it warns in near-real-time
(a spoken beep on the line, or a push/SMS to the elder and family).

## How it would have to work, and the key constraint

A server cannot tap the audio of a normal GSM call to the elder's existing
number. The call has to actually pass through the platform. The realistic path:

1. The elder sets call forwarding (conditional or unconditional) of incoming
   calls to a Kavach cloud number. This is a one-time dial of a carrier code, so
   it is setup-light, not truly zero-setup.
2. Kavach answers on the cloud number, bridges a second leg out to the elder's
   phone, and streams the mixed audio to STT + the rules engine.
3. On a hit, Kavach warns the elder (and optionally family).

Consequences of this shape:
- Every monitored call costs TWO telephony legs (inbound + the bridge back).
- It changes the elder's calling experience (all calls now route via Kavach).
- It adds latency and a hard dependency on the telephony provider's uptime.

## Rough monthly cost per elder

Assume Indian CPaaS (Exotel or Twilio) + a cloud STT (Google Speech-to-Text v2).
Rates at about Rs 84 per US dollar.

Per monitored MINUTE (indicative):
- Inbound leg:            ~Rs 0.30 - 0.80
- Bridge-back leg:        ~Rs 0.50 - 0.80
- Real-time STT:          ~Rs 1.30  (Google v2 standard, about $0.016/min first tier)
- Streaming add-on:       UNKNOWN - Exotel AgentStream is quote-only (contact sales)
  => roughly Rs 2.5 - 4 per monitored minute, plus the unknown streaming fee.

Fixed per elder:
- Dedicated virtual number rental: ~Rs 100 - 500 / month each, plus a one-time
  activation. This is the dominant cost and the main scaling problem: a shared
  number pool can cut it, but then each elder's calls must be told apart, which
  needs more engineering.

Two usage scenarios:
- Light  (about 20 monitored min/month): ~Rs 150 - 580 / elder / month
- Heavy  (about 90 monitored min/month): ~Rs 325 - 900 / elder / month

At 10,000 families that is roughly Rs 15 lakh - 90 lakh per month. So the route
needs a payer: a family subscription, an NGO/CSR sponsor, or a government scheme.
It cannot be free to the elder.

## Dependencies and what breaks if it gets costly

- Telephony provider (Exotel/Twilio/Plivo): per-minute + per-number + streaming.
  If prices rise or a number is reclaimed, monitoring stops for that elder.
- STT provider: per-minute. Telugu and Hindi are supported by Google/Azure, but
  recognition quality on phone-call audio must be tested, not assumed.
- If any paid layer is unfunded, the product falls back to its zero-setup core
  (the elder recounts the call; the rules engine judges) and to the USB ear for
  a single supervised phone.

## Legal and consent (serious, not a footnote)

Transcribing a live call on a server creates personal data and records a third
party (the caller) who has not consented.
- DPDP Act: consent must be free, specific, informed and unambiguous. A blanket
  "this call may be monitored" is weak. The elder can consent for themselves; the
  caller's side is the hard part.
- Interception/monitoring of calls by a third party also sits under older
  telecom/IT law that this scope has not cleared. Needs real legal review before
  any launch.
This is a genuine blocker for a production launch, independent of cost.

## Honest assessment and recommendation

Technically possible, but: setup-light (not zero), a real recurring per-elder
cost of roughly Rs 150 - 900/month dominated by numbers and telephony, a serious
consent/legal question around recording the caller, and added latency and
provider dependence.

Recommendation:
- Hackathon/finale: do NOT build this. Keep the USB ear for the demo (it hears
  the caller cleanly) and the recount flow as the zero-setup real-user product.
- Pitch deck: present the server route honestly as the future "at-scale" path,
  with these costs, the payer question, and the consent dependency stated plainly.
  That honesty is itself a point in the deck's favour.
- If pursued later: get firm quotes (Exotel AgentStream streaming rate, number
  rental), a legal opinion on caller consent, and prototype with one number
  before committing to per-elder numbers.

## Sources (indicative, verify before relying)

- Exotel voice API / pricing model: https://developer.exotel.com/docs/billing/pricing-model , https://exotel.com/blog/voice-call-api-in-india/
- Twilio India voice pricing: https://www.twilio.com/en-us/voice/pricing/in
- Google Cloud Speech-to-Text pricing: https://cloud.google.com/speech-to-text/pricing/
- Call-recording compliance in India (DPDP vs TRAI): https://exotel.com/glossary/call-recording-compliance-in-india/ , https://caller.digital/blog/dpdp-vs-trai-consent-voice-recordings-audit-trail-india-2026
