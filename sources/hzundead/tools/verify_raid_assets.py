"""Validate the approved UV geometry and sampled motion in local files or packaged JAR."""
import gzip, struct, math, sys, zipfile
from pathlib import Path
root=Path('src/main/resources/assets/hzundead/raid')
z=zipfile.ZipFile(sys.argv[1]) if len(sys.argv)>1 else None
def read(n):return z.read('assets/hzundead/raid/'+n) if z else (root/n).read_bytes()
for m in range(4):
    b=gzip.decompress(read(f'approved_{m}.bin.gz'))
    magic,version,n=struct.unpack_from('>4sII',b)
    assert magic==b'HZAP' and version==1 and 0<n<12000
    assert len(b)==12+73*n
    tags=set()
    for tpl in struct.iter_unpack('>B18f',b[12:]):
        tag,*v=tpl;tags.add(tag)
        assert all(math.isfinite(f) for f in v)
        for i in [3,8,13]:
            assert all(-2<=f<=2 for f in v[i:i+3])
            assert all(0<=f<=1 for f in v[i+3:i+5])
    assert tags==({0,1} if m==0 else {0,2} if m==1 else {0})
    p=read(f'approved_{m}.png')
    assert p[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack_from('>II',p,16)==(1024,1024)
clips={}
for m in range(2):
    b=gzip.decompress(read(f'motion_{m}.bin.gz'))
    magic,version,n=struct.unpack_from('>4sII',b)
    assert magic==b'HZMO' and version==1
    i=12
    for _ in range(n):
        clip,frames=struct.unpack_from('>II',b,i);i+=8;flags=[]
        for j in range(frames):
            flags.append(b[i]);vals=struct.unpack_from('>28f',b,i+1);i+=113
            assert all(math.isfinite(v) for v in vals)
            for q in (vals[3:7],vals[11:15]):assert .99<=sum(v*v for v in q)<=1.01
        clips[clip]=(frames,flags)
    assert i==len(b)
assert {c:n for c,(n,_) in clips.items()}=={0:57,1:201,2:37,3:1}
assert 1 in clips[0][1] and 2 in clips[0][1]
if z:
    for name in ['RaidCharges','RaidGrenade','RaidBags','RaidApprovedMesh','RaidMotion','RaidFirstPerson','RaidPropClient','BuildMaterials']:
        assert z.read('dev/hz/undead/'+name+'.class')[:4]==b'\xca\xfe\xba\xbe'
print('Approved four textured models, ring phase, interactive motion and packed classes verified')
