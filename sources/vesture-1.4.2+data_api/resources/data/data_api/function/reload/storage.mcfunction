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


# Modify Data (data)
function data_api:reload/storage_macro {name:"DATA.item_tags", function:"minecraft:container/data"}

# Modify Data (item)
function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:item\".loadup", function:"data_api:entity/item/loadup"}
# Modify Data (glow_item_frames)
function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:glow_item_frame\".loadup", function:"data_api:entity/item/loadup"}
# Modify Data (item_frames)
function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:item_frame\".loadup", function:"data_api:entity/item/loadup"}
# Modify Data (player)
#function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:player\".loadup", function:"..."}
#function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:player\".dead", function:"..."}
#function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:player\".revived", function:"..."}
# Modify Data (villager)
function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:villager\".loadup", function:"data_api:entity/villager/loadup"}
#function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:villager\".level_up", function:"..."}
# Modify Data (wandering_trader)
#function data_api:reload/storage_macro {name:"ENTITY.\"minecraft:wandering_trader\".loadup", function:"..."}
