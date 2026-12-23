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


# Advancement
execute as @s[advancements={data_api:inventory_changed/custom_data={custom_hat_data=true}}] run function data_api:item/tags/custom_hat_data/main
execute as @s[advancements={data_api:inventory_changed/custom_data={drops_from_inventory=true}}] run schedule function data_api:item/tags/drops_from_inventory 1t append
execute as @s[advancements={data_api:inventory_changed/custom_data={prevent_equip=true}}] run function data_api:item/tags/prevent_equip

# Close
advancement revoke @s only data_api:inventory_changed/custom_data
