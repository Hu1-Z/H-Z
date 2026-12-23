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


# Developer Mode
effect give @e[predicate=data_api:effects/invisibility] minecraft:glowing 3 0 true
execute as @e[type=minecraft:area_effect_cloud] at @s run particle minecraft:dust{color:[0.988, 0.329, 0.988], scale:1} ~ ~ ~ 0.05 0.05 0.05 0 10
execute as @e[type=minecraft:armor_stand, nbt={Invisible:true}] at @s run particle minecraft:dust{color:[0.329, 0.988, 0.329], scale:1} ~ ~1 ~ 0.05 0.05 0.05 0 10
execute as @e[type=minecraft:block_display] at @s run particle minecraft:dust{color:[0.016, 0.675, 0.643], scale:1} ~ ~0.1 ~ 0.05 0.05 0.05 0 10
execute as @e[type=minecraft:glow_item_frame, nbt={Invisible:true}] at @s run particle minecraft:dust{color:[0.949, 0.949, 0.357], scale:1} ~ ~ ~ 0.05 0.05 0.05 0 10
execute as @e[type=minecraft:interaction] at @s run particle minecraft:dust{color:[0.984, 0.984, 0.984], scale:1} ~ ~0.5 ~ 0.05 0.05 0.05 0 10
execute as @e[type=minecraft:item_display] at @s run particle minecraft:dust{color:[0.329, 0.984, 0.984], scale:1} ~ ~0.1 ~ 0.05 0.05 0.05 0 10
execute as @e[type=minecraft:item_frame,nbt={Invisible:true}] at @s run particle minecraft:dust{color:[0.988, 0.329, 0.329], scale:1} ~ ~ ~ 0.05 0.05 0.05 0 10
execute as @e[type=minecraft:marker] at @s run particle minecraft:dust{color:[0.329, 0.329, 0.988], scale:1} ~ ~ ~ 0.05 0.05 0.05 0 10
