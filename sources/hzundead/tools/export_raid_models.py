"""Export the approved original HZUndead Blender props; run in Blender background mode.
blender -b HZUndead-raid-tools-selected.blend --python tools/export_raid_models.py
"""
import bpy, math, gzip, struct, random
from collections import defaultdict
from pathlib import Path
from mathutils import Vector
dst=Path(__file__).resolve().parents[1]/'src/main/resources/assets/hzundead/raid'
dst.mkdir(parents=True,exist_ok=True)
bpy.context.scene.frame_set(1)
def color(m):
    def srgb(v):return round(255*min(1,max(0,12.92*v if v<.0031308 else 1.055*v**(1/2.4)-.055)))
    r,g,b=map(srgb,m.diffuse_color[:3])
    return 0xff000000|(r<<16)|(g<<8)|b
def conv(x):return (x.x,x.z,-x.y)
def group(i,o):
    n=o.name
    if i==0:
        if n.startswith(('Case lid','Lid inset','Lid retainers')):return 1
        if n in ('Removable stylized tool handle','Handle identification','Narrow stylized tool silhouette 1'):return 2
    if i==1:
        if n.startswith('Animated screen pixel'):
            index=int(n.split('.')[-1]) if '.' in n else 0
            return 10+(index*7+index//3)%5
        if n.startswith('Screen lower status strip'):return 15
        if n=='Tactile key':return 3
    if i==2 and n.startswith('Game indicator '):return 10+int(n[-1])-1
    return 0
names=['A1_LOCKPICK_Case','B1_DECODER_Pocket','C1_CHARGE_Pack']
out=bytearray(b'HZRM'+struct.pack('>I',3))
for i,n in enumerate(names):
    c=bpy.data.collections[n]; groups=defaultdict(list)
    center=Vector(((i-1)*3.65,0,0))
    scale=.30
    for o in c.objects:
        if o.type!='MESH':continue
        e=o.evaluated_get(bpy.context.evaluated_depsgraph_get());m=e.to_mesh()
        m.calc_loop_triangles()
        normal=e.matrix_world.to_3x3().inverted().transposed()
        g=group(i,o)
        for t in m.loop_triangles:
            mat=m.materials[t.material_index]
            c0=color(mat)
            if g>=10 and i==2:c0=0xff9bffb5
            v=[]
            for j in t.vertices:
                p=(e.matrix_world@m.vertices[j].co-center)*scale
                v.extend(conv(p))
            v.extend(conv((normal@t.normal).normalized()))
            groups[(g,c0)].append(v)
        e.to_mesh_clear()
    out.extend(struct.pack('>I',len(groups)))
    for (g,col),tris in sorted(groups.items()):
        out.extend(struct.pack('>BII',g,col,len(tris)))
        for v in tris:out.extend(struct.pack('>12f',*v))
    print(n,len(groups),'groups',sum(map(len,groups.values())),'triangles')
(dst/'raid_mesh.bin.gz').write_bytes(gzip.compress(out,mtime=0))
