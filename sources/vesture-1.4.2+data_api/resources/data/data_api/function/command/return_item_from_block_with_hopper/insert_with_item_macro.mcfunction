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


# Calculate
$function data_api:command/calculate {args:{input:{block:"~ ~ ~", nbt:"Items[{Slot:$(slot)b}].count"}, input2:{block:"$(pos)", nbt:"Items[{Slot:$(hopper_slot)b}].count"}, output:{score:{name:"*count", objective:"temp.data_api.store"}}}}
function data_api:command/calculate {args:{operation:"subtract", input:{score:{name:"*count", objective:"temp.data_api.store"}}, input2:64, output:{score:{name:"*count2", objective:"temp.data_api.store"}}}}
execute if score *count temp.data_api.store matches 65.. run scoreboard players set *count temp.data_api.store 64

# Modify Data
$execute store result block $(pos) Items[{Slot:$(hopper_slot)b}].count byte 1 run scoreboard players get *count temp.data_api.store
$execute store result block ~ ~ ~ Items[{Slot:$(slot)b}].count byte 1 run scoreboard players get *count2 temp.data_api.store

# Close
$execute if score *count2 temp.data_api.store matches ..0 run item replace block ~ ~ ~ container.$(slot) with minecraft:air
$execute unless data block ~ ~ ~ Items[{Slot:$(slot)b}] run tag @s remove temp.data_api.check
