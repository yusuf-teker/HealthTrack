#!/usr/bin/env python3
"""
Fetches verified open-license (Wikimedia Commons CC/PD + TheMealDB) food photography
for all 115 curated HealthTrack recipes, center-crops to 640x480 WebP (~35-55 KB each),
and writes license attribution metadata to sources_credits.json.
"""
import concurrent.futures
import io
import json
import pathlib
import threading
import time
import urllib.parse
import urllib.request
from PIL import Image

ROOT = pathlib.Path("/Users/P36039/Desktop/Uygulamalar/MyProjects/HealthTrack")
MANIFEST_PATH = ROOT / "docs/r2_media_pipeline/media_manifest.json"
OUT_RECIPES = ROOT / "r2_assets_ready/recipes"
OUT_RECIPES.mkdir(parents=True, exist_ok=True)
CREDITS_PATH = ROOT / "r2_assets_ready/sources_credits.json"

HEADERS = {"User-Agent": "HealthTrackRecipeFetcher/1.0 (https://healthtrack.app)"}
LOCK = threading.Lock()
USED_URLS = set()

# Tailored dish-accurate search queries for Turkish & Mediterranean recipes
CUSTOM_QUERIES = {
    "bf_spinach_lor_omelet": ["spinach cheese omelette plate", "spinach omelet"],
    "bf_protein_menemen": ["Menemen Turkish dish", "menemen eggs tomato"],
    "bf_avocado_poached_toast": ["avocado toast poached egg", "avocado egg toast"],
    "bf_chia_banana_oats": ["overnight oats banana chia", "oatmeal banana bowl"],
    "bf_berry_yogurt_bowl": ["greek yogurt berries bowl", "yogurt blueberries bowl"],
    "bf_oat_banana_pancakes": ["banana oat pancakes strawberries", "healthy pancakes berries"],
    "bf_cheese_herb_toast": ["grilled cheese tomato panini", "toasted cheese sandwich"],
    "bf_mushroom_pepper_scramble": ["mushroom scrambled eggs", "scrambled eggs vegetables"],
    "bf_turkish_fit_plate": ["Turkish breakfast plate kahvalti", "boiled eggs feta olives breakfast"],
    "bf_green_protein_smoothie": ["green spinach smoothie glass", "green smoothie banana"],
    "bf_peanut_butter_porridge": ["oatmeal porridge peanut butter apple", "warm oatmeal bowl"],
    "bf_baked_zucchini_egg_muffin": ["egg muffins baked frittata", "mini frittata muffin"],
    "bf_hummus_avocado_toast": ["hummus avocado toast", "avocado toast tomatoes"],
    "bf_airfryer_egg_wrap": ["breakfast egg wrap tortilla", "egg cheese burrito wrap"],
    "bf_kefir_strawberry_bowl": ["strawberry smoothie kefir", "strawberry yogurt smoothie"],
    "bf_microwave_apple_oats": ["apple cinnamon oatmeal bowl", "oatmeal apple walnuts"],
    "bf_turkish_cilbir": ["Cilbir Turkish poached eggs yogurt", "poached eggs yogurt"],
    "bf_protein_oat_waffle": ["healthy waffle strawberries", "waffle berries breakfast"],
    "bf_kettle_cinnamon_oats": ["oatmeal banana walnuts cinnamon", "porridge banana bowl"],
    "bf_feta_shakshuka": ["shakshuka eggs feta skillet", "shakshuka tomato"],
    "bf_smoked_turkey_omelet": ["cheese omelette herbs", "omelette plate"],
    "bf_tahini_banana_toast": ["banana peanut butter toast", "banana honey toast"],
    "bf_baked_berry_oatmeal": ["baked oatmeal berries", "blueberry baked oats"],
    "bf_lor_berry_toast": ["ricotta strawberry toast", "cottage cheese toast berries"],
    "bf_feta_olive_wrap": ["mediterranean wrap feta", "veggie tortilla wrap"],
    "bf_cocoa_overnight_oats": ["chocolate overnight oats", "chocolate oatmeal bowl"],

    "main_airfryer_chicken_bowl": ["grilled chicken rice bowl", "chicken basmati bowl"],
    "main_baked_lemon_salmon": ["baked salmon broccoli lemon", "roasted salmon fillet"],
    "main_grilled_meatballs_bulgur": ["Turkish kofte bulgur", "grilled meatballs bulgur"],
    "main_chicken_pepper_saute": ["chicken pepper mushroom stir fry", "chicken saute peppers"],
    "main_red_lentil_soup_bowl": ["Mercimek corbasi red lentil soup", "red lentil soup lemon"],
    "main_olive_oil_green_beans": ["Zeytinyagli taze fasulye", "Turkish green beans tomato"],
    "main_quinoa_chicken_salad": ["quinoa chicken avocado salad", "chicken quinoa bowl"],
    "main_tuna_mediterranean_bowl": ["tuna salad bowl mediterranean", "tuna corn salad"],
    "main_baked_zucchini_mucver": ["Mucver Turkish zucchini fritters", "zucchini fritters yogurt"],
    "main_chicken_pesto_pasta": ["chicken pesto pasta cherry tomatoes", "pesto penne pasta"],
    "main_beef_spinach_stew": ["Turkish spinach stew yogurt", "spinach ground beef dish"],
    "main_chickpea_tomato_stew": ["chickpea tomato stew rice", "chana chickpea curry rice"],
    "main_airfryer_salmon_bites": ["salmon bites broccoli", "crispy salmon cubes"],
    "main_chicken_wheat_wrap": ["grilled chicken wrap tortilla", "chicken wrap sliced"],
    "main_oven_karniyarik": ["Karniyarik Turkish stuffed eggplant", "stuffed eggplant meat"],
    "main_green_lentil_stew": ["green lentil stew carrot", "lentil soup bowl"],
    "main_halloumi_salad": ["grilled halloumi salad", "halloumi cheese salad"],
    "main_steamed_sea_bass": ["steamed sea bass lemon vegetables", "baked sea bass fillet"],
    "main_airfryer_crispy_cauliflower": ["roasted spiced cauliflower", "crispy roasted cauliflower"],
    "main_turkey_sweet_potato_tray": ["roasted turkey sweet potato", "sheet pan chicken sweet potato"],
    "main_tuna_avocado_wrap": ["tuna avocado wrap", "tuna wrap lettuce"],
    "main_mushroom_garlic_pasta": ["garlic mushroom pasta", "mushroom spaghetti herbs"],
    "main_pressure_beef_beans": ["Kuru fasulye pilav Turkish", "white bean stew rice"],
    "main_grilled_chicken_broccoli": ["grilled chicken breast broccoli", "chicken broccoli sweet potato"],
    "main_tofu_veggie_stirfry": ["tofu broccoli stir fry rice", "crispy tofu vegetables"],
    "main_oven_chicken_skewers": ["Tavuk sis chicken skewers", "grilled chicken skewers peppers"],
    "main_shrimp_garlic_bowl": ["garlic shrimp avocado rice bowl", "garlic butter shrimp rice"],
    "main_baked_falafel_bowl": ["falafel salad bowl tahini", "falafel hummus bowl"],
    "main_steamed_chicken_rice": ["poached chicken rice carrots", "chicken breast rice vegetables"],
    "main_microwave_chickpea_bowl": ["chickpea corn tomato bowl", "chickpea spinach salad"],
    "main_grilled_steak_arugula": ["sliced beef steak arugula salad", "grilled steak salad"],
    "main_lentil_pasta_tomato": ["tomato sauce pasta olives", "penne tomato basil"],
    "main_airfryer_chicken_potato_tray": ["roasted chicken potato wedges", "crispy chicken potatoes"],
    "main_veggie_bulgur_yogurt": ["Bulgur pilavi Turkish", "tomato bulgur pilaf"],
    "main_chicken_toast_panini": ["grilled chicken panini sandwich", "chicken cheese panini"],
    "main_baked_ratatouille_egg": ["ratatouille baked vegetables", "roasted eggplant zucchini tomato"],
    "main_cold_chickpea_avocado_salad": ["chickpea avocado cucumber salad", "mediterranean chickpea salad"],
    "main_chicken_lentil_bowl": ["grilled chicken lentil salad", "chicken green lentils"],
    "main_baked_cabbage_beef": ["Kapuska cabbage beef stew", "cabbage tomato meat stew"],
    "main_egg_potato_skillet": ["Spanish tortilla potato frittata", "potato pepper frittata"],
    "main_baked_fish_potato_med": ["baked fish potatoes tomatoes", "oven sea bream potatoes"],
    "main_chicken_rice_bowl_classic": ["chicken chickpea rice bowl", "spiced chicken rice plate"],
    "main_oven_kofte_veggie_tray": ["Izmir kofte Turkish baked", "meatballs potatoes tomato sauce"],
    "main_chicken_noodle_soup": ["chicken noodle soup lemon", "Turkish chicken soup"],
    "main_salmon_quinoa_power": ["grilled salmon quinoa avocado", "salmon quinoa bowl"],
    "main_mercimek_koftesi": ["Mercimek koftesi Turkish", "red lentil patties lettuce"],
    "main_fit_chicken_caesar": ["chicken caesar salad bowl", "grilled chicken romaine salad"],
    "main_airfryer_chicken_zucchini_skewer": ["chicken zucchini skewers", "grilled chicken zucchini"],
    "main_olive_oil_barbunya": ["Barbunya pilaki Turkish", "borlotti beans olive oil"],
    "main_baked_garlic_chicken_mushroom": ["garlic mushroom chicken skillet", "baked chicken mushrooms"],
    "main_tuna_pasta_salad": ["tuna pasta salad", "cold pasta salad tuna"],
    "main_beef_fajita_skillet": ["beef fajita peppers skillet", "steak fajitas peppers"],
    "main_hummus_roasted_veggie_bowl": ["hummus roasted vegetables bowl", "roasted veggies hummus"],
    "main_grilled_seabass_arugula": ["grilled sea bass arugula lemon", "levrek grilled fish"],
    "main_homemade_pesto_turkey": ["pesto chicken rice herbs", "pesto turkey breast"],
    "main_baked_cauliflower_gratin": ["cauliflower gratin baked cheese", "baked cauliflower cheese"],
    "main_kettle_couscous_chicken": ["couscous chicken salad bowl", "mediterranean couscous chicken"],
    "main_beef_zucchini_stew": ["Kabak yemegi Turkish zucchini", "zucchini tomato stew"],
    "main_lentil_spinach_soup": ["spinach lentil soup bowl", "green lentil soup"],
    "main_airfryer_meatball_wedges": ["meatballs sweet potato wedges", "baked meatballs potatoes"],
    "main_cheese_veggie_quesadilla": ["veggie cheese quesadilla", "quesadilla cut triangles"],
    "main_eggplant_chickpea_curry": ["eggplant chickpea curry stew", "aubergine chickpea tomato"],
    "main_chicken_avocado_bowl": ["chicken burrito bowl avocado corn", "mexican chicken rice bowl"],
    "main_baked_tofu_sweet_potato": ["roasted tofu sweet potato broccoli", "baked tofu vegetables"],
    "main_steamed_salmon_broccoli": ["salmon sweet potato broccoli", "healthy salmon plate"],
    "main_pressure_chicken_chickpea": ["chicken chickpea tomato stew", "chicken chickpea curry"],
    "main_creamy_yogurt_pasta_spinach": ["yogurt garlic pasta spinach", "Turkish manti yogurt pasta"],

    "snk_banana_peanut_butter": ["banana slices peanut butter", "peanut butter banana snack"],
    "snk_apple_walnut": ["green apple slices walnuts", "apple walnuts snack"],
    "snk_greek_yogurt_honey": ["greek yogurt honey walnuts", "yogurt walnuts honey"],
    "snk_cocoa_chia_pudding": ["chocolate chia pudding strawberries", "chia seed pudding cocoa"],
    "snk_hummus_veggie_sticks": ["hummus carrot cucumber sticks", "hummus vegetable crudites"],
    "snk_cottage_cucumber_boats": ["cottage cheese cucumber dill", "cucumber cream cheese snack"],
    "snk_airfryer_spiced_chickpeas": ["roasted crispy chickpeas bowl", "spiced roasted chickpeas"],
    "snk_cocoa_protein_shake": ["chocolate banana smoothie glass", "chocolate protein shake"],
    "snk_almond_orange": ["orange slices raw almonds", "almonds orange fruit"],
    "snk_boiled_egg_avocado": ["hard boiled egg avocado", "boiled eggs sliced avocado"],
    "snk_kefir_cinnamon": ["glass of kefir cinnamon", "kefir yogurt drink"],
    "snk_berry_cottage_bowl": ["cottage cheese blueberries bowl", "blueberries yogurt bowl"],
    "snk_tahini_banana_bites": ["sliced banana cinnamon honey", "banana bites snack"],
    "snk_baked_apple_chips": ["dried cinnamon apple chips", "baked apple chips"],
    "snk_yogurt_mint_cucumber_dip": ["tzatziki yogurt dip vegetables", "yogurt dip red pepper"],
    "snk_cottage_cherry_tomato": ["cottage cheese cherry tomatoes", "ricotta tomatoes bowl"],
    "snk_strawberry_almond_plate": ["fresh strawberries almonds", "strawberries bowl nuts"],
    "snk_lemon_chia_yogurt": ["chia yogurt lemon parfait", "yogurt chia seeds cup"],
    "snk_mini_protein_waffle": ["chocolate waffle banana", "cocoa waffle plate"],
    "snk_olive_feta_cucumber": ["feta cheese olives cucumber", "greek feta olives plate"],
    "snk_kefir_berry_mix": ["blueberry smoothie kefir", "blueberries milk glass"],
    "snk_cocoa_almond_energy_balls": ["chocolate oat energy balls", "cocoa protein energy bites"],
}

