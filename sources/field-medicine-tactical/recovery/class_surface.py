"""Read JVM class headers and non-synthetic member descriptors without loading code."""
from dataclasses import dataclass
import ast
import json
import re
import struct
import sys
import zipfile

class Reader:
    def __init__(self, value):
        self.data=value; self.pos=0
    def read(self,n):
        out=self.data[self.pos:self.pos+n]; self.pos+=n
        assert len(out)==n
        return out
    def u1(self): return self.read(1)[0]
    def u2(self): return struct.unpack('>H',self.read(2))[0]
    def u4(self): return struct.unpack('>I',self.read(4))[0]

def surface(data):
    r=Reader(data)
    assert r.u4()==0xcafebabe
    r.read(4)
    cp=[None]*r.u2()
    i=1
    while i<len(cp):
        tag=r.u1()
        if tag==1:
            raw=r.read(r.u2())
            cp[i]=raw.decode('utf-8','replace')
        elif tag in (3,4): r.read(4)
        elif tag in (5,6): r.read(8); i+=1
        elif tag in (7,8,16,19,20): cp[i]=r.u2()
        elif tag in (9,10,11,12,17,18):r.read(4)
        elif tag==15:r.read(3)
        else: raise ValueError(f'Unsupported constant pool tag {tag}')
        i+=1
    def clazz(i):return cp[cp[i]] if i else None
    access=r.u2(); this=clazz(r.u2()); superclass=clazz(r.u2())
    interfaces=sorted(clazz(r.u2()) for _ in range(r.u2()))
    def members(methods):
        out=[]
        for _ in range(r.u2()):
            flags=r.u2(); name=cp[r.u2()]; descriptor=cp[r.u2()]
            annotations=[]
            for _ in range(r.u2()):
                attr=cp[r.u2()]; n=r.u4(); r.read(n)
                if attr in ('RuntimeVisibleAnnotations','RuntimeInvisibleAnnotations'):
                    annotations.append(attr)
            if flags&0x1000 or (methods and flags&0x0040) or name.startswith(('lambda$','$SWITCH_TABLE$','$values')): continue
            # Exclude private compiler helpers but retain private Mixin targets and fields in audit
            # as informational differences. Include public/protected/package-private ABI strictly.
            out.append((name,descriptor,flags&0x000f,sorted(annotations)))
        return sorted(out)
    fields=members(False); methods=members(True)
    return dict(name=this,super=superclass,interfaces=interfaces,access=access&0x761f,fields=fields,methods=methods)

def archive(path):
    with zipfile.ZipFile(path) as z:
        return {n: surface(z.read(n)) for n in z.namelist()
                if n.startswith('dev/fieldmed/') and n.endswith('.class')
                and not re.search(r'\$\d+(?:\$|\.)',n)}

def compare(old,new):
    a=archive(old); b=archive(new)
    missing=set(a)-set(b); extras=set(b)-set(a)
    problems=[]
    if missing:problems.append(dict(missing_classes=sorted(missing)))
    for n in sorted(a.keys()&b.keys()):
        s,t=a[n],b[n]
        if (s['super'],s['interfaces'])!=(t['super'],t['interfaces']):
            problems.append(dict(class_name=n,base=(s['super'],s['interfaces']),candidate=(t['super'],t['interfaces'])))
        for kind in ('fields','methods'):
            def abi(x):return {(name,desc,flags) for name,desc,flags,annotations in x[kind] if not flags&2 and name!='<clinit>'}
            differences=abi(s)-abi(t)
            if differences:problems.append(dict(class_name=n,member_type=kind,missing_members=sorted(differences)))
    return dict(original_named_classes=len(a),rebuilt_named_classes=len(b),new_named_classes=sorted(extras),abi_problems=problems)

if __name__=='__main__':
    out=compare(*sys.argv[1:3])
    print(json.dumps(out,indent=2))
    if out['abi_problems']:sys.exit(1)
