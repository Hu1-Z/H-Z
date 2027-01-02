"""Export original R15 Blender meshes, UVs and packed atlas bytes. Run in Blender 4.x."""
import bpy, struct, json, hashlib, sys, math
from pathlib import Path
from mathutils import Vector
out=Path(sys.argv[sys.argv.index('--')+1]); a=out/'assets/hzcloth';
for d in ['mesh','textures/armor','textures/item','geo']: (a/d).mkdir(parents=True,exist_ok=True)
scene=bpy.data.scenes['Scene']; bpy.context.window.scene=scene
SCALE=10/16
bones={'head':0,'body':1,'right_arm':2,'left_arm':3,'right_leg':4,'left_leg':5}
boots={'sneakers','boots','combat_boots','dress_shoes'}
name=lambda n:n.split('_',1)[1].lower()
models={name(c.name):c for c in scene.collection.children if c.name[:2].isdigit()}; assert len(models)==27
report={}
def objects(c):return list(next(g for g in c.children if 'Garment meshes' in g.name).objects)
def xyz(v):return (-v.x*SCALE,v.z*SCALE,v.y*SCALE)
def normal(v):return (-v.x,v.z,v.y)
def image(o):return next(n.image for mat in o.data.materials for n in mat.node_tree.nodes if n.type=='TEX_IMAGE')
def export(key,obs,kind):
 groups={}; imgs=set(); tri=0
 for o in obs:
  assert o.type=='MESH',o.name
  me=o.data;me.calc_loop_triangles();uv=me.uv_layers.active.data
  imgs.add(image(o)); b=bones[o['attachment']]
  if kind in boots and b in (4,5):b+=2
  rows=groups.setdefault(b,[])
  for t in me.loop_triangles:
   # MESH coordinates are in unposed R15 model space (verified in original fit script).
   norm=normal(t.normal)
   row=[]
   for l in t.loops:
    v=me.vertices[me.loops[l].vertex_index].co; u=uv[l].uv
    row.extend((*xyz(v),*norm,float(u.x),1-float(u.y)))
   rows.append(row);tri+=1
 assert len(imgs)==1,(key,[i.name for i in imgs]); img=imgs.pop(); assert img.packed_file
 tex=a/'textures/armor'/f'{kind}.png'; data=bytes(img.packed_file.data); assert data.startswith(b'\x89PNG')
 if tex.exists():assert tex.read_bytes()==data
 else:tex.write_bytes(data)
 f=a/'mesh'/f'{key}.hcm';
 with f.open('wb') as w:
  w.write(b'HCM1');w.write(struct.pack('>B',len(groups)))
  for b,rows in sorted(groups.items()):
   w.write(struct.pack('>BI',b,len(rows)))
   for row in rows:w.write(struct.pack('>24f',*row))
 report[key]={'triangles':tri,'bones':sorted(groups),'texture':kind,'sha256':hashlib.sha256(f.read_bytes()).hexdigest()}
for key,c in models.items():export(key,objects(c),key)
fit=bpy.data.scenes['HZCloth | Совместное ношение'];bpy.context.window.scene=fit
for pair in fit.collection.children[0].children:
 p,s=pair.name[4:].split('__');p,s=name(p),name(s)
 for sub in pair.children:
  if 'Pants variant' in sub.name:export(p+'__'+s,list(sub.objects),p)
  elif 'Footwear variant' in sub.name:export(s+'__'+p,list(sub.objects),s)
assert len(report)==67,len(report)
(out/'assets/hzcloth/mesh_manifest.json').write_text(json.dumps(report,indent=2)+'\n')
# A minimal Bedrock skeleton supplies precisely the PackEngine pose matrices; mesh triangles
# are emitted in the render hook, without replacing them with axis-aligned cubes.
b=[('armorHead',[0,24,0]),('armorBody',[0,24,0]),('armorRightArm',[-5,22,0]),('armorLeftArm',[5,22,0]),('armorRightLeg',[-2,12,0]),('armorLeftLeg',[2,12,0]),('armorRightBoot',[-2,12,0]),('armorLeftBoot',[2,12,0])]
geo={'format_version':'1.12.0','minecraft:geometry':[{'description':{'identifier':'geometry.hzcloth.r15','texture_width':256,'texture_height':256,'visible_bounds_width':3,'visible_bounds_height':4,'visible_bounds_offset':[0,1.5,0]},'bones':[{'name':n,'pivot':p} for n,p in b]}]}
(a/'geo/skeleton.geo.json').write_text(json.dumps(geo,indent=2)+'\n')
print('Exported',len(report),'mesh files and',len(models),'atlases, triangles',sum(v['triangles'] for v in report.values()),flush=True)
# Render 96 px transparent item icons directly from the approved rest-pose meshes.
S=bpy.data.scenes.new('HZCloth icons export');bpy.context.window.scene=S
S.render.engine='CYCLES';S.cycles.device='CPU';S.cycles.samples=6;S.cycles.max_bounces=2;S.cycles.use_denoising=False;S.render.threads_mode='FIXED';S.render.threads=6
S.render.resolution_x=S.render.resolution_y=96;S.render.resolution_percentage=100;S.render.film_transparent=True;S.render.image_settings.file_format='PNG';S.render.image_settings.color_mode='RGBA';S.view_settings.view_transform='Standard';S.view_settings.look='None';S.view_settings.exposure=0
S.world=bpy.data.worlds.new('Icon world');S.world.use_nodes=True;S.world.node_tree.nodes.get('Background').inputs[0].default_value=(.35,.35,.35,1);S.world.node_tree.nodes.get('Background').inputs[1].default_value=.65
cam=bpy.data.objects.new('Icon camera',bpy.data.cameras.new('Icon camera'));S.collection.objects.link(cam);S.camera=cam;cam.data.type='ORTHO'
lights=[]
for pos,power,size in [((3,-4,6),500,5),((-4,-1,4),250,5),((1,5,5),350,5)]:
 d=bpy.data.lights.new('Softbox','AREA');d.energy=power;d.shape='DISK';d.size=size;o=bpy.data.objects.new('Softbox',d);S.collection.objects.link(o);o.location=pos;o.rotation_euler=(Vector((0,0,1.3))-o.location).to_track_quat('-Z','Y').to_euler();lights.append(o)
for key,c in models.items():
 os=[];points=[]
 for src in objects(c):
  o=src.copy();S.collection.objects.link(o);o.parent=None;o.location=(0,0,0);o.rotation_euler=(0,0,0);o.scale=(1,1,1);o.hide_render=False;os.append(o);points.extend(v.co.copy() for v in o.data.vertices)
 center=Vector([(min(v[i] for v in points)+max(v[i] for v in points))/2 for i in range(3)])
 direction=Vector((2.3,-4,2.0)) if 'backpack' not in key else Vector((2.3,4,2.0))
 cam.location=center+direction;cam.rotation_euler=(center-cam.location).to_track_quat('-Z','Y').to_euler();r=cam.rotation_euler.to_matrix().transposed();coords=[r@(v-center) for v in points];span=max(max(abs(v[i]) for v in coords)*2 for i in (0,1));cam.data.ortho_scale=span*1.16
 S.render.filepath=str(a/'textures/item'/f'{key}.png');bpy.ops.render.render(write_still=True)
 for o in os:bpy.data.objects.remove(o,do_unlink=True)
 print('ICON',key,flush=True)