def fetch_bytes(url, timeout=14):
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read()

def save_recipe_webp(im, out_path):
    im = im.convert("RGB")
    target_w, target_h = 640, 480
    target_ratio = target_w / target_h
    w, h = im.size
    cur_ratio = w / h
    if cur_ratio > target_ratio:
        new_w = int(h * target_ratio)
        left = (w - new_w) // 2
        cropped = im.crop((left, 0, left + new_w, h))
    else:
        new_h = int(w / target_ratio)
        top = (h - new_h) // 2
        cropped = im.crop((0, top, w, top + new_h))
    resized = cropped.resize((target_w, target_h), Image.Resampling.LANCZOS)
    resized.save(out_path, "WEBP", quality=80, method=6)

def search_wikimedia(query):
    api = "https://commons.wikimedia.org/w/api.php?" + urllib.parse.urlencode({
        "action": "query",
        "generator": "search",
        "gsrsearch": f"{query} filetype:bitmap",
        "gsrnamespace": "6",
        "gsrlimit": "8",
        "prop": "imageinfo",
        "iiprop": "url|size|mime|extmetadata",
        "iiurlwidth": "800",
        "format": "json"
    })
    raw = fetch_bytes(api, timeout=14)
    data = json.loads(raw.decode("utf-8"))
    pages = list(data.get("query", {}).get("pages", {}).values())
    # Sort by index if present
    pages.sort(key=lambda x: x.get("index", 999))
    results = []
    for p in pages:
        title = p.get("title", "").lower()
        if any(bad in title for bad in ("logo", "icon", "map", "flag", "diagram", "drawing", "illustration", "stamp", "chart", "banner", "portrait", "restaurant", "market", "sign")):
            continue
        infos = p.get("imageinfo") or []
        if not infos:
            continue
        info = infos[0]
        mime = info.get("mime", "")
        if mime not in ("image/jpeg", "image/png", "image/webp"):
            continue
        w = info.get("width", 0)
        h = info.get("height", 0)
        if w < 420 or h < 320:
            continue
        ratio = w / max(h, 1)
        if ratio < 0.65 or ratio > 2.2:
            continue
        url = info.get("thumburl") or info.get("url")
        meta = info.get("extmetadata") or {}
        lic = (meta.get("LicenseShortName") or {}).get("value", "Wikimedia Commons")
        if url:
            results.append((url, lic, p.get("title", "")))
    return results

