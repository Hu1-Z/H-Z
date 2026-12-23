#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
execute as @e[type=#vesture:initialize] run function vesture:entity/remove

# Objective
scoreboard objectives remove vesture
scoreboard objectives remove vesture.player_hurt
scoreboard objectives remove vesture.timer
scoreboard objectives remove vesture.trigger

# Storage
data remove storage data_api:store ENTITY."#minecraft:villagers".level_up[{function: "vesture:entity/trades"}]
data remove storage vesture:store fancy_mobs[{pack: "genmode:vesture"}]
data remove storage vesture:store items
data remove storage vesture:store recipes[{pack: "genmode:vesture"}]
execute unless data storage vesture:store fancy_mobs[0] run data remove storage vesture:store fancy_mobs
execute unless data storage vesture:store recipes[0] run data remove storage vesture:store recipes

# Disable
datapack disable "file/vesture"
datapack disable "file/vesture (modified)"
datapack disable "file/vesture (modified).zip"
datapack disable "file/vesture.zip"
datapack disable "file/vesture-datapack"
datapack disable "file/vesture-datapack.zip"

# Close
tellraw @a {"color": "red", "translate": "%s has been uninstalled. You may now remove the file", "with": [{"translate": "Vesture"}]}