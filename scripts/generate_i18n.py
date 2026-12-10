#!/usr/bin/env python3
"""
Reads i18n/values-<lang>/strings.xml and generates:
  1. core/src/commonMain/kotlin/com/yusufteker/healthtrack/core/i18n/GeneratedTranslations.kt
  2. core/src/commonMain/kotlin/com/yusufteker/healthtrack/core/i18n/Translations_<lang>.kt
  3. web/src/i18n/translations.json
"""
import json
import os
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
I18N_DIR = os.path.join(ROOT, "i18n")
KOTLIN_I18N_DIR = os.path.join(
    ROOT, "core", "src", "commonMain", "kotlin", "com", "yusufteker", "healthtrack", "core", "i18n"
)
WEB_I18N_DIR = os.path.join(ROOT, "web", "src", "i18n")

# Non-TR/EN target languages (TR and EN are already passed inline to trEn/str/t)
TARGET_LANGS = [
    ("de", "DE"),
    ("fr", "FR"),
    ("es", "ES"),
    ("it", "IT"),
    ("pt", "PT"),
    ("ru", "RU"),
    ("ja", "JA"),
    ("ko", "KO"),
    ("zh", "ZH"),
    ("nl", "NL"),
]


def decode_xml_text(s: str) -> str:
    if s is None:
        return ""
    return s.replace("\\n", "\n").replace("\\t", "\t")


def parse_strings_xml(path: str) -> dict[str, str]:
    if not os.path.isfile(path):
        return {}
    tree = ET.parse(path)
    root = tree.getroot()
    result = {}
    for elem in root.findall("string"):
        name = elem.attrib.get("name")
        if name:
            result[name] = decode_xml_text(elem.text or "")
    return result


def escape_kotlin_string(s: str) -> str:
    out = []
    for ch in s:
        if ch == "\\":
            out.append("\\\\")
        elif ch == '"':
            out.append('\\"')
        elif ch == "\n":
            out.append("\\n")
        elif ch == "\r":
            out.append("\\r")
        elif ch == "\t":
            out.append("\\t")
        elif ch == "$":
            out.append("\\$")
        else:
            out.append(ch)
    return '"' + "".join(out) + '"'


def write_kotlin_lang_file(code: str, enum_name: str, en_by_key: dict[str, str], lang_by_key: dict[str, str]):
    pairs = []
    for key, en_val in en_by_key.items():
        tr_val = lang_by_key.get(key)
        if tr_val and tr_val != en_val:
            pairs.append((en_val, tr_val))

    out_path = os.path.join(KOTLIN_I18N_DIR, f"Translations_{code}.kt")
    lines = [
        "package com.yusufteker.healthtrack.core.i18n",
        "",
        f"internal object Translations_{code} {{",
        "    val map: Map<String, String> by lazy {",
        f"        HashMap<String, String>({max(16, int(len(pairs) * 1.4))}).apply {{",
    ]
    chunk_size = 200
    num_chunks = (len(pairs) + chunk_size - 1) // chunk_size
    for c_idx in range(num_chunks):
        lines.append(f"            part{c_idx}(this)")
    lines.append("        }")
    lines.append("    }")

    for c_idx in range(num_chunks):
        chunk = pairs[c_idx * chunk_size : (c_idx + 1) * chunk_size]
        lines.append("")
        lines.append(f"    private fun part{c_idx}(m: HashMap<String, String>) {{")
        for en_val, tr_val in chunk:
            lines.append(f"        m[{escape_kotlin_string(en_val)}] = {escape_kotlin_string(tr_val)}")
        lines.append("    }")

    lines.append("}")
    lines.append("")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))
    return len(pairs)


def max(a, b):
    return a if a > b else b


def write_generated_translations_hub(available_langs: list[tuple[str, str]]):
    out_path = os.path.join(KOTLIN_I18N_DIR, "GeneratedTranslations.kt")
    lines = [
        "package com.yusufteker.healthtrack.core.i18n",
        "",
        "/**",
        " * Auto-generated translation lookup table from `i18n/values-<lang>/strings.xml`.",
        " * Do not edit manually; run `python3 scripts/generate_i18n.py`.",
        " */",
        "object GeneratedTranslations {",
        "    fun translate(englishKey: String, language: AppLanguage): String? {",
        "        val table: Map<String, String> = when (language) {",
    ]
    for code, enum_name in available_langs:
        lines.append(f"            AppLanguage.{enum_name} -> Translations_{code}.map")
    lines.extend([
        "            else -> return null",
        "        }",
        "        return table[englishKey]",
        "    }",
        "}",
        "",
    ])
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))


def write_web_json(en_by_key: dict[str, str]):
    os.makedirs(WEB_I18N_DIR, exist_ok=True)
    web_data = {}
    for code, _ in TARGET_LANGS:
        lang_by_key = parse_strings_xml(os.path.join(I18N_DIR, f"values-{code}", "strings.xml"))
        if not lang_by_key:
            continue
        lang_map = {}
        for key, en_val in en_by_key.items():
            tr_val = lang_by_key.get(key)
            if tr_val:
                lang_map[en_val] = tr_val
        web_data[code] = lang_map

    out_path = os.path.join(WEB_I18N_DIR, "translations.json")
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(web_data, f, ensure_ascii=False)
    print(f"Wrote Web JSON ({len(web_data)} languages) to {os.path.relpath(out_path, ROOT)}")


def main():
    en_by_key = parse_strings_xml(os.path.join(I18N_DIR, "values-en", "strings.xml"))
    if not en_by_key:
        raise SystemExit("i18n/values-en/strings.xml is missing or empty!")

    available_langs = []
    for code, enum_name in TARGET_LANGS:
        xml_path = os.path.join(I18N_DIR, f"values-{code}", "strings.xml")
        lang_by_key = parse_strings_xml(xml_path)
        count = write_kotlin_lang_file(code, enum_name, en_by_key, lang_by_key)
        available_langs.append((code, enum_name))
        print(f"Generated Translations_{code}.kt ({count}/{len(en_by_key)} translated entries)")

    write_generated_translations_hub(available_langs)
    write_web_json(en_by_key)


if __name__ == "__main__":
    main()
