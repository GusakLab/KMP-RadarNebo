#!/usr/bin/env python3
"""
Adds the Ukrainian and Dutch name of every city in
core/src/commonMain/kotlin/com/gusak/lab/radarnebo/geo/UkraineCities.kt, from OpenStreetMap.

Each city is matched to the OSM city or town whose English name it has, or failing that to the nearest one within
3 km. The Ukrainian name is OSM's `name`; the Dutch one is `name:nl` where OSM has it, apart from the
[DUTCH] overrides, and is left out otherwise, so the app falls back to the English name. The script rewrites
only the names in each `MapCity(...)` line and fails on any city it cannot match.

Data © OpenStreetMap contributors, ODbL. Needs no key.
Run: python3 -I tools/download-city-names.py
"""
import json
import math
import os
import re
import sys
import urllib.parse
import urllib.request

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
CITIES = os.path.join(ROOT, "core/src/commonMain/kotlin/com/gusak/lab/radarnebo/geo/UkraineCities.kt")

QUERY = """
[out:json][timeout:150];
area["ISO3166-1"="UA"][admin_level=2]->.ua;
(
  node["place"~"^(city|town)$"](area.ua);
  node["place"="village"]["name"~"^(Прип.ять|Чорнобиль)$"](area.ua);
);
out;
"""

# OSM's Dutch names follow Ukrainian spelling, apart from a few Russian-based or Soviet-era ones. Those take the
# Dutch spelling of the Ukrainian name instead; None drops the Dutch name, so the English one shows.
DUTCH = {
    "Kharkiv": "Charkiv",
    "Odesa": "Odesa",
    "Sevastopol": "Sevastopol",
    "Prypiat": "Prypjat",
    "Dovzhansk": None,
    "Pivdennoukrainsk": None,
}

LINE = re.compile(r'MapCity\(\s*"([^"]+)", ([\d.]+)f, ([\d.]+)f, (\d+)(?:, "[^"]*")*,?\s*\)')
MAX_KM = 3.0


def fetch():
    data = urllib.parse.urlencode({"data": QUERY}).encode()
    request = urllib.request.Request(
        "https://overpass-api.de/api/interpreter", data, headers={"User-Agent": "RadarNebo-build-tool"},
    )
    with urllib.request.urlopen(request, timeout=200) as response:
        return [e for e in json.load(response)["elements"] if "lat" in e]


def km(lat1, lon1, lat2, lon2):
    return math.hypot((lat1 - lat2) * 111.0, (lon1 - lon2) * 111.0 * math.cos(math.radians(lat1)))


def kotlin(text):
    return '"' + text.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$") + '"'


def main():
    places = fetch()
    source = open(CITIES, encoding="utf-8").read()
    unmatched = []

    def rename(match):
        name, lat, lon, population = match.group(1), float(match.group(2)), float(match.group(3)), match.group(4)
        near = [(km(lat, lon, p["lat"], p["lon"]), p["tags"]) for p in places]
        named = [n for n in near if n[1].get("name:en") == name and n[0] < 10]
        close = [n for n in near if n[0] < MAX_KM]
        if not (named or close):
            unmatched.append(name)
            return match.group(0)
        tags = min(named or close, key=lambda n: n[0])[1]
        uk = tags.get("name:uk") or tags["name"]
        nl = DUTCH[name] if name in DUTCH else tags.get("name:nl")
        names = [kotlin(uk)] + ([kotlin(nl)] if nl and nl != name else [])
        args = f'"{name}", {match.group(2)}f, {match.group(3)}f, {population}, {", ".join(names)}'
        # The list is indented by 8; a line that would run past 120 columns puts the arguments on their own.
        if len(f"        MapCity({args}),") > 120:
            return f"MapCity(\n            {args},\n        )"
        return f"MapCity({args})"

    result = LINE.sub(rename, source)
    if unmatched:
        sys.exit("No OSM city near: " + ", ".join(unmatched))
    open(CITIES, "w", encoding="utf-8").write(result)


if __name__ == "__main__":
    main()
