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


# Tellraw (normal)
execute if data storage data_api:temp CALCULATE{operation:"add"} run tellraw @s [{"score":{"name":"*input", "objective":"temp.data_api.operation"}},{"text":" + "},{"score":{"name":"*input2", "objective":"temp.data_api.operation"}},{"text":" = "},{"score":{"name":"*output", "objective":"temp.data_api.operation"}}]
execute if data storage data_api:temp CALCULATE{operation:"subtract"} run tellraw @s [{"score":{"name":"*input", "objective":"temp.data_api.operation"}},{"text":" - "},{"score":{"name":"*input2", "objective":"temp.data_api.operation"}},{"text":" = "},{"score":{"name":"*output", "objective":"temp.data_api.operation"}}]
execute if data storage data_api:temp CALCULATE{operation:"multiply"} run tellraw @s [{"score":{"name":"*input", "objective":"temp.data_api.operation"}},{"text":" × "},{"score":{"name":"*input2", "objective":"temp.data_api.operation"}},{"text":" = "},{"score":{"name":"*output", "objective":"temp.data_api.operation"}}]
execute if data storage data_api:temp CALCULATE{operation:"divide"} run tellraw @s [{"score":{"name":"*input", "objective":"temp.data_api.operation"}},{"text":" ÷ "},{"score":{"name":"*input2", "objective":"temp.data_api.operation"}},{"text":" = "},{"score":{"name":"*output", "objective":"temp.data_api.operation"}}]
execute if data storage data_api:temp CALCULATE{operation:"square"} run tellraw @s [{"score":{"name":"*input", "objective":"temp.data_api.operation"}},{"text":"² = "},{"score":{"name":"*output", "objective":"temp.data_api.operation"}}]
execute if data storage data_api:temp CALCULATE{operation:"square_root"} run tellraw @s [{"text":"√"},{"score":{"name":"*input", "objective":"temp.data_api.operation"}},{"text":" = "},{"score":{"name":"*output", "objective":"temp.data_api.operation"}}]

# Tellraw (array)
execute if data storage data_api:temp CALCULATE{array:true, restricted_output:true} run tellraw @s [{"storage":"data_api:temp", "nbt":"CALCULATE.input"},{"text":" = "},{"score":{"name":"*output", "objective":"temp.data_api.operation"}}]
execute if data storage data_api:temp CALCULATE{array:true, restricted_output:false} run tellraw @s [{"storage":"data_api:temp", "nbt":"CALCULATE.input"},{"text":" = "},{"storage":"data_api:temp","nbt":"CALCULATE.result"}]
