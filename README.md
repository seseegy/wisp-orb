# wisp-orb

Port Jetpack Compose dari Wisp Status Orb OpenCode Mobile (`ai.opencode.mobilecode`
0.8.21), direkam sebagai golden Roborazzi lewat GitHub Actions.

Sumber kebenaran: shader AGSL di `g3e.java:19`, tuning `l3e.java`
(diameter 88, restScale 0.76, dotPitch 2.2, dotSize 0.78), tint per-mode
`b3d.c()` (thinking: base `(0.55, 0.72, 0.98)`, core `(0.93, 0.96, 1.0)`),
channel suara `r3e.java`, pupil `z2e.java`.

Satu frame beku: mode thinking ("Bekerja"), t = 1.0s. Isi sel dot adalah
rekonstruksi dari rumus `i3e`/`cf.I` (bagian `cf.I` tidak ter-decompile dari
jadx, jadi konten dot mengikuti rumus yang sama, bukan byte-identik).

## Golden

- `app/screenshots/wisp_orb_thinking.png` — orb besar 360dp
- `app/screenshots/wisp_working_row.png` — baris "Bekerja / Berpikir…"

Rekam ulang: Actions → "Record Wisp Orb Goldens" → Run workflow.
Verifikasi lokal (butuh Android SDK + JDK 21): `./gradlew :app:verifyRoborazziDebug`.
