#!/usr/bin/env python3
"""
Generates consistent luxury dark-slate studio food photography for all 115 HealthTrack
recipes in 2x2 grids (29 calls total) using Gemini Image Generation API, slices them
into 512x512 WebP files inside ./r2_assets_ready/recipes/, ready for Cloudflare R2 upload.

Usage:
  GEMINI_API_KEY="AIza..." python3 docs/r2_media_pipeline/generate_ai_recipes.py
  ./docs/r2_media_pipeline/upload_to_r2.sh <BUCKET_NAME>
"""
import base64
import io
import json
import os
import pathlib
import sys
import time
import urllib.request
from PIL import Image

ROOT = pathlib.Path("/Users/P36039/Desktop/Uygulamalar/MyProjects/HealthTrack")
MANIFEST = json.loads((ROOT / "docs/r2_media_pipeline/media_manifest.json").read_text())
OUT_DIR = ROOT / "r2_assets_ready/recipes"
OUT_DIR.mkdir(parents=True, exist_ok=True)

API_KEY = os.environ.get("GEMINI_API_KEY", "").strip()
MODEL = os.environ.get("GEMINI_IMAGE_MODEL", "gemini-2.5-flash-image")


def call_gemini_image(prompt: str) -> bytes:
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{MODEL}:generateContent?key={API_KEY}"
    payload = {
        "contents": [{"parts": [{"text": prompt}]}],
        "generationConfig": {"responseModalities": ["IMAGE"]},
    }
    req = urllib.request.Request(
        url,
        data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=90) as resp:
        data = json.loads(resp.read().decode("utf-8"))
    for cand in data.get("candidates", []):
        for part in cand.get("content", {}).get("parts", []):
            inline = part.get("inlineData") or part.get("inline_data")
            if inline and inline.get("data"):
                return base64.b64decode(inline["data"])
    raise RuntimeError(f"No image returned: {str(data)[:300]}")


def slice_2x2(img_bytes: bytes, recipe_ids: list[str]):
    im = Image.open(io.BytesIO(img_bytes)).convert("RGB")
    w, h = im.size
    cw, ch = w / 2.0, h / 2.0
    inset = 0.03
    coords = [(0, 0), (1, 0), (0, 1), (1, 1)]
    for idx, rid in enumerate(recipe_ids):
        c, r = coords[idx]
        x0 = int(c * cw + cw * inset)
        y0 = int(r * ch + ch * inset)
        x1 = int((c + 1) * cw - cw * inset)
        y1 = int((r + 1) * ch - ch * inset)
        crop = im.crop((x0, y0, x1, y1)).resize((512, 512), Image.Resampling.LANCZOS)
        crop.save(OUT_DIR / f"{rid}.webp", "WEBP", quality=82, method=6)


def main():
    if not API_KEY:
        print("ERROR: Set GEMINI_API_KEY environment variable first.")
        sys.exit(1)

    recipes = MANIFEST["recipes"]
    force = "--force" in sys.argv
    todo = recipes if force else [r for r in recipes]
    total_batches = (len(todo) + 3) // 4

    for b in range(0, len(todo), 4):
        batch = todo[b : b + 4]
        slots = ["Top-left", "Top-right", "Bottom-left", "Bottom-right"]
        lines = [
            f"- {slots[i]}: {r['titleEn']} ({r['titleTr']}), appetizing restaurant plating in ceramic bowl/plate."
            for i, r in enumerate(batch)
        ]
        while len(lines) < 4:
            lines.append(f"- {slots[len(lines)]}: Fresh Mediterranean salad bowl with olive oil and herbs.")

        prompt = (
            "Generate a single 1:1 square image composed of a seamless, exact 2x2 grid of 4 high-end "
            "editorial overhead/45-degree food photography shots on dark obsidian slate tabletops. "
            "Edge-to-edge quadrants with NO text, NO labels, NO watermarks, and NO white borders or lines "
            "between quadrants. Warm natural restaurant side-lighting, vibrant fresh ingredients:\n"
            + "\n".join(lines)
        )
        batch_num = (b // 4) + 1
        print(f"[{batch_num}/{total_batches}] Generating: {[r['id'] for r in batch]}", flush=True)
        try:
            raw = call_gemini_image(prompt)
            slice_2x2(raw, [r["id"] for r in batch])
            time.sleep(1.0)
        except Exception as e:
            print(f"  FAILED batch {batch_num}: {e}", flush=True)
            time.sleep(3.0)

    print("✅ Finished generating AI studio recipe photos into r2_assets_ready/recipes/!")


if __name__ == "__main__":
    main()
