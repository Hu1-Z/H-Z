import unittest
from pathlib import Path
from delivery_owner import delivery_name, plan_path

class OwnerTests(unittest.TestCase):
    def test_isolated_paths(self):
        self.assertEqual(delivery_name("ruslan"), "new mods ruslan")
        self.assertEqual(delivery_name("ilya"), "new mods ilya")
        self.assertNotEqual(plan_path(Path("."), "ruslan"), plan_path(Path("."), "ilya"))
    def test_reject_arbitrary_paths(self):
        for value in ("", "new mods", "../ruslan", "Ruslan", "maxim"):
            with self.assertRaises(ValueError):
                delivery_name(value)
