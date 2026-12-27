"""Original 128x128 antialiased pictograms and native-sized Minecraft HUD sprites."""
from pathlib import Path
import base64, json, zlib, hashlib
from PIL import Image, ImageDraw, ImageFilter, ImageChops

S=4
N=64
WHITE=(255,255,255,255)

class Icon:
    def __init__(self):
        self.im=Image.new("RGBA",(N*S,N*S))
        self.d=ImageDraw.Draw(self.im)
    def pts(self,p):
        return [(round(x*S),round(y*S)) for x,y in p]
    def box(self,b):return tuple(round(x*S) for x in b)
    def line(self,p,w=3,closed=False):
        if closed:p=[*p,p[0]]
        self.d.line(self.pts(p),fill=WHITE,width=max(1,round(w*S*.65)),joint="curve")
    def rect(self,b,r=3,w=3):
        self.d.rounded_rectangle(self.box(b),radius=round(r*S),outline=WHITE,width=max(1,round(w*S*.65)))
    def ellipse(self,b,w=3):
        self.d.ellipse(self.box(b),outline=WHITE,width=max(1,round(w*S*.65)))
    def fill(self,b):
        self.d.rectangle(self.box(b),fill=WHITE)
    def polygon(self,p,w=3):self.line(p,w,True)
    def arc(self,b,a,z,w=3):
        self.d.arc(self.box(b),a,z,fill=WHITE,width=max(1,round(w*S*.65)))
    def save(self,path):
        self.im.resize((128,128),Image.Resampling.LANCZOS).save(path)

