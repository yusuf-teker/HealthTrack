#!/usr/bin/env python3
"""
Extracts all TR/EN string pairs from HealthTrack (Kotlin + Web) into:
  - i18n/values-en/strings.xml
  - i18n/values-tr/strings.xml
And migrates matching interpolated str()/trEn() calls to strFmt()/trEnFmt().
"""
import os
import re
import xml.sax.saxutils as saxutils

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
I18N_DIR = os.path.join(ROOT, "i18n")


def find_interpolations(s: str):
    """Find unescaped $ident or ${expr} inside a Kotlin double-quoted string body."""
    res = []
    i = 0
    while i < len(s):
        if s[i] == "\\":
            i += 2
            continue
        if s[i] == "$":
            if i + 1 < len(s) and s[i + 1] == "{":
                depth = 1
                j = i + 2
                in_inner_str = False
                inner_esc = False
                while j < len(s) and depth > 0:
                    ch = s[j]
                    if in_inner_str:
                        if inner_esc:
                            inner_esc = False
                        elif ch == "\\":
                            inner_esc = True
                        elif ch == '"':
                            in_inner_str = False
                    else:
                        if ch == '"':
                            in_inner_str = True
                        elif ch == "{":
                            depth += 1
                        elif ch == "}":
                            depth -= 1
                    j += 1
                if depth == 0:
                    res.append((i, j, s[i + 2 : j - 1]))
                    i = j
                    continue
            elif i + 1 < len(s) and (s[i + 1].isalpha() or s[i + 1] == "_"):
                j = i + 1
                while j < len(s) and (s[j].isalnum() or s[j] == "_"):
                    j += 1
                res.append((i, j, s[i + 1 : j]))
                i = j
                continue
        i += 1
    return res


def replace_interpolations(s: str, interps, expr_to_idx):
    out = []
    last = 0
    for start, end, expr in interps:
        out.append(s[last:start])
        out.append("{" + str(expr_to_idx[expr]) + "}")
        last = end
    out.append(s[last:])
    return "".join(out)


def extract_calls(text: str, func_names):
    results = []
    pattern = re.compile(r"(?<![A-Za-z0-9_])(" + "|".join(func_names) + r")\s*\(")
    for m in pattern.finditer(text):
        func = m.group(1)
        start = m.end()
        depth = 1
        i = start
        in_str = False
        escape = False
        args = []
        arg_start = start
        while i < len(text) and depth > 0:
            ch = text[i]
            if in_str:
                if escape:
                    escape = False
                elif ch == "\\":
                    escape = True
                elif ch == '"':
                    in_str = False
            else:
                if ch == '"':
                    in_str = True
                elif ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
                    if depth == 0:
                        args.append(text[arg_start:i].strip())
                        break
                elif ch == "," and depth == 1:
                    args.append(text[arg_start:i].strip())
                    arg_start = i + 1
            i += 1
        if depth == 0:
            results.append((func, args, m.start(), i + 1))
    return results


def is_single_line_literal(arg: str) -> bool:
    return (
        len(arg) >= 2
        and arg.startswith('"')
        and arg.endswith('"')
        and not arg.startswith('"""')
        and "\n" not in arg
    )


def unescape_kt_string(body: str) -> str:
    # Convert Kotlin string escapes to actual characters for XML storage
    out = []
    i = 0
    while i < len(body):
        if body[i] == "\\" and i + 1 < len(body):
            nxt = body[i + 1]
            if nxt == "n":
                out.append("\n")
                i += 2
                continue
            elif nxt == "t":
                out.append("\t")
                i += 2
                continue
            elif nxt == "r":
                out.append("\r")
                i += 2
                continue
            elif nxt == '"':
                out.append('"')
                i += 2
                continue
            elif nxt == "\\":
                out.append("\\")
                i += 2
                continue
            elif nxt == "$":
                out.append("$")
                i += 2
                continue
        out.append(body[i])
        i += 1
    return "".join(out)


def encode_xml_text(s: str) -> str:
    # Store newlines as literal \n so Android-style strings.xml stays clean
    s_escaped = saxutils.escape(s, {'"': "&quot;"})
    return s_escaped.replace("\n", "\\n").replace("\t", "\\t")


