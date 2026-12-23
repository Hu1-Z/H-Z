import hashlib
import json
from pathlib import Path
import tempfile
import unittest
import zipfile
from approve_new_mods import plan_delivery

def jar(p, *ids):
    with zipfile.ZipFile(p, "w") as z:
        z.writestr("META-INF/neoforge.mods.toml", "\n".join(f'[[mods]]\nmodId="{i}"\n' for i in ids))

def manifest(d, *files):
    (d / "MANIFEST.json").write_text(json.dumps({"files":[{"file":n,"sha256":hashlib.sha256((d/n).read_bytes()).hexdigest()} for n in files]}))

class ApprovalTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.d, self.i = Path(self.temp.name)/"delivery", Path(self.temp.name)/"installed"
        self.d.mkdir()
        self.i.mkdir()

    def test_replace_by_id_and_add(self):
        jar(self.i/"old.jar","testmod")
        jar(self.i/"keep.jar","keep")
        jar(self.d/"renamed.jar","testmod")
        jar(self.d/"new.jar","other")
        manifest(self.d,"renamed.jar","new.jar")
        p = plan_delivery(self.d,self.i)
        self.assertEqual(p[0]["replaces"],["old.jar"])
        self.assertEqual(p[1]["replaces"],[])
        self.assertTrue((self.i/"keep.jar").exists())

    def test_bad_hash(self):
        jar(self.d/"a.jar","moda")
        manifest(self.d,"a.jar")
        jar(self.d/"a.jar","modb")
        with self.assertRaises(ValueError): plan_delivery(self.d,self.i)

    def test_partial_multi_mod(self):
        jar(self.i/"old.jar","moda","modb")
        jar(self.d/"new.jar","moda")
        manifest(self.d,"new.jar")
        with self.assertRaises(ValueError): plan_delivery(self.d,self.i)

    def test_duplicate_installed(self):
        jar(self.i/"old.jar","moda")
        jar(self.i/"duplicate.jar","moda")
        jar(self.d/"new.jar","moda")
        manifest(self.d,"new.jar")
        with self.assertRaises(ValueError): plan_delivery(self.d,self.i)

    def test_unrelated_filename_collision(self):
        jar(self.i/"same.jar","moda")
        jar(self.d/"same.jar","modb")
        manifest(self.d,"same.jar")
        with self.assertRaises(ValueError): plan_delivery(self.d,self.i)

    def test_unlisted_jar(self):
        jar(self.d/"a.jar","moda")
        jar(self.d/"b.jar","modb")
        manifest(self.d,"a.jar")
        with self.assertRaises(ValueError): plan_delivery(self.d,self.i)

if __name__ == "__main__":
    unittest.main()
