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
data modify storage data_api:temp MACRO set value {type:"minecraft:item", position:"~ ~ ~"}
$data modify storage data_api:temp MACRO.nbt.Item set from block ~ ~ ~ $(path)

# Summon
tag @p[distance=..6] add temp.data_api.player
execute if entity @a[tag=temp.data_api.player] at @a[tag=temp.data_api.player] run function data_api:command/macro/summon with storage data_api:temp MACRO
execute unless entity @a[tag=temp.data_api.player] run function data_api:command/macro/summon with storage data_api:temp MACRO
tag @a remove temp.data_api.player

# Close
$item replace block ~ ~ ~ $(slot) with minecraft:air
data remove storage data_api:temp MACRO
