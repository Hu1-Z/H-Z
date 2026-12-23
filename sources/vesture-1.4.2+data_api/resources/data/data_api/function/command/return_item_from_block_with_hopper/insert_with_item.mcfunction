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
scoreboard objectives add temp.data_api.store dummy

# Check Item
$data modify storage data_api:temp STORE set from block $(pos) Items[{Slot:$(hopper_slot)b}]
$data modify storage data_api:temp STORE.count set from block ~ ~ ~ Items[{Slot:$(slot)b}].count
$data modify storage data_api:temp STORE.Slot set from block ~ ~ ~ Items[{Slot:$(slot)b}].Slot
$execute store result score *bool temp.data_api.store run data modify storage data_api:temp STORE set from block ~ ~ ~ Items[{Slot:$(slot)b}]

# If Score
$execute if score *bool temp.data_api.store matches 0 run function data_api:command/return_item_from_block_with_hopper/insert_with_item_macro {hopper_slot:"$(hopper_slot)", pos:"$(pos)",slot:"$(slot)"}

# Close
scoreboard objectives remove temp.data_api.store
data remove storage data_api:temp STORE
