# ClipForge AI Editor — Product and Technical Spec

## Product
A mobile-first, prompt-driven video editor for solo creators. Users upload their own footage, describe an edit in natural language, review an editable plan, adjust visual treatments and export with explicit resolution/FPS/quality controls.

## MVP scope
- Local-only video selection and preview; raw video is not sent to an AI model by default.
- AI endpoint converts the user's text prompt into a validated, structured edit plan.
- User can review/toggle suggested actions and apply supported changes: color look, aspect ratio, opening title, and caption overlay.
- Browser canvas export with selected resolution, frame rate and bitrate; browser-supported container/codec is chosen and disclosed.
- Export status/progress and graceful failure states.
- Keep source dimensions and frame rate as defaults. Re-encoding may affect quality; untouched original can be downloaded as-is.
- Advanced actions (speech transcription, silence removal, multi-clip montage, object removal, generative video-to-video) are clearly marked as not implemented until a real pipeline is connected.

## Architecture
- Frontend/editor: React, local File API, HTMLVideoElement, Canvas, MediaRecorder where supported.
- Prompt planning: Floot server endpoint using `@floot/ai`, with Zod input validation; only prompt text goes to the model.
- Media privacy: source footage stays in browser in the MVP. Never expose API credentials in client code.
- Optional AI-generated b-roll/music/voice: separate explicit opt-in integrations; fal video-to-video model may transform footage and is paid, so never silently route footage there.
- Quality controls: Original download; export resolution 720p/1080p/4K only where browser/device can handle it; FPS and target bitrate; warn that export is a re-encode unless copying untouched source.
- Tests: schema validation, plan parser and editor capability checks; verify preview and mobile viewport before claiming completion.

## Design
Premium post-production desk: charcoal timeline, electric-lime primary action, violet AI guidance, readable timecode, compact but touch-friendly controls. Mobile responsive with the preview and prompt-first controls stacked.

## Out of scope for MVP
A full CapCut-equivalent nonlinear editor, professional multi-track audio mixing, automatic transcription-based silence removal, motion tracking, object removal, and guaranteed bit-identical quality after edits. These require additional media pipelines/models and device testing.
