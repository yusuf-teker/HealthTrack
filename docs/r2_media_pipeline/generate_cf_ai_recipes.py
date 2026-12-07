#!/usr/bin/env python3
"""
HealthTrack — Cloudflare Workers AI (FLUX.1-schnell) Studio Recipe Photo Generator
Uses Cloudflare's FREE daily 10,000 Neurons quota (115 dishes @ 512x512, 4 steps ~= 4,968 Neurons -> $0.00!).

Usage:
  # 1) Test 3 dishes first (including Beef Fajita!) to inspect quality:
  CF_ACCOUNT_ID="xxx" CF_API_TOKEN="yyy" python3 docs/r2_media_pipeline/generate_cf_ai_recipes.py --test

  # 2) Generate all 115 recipes in consistent dark-slate luxury studio style:
  CF_ACCOUNT_ID="xxx" CF_API_TOKEN="yyy" python3 docs/r2_media_pipeline/generate_cf_ai_recipes.py --all

  # 3) Upload straight to Cloudflare R2:
  ./docs/r2_media_pipeline/upload_to_r2.sh <BUCKET_NAME>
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
from PIL import Image

ROOT = pathlib.Path("/Users/P36039/Desktop/Uygulamalar/MyProjects/HealthTrack")
MANIFEST = json.loads((ROOT / "docs/r2_media_pipeline/media_manifest.json").read_text())
OUT_DIR = ROOT / "r2_assets_ready/recipes"
OUT_DIR.mkdir(parents=True, exist_ok=True)
AI_DONE_PATH = ROOT / "r2_assets_ready/.ai_done.json"

ACCOUNT_ID = os.environ.get("CF_ACCOUNT_ID", "").strip()
API_TOKEN = os.environ.get("CF_API_TOKEN", "").strip()
MODEL = "@cf/black-forest-labs/flux-1-schnell"

TEST_IDS = [
    "main_beef_fajita_skillet",
    "bf_protein_menemen",
    "main_airfryer_chicken_bowl",
]


def build_prompt(recipe: dict) -> str:
    title = recipe["titleEn"]
    ings = ", ".join(recipe.get("ingredientsEn") or [])
    ing_clause = f" featuring clearly visible {ings}" if ings else ""
    return (
        f"Luxury editorial overhead 45-degree restaurant food photography of {title}{ing_clause}, "
        "beautifully plated in a matte dark charcoal artisan ceramic bowl or cast-iron skillet "
        "on a dark obsidian slate stone tabletop, soft directional warm natural studio side-lighting, "
        "fresh vibrant colors, subtle steam and crisp textures, Michelin-star food styling, "
        "shallow depth of field, clean composition, zero text, zero watermarks, zero logos, no plastic trays."
    )


def generate_one(recipe: dict) -> tuple[str, bool, str]:
    rid = recipe["id"]
    url = f"https://api.cloudflare.com/client/v4/accounts/{ACCOUNT_ID}/ai/run/{MODEL}"
    payload = {
        "prompt": build_prompt(recipe),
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
            with urllib.request.urlopen(req, timeout=60) as resp:
                body = json.loads(resp.read().decode("utf-8"))
            b64 = (body.get("result") or {}).get("image")
            if not b64:
                return rid, False, f"Empty image result: {str(body)[:200]}"
            raw = base64.b64decode(b64)
            im = Image.open(io.BytesIO(raw)).convert("RGB")
            # Center-crop native 1024x1024 to crisp 640x480 (4:3 editorial meal card ratio)
            w, h = im.size
            target_h = int(w * 3 / 4)
            top = max(0, (h - target_h) // 2)
            cropped = im.crop((0, top, w, top + target_h)).resize((640, 480), Image.Resampling.LANCZOS)
            out_path = OUT_DIR / f"{rid}.webp"
            cropped.save(out_path, "WEBP", quality=82, method=6)
            kb = out_path.stat().st_size // 1024
            return rid, True, f"{kb} KB"
        except urllib.error.HTTPError as e:
            err_text = e.read().decode("utf-8", errors="ignore")[:220]
            if e.code == 429 and attempt < 2:
                time.sleep(3 * (attempt + 1))
                continue
            return rid, False, f"HTTP {e.code}: {err_text}"
        except Exception as e:
            if attempt < 2:
                time.sleep(2)
                continue
            return rid, False, str(e)
    return rid, False, "Max retries exceeded"


def load_ai_done() -> set[str]:
    if AI_DONE_PATH.exists():
        try:
            return set(json.loads(AI_DONE_PATH.read_text()))
        except Exception:
            pass
    # Seed the 3 test recipes if already generated
    return {rid for rid in TEST_IDS if (OUT_DIR / f"{rid}.webp").exists()}


def save_ai_done(done_ids: set[str]):
    AI_DONE_PATH.write_text(json.dumps(sorted(done_ids), indent=2) + "\n")


def main():
    if not ACCOUNT_ID or not API_TOKEN:
        print("ERROR: Please set CF_ACCOUNT_ID and CF_API_TOKEN environment variables.")
        print('Example: CF_ACCOUNT_ID="your_account_id" CF_API_TOKEN="your_token" python3 docs/r2_media_pipeline/generate_cf_ai_recipes.py --next 52')
        sys.exit(1)

    recipes = MANIFEST["recipes"]
    done_ids = load_ai_done()

    if "--test" in sys.argv:
        todo = [r for r in recipes if r["id"] in TEST_IDS]
        print(f"🧪 Test mode: generating {len(todo)} sample studio dishes...")
    elif "--next" in sys.argv:
        idx_arg = sys.argv.index("--next")
        limit = int(sys.argv[idx_arg + 1]) if idx_arg + 1 < len(sys.argv) else 52
        remaining = [r for r in recipes if r["id"] not in done_ids]
        todo = remaining[:limit]
        print(f"🚀 Generating next {len(todo)} AI studio recipes ({len(done_ids)}/{len(recipes)} already upgraded)...")
    elif "--all" in sys.argv:
        todo = [r for r in recipes if r["id"] not in done_ids]
        print(f"🚀 Generating all {len(todo)} remaining AI studio recipes ({len(done_ids)}/{len(recipes)} already upgraded)...")
    else:
        print("Pass --test (3 samples), --next 52 (fits today's free quota), or --all (all remaining).")
        sys.exit(0)

    if not todo:
        print(f"🎉 All {len(recipes)} recipes are already upgraded to AI studio photos!")
        return

    ok_count = 0
    failed = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=3) as ex:
        futures = {ex.submit(generate_one, r): r for r in todo}
        for idx, fut in enumerate(concurrent.futures.as_completed(futures), 1):
            rid, ok, msg = fut.result()
            if ok:
                ok_count += 1
                done_ids.add(rid)
                save_ai_done(done_ids)
                print(f"  [{idx}/{len(todo)}] ✅ {rid}.webp ({msg})", flush=True)
            else:
                failed.append((rid, msg))
                print(f"  [{idx}/{len(todo)}] ❌ {rid}: {msg}", flush=True)

    left = len(recipes) - len(done_ids)
    print(f"\nDone! {ok_count}/{len(todo)} generated. Total AI-upgraded: {len(done_ids)}/{len(recipes)} (remaining: {left}).")
    if failed:
        print("Failed:", failed)


if __name__ == "__main__":
    main()
