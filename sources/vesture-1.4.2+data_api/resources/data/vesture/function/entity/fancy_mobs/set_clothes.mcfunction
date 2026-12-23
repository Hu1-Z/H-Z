#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
$data modify storage vesture:private fancy_mobs.$(slot).item append from storage vesture:store fancy_mobs[{slot: "$(slot)"}]
$data remove storage vesture:private fancy_mobs.$(slot).dyeable

# Prepare Data
$data modify storage vesture:private fancy_mobs.$(slot).range.min set value 0
$data modify storage vesture:private fancy_mobs.$(slot).slot set value '$(slot)'
$execute store result storage vesture:private fancy_mobs.$(slot).range.max int 1 if data storage vesture:private fancy_mobs.$(slot).item[]
$function vesture:command/subtract {nbt: "fancy_mobs.$(slot).range.max", target: "vesture:private", type: "storage", value: 1}
$data modify storage data_api:temp DATA set from storage vesture:private fancy_mobs.$(slot).range
function data_api:command/get_number_from_data
$data modify storage vesture:private fancy_mobs.$(slot).range set from storage data_api:temp DATA

# Import Data
$execute unless data storage vesture:private fancy_mobs.$(slot).item[1] run data modify storage vesture:private fancy_mobs.$(slot).item set from storage vesture:private fancy_mobs.$(slot).item[0]
$execute if data storage vesture:private fancy_mobs.$(slot).item[1] run function vesture:entity/fancy_mobs/set_clothes_macro with storage vesture:private fancy_mobs.$(slot)
$data modify storage data_api:temp DATA set from storage vesture:private fancy_mobs.$(slot).item
execute if data storage data_api:temp DATA.function run data modify storage data_api:temp DATA set from storage data_api:temp DATA.function
function data_api:command/get_item_from_data

# Output Data
$data modify storage data_api:temp DATA merge from storage vesture:private fancy_mobs.$(slot).item.merge
$data modify storage vesture:private fancy_mobs.$(slot) merge from storage data_api:temp DATA
$data modify storage vesture:private fancy_mobs.$(slot).dyeable set from storage vesture:private fancy_mobs.$(slot).item.dyeable

# Close
data remove storage data_api:temp DATA