def make_icons(out):
    out.mkdir(parents=True,exist_ok=True)
    def create(name,fn):
        i=Icon();fn(i);i.save(out/(name+".png"))
    def backpack(i):
        i.rect((13,12,51,55),8);i.arc((23,5,41,20),180,360);i.rect((19,33,45,49),3);i.line([(19,24),(45,24)]);i.line([(8,22),(8,46),(13,48)]);i.line([(51,48),(56,46),(56,22)])
    def vest(i):
        i.polygon([(10,15),(22,9),(26,16),(38,16),(42,9),(54,15),(49,28),(51,53),(13,53),(15,28)])
        i.rect((21,21,43,37),2);i.rect((18,42,29,49),1,2);i.rect((35,42,46,49),1,2)
    def jacket(i):
        i.polygon([(24,9),(16,14),(6,24),(11,51),(20,49),(19,29),(19,56),(45,56),(45,29),(44,49),(53,51),(58,24),(48,14),(40,9)])
        i.line([(24,9),(32,20),(40,9)]);i.line([(32,20),(32,56)]);i.line([(22,39),(28,35)]);i.line([(42,39),(36,35)])
    def pants(i):
        i.polygon([(15,8),(49,8),(52,56),(36,56),(32,29),(28,56),(12,56)])
        i.line([(15,15),(49,15)]);i.line([(24,15),(24,24),(16,28)]);i.line([(40,15),(40,24),(48,28)])
    def boots(i):
        i.polygon([(8,11),(26,11),(26,39),(30,45),(30,54),(6,54),(6,43),(8,35)])
        i.polygon([(38,11),(56,11),(56,35),(58,43),(58,54),(34,54),(34,45),(38,39)])
        for x in (11,41):
            for y in (18,25,32):i.line([(x,y),(x+12,y)],2)
        i.line([(6,48),(30,48)]);i.line([(34,48),(58,48)])
    def bezier(start,segments):
        points=[start]
        for seg in segments:
            if len(seg)==2:
                points.append(seg);continue
            x0,y0=points[-1];x1,y1,x2,y2,x3,y3=seg
            for k in range(1,17):
                t=k/16;u=1-t
                points.append((u**3*x0+3*u*u*t*x1+3*u*t*t*x2+t**3*x3,
                               u**3*y0+3*u*u*t*y1+3*u*t*t*y2+t**3*y3))
        return points
    def mask(i):
        i.polygon([(12,23),(24,15),(40,15),(52,23),(49,39),(40,49),(32,53),(24,49),(15,39)])
        i.line([(12,24),(5,18),(3,31),(15,39)],3)
        i.line([(52,24),(59,18),(61,31),(49,39)],3)
        i.line([(17,27),(32,23),(47,27)],2)
        for y in (31,37,43):i.line([(22,y),(42,y)],2)
    def belt(i):
        i.rect((6,23,58,41),4);i.rect((25,20,39,44),3);i.rect((29,27,35,37),1,2)
        for x in (12,18,46,52):i.ellipse((x,30,x+2,32),1)
    def factions(i):
        i.ellipse((25,8,39,22));i.ellipse((7,17,19,29));i.ellipse((45,17,57,29))
        i.arc((17,22,47,62),180,360,4);i.line([(17,42),(17,55),(47,55),(47,42)])
        i.arc((2,29,24,55),180,270);i.line([(2,42),(2,51),(13,51)])
        i.arc((40,29,62,55),270,360);i.line([(62,42),(62,51),(51,51)])
    def quests(i):
        i.polygon([(7,13),(27,13),(32,18),(37,13),(57,13),(57,49),(38,49),(32,54),(26,49),(7,49)])
        i.line([(32,18),(32,54)])
        for y in (23,30,37):i.line([(13,y),(25,y)],2);i.line([(39,y),(51,y)],2)
    def craft(i):
        i.polygon([(9,10),(19,10),(49,40),(56,39),(59,48),(50,57),(41,54),(43,47),(12,17)])
        i.polygon([(39,8),(50,8),(56,15),(49,22),(43,17),(39,22),(44,28),(20,54),(12,54),(8,49),(33,23),(33,16)])
    def health(i):
        i.polygon([(24,6),(40,6),(40,24),(58,24),(58,40),(40,40),(40,58),(24,58),(24,40),(6,40),(6,24),(24,24)])
    def pistol(i):
        # Original compact service-pistol outline. Thin external profile, restrained details.
        i.polygon([(7,15),(12,15),(12,12),(15,12),(15,15),(48,15),(49,12),(52,12),(52,15),(57,15),(58,18),(58,25),(36,25),(33,29),(30,38),(27,50),(24,53),(10,53),(11,49),(15,35),(18,28),(7,28)],2.8)
        i.line([(8,20),(57,20)],1.8)
        i.line([(19,27),(34,27),(37,31),(37,35),(34,39),(30,40)],2.2)
        i.arc((23,27,30,36),-80,130,1.8)
        i.polygon([(19,33),(28,33),(23,48),(14,48)],1.8)
        for x in (11,14,17,20):i.line([(x,16),(x,19)],1.3)
        i.line([(42,22),(55,22)],1.3)
    def hand(i):
        i.polygon([(17,51),(10,32),(14,27),(22,37),(22,10),(28,8),(32,11),(32,29),(34,7),(40,8),(40,29),(44,14),(50,16),(48,36),(54,24),(58,27),(54,44),(45,56),(22,56)])
    def plate(i):i.polygon([(17,9),(47,9),(53,19),(53,48),(45,56),(19,56),(11,48),(11,19)]);i.line([(18,17),(46,17)],2);i.ellipse((17,47,21,51),2);i.ellipse((43,47,47,51),2)
    def shoulders(i):
        i.polygon([(6,24),(10,17),(19,12),(28,16),(27,29),(21,34),(17,44),(8,46),(5,38)])
        i.polygon([(58,24),(54,17),(45,12),(36,16),(37,29),(43,34),(47,44),(56,46),(59,38)])
        i.line([(8,28),(16,22),(25,21)],2)
        i.line([(7,35),(16,29),(23,28)],2)
        i.line([(56,28),(48,22),(39,21)],2)
        i.line([(57,35),(48,29),(41,28)],2)
    def goggles(i):
        i.polygon([(5,20),(25,17),(32,23),(39,17),(59,20),(56,40),(38,40),(32,33),(26,40),(8,40)])
        i.line([(5,24),(2,24),(2,32),(7,32)]);i.line([(59,24),(62,24),(62,32),(57,32)])
    def nvg(i):
        i.rect((24,9,40,22),2);i.line([(32,22),(32,28),(17,28),(17,34)]);i.line([(32,28),(47,28),(47,34)])
        i.rect((7,31,27,52),4);i.rect((37,31,57,52),4);i.ellipse((11,35,23,47));i.ellipse((41,35,53,47))
    def dogtag(i):
        # Rounded metal tag tilted as in the supplied reference, with a
        # beaded chain. No personal serial or lettering from the photograph.
        chain=bezier((35,27),[(36,15,33,8,24,7),(17,6,11,13,7,9),(3,6,2,14,7,20),(13,26,21,19,26,24),(29,26,30,31,35,27)])
        last=None;dist=0.0
        for p in chain:
            if last is None:dist=2.2
            else:dist+=((p[0]-last[0])**2+(p[1]-last[1])**2)**.5
            if dist>=2.2:
                x,y=p;i.ellipse((x-.65,y-.65,x+.65,y+.65),2);dist=0
            last=p
        i.line(bezier((34,23),[(40,20,45,22,48,28),(58,47),(61,54,55,60,48,61),(43,62,39,58,36,52),(27,34),(24,28,28,25,34,23)]),3.2,True)
        i.ellipse((32,25,38,31),2.3)
        i.line([(35,37),(48,32)],2)
        i.line([(38,44),(51,39)],2)
        i.line([(41,51),(54,46)],2)
    def loot(i):i.rect((7,16,57,53),3);i.line([(7,27),(57,27)]);i.rect((27,23,37,35),2);i.line([(15,19),(15,49)],2);i.line([(49,19),(49,49)],2)
    def move(i):i.line([(7,22),(55,22)],4);i.line([(43,10),(55,22),(43,34)],4);i.line([(57,43),(9,43)],4);i.line([(21,31),(9,43),(21,55)],4)
    def drop(i):i.rect((15,5,49,26),3);i.line([(32,29),(32,56)],4);i.line([(20,44),(32,56),(44,44)],4)
    def realistic(i):i.polygon([(32,7),(52,18),(52,44),(32,56),(12,44),(12,18)]);i.line([(12,18),(32,30),(52,18)]);i.line([(32,30),(32,56)])
    def reset(i):i.arc((12,12,53,53),-90,205,5);i.line([(7,17),(12,29),(25,23)],5)
    def settings(i):
        i.ellipse((15,15,49,49),4);i.ellipse((26,26,38,38),4)
        for a,b in [((32,5),(32,15)),((32,49),(32,59)),((5,32),(15,32)),((49,32),(59,32)),((12,12),(20,20)),((44,44),(52,52)),((12,52),(20,44)),((44,20),(52,12))]:i.line([a,b],4)
    def snowflake(i):
        import math
        for a in range(0,360,60):
            r=math.radians(a);x=32+24*math.cos(r);y=32+24*math.sin(r)
            i.line([(32,32),(x,y)],3)
            for k in (-1,1):
                q=r+k*2.35
                i.line([(32+16*math.cos(r),32+16*math.sin(r)),(x+10*math.cos(q),y+10*math.sin(q))],2)
    def wound(i):
        i.line([(13,45),(23,34),(26,27),(37,15)],4)
        i.line([(24,51),(35,39),(38,31),(51,16)],4)
        i.line([(38,52),(46,43),(49,35),(58,27)],3)
    def accessory(i):i.rect((10,10,54,54),5);i.line([(19,22),(45,22)],3);i.line([(19,32),(45,32)],3);i.line([(19,42),(45,42)],3);i.ellipse((20,18,28,26),2);i.ellipse((35,28,43,36),2)
    for name,fn in {
        "backpack":backpack,"vest":vest,"jacket":jacket,"pants":pants,"boots":boots,
        "mask":mask,"belt":belt,"factions":factions,"quests":quests,"craft":craft,"health":health,
        "pistol":pistol,"hand":hand,"plate":plate,"shoulders":shoulders,"goggles":goggles,
        "nvg":nvg,"dogtag":dogtag,"loot":loot,"move":move,"drop":drop,"realistic":realistic,
        "reset":reset,"settings":settings,"snowflake":snowflake,"wound":wound,"accessory":accessory,
        "close":lambda i:(i.line([(17,17),(47,47)],4),i.line([(47,17),(17,47)],4)),
    }.items():create(name,fn)

    # AKM-style decorative silhouette, drawn independently in a wide aspect ratio.
    # No gunpack assets are copied; this is UI artwork, not a model.
    def rifle_wide(path):
        ss=3
        im=Image.new("RGBA",(256*ss,80*ss))
        d=ImageDraw.Draw(im)
        def line(points,w=2,closed=False):
            if closed:points=[*points,points[0]]
            d.line([(round(x*ss),round(y*ss)) for x,y in points],fill=WHITE,width=max(1,round(w*ss)),joint="curve")
        line([(5,30),(18,31),(39,27),(54,25),(63,21),(88,21),(91,17),(121,17),(124,20),(150,20),(156,24),(181,24),(186,28),(207,28),(209,19),(214,19),(215,28),(239,28),(239,25),(249,25),(249,33),(239,33),(239,31),(185,31),(183,34),(155,34),(151,37),(127,37),(123,40),(124,48),(131,57),(143,66),(137,73),(124,68),(114,60),(107,50),(104,40),(96,40),(88,49),(85,55),(76,53),(82,37),(66,37),(56,36),(38,41),(17,48),(6,50)],2.2,True)
        line([(6,33),(6,46)],1.8)
        line([(53,29),(62,29),(62,34),(53,34)],1.5)
        line([(65,24),(89,24),(92,20),(117,20),(123,24),(127,24),(127,36),(65,36)],1.8)
        line([(68,28),(116,28)],1.3)
        line([(100,24),(112,24),(112,28)],1.4)
        line([(129,24),(150,24),(153,28),(153,33),(129,33)],1.7)
        line([(157,26),(179,26),(179,31),(157,31)],1.5)
        line([(159,28),(177,28)],1.2)
        line([(90,40),(90,45),(94,47),(102,47),(105,43)],1.9)
        line([(96,40),(98,43),(97,45)],1.4)
        line([(112,42),(115,51),(122,60),(133,68)],1.5)
        line([(118,41),(121,50),(127,57),(137,65)],1.4)
        line([(83,39),(79,50)],1.4)
        line([(212,19),(212,16),(216,16),(216,22)],1.5)
        im.resize((256,80),Image.Resampling.LANCZOS).save(path)
    rifle_wide(out/"rifle.png")

    # Operator's actual approved screenshot: isolated original outlines, not redrawn.
    reference=json.loads(Path(__file__).with_name("reference_masks.json").read_text(encoding="utf-8"))
    digest=hashlib.sha256()
    for name in sorted(reference):
        width,height,encoded=reference[name]
        packed=zlib.decompress(base64.b64decode(encoded,validate=True))
        if len(packed)*2!=width*height:raise ValueError("invalid reference mask "+name)
        digest.update(packed)
        alpha=bytes(v*17 for byte in packed for v in (byte>>4,byte&15))
        mask=Image.frombytes("L",(width,height),alpha)
        mask=mask.resize((256,80) if name=="rifle" else (128,128),Image.Resampling.LANCZOS)
        texture=Image.new("RGBA",mask.size,(255,255,255,0))
        texture.putalpha(mask)
        if name not in ("mask","helmet","dogtag"):texture.save(out/(name+".png"))
    if digest.hexdigest()!="0867865c8a11f02f14ef9703f757f913cab1027c60cdd21b5acc53f55aa5510b":
        raise ValueError("reference mask digest mismatch")

    # The two operator-provided monochrome pictures, isolated as tintable HUD masks.
    survival=json.loads(Path(__file__).with_name("survival_icons.json").read_text(encoding="utf-8"))
    for name in ("stamina","load"):
        packed=zlib.decompress(base64.b64decode(survival[name],validate=True))
        if len(packed)!=8192:raise ValueError("invalid survival icon "+name)
        alpha=bytes(v*17 for byte in packed for v in (byte>>4,byte&15))
        texture=Image.new("RGBA",(128,128),(255,255,255,0))
        texture.putalpha(Image.frombytes("L",(128,128),alpha))
        texture.save(out/(name+".png"))

    # Exact approved B (SIDE RAIL) concept, extracted from the supplied image.
    # Only the background/frame/label were removed. The 128px alpha preserves
    # the contour and relative stroke width; tint is provided by TacticalUi.
    packed=zlib.decompress(base64.b64decode(Path(__file__).with_name("helmet_b.mask").read_text().strip(),validate=True))
    if len(packed)!=8192 or hashlib.sha256(packed).hexdigest()!="35c8dcbb5ea7808bb9e2aa8fa36f077d9ae3422afad7081d662fbd599b29711e":
        raise ValueError("approved helmet mask mismatch")
    alpha=bytes(v*17 for byte in packed for v in (byte>>4,byte&15))
    texture=Image.new("RGBA",(128,128),(255,255,255,0))
    texture.putalpha(Image.frombytes("L",(128,128),alpha))
    texture.save(out/"helmet.png")

    # Gauges have the same 128x128 resolution and the same visual bounds. Keep
    # a bright outline and an independent fill level; RGB is tinted by the UI.
    def gauge(name,shape,levels):
        mask=Image.new("L",(N*S,N*S));d=ImageDraw.Draw(mask)
        def poly(points):d.polygon([(x*S,y*S) for x,y in points],fill=255)
        def ellipse(box):d.ellipse(tuple(x*S for x in box),fill=255)
        def rect(box,r):d.rounded_rectangle(tuple(x*S for x in box),radius=r*S,fill=255)
        if shape=="food":
            ellipse((9,18,36,55));ellipse((28,18,55,55));rect((17,23,47,55),9)
            poly([(31,18),(31,7),(36,5),(35,18)]);poly([(35,16),(42,7),(53,7),(46,15)])
        elif shape=="health":
            poly([(24,6),(40,6),(40,24),(58,24),(58,40),(40,40),(40,58),(24,58),(24,40),(6,40),(6,24),(24,24)])
        elif shape=="blood":
            poly([(32,5),(49,28),(54,40),(52,49),(45,56),(32,59),(19,56),(12,49),(10,40),(15,28)])
        else:
            rect((26,6,38,42),6);ellipse((17,31,47,59))
        inner=mask.filter(ImageFilter.MinFilter(17))
        for level in range(levels+1):
            im=Image.new("RGBA",mask.size);pix=im.load();outer=mask.load();inside=inner.load()
            yfill=(59-53*level/levels)*S
            for y in range(mask.height):
                for x in range(mask.width):
                    if outer[x,y]:
                        alpha=255 if not inside[x,y] else (215 if y>=yfill and level else 44)
                        pix[x,y]=(255,255,255,alpha)
            im.resize((128,128),Image.Resampling.LANCZOS).save(out/(name+"_"+str(level)+".png"))
    for name in ("food","health","blood"):gauge(name,name,20)
    gauge("temperature","temperature",4)
    # Six separate anatomical masks; same bounds/scale as the other HUD gauges.
    # Screen-left corresponds to LEFT_ARM/LEFT_LEG, as on HealthScreen.
    body={
        "head": [(24,4),(40,4),(45,9),(45,18),(40,23),(24,23),(19,18),(19,9)],
        "chest": [(22,25),(42,25),(40,43),(24,43)],
        "left_arm": [(21,25),(18,40),(7,45),(3,41),(7,32),(17,25)],
        "right_arm": [(43,25),(46,40),(57,45),(61,41),(57,32),(47,25)],
        "left_leg": [(24,45),(31,45),(31,58),(28,62),(16,62),(16,57),(22,54)],
        "right_leg": [(33,45),(40,45),(42,54),(48,57),(48,62),(36,62),(33,58)],
    }
    union=Image.new("L",(N*S,N*S))
    for part,points in body.items():
        mask=Image.new("L",(N*S,N*S))
        ImageDraw.Draw(mask).polygon([(x*S,y*S) for x,y in points],fill=255)
        union=ImageChops.lighter(union,mask)
        im=Image.new("RGBA",mask.size,(255,255,255,0));im.putalpha(mask)
        im.resize((128,128),Image.Resampling.LANCZOS).save(out/("body_"+part+".png"))
    outline=union.filter(ImageFilter.MaxFilter(13))
    im=Image.new("RGBA",outline.size,(255,255,255,0));im.putalpha(outline)
    im.resize((128,128),Image.Resampling.LANCZOS).save(out/"body_outline.png")
    for png in out.glob("*.png"):
        png.with_suffix(".png.mcmeta").write_text('{"texture":{"blur":true,"clamp":true}}',encoding="utf-8")

