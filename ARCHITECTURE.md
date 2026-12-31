# Instagram Growth AI — Hybrid AI Architecture

## Goal

Build an Android creator app with:
- realistic text-to-image generation;
- image-to-image editing from a gallery photo;
- Hindi voice input and speech output, online and offline;
- no third-party *hosted inference APIs*. When online, inference runs on hardware controlled by the project owner. Model weights may still be open-weight third-party software; this is not the same as training a foundation model from scratch.

## Important current-state note

The existing Android prototype is **not yet compliant** with the goal above: its current source still calls Pollinations for text generation, image generation and image editing. It also has no implemented Hindi speech recognition/TTS. Do not describe the current APK as an offline model or as a tested photo editor. The architecture below is the migration target; it is not a claim that these components have been implemented or tested.

## System diagram

```mermaid
flowchart TD
  A[Android Compose app] --> B[Mode selector]
  B --> C[On-device inference]
  B --> D[Owner-controlled HTTPS API]
  C --> E[Local image model runtime]
  C --> F[Offline Hindi ASR and TTS]
  D --> G[Auth and job queue]
  G --> H[GPU image worker]
  G --> I[Hindi speech worker]
  H --> J[Generated image result]
  I --> K[Hindi audio result]
  J --> A
  K --> A
```

## Android client

- Kotlin + Jetpack Compose; package remains `com.tte.instagramgrowthai`.
- Use Android Photo Picker / `ContentResolver` for source images; do not request broad storage permission unless required.
- Keep prompts, progress, cancel/retry state, result history, save/share and model download status in the UI.
- Define a backend interface such as `ImageGenerationRepository` with separate `LocalImageEngine` and `OwnerServerClient` implementations. Select local/server/hybrid explicitly; never silently fall back to a third-party host.
- Use WorkManager for long downloads and recoverable server jobs. Use OkHttp/Retrofit (or a small HTTPS client) for the owner server.
- Store API session tokens in Android Keystore-backed storage. Never embed a permanent server secret in the APK.

## Image generation and editing

### Owner-controlled server (recommended for realistic quality)

- API service: FastAPI, HTTPS, authentication, request validation, rate limiting, job status and cancellation.
- GPU worker: ComfyUI API or a Diffusers-based worker on a GPU machine owned/managed by the project. Keep model files on that machine; no hosted inference API calls.
- Text-to-image: start with an openly available model whose license permits the intended use, such as SDXL or FLUX variants. Check the exact model card/license before deployment. FLUX model variants have different licenses and hardware needs; do not assume all are unrestricted.
- Photo editing: use an image-to-image/inpainting workflow that accepts the uploaded image plus prompt and optional mask. Preserve the original locally; make a separate output. Include user controls for strength, mask/area and aspect ratio.
- API sketch:
  - `POST /v1/images/generations` — prompt, dimensions, model profile, seed.
  - `POST /v1/images/edits` — multipart source image, prompt, optional mask, strength.
  - `GET /v1/jobs/{id}` — queued/running/succeeded/failed status.
  - `GET /v1/jobs/{id}/result` — authenticated result or short-lived owner-server URL.
- Queue jobs rather than keeping an HTTP request open during inference. Set upload/output limits, cleanup policies and access controls. Do not log private image bytes or API tokens.

### On-device mode (best-effort)

- Keep local image inference optional and installable as a separate model pack; do not put multi-GB weights inside the base APK.
- Evaluate a compatible quantized Stable Diffusion 1.5 / lightweight model with a maintained Android runtime (for example ONNX Runtime Mobile or another runtime that supports the chosen model). Runtime/model compatibility must be proven with a device benchmark before selecting it.
- Local mode should be labelled **experimental** until tested on specific devices. Use reduced resolution/steps, memory checks and graceful out-of-memory handling. A model that runs on a desktop does not automatically run on Android.
- Hybrid behaviour: local generation when the downloaded model and device pass checks; otherwise offer the owner-controlled server as an explicit choice. Never silently send a photo to a remote service.

