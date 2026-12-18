"""Builds Deenora's bundled Quran + adhkar assets from verified sources.

Sources:
  Arabic text   : Tanzil "quran-simple" (via fawazahmed0/quran-api, ara-quransimple)
  English       : Saheeh International / Umm Muhammad (Tanzil, eng-ummmuhammad)
  Urdu          : Fateh Muhammad Jalandhry (Tanzil, urd-fatehmuhammadja)
  Metadata      : fawazahmed0/quran-api info.json (surah names, juz, sajda)
  Adhkar        : Seen-Arabic/Morning-And-Evening-Adhkar-DB (MIT)
"""
import json, sys, re

DATA, DL, OUT = sys.argv[1], sys.argv[2], sys.argv[3]
BISMILLAH = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"


def load(ed):
    q = json.load(open(f"{DATA}/{ed}.json", encoding="utf-8"))["quran"]
    assert len(q) == 6236, ed
    out = [[] for _ in range(114)]
    for v in q:
        out[v["chapter"] - 1].append(v["text"].strip())
    return out

info = json.load(open(f"{DATA}/info.json", encoding="utf-8"))
chapters = info["chapters"]
ar = load("ara-quransimple")
BISMILLAH = ar[0][0]  # exact code points from the source text (Al-Fatihah 1:1)
en = load("eng-ummmuhammad")
ur = load("urd-fatehmuhammadja")

for i in range(114):
    n = len(chapters[i]["verses"])
    assert len(ar[i]) == len(en[i]) == len(ur[i]) == n, i
    # Tanzil prefixes Bismillah to ayah 1 of every surah except 1 and 9; the app shows it as a header instead.
    if i not in (0, 8):
        first = ar[i][0]
        assert first.startswith(BISMILLAH), (i + 1, first[:40])
        rest = first[len(BISMILLAH):].strip()
        assert rest, i + 1
        ar[i][0] = rest

surahs = []
for c in chapters:
    surahs.append({
        "n": c["chapter"], "name": c["name"], "en": c["englishname"],
        "ar": c["arabicname"].replace("سُوْرَةُ", "").strip(),
        "type": "meccan" if c["revelation"].lower().startswith("mec") else "medinan",
        "ayahs": len(c["verses"]), "juz": c["verses"][0]["juz"],
        "page": c["verses"][0]["page"],
    })
juzs = [{"juz": j["juz"], "s": j["start"]["chapter"], "a": j["start"]["verse"],
         "es": j["end"]["chapter"], "ea": j["end"]["verse"]} for j in info["juzs"]["references"]]
sajdas = [[s["chapter"], s["verse"]] for s in info["sajdas"]["references"]]

meta = {"surahs": surahs, "juzs": juzs, "sajdas": sajdas,
        "sources": {
            "arabic": "Tanzil Quran Text (Simple, Hafs) — tanzil.net, used verbatim",
            "en": "Saheeh International — via Tanzil (tanzil.net/trans)",
            "ur": "Fateh Muhammad Jalandhry — via Tanzil (tanzil.net/trans)"}}

def dump(obj, name):
    with open(f"{OUT}/{name}", "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, separators=(",", ":"))

dump(meta, "quran/meta.json")
dump(ar, "quran/ar.json")
dump(en, "quran/en.json")
dump(ur, "quran/ur.json")

# ---- Morning & evening adhkar (MIT dataset) ----
adh = json.load(open(f"{DL}/adhkar/en.json", encoding="utf-8"))

def short_ref(src):
    s = src.replace("\n", " ").strip()
    if '"' in s:
        tail = s.rsplit('"', 1)[1].strip(" .,:;")
        if len(tail) > 8:
            s = tail
    return s.strip()

morning, evening = [], []
for e in adh:
    item = {
        "id": f"adhkar_{e['order']}", "ar": e["content"].strip(),
        "tr": (e.get("transliteration") or "").strip(),
        "en": (e.get("translation") or "").strip(), "ur": "",
        "ref": short_ref(e.get("source") or ""), "count": int(e.get("count") or 1),
        "virtue": (e.get("fadl") or "").strip(),
    }
    if e["type"] in (0, 1):
        morning.append(dict(item, id=item["id"] + "_m"))
    if e["type"] in (0, 2):
        evening.append(dict(item, id=item["id"] + "_e"))

dump({"morning": morning, "evening": evening,
      "source": "Morning-And-Evening-Adhkar-DB by Seen Arabic (MIT License)"}, "duas/adhkar.json")
print("surahs", len(surahs), "juzs", len(juzs), "morning", len(morning), "evening", len(evening))
for m in morning[:34]:
    print("  ref:", m["ref"][:110])
