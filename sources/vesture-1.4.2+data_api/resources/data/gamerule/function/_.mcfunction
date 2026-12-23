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
$data modify storage gamerule:temp MACRO.set set value "$(set)"

# Validate
execute if data storage gamerule:temp MACRO{set:"0"} run data modify storage gamerule:temp MACRO.set set value "false"
execute if data storage gamerule:temp MACRO{set:"0b"} run data modify storage gamerule:temp MACRO.set set value "false"
execute if data storage gamerule:temp MACRO{set:"1"} run data modify storage gamerule:temp MACRO.set set value "true"
execute if data storage gamerule:temp MACRO{set:"1b"} run data modify storage gamerule:temp MACRO.set set value "true"
execute if data storage gamerule:temp MACRO{set:"default"} run data modify storage gamerule:temp MACRO.set set value "reset"
execute unless data storage gamerule:temp MACRO{set:"reset"} unless data storage gamerule:temp MACRO{set:"false"} unless data storage gamerule:temp MACRO{set:"true"} run data modify storage gamerule:temp MACRO.set set value "feedback"

# Settings (false)
$execute unless data storage gamerule:temp MACRO{set:"reset"} if data storage gamerule:temp MACRO{set:"feedback"} if score $(name) $(objective) matches 0 run tellraw @s [{"text":"","color":"light_purple"},{"translate":"Gamerule"},{"text":" "},{"text":"$(gamerule)"},{"text":" "},{"translate":"is currently set to"},{"text":": "},{"text":"\"false\""}]
$execute unless data storage gamerule:temp MACRO{set:"reset"} if data storage gamerule:temp MACRO{set:"false"} run scoreboard players set $(name) $(objective) 0
$execute unless data storage gamerule:temp MACRO{set:"reset"} if data storage gamerule:temp MACRO{set:"false"} run tellraw @s [{"text":"","color":"light_purple"},{"translate":"Gamerule"},{"text":" "},{"text":"$(gamerule)"},{"text":" "},{"translate":"is now set to"},{"text":": "},{"text":"\"false\""}]
# Settings (true)
$execute unless data storage gamerule:temp MACRO{set:"reset"} if data storage gamerule:temp MACRO{set:"feedback"} if score $(name) $(objective) matches 1 run tellraw @s [{"text":"","color":"light_purple"},{"translate":"Gamerule"},{"text":" "},{"text":"$(gamerule)"},{"text":" "},{"translate":"is currently set to"},{"text":": "},{"text":"\"true\""}]
$execute unless data storage gamerule:temp MACRO{set:"reset"} if data storage gamerule:temp MACRO{set:"true"} run scoreboard players set $(name) $(objective) 1
$execute unless data storage gamerule:temp MACRO{set:"reset"} if data storage gamerule:temp MACRO{set:"true"} run tellraw @s [{"text":"","color":"light_purple"},{"translate":"Gamerule"},{"text":" "},{"text":"$(gamerule)"},{"text":" "},{"translate":"is now set to"},{"text":": "},{"text":"\"true\""}]
# Settings (reset)
$execute if data storage gamerule:temp MACRO{set:"reset"} run function $(function) {set:"$(default)"}
