# Instagram Growth AI — owner-controlled AI server

This service runs image inference on a GPU machine you control. It does not call Pollinations, Replicate, Stability hosted inference, or another hosted AI inference API. Model weights are downloaded from the model publisher when first started, so review and accept the model's licence first.

## Hardware
- Recommended first target: NVIDIA GPU with 12–16 GB VRAM for SDXL; 24 GB is more comfortable.
- System RAM: 16–32 GB; SSD: 30–60 GB free for model/cache/output.
- CPU-only can start but image generation may be extremely slow and memory-limited.
- The default SDXL model licence/terms must be checked for your intended use. This is not a model trained from scratch.

## Run locally
Python 3.10/3.11 and a compatible PyTorch/CUDA setup are recommended. In this directory:
```bash
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000
```
First generation downloads several GB of weights. Health check: `GET http://YOUR_SERVER:8000/health`; interactive API docs: `/docs`.

Or build the CUDA Docker image on a compatible NVIDIA host:
```bash
docker build -t instagram-growth-ai-server .
docker run --gpus all -p 8000:8000 -v igai-model-cache:/root/.cache/huggingface -v igai-output:/app/output instagram-growth-ai-server
```

## Self-hosted text model (Ollama)
Install Ollama on the same server and download a model, for example `ollama pull llama3.2:3b`. Keep Ollama listening on `127.0.0.1:11434`; the FastAPI `/v1/chat` endpoint calls this local service, not a hosted inference provider. Set `OLLAMA_MODEL` to another model you have installed. The 3B model needs several GB of RAM; larger models need more.

## API
- `POST /v1/images/generations` JSON: `{"prompt":"photorealistic cinematic portrait","width":768,"height":768,"steps":25,"seed":123}`
- `POST /v1/images/edits` multipart fields: `image` file, `prompt` text, optional `strength` (0.15–0.9), `steps`.
- Response: `{"url":"/files/<generated>.png","device":"cuda","model":"..." }`
- `POST /v1/chat` JSON: `{"prompt":"Write 5 Hinglish reel hooks about filmmaking"}` (requires local Ollama)
- `GET /health`

## Important security / deployment notes
This starter is not production-hardened: add authentication, HTTPS, request quotas, cleanup/retention for generated photos, logging redaction, and a reverse proxy before exposing it publicly. Do not port-forward an unauthenticated instance to the public internet. Keep user uploads private and delete files on a retention schedule.

## Status
This is a starter implementation; it has not been deployed or load-tested from this repository. Text generation and Hindi speech endpoints are not implemented here yet. Android integration and APK build must be checked in GitHub Actions before treating the feature as working.
