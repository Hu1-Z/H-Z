"""Validate the packaged alpha resources using only the Python standard library."""
from pathlib import Path
import json
import struct
import sys
import zipfile
import subprocess
import re

version_match = re.search(r"(?m)^\s*version\s*=\s*'([^']+)'\s*$", Path('build.gradle').read_text())
assert version_match, 'Missing Gradle project version'
version = version_match.group(1)
root = Path('src/main/resources')
archive = zipfile.ZipFile(sys.argv[1]) if len(sys.argv) > 1 else None
def read(path):
    return archive.read(path) if archive else (root / path).read_bytes()
def data(path):
    return json.loads(read(path))

if archive:
    assert archive.testzip() is None
    for name in ['StalkerClient', 'StalkerTypes', 'NightStalker', 'StalkerLeap', 'EliteCombat', 'WeaponNoise$Tacz',
                 'StalkerClimb', 'Maneuver', 'Bile$Spray', 'Afflictions$AcidDamage', 'GripVisual', 'Clinch',
                 'HunterRules','HunterTrail','HunterTrail$Trace','StalkerSurvival','StalkerEntrance','StalkerCover','StalkerRules','StalkerRules$Clock','BruteHead','BruteHead$Tacz','StalkerMesh','Vanguard','AttackVisual','StalkerPassage','StalkerAccess','StalkerAccessGeometry','StalkerAccessGeometry$Portal','AcidPatch','AcidPatchRenderer','AcidSurface','LedgePursuit','InfectedClimb',
                 'CrowdCombat','CrowdRules','CrowdPoseMath','CrowdMedicine','CrowdVisual','CrowdNetwork','CrowdNetwork$PoseLink','CrowdClient','mixin/CrowdMeleeMixin','mixin/CrowdRenderMixin','UndeadItems','HordeEgg','HordePlan','RegionTool','RegionScreen','RegionNetwork','RegionEdit','RegionClient','CommonSpawns','OpenDoorway','MutantDuck','DuckVisual','mixin/MutantDuckDimensionsMixin','mixin/MutantDuckRendererMixin','Siege','SiegeGoal','SiegeRules','Sanctuary','CrawlerFence','StalkerLedge','Traversal','mixin/CrawlerClimbMixin','mixin/NativeGriefMixin','mixin/AcidLimbMixin', 'mixin/BruteArmsMixin', 'mixin/BruteEventMixin']:
        assert read(f'dev/hz/undead/{name}.class')[:4] == bytes.fromhex('cafebabe')
    assert not any(n.startswith(('software/bernie/', 'com/tacz/')) for n in archive.namelist())