def make_hotbar(out):
    out.mkdir(parents=True,exist_ok=True)
    S=4
    def canvas(w,h):return Image.new("RGBA",(w*S,h*S))
    def box(d,b,c):
        x,y,X,Y=b
        d.rectangle((x*S,y*S,X*S-1,Y*S-1),fill=c)
    def frame(d,x,y,w,h,body,edge=(69,82,91,255)):
        box(d,(x,y,x+w,y+h),(11,14,18,255))
        box(d,(x+1,y+1,x+w-1,y+h-1),edge)
        box(d,(x+2,y+2,x+w-2,y+h-2),body)
        box(d,(x+2,y+2,x+w-2,y+3),(34,42,49,255))
        box(d,(x+2,y+h-3,x+w-2,y+h-2),(16,21,26,255))
    im=canvas(182,22);d=ImageDraw.Draw(im)
    frame(d,0,0,182,22,(22,27,33,255))
    for j in range(9):frame(d,1+j*20,1,20,20,(34,42,49,255))
    im.save(out/"hotbar.png")
    im=canvas(24,24);d=ImageDraw.Draw(im)
    for b in [(0,0,24,2),(0,22,24,24),(0,2,2,22),(22,2,24,22)]:
        box(d,b,(22,27,33,255))
    for b in [(1,1,23,2),(1,22,23,23),(1,2,2,22),(22,2,23,22)]:
        box(d,b,(127,159,177,255))
    for b in [(2,2,7,3),(17,2,22,3),(2,21,7,22),(17,21,22,22),(2,3,3,7),(21,3,22,7),(2,17,3,21),(21,17,22,21)]:
        box(d,b,(166,177,186,255))
    im.save(out/"hotbar_selection.png")
    for side in ("left","right"):
        im=canvas(29,24);d=ImageDraw.Draw(im)
        x=1 if side=="left" else 7
        frame(d,x,1,21,22,(34,42,49,255))
        if side=="left":box(d,(22,8,28,16),(69,82,91,255));box(d,(23,9,28,15),(22,27,33,255))
        else:box(d,(1,8,7,16),(69,82,91,255));box(d,(1,9,6,15),(22,27,33,255))
        im.save(out/("hotbar_offhand_"+side+".png"))
    for kind in ("background","progress"):
        im=canvas(182,5);d=ImageDraw.Draw(im)
        box(d,(0,0,182,5),(11,14,18,255))
        box(d,(1,1,181,4),(69,82,91,255) if kind=="background" else (127,159,177,255))
        for j in range(1,9):box(d,(1+j*20,1,2+j*20,4),(22,27,33,255))
        im.save(out/("experience_bar_"+kind+".png"))

def build(root):
    make_icons(root/"assets/fieldmed/textures/gui/tactical")
    make_hotbar(root/"assets/minecraft/textures/gui/sprites/hud")

