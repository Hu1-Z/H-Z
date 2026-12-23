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
execute as @s[tag=!init.data_api.stall2] run function data_api:command/function_array/from_storage_channel_0 {storage:"data_api:store", nbt:"ENTITY.\"minecraft:item\".data"}

# If Data
#execute as @s[tag=!init.data_api.stall2] as @s[type=minecraft:item, tag=!init.data_api.stall2, nbt={Age:0s, Item:{id:"minecraft:bone_meal"}}] unless data entity @s Thrower run function data_api:block/composter/output
#execute as @s[tag=!init.data_api.stall2] if data entity @s Item.components."minecraft:custom_data".custom_armor_data run data modify entity @s Item.components."minecraft:dyed_color".rgb set from entity @s Item.components."minecraft:custom_data".custom_armor_data.color
execute as @s[tag=!init.data_api.stall2] if data entity @s Item.components."minecraft:custom_data".custom_hat_data unless data entity @s Item.components."minecraft:custom_data".custom_hat_data{wearing:false} run function data_api:item/tags/custom_hat_data/item
execute as @s[tag=!init.data_api.stall2] if data entity @s Item.components."minecraft:custom_data".has_temporary_data run function data_api:item/tags/has_temporary_data

# Close
execute if data entity @s Item.components."minecraft:custom_data".drop run function data_api:item/tags/drop
execute if data entity @s Item.components."minecraft:custom_data".gui run kill @s
