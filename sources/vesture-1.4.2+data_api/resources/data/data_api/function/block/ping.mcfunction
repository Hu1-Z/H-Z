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
execute if predicate data_api:time_check/period/1s unless entity @e[type=minecraft:marker, tag=block.data_api.block_entity,tag=ping.data_api.block] as @e[type=minecraft:marker, tag=block.data_api.block_entity] run tag @s add ping.data_api.block

# If Data
#execute as @e[type=minecraft:marker, nbt={data:{block:{tags:["#minecraft:campfires"]}}}] at @s run function data_api:block/campfires/main
#execute as @e[type=minecraft:marker, nbt={data:{block:{tags:["#minecraft:furnaces"]}}}] at @s run function data_api:block/furnaces/main
#execute as @e[type=minecraft:marker, nbt={data:{block:{id:"minecraft:chiseled_bookshelf"}}}] at @s run function data_api:block/chiseled_bookshelf/main
#execute as @e[type=minecraft:marker, nbt={data:{block:{id:"minecraft:composter"}}}] at @s run function data_api:block/composter/main
execute as @e[type=minecraft:marker, nbt={data:{crafter:true}}] unless data entity @s data.Items[] at @s positioned ~ ~-0.5 ~ run function data_api:block/crafter/main

# Close
execute as @n[type=minecraft:marker, tag=ping.data_api.block] at @s unless block ~ ~ ~ minecraft:moving_piston run function data_api:block/main
execute as @n[type=minecraft:marker, tag=data.kill] at @s run function data_api:block/kill
