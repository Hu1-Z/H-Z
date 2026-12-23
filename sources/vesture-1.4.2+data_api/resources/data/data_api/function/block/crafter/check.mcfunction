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


# Unless Entity
$execute if entity @n[type=minecraft:interaction, tag=entity.data_api.interaction, distance=..0.002] \
    unless entity @p[distance=..6, nbt={SelectedItem: {components: {"minecraft:custom_data": {craftable_on: ["$(id)"]}}}}] \
    run kill @e[type=minecraft:interaction, tag=entity.data_api.interaction, distance=..0.002]

# If Entity
$execute unless entity @n[type=minecraft:interaction, tag=entity.data_api.interaction, distance=..0.002] \
    if entity @p[distance=..6, nbt={SelectedItem: {components: {"minecraft:custom_data": {craftable_on: ["$(id)"]}}}}] \
    run function data_api:block/crafter/summon