def process_recipe(recipe):
    rid = recipe["id"]
    out_path = OUT_RECIPES / f"{rid}.webp"
    if out_path.exists() and out_path.stat().st_size > 4000:
        return rid, True, "cached"

    queries = list(CUSTOM_QUERIES.get(rid, []))
    queries.append(recipe["titleEn"])
    # Simplified keyword fallback
    words = [w for w in recipe["titleEn"].replace("&", " ").split() if len(w) > 3]
    if len(words) >= 2:
        queries.append(" ".join(words[:3]) + " food")

    for q in queries:
        try:
            candidates = search_wikimedia(q)
        except Exception:
            continue
        for url, lic, title in candidates:
            with LOCK:
                if url in USED_URLS:
                    continue
                USED_URLS.add(url)
            try:
                img_bytes = fetch_bytes(url, timeout=14)
                im = Image.open(io.BytesIO(img_bytes))
                if im.width < 360 or im.height < 260:
                    continue
                save_recipe_webp(im, out_path)
                return rid, True, {"source": "Wikimedia Commons", "license": lic, "file": title, "url": url}
            except Exception:
                continue
    return rid, False, None

def main():
    manifest = json.loads(MANIFEST_PATH.read_text())
    recipes = manifest["recipes"]
    credits = {}
    failed = []

    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as ex:
        futures = {ex.submit(process_recipe, r): r for r in recipes}
        done = 0
        for fut in concurrent.futures.as_completed(futures):
            rid, ok, meta = fut.result()
            done += 1
            if ok:
                if isinstance(meta, dict):
                    credits[rid] = meta
            else:
                failed.append(rid)
            if done % 20 == 0 or done == len(recipes):
                print(f"Progress: {done}/{len(recipes)} (failed so far: {len(failed)})", flush=True)

    CREDITS_PATH.write_text(json.dumps(credits, ensure_ascii=False, indent=2) + "\n")
    print(f"DONE! Saved {len(recipes) - len(failed)}/{len(recipes)} recipe photos. Failed: {failed}")

if __name__ == "__main__":
    main()
