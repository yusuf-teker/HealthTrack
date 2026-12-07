#!/usr/bin/env python3
"""
HealthTrack — Cloudflare Workers AI (FLUX.1-schnell) Workout Equipment & 2-Frame Animation Sprite Generator
Generates:
  1) 384x384 dark-obsidian luxury studio WebP equipment cards -> r2_assets_ready/equipment/eq_<id>.webp
  2) 640x320 standardized 2-frame horizontal sprite WebP animations -> r2_assets_ready/exercises/ex_<id>.webp
     (Left 320x320 = Start Pose, Right 320x320 = Peak Contraction Pose)

Usage:
  # 1) Test 2 equipment cards + 2 exercise sprites first:
  CF_ACCOUNT_ID="xxx" CF_API_TOKEN="yyy" python3 docs/r2_media_pipeline/generate_cf_ai_workouts.py --test

  # 2) Generate all 18 equipment studio cards:
  CF_ACCOUNT_ID="xxx" CF_API_TOKEN="yyy" python3 docs/r2_media_pipeline/generate_cf_ai_workouts.py --equipment

  # 3) Generate next N exercise 2-frame sprites (fits free 10k Neurons/day quota):
  CF_ACCOUNT_ID="xxx" CF_API_TOKEN="yyy" python3 docs/r2_media_pipeline/generate_cf_ai_workouts.py --exercises --next 25

  # 4) Upload straight to Cloudflare R2:
  ./docs/r2_media_pipeline/upload_to_r2.sh healthtrack-meals
"""
import base64
import concurrent.futures
import io
import json
import os
import pathlib
import sys
import time
import urllib.error
import urllib.request
from PIL import Image, ImageOps

ROOT = pathlib.Path("/Users/P36039/Desktop/Uygulamalar/MyProjects/HealthTrack")
MANIFEST = json.loads((ROOT / "docs/r2_media_pipeline/workout_media_manifest.json").read_text())
EQ_DIR = ROOT / "r2_assets_ready/equipment"
EX_DIR = ROOT / "r2_assets_ready/exercises"
EQ_DIR.mkdir(parents=True, exist_ok=True)
EX_DIR.mkdir(parents=True, exist_ok=True)
DONE_PATH = ROOT / "r2_assets_ready/.workout_ai_done.json"

ACCOUNT_ID = os.environ.get("CF_ACCOUNT_ID", "").strip()
API_TOKEN = os.environ.get("CF_API_TOKEN", "").strip()
MODEL = "@cf/black-forest-labs/flux-1-schnell"


def build_exercise_sprite_prompt(ex: dict) -> str:
    return (
        f"Clean two-panel side-by-side fitness demonstration diptych for '{ex['nameEn']}' "
        f"({ex['cameraAngle']}), split evenly down the vertical center on a pure uniform matte obsidian-black background "
        f"with NO dividing border line and plenty of dark breathing room above head and below feet. "
        f"Same athletic fitness model wearing sleek matte charcoal-black athletic wear with crisp teal rim lighting on both sides. "
        f"LEFT HALF: {ex['startPoseEn']}. "
        f"RIGHT HALF: {ex['peakPoseEn']}. "
        "Anatomically accurate biomechanics, full body visible inside each half, identical camera framing in both halves, "
        "photorealistic studio fitness coaching style, zero text, zero arrows, zero labels, zero watermarks."
    )


def call_workers_ai(prompt: str) -> Image.Image:
    url = f"https://api.cloudflare.com/client/v4/accounts/{ACCOUNT_ID}/ai/run/{MODEL}"
    payload = {
        "prompt": prompt,
        "steps": 4,
    }
    req = urllib.request.Request(
        url,
        data=json.dumps(payload).encode("utf-8"),
        headers={
            "Authorization": f"Bearer {API_TOKEN}",
            "Content-Type": "application/json",
        },
        method="POST",
    )
    for attempt in range(3):
        try:
            with urllib.request.urlopen(req, timeout=90) as resp:
                body = json.loads(resp.read().decode("utf-8"))
            b64 = (body.get("result") or {}).get("image")
            if not b64:
                raise RuntimeError(f"Empty image payload: {str(body)[:200]}")
            raw = base64.b64decode(b64)
            return Image.open(io.BytesIO(raw)).convert("RGB")
        except urllib.error.HTTPError as e:
            err_text = e.read().decode("utf-8", errors="ignore")[:220]
            if e.code == 429 and attempt < 2:
                time.sleep(4 * (attempt + 1))
                continue
            raise RuntimeError(f"HTTP {e.code}: {err_text}")
        except Exception:
            if attempt < 2:
                time.sleep(2)
                continue
            raise
    raise RuntimeError("Max retries exceeded")


def generate_equipment_one(item: dict) -> tuple[str, bool, str]:
    key = f"eq_{item['id']}"
    try:
        im = call_workers_ai(item["prompt"])
        resized = im.resize((384, 384), Image.Resampling.LANCZOS)
        out_path = EQ_DIR / f"{key}.webp"
        resized.save(out_path, "WEBP", quality=82, method=6)
        return key, True, f"{out_path.stat().st_size // 1024} KB"
    except Exception as e:
        return key, False, str(e)


