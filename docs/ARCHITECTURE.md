# LiveSubtitleAI

Status: planning; no APK or working transcription implementation yet.

Goal: free Android 10+ live Persian captions for permitted internal media audio.

- Capture: MediaProjection consent, AudioPlaybackCaptureConfiguration and AudioRecord, foreground mediaProjection service. Respect source application capture restrictions.
- Recognition: evaluate multilingual whisper.cpp with quantized tiny/base models, resample PCM to 16 kHz mono, bounded queue and voice activity detection.
- Translation: evaluate an offline multilingual translation model supporting Persian; verify language coverage and licensing before bundling. Preserve Persian input without translation.
- Overlay: user-granted SYSTEM_ALERT_WINDOW, TYPE_APPLICATION_OVERLAY, RTL text and adjustable position. Explicit start/stop controls.
- Privacy: local processing by default, no audio persistence or upload without explicit consent. No secrets in repository.
- Build: Gradle Android project and GitHub Actions, debug APK artifact initially. Verify dependency licenses and model provenance.
- Validation: Android 14 physical device, permitted media playback, Persian rendering, latency, memory, battery, lifecycle and capture denial. No claim of universal capture or real-time performance until measured.
