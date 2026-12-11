# Android "adb pair" wireless-debugging pairing — protocol notes

For the in-app pairing (Option A, fully in-app, no computer). Pinned from AOSP
`packages/modules/adb` (Apache-2.0) and the pure-Kotlin reference
`dinbtechit/spake2-boringssl` (Apache-2.0, interop-tested against BoringSSL).
Kavach is the **client** (SPAKE2 role **alice**, TLS client).

## Transport and framing

- TCP to the phone's pairing port (discovered by mDNS `_adb-tls-pairing._tcp`), then a
  **TLS 1.3** handshake (min=max=TLS1.3). Peer-cert verification is disabled on both sides
  (accept any cert); identity is a self-signed cert + private key (PEM).
- `PairingPacketHeader` (packed, 6 bytes): `uint8 version` (=1), `uint8 type`, `uint32 payload`
  **big-endian**. `payload` must be 1..`kMaxPayloadSize`=16384.
- `PairingPacket.Type`: `SPAKE2_MSG = 0`, `PEER_INFO = 1`.
- Exchange, 4 framed packets (each side writes then reads): (1) SPAKE2_MSG each way (plaintext),
  (2) PEER_INFO each way (AES-GCM ciphertext).

## SPAKE2 (BoringSSL spake25519 over Ed25519)

- Roles: client=`spake2_role_alice`, server=`spake2_role_bob`.
- Names (incl. trailing NUL, 16 bytes each): client `"adb pair client"`, server `"adb pair server"`.
- **Password = pairing-code ASCII bytes ‖ 64 bytes TLS exported keying material.**
  Exporter: `SSL_export_keying_material`, label `"adb-label"` with length 10 (includes NUL),
  no context, 64 bytes.
- `SPAKE2_MAX_MSG_SIZE=32`, `SPAKE2_MAX_KEY_SIZE=64`. Message = 32 bytes; key = 64 bytes.
- M (compressed): `5ada7e4bf6ddd9adb6626d32131c6b5c51a1e347a3478f53cfcf441b88eed12e`
- N (compressed): `10e3df0ae37d8e7a99b5fe74b44672103dbddcbd06af680d71329a11693bc778`
  - M affine x=31406539342727633121250288103050113562375374900226415211311216773867585644232,
    y=21177308356423958466833845032658859666296341766942662650232962324899758529114
  - N affine x=49918732221787544735331783592030787422991506689877079631459872391322455579424,
    y=54629554431565467720832445949441049581317094546788069926228343916274969994000
- Password scalar `ps = reduce(SHA-512(password))` (64→32 mod L). Then BoringSSL "password scalar
  hack" unless disabled: `order=L`; for i in 0..2: if bit i of the **current** `ps[0]` is set,
  `ps += order`; `order <<= 1`.
- Ephemeral private scalar: `priv = (reduce(32 random bytes)) * 8` (left-shift-3, kept in 32 bytes).
- generate_msg (alice): `pub = priv·B`; `mask = ps·M`; msg = `encode(pub + mask)` (32 bytes).
- process_msg (alice): `Q* = decode(their_msg)`; `Q = Q* + (−(ps·N))`; `dh = encode(priv·Q)`.
  Key = `SHA-512( LP(aliceName) ‖ LP(bobName) ‖ LP(aliceMsg) ‖ LP(bobMsg) ‖ LP(dh) ‖ LP(SHA-512(password)) )`,
  where `LP(x)` = 8-byte little-endian length of x, then x. Message order is Alice-first for both roles.
  (bob swaps M/N and its own/their names, but the transcript item order is the same global order.)

## AES-128-GCM (pairing_auth/aes_128_gcm.cpp)

- Key = `HKDF-SHA256(ikm = 64-byte SPAKE2 key, salt = none, info = "adb pairing_auth aes-128-gcm key"
  (32 bytes, no NUL), L = 16)`.
- AES-128-GCM, 12-byte nonce, 16-byte tag appended to ciphertext, **no AAD**.
- Nonce = 12 bytes: first 8 bytes = `enc_sequence_` / `dec_sequence_` as **little-endian uint64**,
  last 4 bytes zero. Independent enc/dec counters start at 0 and increment by 1 only on success.
- `EncryptedSize(n) = n + 16`.

## PeerInfo (pairing_connection.h)

- Packed, 8192 bytes: `uint8 type` + `uint8 data[8191]`. `kMaxPeerInfoSize = 8192`.
- `PeerInfoType`: `ADB_RSA_PUB_KEY = 0`, `ADB_DEVICE_GUID = 1`.
- For ADB_RSA_PUB_KEY the `data` carries the adb public-key line
  (`<base64 of the android_pubkey struct> <name>`), NUL-padded. android_pubkey struct is
  little-endian words: `modulus_size_words` (64 for RSA-2048), `n0inv`, `modulus[256]`, `rr[256]`,
  `exponent`. Encrypt the whole 8192-byte struct as the PEER_INFO payload.

## After pairing: connect + shell

- Our key is now authorized. mDNS `_adb-tls-connect._tcp` → connect port (changes per boot; Wireless
  debugging must be re-enabled after each reboot — unavoidable). TLS 1.3 with our cert (now trusted),
  then the adb host protocol (CNXN, then OPEN `shell:...`) to run `CallEarServer` as the shell user.

Status: SPAKE2 + Ed25519 implemented in Kotlin and offline-verified (M/N affine, base identity,
alice/bob round-trip). Remaining: AES-GCM, TLS wiring, PeerInfo, connect/shell, wizard UI, and the
bit-exact handshake test against the phone's adbd.
