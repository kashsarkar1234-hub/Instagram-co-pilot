"""Owner-controlled image generation API for Instagram Growth AI.

Loads open-weight Diffusers models locally/on your own GPU server. No hosted AI inference API.
First run downloads model weights from their publisher; review model licences before use.
"""
import io, os, uuid, requests
from pathlib import Path
from typing import Optional
from fastapi import FastAPI, UploadFile, File, Form, HTTPException
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles
from pydantic import BaseModel, Field
from PIL import Image
import torch
from diffusers import AutoPipelineForText2Image, AutoPipelineForImage2Image

MODEL_ID = os.getenv("IMAGE_MODEL_ID", "stabilityai/stable-diffusion-xl-base-1.0")
DEVICE = "cuda" if torch.cuda.is_available() else "cpu"
DTYPE = torch.float16 if DEVICE == "cuda" else torch.float32
OUT = Path(os.getenv("OUTPUT_DIR", "/app/output"))
OUT.mkdir(parents=True, exist_ok=True)
app = FastAPI(title="Instagram Growth AI Owner Server", version="0.1.0")
app.mount("/files", StaticFiles(directory=str(OUT)), name="files")
text_pipe = None
edit_pipe = None

class GenerateRequest(BaseModel):
    prompt: str = Field(min_length=2, max_length=2500)
    width: int = 768
    height: int = 768
    steps: int = 35
    seed: Optional[int] = None

def load_pipelines():
    global text_pipe, edit_pipe
    if text_pipe is None:
        kwargs = {"torch_dtype": DTYPE, "use_safetensors": True}
        if DEVICE == "cuda": kwargs["variant"] = "fp16"
        text_pipe = AutoPipelineForText2Image.from_pretrained(MODEL_ID, **kwargs)
        text_pipe.to(DEVICE)
        if DEVICE == "cuda":
            text_pipe.enable_attention_slicing()
        edit_pipe = AutoPipelineForImage2Image.from_pipe(text_pipe)
        edit_pipe.to(DEVICE)
    return text_pipe, edit_pipe

def save_image(image):
    name = f"{uuid.uuid4().hex}.png"
    image.save(OUT / name, format="PNG")
    return {"url": f"/files/{name}", "device": DEVICE, "model": MODEL_ID}

@app.get("/health")
def health():
    return {"status": "ok", "device": DEVICE, "model_loaded": text_pipe is not None, "model_id": MODEL_ID}

@app.post("/v1/images/generations")
def generate(req: GenerateRequest):
    try:
        pipe, _ = load_pipelines()
        generator = torch.Generator(device=DEVICE).manual_seed(req.seed) if req.seed is not None else None
        result = pipe(prompt=req.prompt + ", photorealistic, high detail, realistic skin texture, natural lighting, sharp focus, professional photography", negative_prompt="blurry, low resolution, plastic skin, over-smoothed face, distorted face, asymmetrical eyes, bad anatomy, extra fingers, malformed hands, duplicate person, watermark, text, jpeg artifacts", width=max(512, min(1024, req.width)), height=max(512, min(1024, req.height)), num_inference_steps=max(20, min(50, req.steps)), guidance_scale=7.0, generator=generator)
        return save_image(result.images[0])
    except Exception as e:
        raise HTTPException(500, f"Image generation failed: {type(e).__name__}: {str(e)[:300]}")

@app.post("/v1/images/edits")
async def edit(prompt: str = Form(...), image: UploadFile = File(...), strength: float = Form(0.28), steps: int = Form(35)):
    if not image.content_type or not image.content_type.startswith("image/"):
        raise HTTPException(415, "Upload a supported image file.")
    try:
        raw = await image.read()
        if len(raw) > 15 * 1024 * 1024: raise HTTPException(413, "Image must be 15 MB or smaller.")
        source = Image.open(io.BytesIO(raw)).convert("RGB")
        source.thumbnail((1024, 1024))
        _, pipe = load_pipelines()
        result = pipe(prompt=prompt + ", preserve the same person identity and facial likeness, same facial geometry, eyes, nose, lips, skin tone and age, realistic natural skin texture", negative_prompt="different person, changed identity, altered face shape, asymmetrical eyes, deformed face, plastic skin, blurry, low quality, distorted hands, watermark, text", image=source, strength=max(0.20, min(0.80, strength)), num_inference_steps=max(20, min(50, steps)), guidance_scale=5.5)
        return save_image(result.images[0])
    except HTTPException: raise
    except Exception as e:
        raise HTTPException(500, f"Photo editing failed: {type(e).__name__}: {str(e)[:300]}")

@app.get("/")
def root():
    return {"name": "Instagram Growth AI Owner Server", "docs": "/docs", "health": "/health"}


class ChatRequest(BaseModel):
    prompt: str = Field(min_length=1, max_length=8000)

@app.post("/v1/chat")
def chat(req: ChatRequest):
    """Use Ollama running on this same owner-controlled server (default model llama3.2:3b)."""
    ollama_url = os.getenv("OLLAMA_URL", "http://127.0.0.1:11434/api/generate")
    ollama_model = os.getenv("OLLAMA_MODEL", "llama3.2:3b")
    try:
        response = requests.post(ollama_url, json={"model": ollama_model, "prompt": req.prompt, "stream": False}, timeout=180)
        response.raise_for_status()
        data = response.json()
        answer = data.get("response", "").strip()
        if not answer:
            raise ValueError("Ollama returned an empty response")
        return {"text": answer, "model": ollama_model}
    except Exception as e:
        raise HTTPException(502, f"Self-hosted chat model unavailable: {type(e).__name__}: {str(e)[:250]}")