def _sample_dark_studio_bg(panel: Image.Image) -> tuple[int, int, int]:
    """Sample top-left/top-right corner pixel clamped to dark obsidian tones."""
    r1, g1, b1 = panel.getpixel((4, 4))
    r2, g2, b2 = panel.getpixel((panel.width - 5, 4))
    r = min(40, (r1 + r2) // 2)
    g = min(45, (g1 + g2) // 2)
    b = min(55, (b1 + b2) // 2)
    return (r, g, b)


def _fit_panel_to_square(panel: Image.Image, size: int = 320) -> Image.Image:
    bg = _sample_dark_studio_bg(panel)
    canvas = Image.new("RGB", (size, size), bg)
    fitted = ImageOps.contain(panel, (size - 8, size - 12), Image.Resampling.LANCZOS)
    x = (size - fitted.width) // 2
    y = size - fitted.height - 6
    canvas.paste(fitted, (x, max(0, y)))
    return canvas


def generate_exercise_one(item: dict) -> tuple[str, bool, str]:
    key = f"ex_{item['id']}"
    try:
        prompt = build_exercise_sprite_prompt(item)
        # FLUX.1-schnell returns native 1024x1024; split into left/right halves and pack cleanly into 640x320
        im = call_workers_ai(prompt)
        w, h = im.size
        left_half = im.crop((0, 0, w // 2, h))
        right_half = im.crop((w // 2, 0, w, h))

        sprite = Image.new("RGB", (640, 320), _sample_dark_studio_bg(left_half))
        sprite.paste(_fit_panel_to_square(left_half, 320), (0, 0))
        sprite.paste(_fit_panel_to_square(right_half, 320), (320, 0))

        out_path = EX_DIR / f"{key}.webp"
        sprite.save(out_path, "WEBP", quality=80, method=6)
        return key, True, f"{out_path.stat().st_size // 1024} KB"
    except Exception as e:
        return key, False, str(e)


def load_done() -> set[str]:
    if DONE_PATH.exists():
        try:
            return set(json.loads(DONE_PATH.read_text()))
        except Exception:
            pass
    return set()


def save_done(done: set[str]):
    DONE_PATH.write_text(json.dumps(sorted(done), indent=2) + "\n")


def run_batch(jobs: list[tuple[str, dict]], worker_fn, done: set[str]):
    if not jobs:
        print("Nothing remaining to generate.")
        return
    with concurrent.futures.ThreadPoolExecutor(max_workers=2) as ex:
        futures = {ex.submit(worker_fn, item): key for key, item in jobs}
        for idx, fut in enumerate(concurrent.futures.as_completed(futures), 1):
            key, ok, msg = fut.result()
            if ok:
                done.add(key)
                save_done(done)
                print(f"  [{idx}/{len(jobs)}] ✅ {key}.webp ({msg})", flush=True)
            else:
                print(f"  [{idx}/{len(jobs)}] ❌ {key}: {msg}", flush=True)


def main():
    if not ACCOUNT_ID or not API_TOKEN:
        print("ERROR: Please set CF_ACCOUNT_ID and CF_API_TOKEN environment variables.")
        sys.exit(1)

    done = load_done()
    equipment = MANIFEST["equipment"]
    exercises = MANIFEST["exercises"]

    limit = None
    if "--next" in sys.argv:
        idx = sys.argv.index("--next")
        limit = int(sys.argv[idx + 1]) if idx + 1 < len(sys.argv) else 20

    if "--test" in sys.argv:
        print("🧪 Generating 2 sample equipment cards + 2 sample exercise 2-frame sprites...")
        run_batch([(f"eq_{e['id']}", e) for e in equipment[:2]], generate_equipment_one, done)
        run_batch([(f"ex_{x['id']}", x) for x in exercises[:2]], generate_exercise_one, done)
        return

    if "--equipment" in sys.argv or "--all" in sys.argv:
        eq_todo = [(f"eq_{e['id']}", e) for e in equipment if f"eq_{e['id']}" not in done]
        if limit and "--equipment" in sys.argv and "--exercises" not in sys.argv:
            eq_todo = eq_todo[:limit]
        print(f"🏋️ Generating {len(eq_todo)} equipment dark-studio WebP cards...")
        run_batch(eq_todo, generate_equipment_one, done)

    if "--exercises" in sys.argv or "--all" in sys.argv:
        ex_todo = [(f"ex_{x['id']}", x) for x in exercises if f"ex_{x['id']}" not in done]
        if limit:
            ex_todo = ex_todo[:limit]
        print(f"🎬 Generating {len(ex_todo)} exercise 640x320 2-frame animation sprites...")
        run_batch(ex_todo, generate_exercise_one, done)

    if not any(a in sys.argv for a in ("--test", "--equipment", "--exercises", "--all")):
        print("Pass --test, --equipment, --exercises [--next N], or --all.")


if __name__ == "__main__":
    main()
