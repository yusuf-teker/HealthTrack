#!/usr/bin/env python3
"""
HealthTrack — Gemini Image 3-Frame Exercise Animation Sprite Generator (960x320 WebP)

Uses yuhonas/free-exercise-db (Unlicense / Public Domain) 0.jpg + 1.jpg photos as biomechanical
pose references when matched, and restyles into a uniform matte obsidian-black studio 3-frame
horizontal strip:
  Frame 1 (0..320)   = Start Pose
  Frame 2 (320..640) = Mid-Rep Transition Pose
  Frame 3 (640..960) = Peak Contraction Pose

Output: r2_assets_ready/exercises/ex_<id>.webp (960x320 WebP, ~45-70 KB)

Usage:
  GEMINI_API_KEY="AIza..." python3 docs/r2_media_pipeline/generate_gemini_workout_sprites.py --test
  GEMINI_API_KEY="AIza..." python3 docs/r2_media_pipeline/generate_gemini_workout_sprites.py --next 20
  GEMINI_API_KEY="AIza..." python3 docs/r2_media_pipeline/generate_gemini_workout_sprites.py --all
"""
import base64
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
EX_DIR = ROOT / "r2_assets_ready/exercises"
EX_DIR.mkdir(parents=True, exist_ok=True)
DONE_PATH = ROOT / "r2_assets_ready/.gemini_workout_done.json"
FEDB_CACHE = ROOT / "r2_assets_ready/.free_exercise_db.json"

API_KEY = os.environ.get("GEMINI_API_KEY", "").strip()
MODEL = os.environ.get("GEMINI_IMAGE_MODEL", "gemini-2.5-flash-image")
FEDB_BASE = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main"

TEST_IDS = ["bench_press", "barbell_back_squat"]


def load_fedb_index() -> list[dict]:
    if FEDB_CACHE.exists():
        try:
            return json.loads(FEDB_CACHE.read_text())
        except Exception:
            pass
    try:
        with urllib.request.urlopen(f"{FEDB_BASE}/dist/exercises.json", timeout=30) as resp:
            text = resp.read().decode("utf-8")
        FEDB_CACHE.write_text(text)
        return json.loads(text)
    except Exception:
        return []


