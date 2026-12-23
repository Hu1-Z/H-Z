#!/usr/bin/env python3
"""Extract approved JAR resources and decompile classes without executing mods."""
import argparse
import hashlib
import json
import shutil
import subprocess
import tempfile
import zipfile
from pathlib import Path, PurePosixPath

ROOT = Path(__file__).resolve().parents[1]
MODS = ROOT / "modpack" / "mods"
SOURCES = ROOT / "sources"

def digest(path):
    with path.open("rb") as f:
        return hashlib.file_digest(f, "sha256").hexdigest()

def extract(jar, dest):
    classes = 0
    with zipfile.ZipFile(jar) as z:
        if sum(i.file_size for i in z.infolist()) > 4 * 1024**3:
            raise ValueError("Unpacked archive exceeds 4 GiB safety limit")
        for entry in z.infolist():
            p = PurePosixPath(entry.filename)
            if p.is_absolute() or ".." in p.parts or "\\" in entry.filename or ":" in entry.filename:
                raise ValueError(f"Unsafe archive path: {entry.filename}")
            if entry.is_dir():
                continue
            if entry.filename.endswith(".class"):
                classes += 1
                continue
            target = dest.joinpath(*p.parts)
            target.parent.mkdir(parents=True, exist_ok=True)
            with z.open(entry) as src, target.open("wb") as out:
                shutil.copyfileobj(src, out)
    return classes

def process(jar, vf):
    target = SOURCES / jar.stem
    if target.exists():
        raise ValueError("Destination exists; refusing to overwrite")
    if not zipfile.is_zipfile(jar):
        raise ValueError("Not a readable JAR; check LFS download")
    with tempfile.TemporaryDirectory(prefix="hz-import-", dir=SOURCES) as tmp:
        work = Path(tmp) / "result"
        resources = work / "resources"
        sources = work / "decompiled"
        resources.mkdir(parents=True)
        sources.mkdir()
        classes = extract(jar, resources)
        if classes:
            subprocess.run(
                ["java", "-Xmx4g", "-jar", str(vf), "--folder", str(jar), str(sources)],
                check=True, timeout=1800,
            )
        # Vineflower can copy input resources, already preserved separately.
        for p in list(sources.rglob("*")):
            if p.is_file() and p.suffix.lower() not in {".java", ".kt"}:
                p.unlink()
        for p in sorted(sources.rglob("*"), key=lambda x: len(x.parts), reverse=True):
            if p.is_dir() and not any(p.iterdir()):
                p.rmdir()
        source_count = sum(1 for p in sources.rglob("*") if p.is_file())
        if classes and not source_count:
            raise ValueError("Classes found but no source files produced")
        for p in work.rglob("*"):
            if p.is_file() and p.suffix.lower() != ".jar" and p.stat().st_size >= 95 * 1024**2:
                raise ValueError(f"Large non-JAR resource needs separate LFS setup: {p.name}")
        metadata = {
            "jar": jar.name, "sha256": digest(jar), "classes": classes,
            "source_files": source_count, "resource_files": sum(p.is_file() for p in resources.rglob("*")),
            "source_kind": "decompiled, not original", "build_tested": False,
            "rights": "confirmed by operator for this selection; retain upstream notices",
        }
        (work / "IMPORT.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
        work.rename(target)
    return metadata

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--vineflower", required=True, type=Path)
    parser.add_argument("--jars", required=True, help="Comma-separated exact filenames, or ALL")
    parser.add_argument("--rights-confirmed", action="store_true", required=True)
    a = parser.parse_args()
    vf = a.vineflower.resolve()
    if not vf.is_file():
        parser.error("Vineflower JAR missing")
    available = {p.name: p for p in MODS.glob("*.jar")}
    names = sorted(available) if a.jars.strip() == "ALL" else list(dict.fromkeys(n.strip() for n in a.jars.split(",") if n.strip()))
    if not names or any(n not in available for n in names):
        parser.error("Selection empty or contains unknown filenames")
    SOURCES.mkdir(exist_ok=True)
    report = {"requested": names, "completed": [], "failed": []}
    for name in names:
        print("Processing:", name, flush=True)
        try:
            report["completed"].append(process(available[name], vf))
        except Exception as exc:
            report["failed"].append({"jar": name, "error": str(exc)})
    (SOURCES / "IMPORT_REPORT.json").write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"Completed: {len(report['completed'])}; failed: {len(report['failed'])}", flush=True)

if __name__ == "__main__":
    main()