def migrate_kotlin_fmt_calls(dry_run=False):
    converted_files = 0
    converted_calls = 0
    skipped_mismatches = []

    for root_dir in ["app", "core"]:
        base = os.path.join(ROOT, root_dir)
        for root, _, fnames in os.walk(base):
            if "build" in root.split(os.sep):
                continue
            for fname in sorted(fnames):
                if not fname.endswith(".kt"):
                    continue
                path = os.path.join(root, fname)
                with open(path, "r", encoding="utf-8") as f:
                    content = f.read()

                calls = extract_calls(content, ["str", "trEn"])
                replacements = []
                needs_str_fmt_import = False
                needs_tr_en_fmt_import = False

                for func, args, s_idx, e_idx in calls:
                    if len(args) < 2:
                        continue
                    a0, a1 = args[0], args[1]
                    if not (is_single_line_literal(a0) and is_single_line_literal(a1)):
                        continue
                    b0, b1 = a0[1:-1], a1[1:-1]
                    i0 = find_interpolations(b0)
                    i1 = find_interpolations(b1)
                    if not i0 and not i1:
                        continue

                    exprs0 = [x[2] for x in i0]
                    exprs1 = [x[2] for x in i1]
                    if set(exprs0) != set(exprs1):
                        skipped_mismatches.append((path, a0, a1))
                        continue

                    # Preserve order of first appearance
                    ordered_exprs = []
                    for e in exprs0 + exprs1:
                        if e not in ordered_exprs:
                            ordered_exprs.append(e)
                    expr_to_idx = {e: idx for idx, e in enumerate(ordered_exprs)}

                    new_b0 = replace_interpolations(b0, i0, expr_to_idx)
                    new_b1 = replace_interpolations(b1, i1, expr_to_idx)
                    args_str = ", ".join(ordered_exprs)

                    if func == "str":
                        new_call = f'strFmt("{new_b0}", "{new_b1}", {args_str})'
                        needs_str_fmt_import = True
                    else:
                        lang_part = ""
                        if len(args) >= 3:
                            lang_arg = args[2].strip()
                            if re.match(r"^lang\s*=", lang_arg):
                                lang_part = f", {lang_arg}"
                            else:
                                lang_part = f", lang = {lang_arg}"
                        new_call = f'trEnFmt("{new_b0}", "{new_b1}", {args_str}{lang_part})'
                        needs_tr_en_fmt_import = True

                    replacements.append((s_idx, e_idx, new_call))

                if replacements:
                    new_content = content
                    for s_idx, e_idx, new_call in reversed(replacements):
                        new_content = new_content[:s_idx] + new_call + new_content[e_idx:]

                    # Add imports if needed
                    if needs_str_fmt_import and "import com.yusufteker.healthtrack.theme.strFmt" not in new_content:
                        if "import com.yusufteker.healthtrack.theme.str" in new_content:
                            new_content = new_content.replace(
                                "import com.yusufteker.healthtrack.theme.str\n",
                                "import com.yusufteker.healthtrack.theme.str\nimport com.yusufteker.healthtrack.theme.strFmt\n",
                                1,
                            )
                        else:
                            new_content = re.sub(
                                r"(package [^\n]+\n)",
                                r"\1\nimport com.yusufteker.healthtrack.theme.strFmt\n",
                                new_content,
                                count=1,
                            )
                    if needs_tr_en_fmt_import and "import com.yusufteker.healthtrack.core.i18n.trEnFmt" not in new_content:
                        if "import com.yusufteker.healthtrack.core.i18n.trEn" in new_content:
                            new_content = new_content.replace(
                                "import com.yusufteker.healthtrack.core.i18n.trEn\n",
                                "import com.yusufteker.healthtrack.core.i18n.trEn\nimport com.yusufteker.healthtrack.core.i18n.trEnFmt\n",
                                1,
                            )
                        else:
                            new_content = re.sub(
                                r"(package [^\n]+\n)",
                                r"\1\nimport com.yusufteker.healthtrack.core.i18n.trEnFmt\n",
                                new_content,
                                count=1,
                            )

                    if not dry_run:
                        with open(path, "w", encoding="utf-8") as f:
                            f.write(new_content)
                    converted_files += 1
                    converted_calls += len(replacements)

    print(f"Migrated {converted_calls} interpolated calls across {converted_files} files.")
    print(f"Skipped {len(skipped_mismatches)} mismatched interpolated calls.")


def collect_all_pairs():
    # Map english_text -> turkish_text (first seen wins if duplicate EN)
    pairs = {}

    for root_dir in ["app", "core"]:
        base = os.path.join(ROOT, root_dir)
        for root, _, fnames in os.walk(base):
            if "build" in root.split(os.sep):
                continue
            for fname in sorted(fnames):
                if not fname.endswith(".kt"):
                    continue
                path = os.path.join(root, fname)
                with open(path, "r", encoding="utf-8") as f:
                    content = f.read()
                for func, args, _, _ in extract_calls(content, ["str", "trEn", "strFmt", "trEnFmt"]):
                    if len(args) >= 2 and is_single_line_literal(args[0]) and is_single_line_literal(args[1]):
                        tr_raw = unescape_kt_string(args[0][1:-1])
                        en_raw = unescape_kt_string(args[1][1:-1])
                        if en_raw and en_raw not in pairs:
                            pairs[en_raw] = tr_raw

    # Also extract JS/JSX t("tr", "en") and tWeb("tr", "en") from web/src
    web_src = os.path.join(ROOT, "web", "src")
    if os.path.isdir(web_src):
        web_pat = re.compile(r"""(?<![A-Za-z0-9_])(?:t|tWeb)\(\s*(['"])((?:\\.|(?!\1).)*)\1\s*,\s*(['"])((?:\\.|(?!\3).)*)\3""")
        for root, _, fnames in os.walk(web_src):
            for fname in sorted(fnames):
                if not fname.endswith((".js", ".jsx")):
                    continue
                path = os.path.join(root, fname)
                with open(path, "r", encoding="utf-8") as f:
                    content = f.read()
                for m in web_pat.finditer(content):
                    tr_raw = m.group(2)
                    en_raw = m.group(4)
                    if en_raw and en_raw not in pairs:
                        pairs[en_raw] = tr_raw

    return pairs


def write_xml(lang_code: str, entries: list[tuple[str, str]]):
    out_dir = os.path.join(I18N_DIR, f"values-{lang_code}")
    os.makedirs(out_dir, exist_ok=True)
    out_path = os.path.join(out_dir, "strings.xml")
    lines = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
    for key, val in entries:
        lines.append(f'    <string name="{key}">{encode_xml_text(val)}</string>')
    lines.append("</resources>")
    lines.append("")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))
    print(f"Wrote {len(entries)} entries to {os.path.relpath(out_path, ROOT)}")


if __name__ == "__main__":
    migrate_kotlin_fmt_calls(dry_run=False)
    pairs = collect_all_pairs()
    en_entries = []
    tr_entries = []
    for idx, (en_val, tr_val) in enumerate(sorted(pairs.items(), key=lambda x: x[0]), start=1):
        key = f"ht_{idx:04d}"
        en_entries.append((key, en_val))
        tr_entries.append((key, tr_val))
    write_xml("en", en_entries)
    write_xml("tr", tr_entries)
