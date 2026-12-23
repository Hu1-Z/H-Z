#!/usr/bin/env python3
"""Approve one tested delivery into the canonical modpack; never execute JARs."""
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import tomllib
import zipfile

from delivery_owner import delivery_name

ROOT = Path(__file__).resolve().parents[1]
def sha256(p):
    with p.open("rb") as f:
        return hashlib.file_digest(f, "sha256").hexdigest()

def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT, text=True).strip()

def jar_ids(path):
    with zipfile.ZipFile(path) as z:
        names = set(z.namelist())
        ids = []
        for meta in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
            if meta in names:
                ids = [m["modId"] for m in tomllib.loads(z.read(meta).decode("utf-8-sig"))["mods"]]
                break
        else:
            if "fabric.mod.json" in names:
                data = json.loads(z.read("fabric.mod.json"))
                ids = [data["id"]] + data.get("provides", [])
            elif "quilt.mod.json" in names:
                ids = [json.loads(z.read("quilt.mod.json"))["quilt_loader"]["id"]]
        if any(not isinstance(i, str) or not re.fullmatch(r"[a-z][a-z0-9_-]*", i) for i in ids):
            raise ValueError(f"Unresolved or invalid mod ID in {path.name}")
        return frozenset(ids)

def plan_delivery(delivery, installed):
    manifest = json.loads((delivery / "MANIFEST.json").read_text(encoding="utf-8"))
    rows = manifest["files"]
    if not isinstance(rows, list) or not rows:
        raise ValueError("Empty manifest")
    names = [row["file"] for row in rows]
    if len(set(names)) != len(names) or any(not re.fullmatch(r"[^/\\]+\.jar", n) or n in (".jar", "..jar") for n in names):
        raise ValueError("Invalid or repeated filename")
    if set(names) != {p.name for p in delivery.glob("*.jar")}:
        raise ValueError("Delivery JAR list differs from manifest")
    old_ids = {p.name: jar_ids(p) for p in sorted(installed.glob("*.jar"))}
    new_ids, result, claimed = {}, [], set()
    for row in rows:
        name = row["file"]
        path = delivery / name
        if not path.is_file() or path.is_symlink() or sha256(path) != row["sha256"]:
            raise ValueError(f"Delivery SHA-256 mismatch: {name}")
        with zipfile.ZipFile(path) as z:
            if z.testzip() is not None:
                raise ValueError(f"Bad JAR CRC: {name}")
            if "META-INF/neoforge.mods.toml" not in z.namelist():
                raise ValueError(f"Not a NeoForge delivery JAR: {name}")
        ids = jar_ids(path)
        if not ids or claimed & ids:
            raise ValueError(f"Missing or duplicate delivered mod IDs: {name}")
        claimed.update(ids)
        new_ids[name] = ids
        matches = [old for old, old_set in old_ids.items() if old_set & ids]
        if any(not old_ids[old] <= ids for old in matches):
            raise ValueError(f"Partial replacement of multi-mod JAR: {name}")
        if len(matches) > 1:
            raise ValueError(f"Ambiguous replacement (multiple installed JARs): {name}")
        if name in old_ids and name not in matches:
            raise ValueError(f"Filename collision with unrelated JAR: {name}")
        result.append({**row, "mod_ids": sorted(ids), "replaces": matches})
    return result

def main():
    if os.environ.get("TESTED_CONFIRMED") != "true":
        raise ValueError("Manual Minecraft test confirmation required")
    approved = os.environ["DELIVERY_COMMIT"].strip()
    if not re.fullmatch(r"[0-9a-fA-F]{7,40}", approved):
        raise ValueError("Enter the delivery commit SHA (7-40 hex characters)")
    approved = git("rev-parse", "--verify", approved + "^{commit}")
    base = git("rev-parse", "HEAD")
    subprocess.run(["git", "merge-base", "--is-ancestor", approved, base], cwd=ROOT, check=True)
    owner = os.environ["DELIVERY_OWNER"]
    folder = delivery_name(owner)
    # Pin only the selected owner\'s manifest and every LFS pointer to the reviewed delivery.
    if git("rev-parse", approved + ":" + folder) != git("rev-parse", "HEAD:" + folder):
        raise ValueError("Delivery changed since review; download and test current files first")
    delivery, installed = ROOT / folder, ROOT / "modpack" / "mods"
    manifest = json.loads((delivery / "MANIFEST.json").read_text(encoding="utf-8"))
    if manifest.get("owner") != owner:
        raise ValueError("Manifest owner mismatch")
    changes = plan_delivery(delivery, installed)
    for row in changes:
        dest = installed / row["file"]
        for old in row["replaces"]:
            (installed / old).unlink()
        shutil.copyfile(delivery / row["file"], dest)
        if sha256(dest) != row["sha256"]:
            raise ValueError("Destination checksum mismatch")
    record = {"delivery_owner": owner, "approved_delivery_commit": approved, "previous_main": base,
              "approved_by": os.environ["GITHUB_ACTOR"], "approval_run": os.environ["GITHUB_RUN_ID"],
              "manual_test_confirmed_by_operator": True, "files": changes}
    out = ROOT / "docs" / "mod-approvals"
    out.mkdir(parents=True, exist_ok=True)
    (out / (os.environ["GITHUB_RUN_ID"] + ".json")).write_text(json.dumps(record, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps(record, indent=2, ensure_ascii=False))

if __name__ == "__main__":
    main()
