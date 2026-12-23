#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
execute unless data entity @s[type=!#minecraft:piglins, type=!minecraft:zombified_piglin] ArmorItems[3].id if predicate data_api:random_chance/95_of_100 run data modify storage vesture:private fancy_mobs.head set value {dyeable: true, id: "minecraft:leather_helmet"}
execute unless data entity @s ArmorItems[2].id if predicate data_api:random_chance/95_of_100 run data modify storage vesture:private fancy_mobs.chest set value {dyeable: true, id: "minecraft:leather_chestplate"}
execute unless data entity @s ArmorItems[1].id if predicate data_api:random_chance/95_of_100 run data modify storage vesture:private fancy_mobs.legs set value {dyeable: true, id: "minecraft:leather_leggings"}
execute unless data entity @s ArmorItems[0].id if predicate data_api:random_chance/95_of_100 run data modify storage vesture:private fancy_mobs.feet set value {dyeable: true, id: "minecraft:leather_boots"}

# Prepare Data
execute if data storage vesture:private fancy_mobs.head if predicate data_api:random_chance/95_of_100 run function vesture:entity/fancy_mobs/set_clothes {slot: "head"}

# Output Data
data modify entity @s ArmorItems[3] set from storage vesture:private fancy_mobs.head
data modify entity @s ArmorItems[2] set from storage vesture:private fancy_mobs.chest
data modify entity @s ArmorItems[1] set from storage vesture:private fancy_mobs.legs
data modify entity @s ArmorItems[0] set from storage vesture:private fancy_mobs.feet

# If Entity
execute as @s[type=minecraft:husk] run function vesture:entity/fancy_mobs/modify_clothes {\
    chest: "vesture:function/set_color/husk", \
    feet: "vesture:function/set_color/zombie_feet", \
    head: "vesture:function/set_color/husk", \
    legs: "vesture:function/set_color/husk_legs"}
execute as @s[type=minecraft:piglin_brute] run function vesture:entity/fancy_mobs/modify_clothes {\
    chest: "vesture:function/set_color/piglin_brute", \
    feet: "vesture:function/set_color/piglin_brute", \
    head: "vesture:function/set_color/piglin_brute", \
    legs: "vesture:function/set_color/piglin_brute"}
execute as @s[type=minecraft:skeleton] run function vesture:entity/fancy_mobs/modify_clothes {\
    chest: "data_api:function/set_color/white", \
    feet: "data_api:function/set_color/light_gray", \
    head: "data_api:function/set_color/light_gray", \
    legs: "data_api:function/set_color/gray"}
execute as @s[type=minecraft:stray] run function vesture:entity/fancy_mobs/modify_clothes {\
    chest: "vesture:function/set_color/stray", \
    feet: "vesture:function/set_color/stray", \
    head: "vesture:function/set_color/stray", \
    legs: "vesture:function/set_color/stray"}
execute as @s[type=minecraft:wither_skeleton] run function vesture:entity/fancy_mobs/modify_clothes {\
    chest: "data_api:function/set_color/black", \
    feet: "data_api:function/set_color/black", \
    head: "data_api:function/set_color/black", \
    legs: "data_api:function/set_color/black"}
execute as @s[type=minecraft:zombie] run function vesture:entity/fancy_mobs/modify_clothes {\
    chest: "vesture:function/set_color/zombie", \
    feet: "vesture:function/set_color/zombie_feet", \
    head: "vesture:function/set_color/zombie", \
    legs: "vesture:function/set_color/zombie_legs"}

# Close
data remove storage vesture:private fancy_mobs