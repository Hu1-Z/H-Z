#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
data remove entity @s[type=#minecraft:villagers] Offers.Recipes[{sell: {components: {"minecraft:custom_data": {pack: "genmode:vesture"}}}}]

# Modify Data (type)
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, type: "minecraft:desert"}}] run function vesture:entity/set_trade {buy: 10, merge: {components: {"minecraft:dyed_color": {rgb: 16014340}}}, sell: '{nbt: \'items[{id: "desert_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, type: "minecraft:savanna"}}] run function vesture:entity/set_trade {buy: 10, merge: {}, sell: '{nbt: \'items[{id: "savanna_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, type: "minecraft:snow"}}] run function vesture:entity/set_trade {buy: 10, merge: {components: {"minecraft:dyed_color": {rgb: 6065802}}}, sell: '{nbt: \'items[{id: "snow_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, type: "minecraft:swamp"}}] run function vesture:entity/set_trade {buy: 10, merge: {}, sell: '{nbt: \'items[{id: "swamp_hat"}].item\', storage: "vesture:store"}'}

# Modify Data (profession)
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:armorer"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "armorers_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:butcher"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "butchers_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:cartographer"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "cartographers_monocle"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:farmer"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "farmers_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:fisherman"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "fishermans_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:fletcher"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "fletchers_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:librarian"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "librarians_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:shepherd"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "shepherds_hat"}].item\', storage: "vesture:store"}'}
execute as @s[type=minecraft:villager, nbt={VillagerData: {level: 5, profession: "minecraft:weaponsmith"}}] run function vesture:entity/set_trade {buy: 15, merge: {}, sell: '{nbt: \'items[{id: "weaponsmiths_eye_patch"}].item\', storage: "vesture:store"}'}

# Modify Data (wandering trader)
execute as @s[type=minecraft:wandering_trader] run function vesture:entity/set_trade {buy: 20, merge: {}, sell: '{nbt: \'items[{id: "wandering_traders_hood"}].item\', storage: "vesture:store"}'}