assert f'version="{version}"' in read('META-INF/neoforge.mods.toml').decode()
assert 'versionRange="[2.1.3-ruslan.5]"' in read('META-INF/neoforge.mods.toml').decode()
base = 'assets/hzundead/'
# Original egg textures, models and all item/tool translations.
items=['night_stalker_spawn_egg','infected_spawn_egg']+[f'horde_{i}_spawn_egg' for i in range(1,6)]+['region_tool']
for item in items:
    model=data(base+f'models/item/{item}.json')
    assert model['textures']['layer0']==f'hzundead:item/{item}'
    png=read(base+f'textures/item/{item}.png')
    assert png[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack('>II',png[16:24])==(16,16)
    for lang in ['ru_ru','en_us']:
        assert 'item.hzundead.'+item in data(base+f'lang/{lang}.json')
for lang in ['ru_ru','en_us']:
    translations=data(base+f'lang/{lang}.json')
    for key in ['title','regions','create','population','filter','current','apply','siege_on','siege_off','delete','confirm_delete','pos1_here','pos2_here','refresh','status.invalid_create','status.invalid_siege','status.invalid_density']:
        assert 'gui.hzundead.region.'+key in translations
assert 'CrowdMeleeMixin' in data('hzundead.mixins.json')['mixins']
assert 'CrowdRenderMixin' in data('hzundead.mixins.json')['client']
for lang in ['ru_ru','en_us']:
    assert 'key.hzundead.struggle' in data(base+f'lang/{lang}.json')
print('Eight item models, original 16x16 textures and both locale sets passed')
# The base Screen.render owns widget drawing and calls the background pass.
# Rendering panel text before super.render would blur the text a second time.
screen_source=Path('src/main/java/dev/hz/undead/RegionScreen.java').read_text()
assert not re.search(r'\bvoid render\(',screen_source)
assert screen_source.count('super.renderBackground(g,mx,my,dt)')==1
assert screen_source.index('super.renderBackground(g,mx,my,dt)') < screen_source.index('g.fill(x,y,x+PANEL,y+HEIGHT,0xFF18222B)')
if archive:
    screen=subprocess.check_output(['javap','-p','-c','-classpath',sys.argv[1],'dev.hz.undead.RegionScreen'],text=True)
    assert 'public void render(' not in screen
    background=screen.split('public void renderBackground(',1)[1].split('\n\n',1)[0]
    assert background.count('Screen.renderBackground:')==1
    assert background.index('Screen.renderBackground:') < background.index('GuiGraphics.fill:') < background.index('GuiGraphics.drawString:')
print('Region screen: one background blur before opaque panel and text; vanilla widgets last')

entity = 'hzundead:night_stalker'
for tag in ['infected', 'elite']:
    assert data(f'data/hzundead/tags/entity_type/{tag}.json')['values'].count(entity) == 1
common = {'mutantszombies:'+name for name in ('crawler','blister_zombie','rotten_mutant','split_head_zombie','spitter','zombie_brute')}
def ids(tag):
    return {entry if isinstance(entry,str) else entry['id'] for entry in data(f'data/hzundead/tags/entity_type/{tag}.json')['values']}
assert common <= ids('infected') and not (common & ids('elite'))
assert data('data/hzundead/neoforge/biome_modifier/common_infected.json') == {'type':'hzundead:common_infected'}
spawn = data('data/hzundead/neoforge/biome_modifier/stalker.json')['spawners']
assert spawn['type'] == entity and spawn['minCount'] == spawn['maxCount'] == 1
model = data(base+'geo/night_stalker.geo.json')['minecraft:geometry'][0]
texture = read(base+'textures/entity/night_stalker.png')
assert texture[:8] == b'\x89PNG\r\n\x1a\n'
width, height = struct.unpack('>II',texture[16:24])
assert (width, height) == tuple(model['description']['texture_'+dim] for dim in ('width', 'height'))
bones = set()
for bone in model['bones']:
    assert bone['name'] not in bones and ('parent' not in bone or bone['parent'] in bones)
    bones.add(bone['name'])
    for cube in bone.get('cubes', []):
        u,v = cube['uv']
        x,y,z = cube['size']
        assert min(u,v)>=0 and min(x,y,z)>0 and u+2*(x+z)<=width and v+y+z<=height
clips = data(base+'animations/night_stalker.animation.json')['animations']
assert set(clips) == set('idle walk run crawl crouch sprint climb pin rest flight land left right roar hurt death'.split())
assert clips['rest']['loop'] and clips['rest']['animation_length']==3.2
assert 'position' in clips['rest']['bones']['hips']
assert clips['crawl']['loop'] and clips['crawl']['animation_length']==.5
assert len(bones)==18 and set(clips['crawl']['bones'])<=bones
assert struct.unpack('>II',read(base+'textures/entity/bile_pool.png')[16:24])==(256,64)
assert clips['climb']['loop'] and clips['pin']['loop'] and clips['land']['animation_length'] == .2
assert clips['left']['animation_length'] == clips['right']['animation_length'] == .4
mixins = data('hzundead.mixins.json')
assert 'AcidLimbMixin' in mixins['mixins'] and {'BruteArmsMixin','BruteEventMixin'} <= set(mixins['client'])
assert 'MutantDuckDimensionsMixin' in mixins['mixins'] and 'MutantDuckRendererMixin' in mixins['client']
assert 'MutantMotionMixin' in mixins['client']
assert 'MutantVolumeMixin' in mixins['mixins']
assert {'CrawlerClimbMixin','NativeGriefMixin'} <= set(mixins['mixins'])
fortifications = ['fortified_'+tier for tier in ['wood','stone','brick','concrete','iron']]
assert data('data/hzundead/tags/block/siege_protected.json') == {'replace': False, 'values': ['hzundead:'+name for name in fortifications]}
dependency='../../modpack/mods/MutantsZombies-1.3.1-NeoForge-mc1.21.jar'
if archive:
    volume=read('dev/hz/undead/mixin/MutantVolumeMixin.class')
    for mob in ('CrawlerEntity','BlisterZombieEntity'):
        target='net.petemc.mutantszombies.entity.'+mob
        assert target.encode() in volume
        listing=subprocess.check_output(['javap','-p','-c','-s','-classpath',dependency,target],text=True)
        assert 'extends net.minecraft.world.entity.monster.Monster' in listing
        assert ' getSoundVolume();' not in listing
        step=listing.split(' playStepSound(',1)[1].split('\n\n',1)[0]
        descriptor=step.split('descriptor: ',1)[1].splitlines()[0]
        assert ('playStepSound'+descriptor).encode() in volume and 'float 0.15f' in step
    print('Crawler and Blister voice and footstep bindings passed')
    listing=subprocess.check_output(['javap','-p','-s','-classpath',dependency,'net.petemc.mutantszombies.entity.CrawlerEntity'],text=True)
    assert 'boolean onClimbable();' in listing and b'onClimbable()Z' in read('dev/hz/undead/mixin/CrawlerClimbMixin.class')
    for entity, config in [('ZombieBruteEntity','getZombieBrutesBreakLogsAndLeavesAroundThem'),('MutantBruteEntity','getMutantBrutesBreakLogsAndLeavesAroundThem'),('SpitterEntity','getSpittersBreakLogsAndLeavesAroundThem')]:
        listing=subprocess.check_output(['javap','-p','-c','-classpath',dependency,'net.petemc.mutantszombies.entity.'+entity],text=True)
        assert config+':()Z' in listing and (config+'()Z').encode() in read('dev/hz/undead/mixin/NativeGriefMixin.class')
# Match each optional integration against the actual 1.3.1 model classes shipped in the pack.
for kind in ['BlisterZombie','SplitHeadZombie','RottenMutant','Crawler','Spitter','MutantBrute','ZombieBrute']:
    mixin=kind+'PoseMixin'
    assert mixin in mixins['client']
    if not archive:
        continue
    compiled=read('dev/hz/undead/mixin/'+mixin+'.class')
    name='net.petemc.mutantszombies.client.model.'+kind+'Model'
    listing=subprocess.check_output(['javap','-p','-s','-classpath',dependency,name],text=True)
    descriptor=re.search(rb'setupAnim(\(L[^;]+;FFFFF\)V)',compiled).group(1).decode()
    assert 'descriptor: '+descriptor in listing,(name,descriptor)
    src=Path('src/main/java/dev/hz/undead/mixin/'+mixin+'.java').read_text()
    fields=re.findall(r'ModelPart (\w+);',src)
    assert len(fields)>=3
    for field in fields:
        assert 'ModelPart '+field+';' in listing,(name,field)
if archive:
    print('All seven MutantsZombies 1.3.1 model method descriptors and fields passed')
for effect in ['bile', 'infection']:
    icon = read(base+'textures/mob_effect/'+effect+'.png')
    assert struct.unpack('>II',icon[16:24])==(18,18)
for name,clip in clips.items():
    assert set(clip['bones']) <= bones and clip['animation_length'] > 0
    for channels in clip['bones'].values():
        for keys in channels.values():
            if isinstance(keys,dict):
                times = list(map(float,keys))
                assert times == sorted(times) and 0 <= times[0] <= times[-1] <= clip['animation_length'], name
                if clip['loop']:
                    assert list(keys.values())[0] == list(keys.values())[-1], name
sounds = data(base+'sounds.json')
roles = ['crawler','blister','split','rotten','spitter','brute','mutant_brute']
for role in roles:
    key = 'alert_' + role
    assert sounds[key]['sounds'] == ['hzundead:' + key]
    for lang in ('ru_ru','en_us'):
        assert data(base+'lang/'+lang+'.json')[sounds[key]['subtitle']]
    cue = read(base+'sounds/'+key+'.ogg')
    assert cue.startswith(b'OggS') and b'\x01vorbis\x00\x00\x00\x00\x01' in cue[:64]
assert len({read(base+'sounds/alert_'+r+'.ogg') for r in roles})==len(roles)
print('Seven distinct positional mutant alerts and localized subtitles passed')
burst = sounds['spitter_burst']
assert burst['sounds'] == [{'name':'minecraft:entity.generic.explode','type':'event'}]
if archive:
    bile=subprocess.check_output(['javap','-p','-c','-classpath',sys.argv[1],'dev.hz.undead.Bile'],text=True)
    death=bile.split(' void burst(',1)[1].split('\n\n',1)[0]
    assert bile.count('StalkerTypes.SPITTER_BURST:') == death.count('StalkerTypes.SPITTER_BURST:') == 1
    assert '.explode:' not in death
    print('Single Spitter burst call site in the death handler passed')
sound = sounds['stalker_call']
assert sound['sounds'] == ['hzundead:stalker_call']
ogg = read(base+'sounds/stalker_call.ogg')
assert ogg.startswith(b'OggS') and b'\x01vorbis\x00\x00\x00\x00\x01' in ogg[:64]
for lang in ('ru_ru','en_us'):
    strings = data(base+'lang/'+lang+'.json')
    assert strings['entity.hzundead.brute_crown'] and strings['entity.hzundead.brute_secondary']
    assert strings['hint.hzundead.escape'] and strings['effect.hzundead.bile'] and strings['effect.hzundead.infection']
    assert strings['entity.hzundead.night_stalker'] and strings[sound['subtitle']] and strings[burst['subtitle']]
print('Elite resource checks passed:', len(bones), 'bones,', len(clips), 'animations, mono Vorbis, tags, spawns and translations')



if archive:
    for name in ['HZTeams','TeamBook','TeamData','TeamCommands','TeamConfig','TeamPresentation','mixin/TeamChatMixin','mixin/TeamTabMixin']:
        assert read(f'dev/hz/undead/{name}.class')[:4] == bytes.fromhex('cafebabe')
    assert not any(n.startswith('github/pitbox46/hiddennames/') for n in archive.namelist())
assert 'TeamChatMixin' in data('hzundead.mixins.json')['mixins']
assert 'TeamTabMixin' in data('hzundead.mixins.json')['client']
for lang in ['ru_ru','en_us']:
    assert data(base+f'lang/{lang}.json')['hzundead.team.prefix'] == '[%s] '
print('HZTeam classes, marker, client/server mixins and no bundled HiddenNames verified')

if archive:
    for name in ['SecurityBlocks','SecurityBlock','SecurityEntity','LockPin','LockRules','SecurityConfig','KeypadMenu','KeypadScreen','SafeMenu','SafeScreen','SecurityClient']:
        assert read(f'dev/hz/undead/{name}.class')[:4] == bytes.fromhex('cafebabe')
for name in ['small_safe','large_safe','steel_door']:
    variants=data(base+'blockstates/'+name+'.json')['variants']
    assert len(variants)==32
    for v in variants.values():
        model=data(base+'models/'+v['model'].split(':')[1]+'.json')
        for tex in model['textures'].values():
            assert read(base+'textures/'+tex.split(':')[1]+'.png').startswith(b'\x89PNG')
    assert data(base+'models/item/'+name+'.json')
    for lang in ['en_us','ru_ru']:
        assert data(base+'lang/'+lang+'.json')['block.hzundead.'+name]
    for tag in ['wither_immune','dragon_immune']:
        assert 'hzundead:'+name in data('data/minecraft/tags/block/'+tag+'.json')['values']
print('Security classes, complete model variants, textures, localized blocks and immunity tags passed')

if archive:
    assert read('dev/hz/undead/RememberedAccess.class')[:4] == bytes.fromhex('cafebabe')
for model_name,min_parts,max_y in [('block/small_safe',30,13),('block/large_safe_lower',15,16),('block/large_safe_upper',15,16),('item/large_safe',45,32)]:
    model=data(base+'models/'+model_name+'.json')
    assert len(model['elements'])>=min_parts
    for elem in model['elements']:
        assert all(0<=a<b<=limit for a,b,limit in zip(elem['from'],elem['to'],(16,max_y,16))), (model_name,elem)
        assert all(face['texture'][1:] in model['textures'] for face in elem['faces'].values())
        if 'rotation' in elem:
            assert elem['rotation']['angle'] in [-45,-22.5,0,22.5,45]
    for texture in model['textures'].values():
        assert read(base+'textures/'+texture.split(':')[1]+'.png').startswith(b'\x89PNG')
for lang in ['ru_ru','en_us']:
    assert data(base+'lang/'+lang+'.json')['item.hzundead.build_tool']
print('Three-dimensional safe geometry, model materials, access cache and hearth counter locales passed')


for name in ['lockpick','decoder','c4_charge']:
    assert data(base+'models/item/'+name+'.json')['textures']['layer0']=='hzundead:item/'+name
    assert struct.unpack('>II',read(base+'textures/item/'+name+'.png')[16:24])==(16,16)
    for lang in ['ru_ru','en_us']:
        assert data(base+'lang/'+lang+'.json')['item.hzundead.'+name]
for model in ['small_safe','large_safe_lower','large_safe_upper']:
    damaged=data(base+'models/block/'+model+'_damaged.json')
    assert len(damaged['elements'])>=6
    assert all(0<=a<b<=16 for e in damaged['elements'] for a,b in zip(e['from'],e['to']))
if archive:
    for name in ['Raids','RaidRules','mixin/LootZoneGuardMixin','mixin/LootChestGuardMixin']:
        assert read('dev/hz/undead/'+name+'.class')[:4]==bytes.fromhex('cafebabe')
print('Raid item sprites, damaged safe geometry and raid/loot integration classes passed')
import gzip, math
for name in ['lockpick','decoder','c4_charge']:
    assert data(base+'models/item/'+name+'.json')['parent']=='builtin/entity'
mesh=gzip.decompress(read(base+'raid/raid_mesh.bin.gz'))
assert mesh[:8]==b'HZRM'+struct.pack('>I',3)
offset=8
for expected in [{0,1,2},{0,3,10,11,12,13,14,15},{0,10,11,12}]:
    count=struct.unpack_from('>I',mesh,offset)[0];offset+=4
    groups=set();total=0
    for _ in range(count):
        group,colour,n=struct.unpack_from('>BII',mesh,offset);offset+=9
        assert 0<n<=5000 and colour>>24==255
        groups.add(group);total+=n
        for xyz in struct.iter_unpack('>12f',mesh[offset:offset+48*n]):
            assert all(math.isfinite(v) and abs(v)<=2 for v in xyz)
        offset+=48*n
    assert groups==expected and total<=3000,(groups,total)
assert offset==len(mesh)
assert struct.unpack('>II',read(base+'raid/white.png')[16:24])==(1,1)
if archive:
    for name in ['RaidMesh','RaidVisual','RaidVisualNetwork','RaidRenderers']:
        assert read('dev/hz/undead/'+name+'.class')[:4]==bytes.fromhex('cafebabe')
print('Approved Blender raid models, material groups and client renderers passed')


# Alpha 4: ensure all fortifications have intact vanilla models, crack layers,
# protection tags, localizations and the server/client respawn hooks.
for name in fortifications:
    state = data(base+'blockstates/'+name+'.json')
    assert len(state['multipart']) == 10
    for tag in ['wither_immune','dragon_immune','features_cannot_replace']:
        assert 'hzundead:'+name in data('data/minecraft/tags/block/'+tag+'.json')['values']
    for lang in ['en_us','ru_ru']:
        assert data(base+'lang/'+lang+'.json')['block.hzundead.'+name]
for i in range(1,10):
    assert data(base+f'models/block/crack_{i}.json')['textures']['crack'] == f'minecraft:block/destroy_stage_{i}'
assert data('data/hzundead/recipe/build_tool.json')['result']['id'] == 'hzundead:build_tool'
wrench = data(base+'models/item/build_tool.json')
assert wrench['parent']=='minecraft:block/block', 'Cuboid item models must not inherit generated/handheld'
assert len(wrench['elements'])>=5 and all(e['faces'] for e in wrench['elements'])
assert {'gui','ground','fixed','firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'} <= set(wrench['display'])
assert all(0<=a<b<=16 for e in wrench['elements'] for a,b in zip(e['from'],e['to']))
assert 'RaidRespawnServerMixin' in mixins['mixins'] and 'RaidDeathScreenMixin' in mixins['client']
if archive:
    for name in ['BuildTool','BuildZones','BuildVisualClient','BuildVisualNetwork$PlacementIntent','ProtectionBlocks','ProtectionLedger','RaidRespawn','RaidRespawnClient','mixin/RaidRespawnServerMixin','mixin/RaidDeathScreenMixin']:
        assert read('dev/hz/undead/'+name+'.class')[:4]==bytes.fromhex('cafebabe')
print('Fortification models, protection tags, crack layers, construction wrench, locales and respawn hooks passed')

# Alpha 5: independent variant logic and original spawn egg, without copied TZP textures.
if archive:
    for name in ['ZombieVariant','ZombieMix','InfectedClimb','BileArc','Bile$Spray']:
        assert read('dev/hz/undead/'+name+'.class')[:4]==bytes.fromhex('cafebabe')
for lang in ['en_us','ru_ru']:
    assert data(base+'lang/'+lang+'.json')['tooltip.hzundead.horde.type.8']
print('Alpha 5 variant, ledge AI, acid arc, egg and tooltips passed')
