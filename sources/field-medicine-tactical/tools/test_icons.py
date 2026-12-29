import tempfile
import base64,zlib,hashlib
import unittest
from pathlib import Path
from PIL import Image
from icons import build

class IconTests(unittest.TestCase):
    def test_assets(self):
        with tempfile.TemporaryDirectory() as td:
            root=Path(td)
            build(root)
            path=root/"assets/fieldmed/textures/gui/tactical"
            names={"backpack","vest","jacket","pants","boots","helmet","mask","belt","factions","quests","craft","health","rifle","pistol","hand","plate","shoulders","goggles","nvg","dogtag","loot","move","drop","realistic","reset","settings","snowflake","wound","accessory","close"}
            names.update(f"{kind}_{level}" for kind in ("food","health","blood") for level in range(21))
            names.update(f"temperature_{level}" for level in range(5))
            names.update(f"plate_{side}_{level}" for side in ("F","B") for level in range(21))
            names.update(f"plate_{side}_absent" for side in ("F","B"))
            self.assertEqual(names,{p.stem for p in path.glob("*.png")})
            for name in names:
                with Image.open(path/(name+".png")) as image:
                    self.assertEqual((256,80) if name=="rifle" else (128,128),image.size)
                    self.assertEqual("RGBA",image.mode)
                    self.assertIn('"blur":true',(path/(name+".png.mcmeta")).read_text())
                    self.assertEqual(0,image.getpixel((0,0))[3])
                    self.assertGreater(image.getchannel("A").getextrema()[1],0)
            with Image.open(path/"helmet.png") as helmet:
                pixels=list(helmet.getchannel("A").getdata())
                packed=bytes((pixels[i]//17<<4)|(pixels[i+1]//17) for i in range(0,len(pixels),2))
                self.assertEqual("35c8dcbb5ea7808bb9e2aa8fa36f077d9ae3422afad7081d662fbd599b29711e",hashlib.sha256(packed).hexdigest())
            for name in ("food","health","blood"):
                with Image.open(path/(name+"_0.png")) as empty,Image.open(path/(name+"_20.png")) as full:
                    self.assertGreater(sum(full.getchannel("A").getdata()),sum(empty.getchannel("A").getdata()))
            for side in ("F","B"):
                with Image.open(path/f"plate_{side}_0.png") as empty,Image.open(path/f"plate_{side}_20.png") as full:
                    self.assertNotEqual(empty.tobytes(),full.tobytes())
                    self.assertEqual(255,empty.getpixel((64,64))[3])
            hud=root/"assets/minecraft/textures/gui/sprites/hud"
            for name,w,h in [("hotbar",182,22),("hotbar_selection",24,24),("hotbar_offhand_left",29,24),("hotbar_offhand_right",29,24),("experience_bar_background",182,5),("experience_bar_progress",182,5)]:
                with Image.open(hud/(name+".png")) as im:
                    self.assertEqual((w*4,h*4),im.size)
                    if name=="hotbar_selection":self.assertEqual(0,im.getpixel((12*4,12*4))[3])

if __name__=="__main__":unittest.main()
