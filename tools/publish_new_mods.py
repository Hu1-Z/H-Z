#!/usr/bin/env python3
"""Stage a complete delivery only from explicitly selected successful CI runs."""
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import zipfile

from delivery_owner import delivery_name, plan_path

ROOT = Path(__file__).resolve().parents[1]
def gh(*args):
    return subprocess.check_output(["gh", *args], text=True, cwd=ROOT)

def main():
    repo = os.environ["GITHUB_REPOSITORY"]
    owner = os.environ["DELIVERY_OWNER"]
    plan = json.loads(plan_path(ROOT, owner).read_text(encoding="utf-8"))
    builds = plan["builds"]
    if not builds:
        raise ValueError("Empty delivery; refusing to clear previous JARs")
    target = ROOT / delivery_name(owner)
    with tempfile.TemporaryDirectory() as temp:
        temp = Path(temp)
        stage = temp / "stage"
        stage.mkdir()
        entries = []
        for index, build in enumerate(builds):
            run_id = int(build["run_id"])
            run = json.loads(gh("api", f"repos/{repo}/actions/runs/{run_id}"))
            if run["status"] != "completed" or run["conclusion"] != "success":
                raise ValueError(f"Run {run_id} did not succeed")
            if run["head_sha"] != build["head_sha"]:
                raise ValueError(f"Run {run_id} SHA mismatch")
            download = temp / str(index)
            download.mkdir()
            gh("run", "download", str(run_id), "--repo", repo, "--name", build["artifact"], "--dir", str(download))
            jars = sorted(download.rglob("*.jar"))
            if not jars:
                raise ValueError(f"No JAR in run {run_id}")
            for jar in jars:
                if not zipfile.is_zipfile(jar):
                    raise ValueError(f"Invalid JAR {jar.name}")
                with zipfile.ZipFile(jar) as archive:
                    if archive.testzip() is not None:
                        raise ValueError(f"CRC mismatch: {jar.name}")
                    if "META-INF/neoforge.mods.toml" not in archive.namelist():
                        raise ValueError(f"Missing NeoForge metadata: {jar.name}")
                dest = stage / jar.name
                if dest.exists():
                    raise ValueError(f"Duplicate JAR filename: {jar.name}")
                shutil.copyfile(jar, dest)
                entries.append({"file":jar.name,"sha256":hashlib.sha256(dest.read_bytes()).hexdigest(),"run_id":run_id,"head_sha":run["head_sha"],"artifact":build["artifact"],"status":build["status"]})
        target.mkdir(exist_ok=True)
        for old in target.iterdir():
            if old.name == "README.md":
                continue
            if old.is_dir() and not old.is_symlink():
                shutil.rmtree(old)
            else:
                old.unlink()
        for jar in stage.iterdir():
            shutil.copyfile(jar, target / jar.name)
        (target / "MANIFEST.json").write_text(json.dumps({"owner":owner,"files":entries}, indent=2, ensure_ascii=False)+"\n", encoding="utf-8")
        print(f"Staged {len(entries)} validated JAR(s); previous delivery cleared locally.")

if __name__ == "__main__":
    main()
