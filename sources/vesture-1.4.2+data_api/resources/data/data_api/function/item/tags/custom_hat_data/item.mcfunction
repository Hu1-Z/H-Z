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


# Modify Data
data modify entity @s Item.id set from entity @s Item.components."minecraft:custom_data".custom_hat_data.hat_off.id
data modify entity @s Item.components."minecraft:custom_model_data" set from entity @s Item.components."minecraft:custom_data".custom_hat_data.hat_off.custom_model_data

# Close
data modify entity @s Item.components."minecraft:custom_data".custom_hat_data.wearing set value false