## Hindi voice

### Offline
- Speech-to-text: evaluate an on-device Hindi-capable ASR model/runtime (for example sherpa-onnx with a compatible Hindi model, or a suitable Vosk model after checking its language/model availability).
- Text-to-speech: use Android `TextToSpeech` with a locally installed Hindi voice first. This depends on the device's installed engine/voice and is not a bundled, project-owned voice model. For a fully bundled voice, choose a Hindi-capable model/runtime only after checking its model license, APK size, latency and memory requirements.
- Provide a visible voice-pack download, language check, microphone permission explanation and typed-input fallback.

### Owner-server voice
- Deploy a Hindi-capable open-weight TTS model (evaluate AI4Bharat Indic Parler-TTS or another model with an explicit Hindi model card/license) on the owner's server; use a separate ASR worker if server-side transcription is needed.
- Suggested API: `POST /v1/speech/transcriptions` and `POST /v1/speech/synthesis`.
- Stream or return compressed audio; do not send recordings anywhere without clear user action and disclosure. Delete uploaded audio after processing unless the user opts to keep it.

## Hardware and storage expectations

These are planning estimates, not guarantees; exact requirements depend on model, quantization, resolution, runtime and concurrent workload.

| Component | Practical starting point | Notes |
|---|---|---|
| Android base app | roughly 20–60 MB is a design target, not a promise | APK size depends on native runtimes and ABIs. |
| Local lightweight image model | often 2–5+ GB download; 8 GB RAM is a more realistic starting point | Mid-range/older phones may be slow or fail due to memory pressure. |
| Local high-quality/SDXL-class model | often 6–10+ GB weights and 12–16 GB RAM or more recommended | Not suitable for many phones; no universal Android performance guarantee. |
| Owner GPU server, SDXL-class | start around 12–16 GB VRAM; more VRAM gives more headroom | 24 GB VRAM is a more comfortable target for larger models/editing workflows. |
| Owner GPU server, heavier FLUX-class models | typically 24 GB VRAM or more depending on quantization/workflow | Some variants need substantially more memory. Verify the exact model card. |
| Voice | model packs can range from tens of MB to multiple GB | Hindi quality, offline support and licenses vary by model. |

A 100 MB APK is not a realistic container for a high-quality image model. Keep weights as separate downloads or on the owner's server.

## Privacy, safety and licensing

- Make local vs server processing obvious before an image/audio upload.
- Require explicit user action before sending personal photos or voice to the owner server.
- Apply authentication, request quotas, file type/size validation and server-side abuse protection.
- No system can honestly promise literally unlimited generation: hardware, storage, power, queue capacity and model licenses impose limits.
- “No third-party hosted inference APIs” does not mean “no third-party models”: model licenses and attribution requirements still apply.

## Implementation phases

1. **Remove external inference calls** from the Android prototype and replace them with explicit “local model/server not configured” states.
2. Add the typed API contract, owner-server configuration, auth and job-status UI; test against a locally hosted mock first.
3. Deploy an owner-controlled GPU worker and test generation/editing end-to-end with sample images.
4. Add offline Hindi TTS and ASR, then benchmark Hindi voice quality and latency.
5. Prototype local image inference on a defined Android test-device matrix; ship only if stability and speed are acceptable.
6. Add model licensing notices, privacy disclosures, save/share, retries, telemetry that avoids image/audio contents, and release signing.

## Verification checklist

- [ ] No calls to third-party hosted inference endpoints remain.
- [ ] Server mode points only to a configured owner-controlled endpoint.
- [ ] Local mode works with airplane mode enabled and model packs already downloaded.
- [ ] Photo editing preserves the original and returns a separate output.
- [ ] Offline Hindi ASR/TTS tested on actual devices without network access.
- [ ] Server mode tested with authentication, failed jobs, timeouts and large uploads.
- [ ] CI build passes; install and feature tests are performed on physical Android devices.