def find_fedb_reference_images(ex: dict, fedb: list[dict]) -> list[bytes]:
    if not fedb:
        return []
    target_name = ex["nameEn"].lower()
    tokens = [t for t in target_name.replace("-", " ").split() if len(t) > 2]
    best = None
    best_score = 0
    for item in fedb:
        imgs = item.get("images") or []
        if len(imgs) < 2:
            continue
        iname = item.get("name", "").lower()
        if iname == target_name:
            best = item
            break
        score = sum(1 for t in tokens if t in iname)
        if score > best_score:
            best_score = score
            best = item
    if not best or best_score < max(1, len(tokens) // 2):
        return []
    out = []
    for rel in (best.get("images") or [])[:2]:
        try:
            with urllib.request.urlopen(f"{FEDB_BASE}/exercises/{rel}", timeout=20) as r:
                out.append(r.read())
        except Exception:
            pass
    return out


def build_prompt(ex: dict, has_refs: bool) -> str:
    ref_clause = (
        "Use the attached reference photos strictly for accurate human biomechanics, machine/barbell geometry, and start/end poses, "
        "and completely replace the gym room and clothing with a uniform luxury dark-studio look. "
        if has_refs
        else "Maintain 100% accurate human anatomy and realistic equipment mechanics. "
    )
    return (
        f"Generate a single wide 16:9 horizontal strip containing EXACTLY 3 equal side-by-side square frames "
        f"(LEFT frame, CENTER frame, RIGHT frame) demonstrating '{ex['nameEn']}' from a {ex['cameraAngle']}. "
        f"{ref_clause}"
        "All 3 frames must feature the exact same athletic fitness model in sleek matte charcoal-black athletic wear, "
        "against a uniform matte obsidian-black gym studio backdrop with subtle teal rim lighting and identical camera angle. "
        f"LEFT FRAME (Start): {ex['startPoseEn']}. "
        f"CENTER FRAME (Mid Transition): {ex['midPoseEn']}. "
        f"RIGHT FRAME (Peak): {ex['peakPoseEn']}. "
        "Zero text, zero numbers, zero arrows, zero panel labels, zero borders, zero watermarks."
    )


def call_gemini_image(prompt: str, ref_images: list[bytes]) -> Image.Image:
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{MODEL}:generateContent?key={API_KEY}"
    parts: list[dict] = [{"text": prompt}]
    for raw in ref_images:
        parts.append({
            "inlineData": {
                "mimeType": "image/jpeg",
                "data": base64.b64encode(raw).decode("ascii"),
            }
        })
    payload = {
        "contents": [{"parts": parts}],
        "generationConfig": {"responseModalities": ["IMAGE"]},
    }
    req = urllib.request.Request(
        url,
        data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    for attempt in range(3):
        try:
            with urllib.request.urlopen(req, timeout=90) as resp:
                data = json.loads(resp.read().decode("utf-8"))
            for cand in data.get("candidates", []):
                for part in cand.get("content", {}).get("parts", []):
                    inline = part.get("inlineData") or part.get("inline_data")
                    if inline and inline.get("data"):
                        raw = base64.b64decode(inline["data"])
                        return Image.open(io.BytesIO(raw)).convert("RGB")
            raise RuntimeError(f"No image returned: {str(data)[:220]}")
        except urllib.error.HTTPError as e:
            err = e.read().decode("utf-8", errors="ignore")[:220]
            if e.code == 429 and attempt < 2:
                time.sleep(5 * (attempt + 1))
                continue
            raise RuntimeError(f"HTTP {e.code}: {err}")
        except Exception:
            if attempt < 2:
                time.sleep(2)
                continue
            raise
    raise RuntimeError("Max retries exceeded")


def pack_3frame_960x320(im: Image.Image) -> Image.Image:
    w, h = im.size
    third = w // 3
    frames = [
        ImageOps.fit(im.crop((0, 0, third, h)), (320, 320), Image.Resampling.LANCZOS),
        ImageOps.fit(im.crop((third, 0, third * 2, h)), (320, 320), Image.Resampling.LANCZOS),
        ImageOps.fit(im.crop((third * 2, 0, w, h)), (320, 320), Image.Resampling.LANCZOS),
    ]
    sprite = Image.new("RGB", (960, 320))
    sprite.paste(frames[0], (0, 0))
    sprite.paste(frames[1], (320, 0))
    sprite.paste(frames[2], (640, 0))
    return sprite


def load_done() -> set[str]:
    if DONE_PATH.exists():
        try:
            return set(json.loads(DONE_PATH.read_text()))
        except Exception:
            pass
    return set()


def save_done(done: set[str]):
    DONE_PATH.write_text(json.dumps(sorted(done), indent=2) + "\n")


def main():
    if not API_KEY:
        print("ERROR: Set GEMINI_API_KEY environment variable first.")
        sys.exit(1)

    fedb = load_fedb_index()
    done = load_done()
    exercises = MANIFEST["exercises"]

    if "--test" in sys.argv:
        todo = [e for e in exercises if e["id"] in TEST_IDS]
    elif "--next" in sys.argv:
        idx = sys.argv.index("--next")
        limit = int(sys.argv[idx + 1]) if idx + 1 < len(sys.argv) else 20
        todo = [e for e in exercises if e["id"] not in done][:limit]
    elif "--all" in sys.argv:
        todo = [e for e in exercises if e["id"] not in done]
    else:
        print("Pass --test, --next N, or --all.")
        sys.exit(0)

    print(f"🎬 Generating {len(todo)} 3-frame 960x320 dark-studio sprites...")
    for idx, ex in enumerate(todo, 1):
        eid = ex["id"]
        try:
            refs = find_fedb_reference_images(ex, fedb)
            prompt = build_prompt(ex, has_refs=bool(refs))
            raw_img = call_gemini_image(prompt, refs)
            sprite = pack_3frame_960x320(raw_img)
            out_path = EX_DIR / f"ex_{eid}.webp"
            sprite.save(out_path, "WEBP", quality=80, method=6)
            kb = out_path.stat().st_size // 1024
            done.add(eid)
            save_done(done)
            print(f"  [{idx}/{len(todo)}] ✅ ex_{eid}.webp ({kb} KB, refs={len(refs)})", flush=True)
        except Exception as err:
            print(f"  [{idx}/{len(todo)}] ❌ ex_{eid}: {err}", flush=True)


if __name__ == "__main__":
    main()
