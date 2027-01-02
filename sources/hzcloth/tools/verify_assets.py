"""Validate complete R15 mesh, catalog, translation, texture and pack definitions in source or JAR."""
import hashlib,json,math,struct,sys,zipfile
from pathlib import Path
base=Path(__file__).resolve().parents[1];r=base/'src/main/resources';assets={str(f.relative_to(r)):f.read_bytes() for f in r.rglob('*') if f.is_file()}
for f in base.glob('assets-r15-*.zip'):
 with zipfile.ZipFile(f) as z:
  assert z.testzip() is None
  for n in z.namelist():
   assert n not in assets;assets[n]=z.read(n)
if len(sys.argv)>1:
 with zipfile.ZipFile(sys.argv[1]) as z:
  assert z.testzip() is None
  assert all(z.read(n)==data for n,data in assets.items()),'JAR resources differ'
  assert 'dev/hz/cloth/HZCloth.class' in z.namelist() and 'dev/hz/cloth/R15Renderer.class' in z.namelist()
a='assets/hzcloth/'; get=lambda n:json.loads(assets[a+n]);catalog=json.loads((base/'catalog.json').read_text());manifest=get('mesh_manifest.json');assert len(catalog)==27 and len(manifest)==67
assert len({i['id'] for i in catalog})==27
legs={i['id'] for i in catalog if i['category']=='leggings'};boots={i['id'] for i in catalog if i['category']=='boots'}
assert set(manifest)=={i['id'] for i in catalog}|{f'{p}__{s}' for p in legs for s in boots}|{f'{s}__{p}' for p in legs for s in boots}
for i in catalog:
 k=i['id'];d=get('packengine/armor/'+k+'.json');assert d['id']==k and d['armor']==i['armor'] and d['toughness']==i['toughness'] and d['durability']==i['durability'];assert d['fracturepoint']['category']==i['category']
 # Every actual garment has its explicit region; backpack straps also cover chest.
 expected={'headgear':'head','uniform':'chest','vest':'chest','chestplate':'chest','backpack':'chest','leggings':'legs','boots':'legs'}
 assert d.get('hide_skin_layer')==[expected[i['category']]],(k,'overlay coverage')
 if i['category']=='backpack':assert d['fracturepoint']['storage']['slots']==[i['capacity']] and d['fracturepoint']['curios']==['backpack']
 else:assert 'storage' not in d['fracturepoint']
 for locale in ('ru_ru','en_us'):assert get('lang/'+locale+'.json')[d['translation_key']]
 for kind in ('armor','item'):
  png=assets[a+'textures/'+kind+'/'+k+'.png'];assert png[:8]==b'\x89PNG\r\n\x1a\n';width,height=struct.unpack_from('>2I',png,16);assert width==height==(256 if kind=='armor' else 96),(k,kind,width,height)
for k,m in manifest.items():
 data=assets[a+'mesh/'+k+'.hcm'];assert hashlib.sha256(data).hexdigest()==m['sha256'];assert data[:4]==b'HCM1';n=data[4];offset=5;tri=0;bones=[]
 for _ in range(n):
  bone,count=struct.unpack_from('>BI',data,offset);offset+=5;assert bone<8 and count>0;tri+=count;bones.append(bone)
  for v in struct.iter_unpack('>8f',data[offset:offset+count*96]):assert all(math.isfinite(x) for x in v) and all(0<=x<=1 for x in v[6:]),(k,v)
  offset+=count*96
 assert offset==len(data) and tri==m['triangles'] and bones==m['bones']
assert get('packengine/pack.json')['version']=='1.0.0-alpha.1.1'
print('Verified 27 definitions, 27 original atlases, 27 rendered icons, 67 exact mesh files (40 pair variants), locale coverage, hashes, skin overlay regions and native backpack sizes.')
