import json
from pathlib import Path
p=Path(__file__).resolve().parents[1];a=p/'src/main/resources/assets/hzcloth';
# Agreed armor numbers; first-test durability doubled as discussed. IDs stable.
rows=[('tshirt','Футболка','T-shirt','uniform',0,0,0,80),('shirt','Рубашка','Shirt','uniform',0,0,2,120),('hoodie','Худи','Hoodie','uniform',0,0,2,160),('sweater','Свитер','Sweater','uniform',0,0,0,160),('leather_jacket','Кожаная куртка','Leather jacket','uniform',1,0,4,280),('windbreaker','Ветровка','Windbreaker','uniform',0,0,4,180),('puffer','Пуховик','Puffer jacket','uniform',0,0,4,200),('parka','Парка','Parka','uniform',0,0,6,280),('jeans','Джинсы','Jeans','leggings',0,0,2,200),('cargo','Штаны карго','Cargo pants','leggings',0,0,6,260),('sneakers','Кеды','Sneakers','boots',0,0,0,140),('boots','Рабочие ботинки','Work boots','boots',1,0,0,300),('cap','Кепка','Cap','headgear',0,0,0,100),('beanie','Вязаная шапка','Beanie','headgear',0,0,0,120),('police_top','Полицейская форма','Police uniform','uniform',2,0,4,240),('police_pants','Полицейские штаны','Police trousers','leggings',1,0,4,240),('tactical_top','Форма спецназа','Special forces uniform','uniform',4,0,6,360),('tactical_pants','Штаны спецназа','Special forces trousers','leggings',2,0,6,360),('combat_boots','Берцы','Combat boots','boots',1,0,0,400),('dress_shoes','Мужские туфли','Dress shoes','boots',0,0,0,120),('hunting_vest','Охотничий жилет','Hunting vest','vest',2,0,6,200),('police_rig','Полицейская разгрузка','Police load-bearing vest','vest',4,0,9,320),('police_armor','Бронежилет спецназа','Special forces body armor','chestplate',6,1,9,560),('school_backpack','Школьный рюкзак','School backpack','backpack',0,0,9,200),('hunting_backpack','Охотничий рюкзак','Hunting backpack','backpack',0,0,18,360),('hunting_top','Охотничья куртка','Hunting jacket','uniform',0,0,6,300),('hunting_pants','Охотничьи штаны','Hunting trousers','leggings',0,0,6,300)]
assert len(rows)==27
slots={'uniform':('chest','body'),'leggings':('legs','legs'),'boots':('feet','feet'),'headgear':('head','head'),'vest':('chest','chest'),'chestplate':('chest','chest'),'backpack':('chest','chest')}
langs={'ru_ru':{},'en_us':{}};catalog=[]
for i,ru,en,category,armor,tough,cap,dur in rows:
 key='item.hzcloth.'+i;langs['ru_ru'][key]=ru;langs['en_us'][key]=en
 slot,render=slots[category];fp={'category':category}
 if category=='backpack':fp.update(curios=['backpack'],storage={'style':'backpack','slots':[cap],'max_stack':64,'ammo_source':False})
 elif category=='uniform':fp['curios']=['uniform']
 # Clothing pockets are HZSurvival's canonical vanilla CONTAINER component,
 # NOT a second native Fracture Point pouch. Only backpacks use GearStorage.
 obj=dict(id=i,display_name=en,translation_key=key,icon=f'hzcloth:textures/item/{i}.png',slot=slot,render_as=render,model='hzcloth:geo/skeleton.geo.json',texture=f'hzcloth:textures/armor/{i}.png',armor=armor,toughness=tough,knockback_resistance=0,durability=dur,enchantability=0,equip_sound='minecraft:item.armor.equip_leather',fracturepoint=fp)
 # The native player overlay has three regions, with sleeves grouped into
 # chest and foot overlays grouped into legs. Include accessories/straps.
 region={'headgear':'head','uniform':'chest','vest':'chest','chestplate':'chest','backpack':'chest','leggings':'legs','boots':'legs'}
 obj['hide_skin_layer']=[region[category]]
 (a/'packengine/armor'/f'{i}.json').write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n')
 catalog.append(dict(id=i,category=category,armor=armor,toughness=tough,capacity=cap,durability=dur,ru=ru,en=en))
for loc,l in langs.items():
 l.update({'item.hzcloth.pockets':'Карманы: %s' if loc=='ru_ru' else 'Pockets: %s','item.hzcloth.backpack':'Ячейки: %s' if loc=='ru_ru' else 'Slots: %s'})
 (a/'lang'/f'{loc}.json').write_text(json.dumps(l,ensure_ascii=False,indent=2)+'\n')
(a/'packengine/pack.json').write_text(json.dumps(dict(format_version=1,name='HZCloth',description='Original H-Z R15 clothing and equipment',version='1.0.0-alpha.1.1'),indent=2)+'\n')
(p/'catalog.json').write_text(json.dumps(catalog,ensure_ascii=False,indent=2)+'\n')
