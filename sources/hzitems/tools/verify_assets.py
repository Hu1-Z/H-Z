"""Verify the shipped item and wall assets, not only the source manifest."""
import json,re,struct,sys,zipfile,zlib
from pathlib import Path
def png(data):
    assert data[:8]==b"\x89PNG\r\n\x1a\n"
    pos=8; chunks=[]
    while pos<len(data):
        size=struct.unpack_from(">I",data,pos)[0]; typ=data[pos+4:pos+8]; value=data[pos+8:pos+8+size];pos+=size+12
        if typ==b"IHDR":
            w,h,depth,color,_,_,interlace=struct.unpack(">IIBBBBB",value); assert (w,h,depth,interlace)==(128,128,8,0); assert color in (2,6)
        elif typ==b"IDAT":chunks.append(value)
    c=4 if color==6 else 3;raw=zlib.decompress(b"".join(chunks));stride=w*c;rows=[];prev=bytearray(stride);pos=0
    def paeth(a,b,c):
        p=a+b-c;pa,pb,pc=abs(p-a),abs(p-b),abs(p-c)
        return a if pa<=pb and pa<=pc else b if pb<=pc else c
    for _ in range(h):
        f=raw[pos];row=bytearray(raw[pos+1:pos+1+stride]);pos+=stride+1
        for x in range(stride):
            a=row[x-c] if x>=c else 0;b=prev[x];k=prev[x-c] if x>=c else 0
            row[x]=(row[x]+(0 if f==0 else a if f==1 else b if f==2 else (a+b)//2 if f==3 else paeth(a,b,k)))&255
        rows.append(row);prev=row
    return c,rows
def main():
    mode,jar=sys.argv[1:3]
    with zipfile.ZipFile(jar) as z:
        assert z.testzip() is None
        if mode=="items":
            ids=re.findall(r'new Entry\("([a-z0-9_]+)",Category\.[A-Z]+\)',Path("src/main/java/dev/hz/items/ItemCatalog.java").read_text())
            assert len(ids)==len(set(ids))==38
            for lang in ["ru_ru","en_us"]:
                names=json.loads(z.read(f"assets/hzitems/lang/{lang}.json"))
                assert set(names)=={"item.hzitems."+i for i in ids}
            for id in ids:
                model=json.loads(z.read(f"assets/hzitems/models/item/{id}.json"))
                assert model["textures"]["layer0"]=="hzitems:item/"+id
                c,rows=png(z.read(f"assets/hzitems/textures/item/{id}.png"))
                assert c==4
                alpha=[a for r in rows for a in r[3::4]]
                assert min(alpha)==0 and max(alpha)==255 and 500<sum(a>0 for a in alpha)<15000,id
            assert "dev/hz/items/HZCreativeTab.class" in z.namelist()
            assert "dev/hz/items/HZItems.class" in z.namelist()
            assert 'version="1.0.0"' in z.read("META-INF/neoforge.mods.toml").decode()
            for group in ("build","household","mechanical","electronic","valuable","trophy","money"):
                values=json.loads(z.read(f"data/hzitems/tags/item/{group}.json"))["values"]
                assert all(v.startswith("hzitems:") and v[8:] in ids for v in values)
            print("38 registered catalog assets, RGBA 128x128, names, tag groups and shared tab OK")
        elif mode=="walls":
            for id in ("fortified_wood","fortified_stone","fortified_brick","fortified_concrete","fortified_iron"):
                state=json.loads(z.read(f"assets/hzundead/blockstates/{id}.json"))["multipart"]
                assert state[0]["apply"]["model"]=="hzundead:block/"+id
                assert len(state)==10
                for n in range(1,10):
                    assert state[n]["when"]["damage"]==str(n) and state[n]["apply"]["model"]=="hzundead:block/crack_"+str(n)
                assert json.loads(z.read(f"assets/hzundead/models/block/{id}.json"))["textures"]["all"]=="hzundead:block/"+id
                c,rows=png(z.read(f"assets/hzundead/textures/block/{id}.png"))
                assert c==3 and rows[0]==rows[-1] and all(r[:3]==r[-3:] for r in rows),id
            for n in ("HZCreativeTab","TrophyDrops","FortificationMaterials","ProtectionLedger"):
                assert f"dev/hz/undead/{n}.class" in z.namelist()
            print("5 tileable 128x128 walls, exact opposing edges, 45 crack-state references and integration classes OK")
        else: raise ValueError(mode)
if __name__=="__main__":main()
