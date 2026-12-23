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
effect give @s minecraft:invisibility infinite 0 true
tp @s ~ -1000 ~

# Modify Data
data modify entity @s DeathLootTable set value "null"
data modify entity @s NoAI set value 0b
data modify entity @s NoGravity set value 0b
data modify entity @s Owner set value [I; 0, 0, 0, 0]
data remove entity @s Tags

# Close
kill @s
