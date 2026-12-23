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
tag @s add temp.data_api.check
execute as @n[type=minecraft:interaction, tag=temp.data_api.target] at @s positioned ~ ~0.5 ~ align xyz run tag @n[type=minecraft:marker, nbt={data:{crafter:true}}, dx=0,dy=0,dz=0] add temp.data_api.target2

# If Data
execute as @s[tag=temp.data_api.check] unless predicate data_api:flags/is_sneaking run function data_api:block/crafter/take

# Close
tag @s remove temp.data_api.check
tag @e remove temp.data_api.target2
