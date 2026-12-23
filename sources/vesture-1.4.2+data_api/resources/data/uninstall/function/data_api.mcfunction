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
tag @e[type=#data_api:init] remove init.data_api
execute as @e[type=minecraft:marker, tag=block.data_api.block_entity] at @s run function data_api:block/kill
execute as @e[type=minecraft:marker, tag=temp.data_api.glow] at @s run function data_api:objective/set_light/remove
execute as @e[tag=entity.data_api.custom_mob] run function data_api:entity/custom_mob/remove

# Objectives
scoreboard objectives remove data_api.Settings
scoreboard objectives remove data_api.Toggle
scoreboard objectives remove adv.Trigger
scoreboard objectives remove debug.data_api.entities
scoreboard objectives remove entt.Villager
scoreboard objectives remove gui.Button
scoreboard objectives remove gui.Count
scoreboard objectives remove gui.CountB
scoreboard objectives remove gui.Page
scoreboard objectives remove gui.PageB
scoreboard objectives remove gui.Items
scoreboard objectives remove gui.ItemsB
scoreboard objectives remove item.HandCooldown
scoreboard objectives remove item.HandUsed
scoreboard objectives remove item.SlotUsed
scoreboard objectives remove item.TickCooldown
scoreboard objectives remove match.Brightness
scoreboard objectives remove set.Light
scoreboard objectives remove tell.Priority
scoreboard objectives remove use_item.bow
scoreboard objectives remove use_item.carrot_stick
scoreboard objectives remove use_item.crossbow
scoreboard objectives remove use_item.fishing_rod
scoreboard objectives remove use_item.fungus_stick

# Storages
data remove storage data_api:store DATA
data remove storage data_api:store ENTITY
data remove storage data_api:store player_gui

# Close
datapack disable "file/data_api"
datapack disable "file/data_api.zip"
tellraw @a [{"text":"[","color":"red"},{"translate":"Data API"},{"text":" "},{"translate":"has been uninstalled"},{"text":". "},{"translate":"You may now remove the file"},{"text":"]"}]
