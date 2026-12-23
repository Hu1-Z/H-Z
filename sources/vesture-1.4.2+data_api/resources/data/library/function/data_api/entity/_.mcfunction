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
#execute as @s[tag=!temp.data_api.init] run summon minecraft:cod ~ ~ ~ {Tags:["temp.data_api.init"]}
#execute unless entity @e[type=#minecraft:display_entities, tag=temp.data_api.init] run summon minecraft:item_display ~ ~ ~ {Tags:["data.ENTITY", "temp.data_api.init"]}
#execute as @n[type=!#minecraft:display_entities, tag=temp.data_api.init] run data merge entity @s {CustomName:'{...}', DeathLootTable:"...", active_effects:[{id:"minecraft:invisibility", amplifier:false, duration:-1, show_particles:false}]}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] transformation set value {left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[1f,1f,1f]}

# Custom Data
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item set value {...}
#execute as @n[type=#minecraft:display_entities, tag=temp.data_api.init] run data modify entity @s item.components."minecraft:custom_data".custom_entity_data.animations[{model:"fallback"}].item set from entity @s item
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.animations append value {model:"dead", frames:[{item:{...}, frame:<20 to 0>}]}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.animations append value {model:"crouching", item:{...}}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.animations append value {model:"flying", item:{...}}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.animations append value {model:"hurt", item:{...}}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.animations append value {model:"moving", item:{...}}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.animations append value {model:"sitting", item:{...}}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.animations append value {model:"sleeping", item:{...}}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.animations append value {model:"standing", item:{...}}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.custom_bucket_data set value {...}
#data modify entity @n[type=#minecraft:display_entities, tag=temp.data_api.init] item.components."minecraft:custom_data".custom_entity_data.track_color set value true

# Close
#tellraw @s[type=minecraft:player] [{"text":"","color":"light_purple"},{"translate":"Summoned new"},{"text":" "},{"selector":"@n[type=!#minecraft:display_entities, tag=temp.data_api.init]"}]
#ride @n[type=#minecraft:display_entities, tag=temp.data_api.init] mount @n[type=!#minecraft:display_entities, tag=temp.data_api.init]
#tag @e remove temp.data_api.init
