"""Only explicitly named delivery owners are valid. No arbitrary filesystem paths."""
from pathlib import Path

OWNERS = ("ruslan", "ilya")

def delivery_name(owner):
    if owner not in OWNERS:
        raise ValueError(f"Unknown delivery owner: {owner!r}")
    return "new mods " + owner

def plan_path(root, owner):
    delivery_name(owner)
    return Path(root) / "docs" / ("new-mods-" + owner + "-release.json")
