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
tag @s[tag=init.data_api.stall] add init.data_api.stall2
tag @s remove init.data_api.stall

# If Type
#execute as @s[type=minecraft:cat] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:cat\".loadup"}
execute as @s[type=minecraft:item] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:item\".loadup"}
#execute as @s[type=minecraft:item_frame] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:item_frame\".loadup"}
#execute as @s[type=minecraft:glow_item_frame] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:glow_item_frame\".loadup"}
#execute as @s[type=minecraft:parrot] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:parrot\".loadup"}
execute as @s[type=minecraft:player] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:player\".loadup"}
execute as @s[type=minecraft:villager] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:villager\".loadup"}
execute as @s[type=minecraft:wandering_trader] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:wandering_trader\".loadup"}
#execute as @s[type=minecraft:wolf] run function data_api:command/function_array/from_storage {storage:"data_api:store", nbt:"ENTITY.\"minecraft:wolf\".loadup"}

# Close
tag @s[tag=!init.data_api.stall] add init.data_api
tag @s remove init.data_api.stall2
