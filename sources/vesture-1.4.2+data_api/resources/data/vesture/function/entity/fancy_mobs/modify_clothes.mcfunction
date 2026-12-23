#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Modify Data
$execute if data storage vesture:private fancy_mobs.head{dyeable: true} run item modify entity @s armor.head $(head)
$execute if data storage vesture:private fancy_mobs.chest{dyeable: true} run item modify entity @s armor.chest $(chest)
$execute if data storage vesture:private fancy_mobs.legs{dyeable: true} run item modify entity @s armor.legs $(legs)
$execute if data storage vesture:private fancy_mobs.feet{dyeable: true} run item modify entity @s armor.feet $(feet)