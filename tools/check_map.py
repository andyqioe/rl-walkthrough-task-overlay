"""Check compiled approach tiles against OSRS map placements and local collision edges."""
import argparse
import collections
import functools
import gzip
import hashlib
import os
from pathlib import Path
import struct
import subprocess
import time
import zipfile

ROOT = Path(__file__).resolve().parents[1]
COLLISION = "https://raw.githubusercontent.com/Skretzo/shortest-path/v1.23.2/src/main/resources/collision-map.zip"
DIGEST = "32cfb7ee5e59c3475b4f53aa61efcccab4bec961a3fe355221bf319464d3c6f3"


def fetch(path, url, offline):
    if not path.exists():
        if offline:
            raise FileNotFoundError(path)
        tmp = path.with_suffix(".part")
        subprocess.run(["curl", "-fsSL", "--retry", "2", "--max-time", "45", "-o", str(tmp), url], check=True)
        tmp.replace(path)
        time.sleep(0.25)
    return path.read_bytes()


def sites(names):
    paths = list(sorted((ROOT / "src/main/java/com/prifguide/data").glob("*Sites.java")))
    if names:
        paths = [p for p in paths if p.stem in names]
        missing = set(names) - {p.stem for p in paths}
        if missing:
            raise ValueError(f"Unknown sites {missing}")
    cp = os.pathsep.join(["target/classes", "target/lib/*"])
    lines = subprocess.check_output(["java", "-cp", cp, "tools/MapSites.java", *paths], cwd=ROOT, text=True)
    for line in lines.splitlines():
        name, x, y, plane, ids, kind = line.split("\t")
        yield name, int(x), int(y), int(plane), {int(i) for i in ids.split(",") if i}, kind


def placements(group, data):
    # Build 243 uses a gzip group with one chunk. Terrain is file 0, locations are file 1.
    if data[0] != 2:
        raise ValueError(f"Unknown compression in {group}")
    raw = gzip.decompress(data[9:9 + int.from_bytes(data[1:5], "big")])
    if raw[-1] != 1:
        raise ValueError(f"Unknown chunk layout in {group}")
    a, delta = struct.unpack_from(">ii", raw, len(raw) - 21)
    terrain = iter(raw[:a])
    bridges = set()
    for z in range(4):
        for x in range(64):
            for y in range(64):
                while True:
                    tag = next(terrain) * 256 + next(terrain)
                    if tag <= 1:
                        if tag == 1:
                            next(terrain)
                        break
                    if tag <= 49:
                        next(terrain)
                        next(terrain)
                    elif z == 1 and tag <= 81 and (tag - 49) & 2:
                        bridges.add((x, y))
    loc = iter(raw[a:2 * a + delta])

    def smart():
        n = next(loc)
        return n if n < 128 else (n - 128) * 256 + next(loc)

    result = collections.defaultdict(list)
    obj = -1
    while True:
        change = smart()
        if not change:
            break
        while change == 32767:
            obj += change
            change = smart()
        obj += change
        packed = 0
        while (change := smart()):
            packed += change - 1
            next(loc)  # Shape and rotation
            x, y, z = (packed >> 6) & 63, packed & 63, packed >> 12
            if (x, y) in bridges:
                z -= 1
            result[obj].append(((group >> 8) * 64 + x, (group & 255) * 64 + y, z))
    # Some terrain groups include a trailing extension byte after the tile records.
    if next(loc, None) is not None:
        raise ValueError(f"Trailing map data in {group}")
    return result


def region(x, y):
    return (x >> 6) * 256 + (y >> 6)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("names", nargs="*", help="Optional names of site catalogues")
    parser.add_argument("--cache", type=Path, default=ROOT / "target/map-check")
    parser.add_argument("--revision", type=int, default=2796, help="OpenRS2 cache ID")
    parser.add_argument("--offline", action="store_true")
    args = parser.parse_args()
    base = args.cache / str(args.revision)
    base.mkdir(parents=True, exist_ok=True)
    collision = args.cache / "collision-map.zip"
    if hashlib.sha256(fetch(collision, COLLISION, args.offline)).hexdigest() != DIGEST:
        raise ValueError("Unexpected collision map digest")
    archive = zipfile.ZipFile(collision)

    @functools.lru_cache(None)
    def block(rx, ry):
        name = f"{rx}_{ry}"
        return archive.read(name) if name in archive.NameToInfo else b""

    def flags(x, y, z):
        data = block(x >> 6, y >> 6)
        i = z * 2048 + (y % 64) * 32 + (x % 64) // 2
        return (data[i] >> (4 * (x % 2))) & 3 if i < len(data) else 0

    def walkable(x, y, z):
        return flags(x, y, z) or flags(x - 1, y, z) & 2 or flags(x, y - 1, z) & 1

    @functools.lru_cache(None)
    def objects(group):
        url = f"https://archive.openrs2.org/caches/runescape/{args.revision}/archives/5/groups/{group}.dat"
        return placements(group, fetch(base / f"{group}.dat", url, args.offline))

    checked = collections.Counter()
    failures = 0
    for name, x, y, z, ids, kind in sites(args.names):
        checked[kind] += 1
        if kind == "sea":
            entry = f"sea/{x >> 6}_{y >> 6}"
            wet = entry in archive.NameToInfo and archive.read(entry)[(y % 64) * 64 + x % 64] != 0
            print("OK" if wet else "FAIL", name, x, y, z, kind)
            if not wet:
                failures += 1
            continue
        distance = min((max(abs(dx), abs(dy)) for dx in range(-2, 3) for dy in range(-2, 3)
                        if walkable(x + dx, y + dy, z)), default=None)
        nearby = {region(x + dx, y + dy) for dx in (-2, 2) for dy in (-2, 2)}
        hits = [(obj, a, b) for group in sorted(nearby) for obj in sorted(ids)
                for a, b, plane in objects(group)[obj]
                if z == plane and max(abs(a - x), abs(b - y)) <= 2]
        # A static object needs a matching placement. NPCs can roam and are checked in the live scene.
        good = distance is not None and (not ids or hits)
        if not good:
            failures += 1
        print("OK" if good else "FAIL", name, x, y, z, kind, f"walk={distance}", hits or sorted(ids))
    print(dict(checked), "map groups", objects.cache_info().currsize, "failures", failures)
    if failures or not checked:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
