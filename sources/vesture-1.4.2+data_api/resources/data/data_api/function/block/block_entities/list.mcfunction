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


# If Block
execute if block ~ ~ ~ #minecraft:anvil run data merge entity @s {CustomName:'{"translate":"block.minecraft.anvil"}', data:{block:{id:"minecraft:anvil"}, crafter:true, Items:[], Triggers:[7001000,7001001,7001002]}}
execute if block ~ ~ ~ minecraft:blast_furnace run data merge entity @s {CustomName:'{"translate":"block.minecraft.blast_furnace"}', data:{block:{id:"minecraft:blast_furnace"}, Items:{}}}
execute if block ~ ~ ~ minecraft:campfire run data merge entity @s {CustomName:'{"translate":"block.minecraft.campfire"}', data:{block:{id:"minecraft:campfire"}, Items:[]}}
execute if block ~ ~ ~ #minecraft:cauldrons run data merge entity @s {CustomName:'{"translate":"block.minecraft.cauldron"}', data:{block:{id:"minecraft:cauldron"}}}
execute if block ~ ~ ~ minecraft:chiseled_bookshelf run data merge entity @s {CustomName:'{"translate":"block.minecraft.chiseled_bookshelf"}', data:{block:{id:"minecraft:chiseled_bookshelf"}, item_count:0, TransferCooldown:0}}
execute if block ~ ~ ~ minecraft:composter run data merge entity @s {CustomName:'{"translate":"block.minecraft.composter"}', data:{block:{id:"minecraft:composter"}, TransferCooldown:0}}
execute if block ~ ~ ~ minecraft:crafting_table run data merge entity @s {CustomName:'{"translate":"block.minecraft.crafting_table"}', data:{block:{id:"minecraft:crafting_table"}}}
execute if block ~ ~ ~ minecraft:enchanting_table run data merge entity @s {CustomName:'{"translate":"block.minecraft.enchanting_table"}', data:{block:{id:"minecraft:enchanting_table"}, crafter:true, Items:[], Triggers:[7001010,7001011,7001012]}}
execute if block ~ ~ ~ minecraft:fletching_table run data merge entity @s {CustomName:'{"translate":"block.minecraft.fletching_table"}', data:{block:{id:"minecraft:fletching_table"}, crafter:true, Items:[], Triggers:[7001020,7001021,7001022]}}
execute if block ~ ~ ~ minecraft:furnace run data merge entity @s {CustomName:'{"translate":"block.minecraft.furnace"}', data:{block:{id:"minecraft:furnace"}, Items:{}}}
execute if block ~ ~ ~ minecraft:jukebox run data merge entity @s {CustomName:'{"translate":"block.minecraft.jukebox"}', data:{block:{id:"minecraft:jukebox"}}}
execute if block ~ ~ ~ minecraft:loom run data merge entity @s {CustomName:'{"translate":"block.minecraft.loom"}', data:{block:{id:"minecraft:loom"}, crafter:true, Items:[], Triggers:[7001040,7001041,7001042]}}
execute if block ~ ~ ~ minecraft:smithing_table run data merge entity @s {CustomName:'{"translate":"block.minecraft.smithing_table"}', data:{block:{id:"minecraft:smithing_table"}, crafter:true, Items:[], Triggers:[7001030,7001031,7001032]}}
execute if block ~ ~ ~ minecraft:smoker run data merge entity @s {CustomName:'{"translate":"block.minecraft.smoker"}', data:{block:{id:"minecraft:smoker"}, Items:{}}}
execute if block ~ ~ ~ minecraft:soul_campfire run data merge entity @s {CustomName:'{"translate":"block.minecraft.soul_campfire"}', data:{block:{id:"minecraft:soul_campfire"}, Items:[]}}

# Tags
execute if block ~ ~ ~ #minecraft:campfires run data modify entity @s data.block.tags append value "#minecraft:campfires"
execute if block ~ ~ ~ #minecraft:furnaces run data modify entity @s data.block.tags append value "#minecraft:furnaces"
