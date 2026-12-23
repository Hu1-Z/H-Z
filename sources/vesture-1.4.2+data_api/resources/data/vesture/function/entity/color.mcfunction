#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Function
data modify entity @s[nbt={Item: {components: {"minecraft:custom_data": {id: "vesture:arm_guard"}}}}] Item.components."minecraft:custom_model_data" set value 7110196
data modify entity @s[nbt={Item: {components: {"minecraft:custom_data": {id: "vesture:arm_guard"}}}}] Item.components."minecraft:lore" insert 1 value '{"color": "gray", "italic": false, "translate": "- %s", "with": [{"color": "yellow", "translate": "item.minecraft.gold_ingot"}]}'
data remove entity @s[nbt={Item: {components: {"minecraft:custom_data": {id: "vesture:arm_guard"}}}}] Item.components."minecraft:lore"[2]

# Modify Data
item modify entity @s[nbt={Item: {components: {"minecraft:custom_data": {id: "vesture:desert_hat"}}}}] contents vesture:function/set_color/villager_desert
item modify entity @s[nbt={Item: {components: {"minecraft:custom_data": {id: "vesture:snow_hat"}}}}] contents vesture:function/set_color/villager_snow
item modify entity @s[nbt={Item: {components: {"minecraft:custom_data": {id: "vesture:tattered_cap"}}}}] contents vesture:function/set_color/husk
item modify entity @s[nbt={Item: {components: {"minecraft:custom_data": {id: "vesture:torn_cap"}}}}] contents vesture:function/set_color/stray

# Close
tag @s remove vesture.color