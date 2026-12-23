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


# If Data
execute as @s[tag=temp.data_api.check] unless data entity @n[type=minecraft:marker, tag=temp.data_api.target2] data.Items[{Slot:0b}] run function data_api:block/crafter/insert_macro {number:"0"}
execute as @s[tag=temp.data_api.check] unless data entity @n[type=minecraft:marker, tag=temp.data_api.target2] data.Items[{Slot:1b}] run function data_api:block/crafter/insert_macro {number:"1"}
execute as @s[tag=temp.data_api.check] unless data entity @n[type=minecraft:marker, tag=temp.data_api.target2] data.Items[{Slot:2b}] run function data_api:block/crafter/insert_macro {number:"2"}
