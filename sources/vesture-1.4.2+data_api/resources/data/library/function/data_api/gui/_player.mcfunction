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
#data modify storage gui:temp PAGE.page set value X
#data modify storage gui:temp PAGE.UUID set from entity @s UUID

# Tags
#data modify storage gui:temp PAGE.convert_data set value true
#data modify storage gui:temp PAGE.keep_items set value true
#data modify storage gui:temp PAGE.store_items set value true

# Items
#data modify storage gui:temp PAGE.Items append value {Slot:Xb, id:"...", count:1}

# Close
#$data modify storage data_api:store player_gui[{uuid:$(UUID)}].pages[{page:X}] set from storage gui:temp PAGE
#data remove storage gui:temp PAGE
