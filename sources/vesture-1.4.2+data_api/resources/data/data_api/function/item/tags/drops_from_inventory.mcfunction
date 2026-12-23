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
tag @a add ping.data_api.drop

# Schedule
execute as @a at @s run function data_api:command/check_data/inventory_single {function:"data_api:command/drop_item", check:"if",type:"entity",target:"@s",container:"Inventory",data:"components.\"minecraft:custom_data\"{drops_from_inventory:true}"}

# Close
tag @a remove ping.data_api.drop
