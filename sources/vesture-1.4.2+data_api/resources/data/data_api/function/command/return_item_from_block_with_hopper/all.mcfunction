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
tag @s add temp.data_api.check

# If Data
$execute as @s[tag=temp.data_api.check] if block ~ ~1 ~ minecraft:hopper[enabled=true, facing= down] run function data_api:command/return_item_from_block_with_hopper/macro {pos:"~ ~1 ~",slot:"$(slot)"}
$execute as @s[tag=temp.data_api.check] if block ~ ~ ~-1 minecraft:hopper[enabled=true, facing= south] run function data_api:command/return_item_from_block_with_hopper/macro {pos:"~ ~ ~-1",slot:"$(slot)"}
$execute as @s[tag=temp.data_api.check] if block ~ ~ ~1 minecraft:hopper[enabled=true, facing= north] run function data_api:command/return_item_from_block_with_hopper/macro {pos:"~ ~ ~1",slot:"$(slot)"}
$execute as @s[tag=temp.data_api.check] if block ~1 ~ ~ minecraft:hopper[enabled=true, facing= west] run function data_api:command/return_item_from_block_with_hopper/macro {pos:"~1 ~ ~",slot:"$(slot)"}
$execute as @s[tag=temp.data_api.check] if block ~-1 ~ ~ minecraft:hopper[enabled=true, facing= east] run function data_api:command/return_item_from_block_with_hopper/macro {pos:"~-1 ~ ~",slot:"$(slot)"}

# Close
$execute as @s[tag=temp.data_api.check] run function data_api:command/return_item_from_block  {path:"Items[{Slot:$(slot)b}]", slot:"container.$(slot)"}
tag @s remove temp.data_api.check
