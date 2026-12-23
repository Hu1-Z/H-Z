#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#  This Datapack was generated for private distribution only  #
# ----------------------------------------------------------- #
#                         DATAPACK INFO                       #
# ----------------------------------------------------------- #
#     Author: GenMode                                         #
#     Twitter: @DatapackGen                                   #
#     URL: https://github.com/GenMode/Minecraft/wiki          #
#                                                             #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
# Tracking: 11cpt

# Init
execute as @e[type=#data_api:init, tag=!init.data_api] at @s run function data_api:entity/loadup

# Block
#execute as @e[type=minecraft:marker, scores={gui.Page=-1..}] at @s if entity @a[distance=..6] run function data_api:container/custom_gui/check
execute if score *blockEntities data_api.Toggle matches 1 if entity @e[type=minecraft:marker, tag=block.data_api.block_entity] run function data_api:block/ping
#execute if entity @e[type=marker, tag=block.data_api.glow] run function data_api:objective/set_light/check

# Entity
#execute if entity @e[type=#minecraft:display_entities, nbt={item:{components:{"minecraft:custom_data":{custom_entity_data:{}}}}}] run function data_api:entity/custom_mob/ping
execute if entity @e[type=minecraft:villager, scores={entt.Villager=-1..}] run function data_api:entity/villager/ping

# Item
#execute as @n[type=#data_api:wears_armor, predicate=data_api:misc/items/tags/prevent_equip] at @s run function data_api:item/tags/prevent_equip
execute as @n[type=#data_api:wears_hats, predicate=data_api:misc/items/tags/custom_hat_data/entity] run function data_api:item/tags/custom_hat_data/swap {mode:"hat_on", slot:"armor.head", validity:"true"}

# Objective
#execute if entity @e[scores={set.Light=1..15}] run function data_api:objective/set_light/ping
#execute if entity @e[type=#minecraft:display_entities, scores={match.Brightness=-1..}] run function data_api:objective/match_brightness/ping
execute if score *devMode data_api.Toggle matches 1 if predicate data_api:time_check/period/1s run function data_api:objective/settings
