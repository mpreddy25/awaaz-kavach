"""Builds the pitch deck PDF from docs/DECK.md.

Each '---' separated section becomes one landscape slide. All content stays real text in the
PDF (the organiser reads the words, not the images). Printing uses a local Chromium browser
(Edge or Chrome) in headless mode, so no extra packages are needed.

Usage:  python docs/deck/build_deck.py
Output: docs/deck/awaaz-kavach-deck.html and docs/deck/awaaz-kavach-deck.pdf
"""
import html
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
SRC = HERE.parent / "DECK.md"
OUT_HTML = HERE / "awaaz-kavach-deck.html"
OUT_PDF = HERE / "awaaz-kavach-deck.pdf"


def inline(text: str) -> str:
    t = html.escape(text, quote=False)
    t = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", t)
    t = re.sub(r"(?<!\*)\*(?!\s)(.+?)(?<!\s)\*(?!\*)", r"<em>\1</em>", t)
    t = re.sub(r"`(.+?)`", r"<code>\1</code>", t)
    t = re.sub(r"\[(.+?)\]\((https?://[^)]+)\)", r'<a href="\2">\1</a>', t)
    t = re.sub(r"(?<![\"'>=])(https?://[^\s<;]+)", r'<a href="\1">\1</a>', t)
    return t


def render(md: str) -> str:
    out, lines, i = [], md.splitlines(), 0
    while i < len(lines):
        line = lines[i].rstrip()
        if not line.strip():
            i += 1
            continue
        if line.startswith("#"):
            level = len(line) - len(line.lstrip("#"))
            out.append(f"<h{level}>{inline(line[level:].strip())}</h{level}>")
            i += 1
        elif line.startswith("|"):
            rows = []
            while i < len(lines) and lines[i].startswith("|"):
                cells = [c.strip() for c in lines[i].strip().strip("|").split("|")]
                if not all(re.fullmatch(r":?-{3,}:?", c) for c in cells):
                    rows.append(cells)
                i += 1
            head, body = rows[0], rows[1:]
            out.append("<table><thead><tr>" + "".join(f"<th>{inline(c)}</th>" for c in head) + "</tr></thead><tbody>")
            out.extend("<tr>" + "".join(f"<td>{inline(c)}</td>" for c in r) + "</tr>" for r in body)
            out.append("</tbody></table>")
        elif re.match(r"^(\d+\.|-)\s", line):
            ordered = line[0].isdigit()
            tag = "ol" if ordered else "ul"
            items = []
            while i < len(lines) and re.match(r"^(\d+\.|-)\s", lines[i]):
                items.append(re.sub(r"^(\d+\.|-)\s+", "", lines[i].rstrip()))
                i += 1
            out.append(f"<{tag}>" + "".join(f"<li>{inline(x)}</li>" for x in items) + f"</{tag}>")
        else:
            para = [line.strip()]
            i += 1
            while i < len(lines) and lines[i].strip() and not re.match(r"^(#|\||-\s|\d+\.\s)", lines[i]):
                para.append(lines[i].strip())
                i += 1
            out.append(f"<p>{inline(' '.join(para))}</p>")
    return "\n".join(out)


CSS = """
@page { size: 13.333in 7.5in; margin: 0; }
* { box-sizing: border-box; }
body { margin: 0; font-family: "Segoe UI", "Nirmala UI", "Noto Sans", Arial, sans-serif; color: #0f1b2d; }
.slide { width: 13.333in; height: 7.5in; padding: 0.55in 0.75in 0.5in; page-break-after: always; position: relative; overflow: hidden;
         background: linear-gradient(180deg, #eef4ff 0, #ffffff 1.3in); }
.slide::before { content: ""; position: absolute; left: 0; top: 0; bottom: 0; width: 0.18in; background: #0b3d91; }
.slide .foot { position: absolute; bottom: 0.25in; right: 0.75in; font-size: 11pt; color: #5a6b85; }
h1 { font-size: 34pt; margin: 0 0 0.2in; color: #0a2a63; }
h2 { font-size: 28pt; margin: 0 0 0.18in; color: #0a2a63; }
p, li { font-size: 15.5pt; line-height: 1.38; margin: 0 0 0.09in; }
ul, ol { margin: 0.05in 0 0.1in 0.3in; padding: 0; }
table { border-collapse: collapse; width: 100%; font-size: 11.5pt; margin-top: 0.08in; }
th { background: #0b3d91; color: #fff; text-align: left; padding: 6px 8px; }
td { border-bottom: 1px solid #d6e0ee; padding: 5px 8px; vertical-align: top; }
code { background: #eef4ff; padding: 1px 5px; border-radius: 4px; }
a { color: #1740b0; text-decoration: none; word-break: break-all; }
.slide.title { background: linear-gradient(135deg, #0b3d91, #2563eb); color: #fff; display: flex; flex-direction: column; justify-content: center; }
.slide.title::before { display: none; }
.slide.title h1, .slide.title h2 { color: #fff; font-size: 44pt; line-height: 1.15; max-width: 11in; }
.slide.title p { font-size: 22pt; color: #dbe7ff; }
.slide.title .foot { color: #b9d0ff; }
.slide.dense p, .slide.dense li { font-size: 13.5pt; }
.slide.xdense p, .slide.xdense li { font-size: 12.5pt; line-height: 1.3; margin-bottom: 0.05in; }
.slide.xdense table { font-size: 10.5pt; }
.slide.xdense h2 { font-size: 24pt; }
.slide.sources p, .slide.sources li { font-size: 11.5pt; }
"""


def main() -> int:
    md = SRC.read_text(encoding="utf-8")
    parts = [p.strip() for p in re.split(r"^---\s*$", md, flags=re.M)]
    parts = [p for p in parts[1:] if p]  # drop the editor's preamble before the first ---
    slides = []
    for n, part in enumerate(parts, 1):
        cls = "title" if n == 1 else ("sources" if part.startswith("## Sources") else ("xdense" if len(part) > 2000 else "dense" if len(part) > 1500 else ""))
        slides.append(f'<section class="slide {cls}">{render(part)}<div class="foot">Awaaz Kavach · {n}/{len(parts)}</div></section>')
    doc = f'<!doctype html><html lang="en"><head><meta charset="utf-8"><title>Awaaz Kavach: pitch deck</title><style>{CSS}</style></head><body>{"".join(slides)}</body></html>'
    OUT_HTML.write_text(doc, encoding="utf-8")

    candidates = [
        os.environ.get("CHROME_PATH", ""),
        r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Google\Chrome\Application\chrome.exe",
        shutil.which("chromium") or "", shutil.which("google-chrome") or "",
    ]
    browser = next((c for c in candidates if c and Path(c).exists()), None)
    if not browser:
        print(f"Wrote {OUT_HTML}. No Chromium browser found; open it and print to PDF manually.")
        return 0
    subprocess.run([browser, "--headless=new", "--disable-gpu", "--no-pdf-header-footer",
                    f"--print-to-pdf={OUT_PDF}", OUT_HTML.as_uri()], check=True, timeout=120)
    print(f"Wrote {OUT_PDF} ({OUT_PDF.stat().st_size // 1024} KB, {len(parts)} slides)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
