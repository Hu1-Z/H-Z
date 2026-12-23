#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
scoreboard objectives add data_api.Settings dummy
scoreboard objectives add vesture dummy

# Function
execute if score *update data_api.Settings matches 10603 unless score *update vesture matches 10402 run function vesture:load/main {update: 10402}
schedule function vesture:schedule 5t replace

# Close
execute unless score *update data_api.Settings matches 10603 run tellraw @a {\
    "bold": true, \
    "color": "red", \
    "translate": "dataPack.minecraft.missing_dependency", \
    "with": [\
        {"translate": "Data API","underlined": true}, \
        "1.6.3", \
        {"translate": "Vesture","underlined": true}]}