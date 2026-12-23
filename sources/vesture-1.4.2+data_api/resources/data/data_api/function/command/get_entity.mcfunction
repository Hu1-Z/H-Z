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


# Init
execute at @s run summon minecraft:armor_stand ~ ~ ~ {Invisible:true, Silent:true, Small:true, Tags:["temp.data_api.entity"]}

# Modify Data
ride @s mount @n[type=minecraft:armor_stand, tag=temp.data_api.entity]
data modify storage data_api:temp DATA.id set from entity @n[type=minecraft:armor_stand, tag=temp.data_api.entity] Passengers[0].id

# Close
kill @e[type=minecraft:armor_stand, tag=temp.data_api.entity]
