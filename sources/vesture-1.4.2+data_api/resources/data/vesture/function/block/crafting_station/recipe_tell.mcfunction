#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#
#                      DATAPACK INFO                     #
# ------------------------------------------------------ #
#     Author: GenMode                                    #
#     URL: https://github.com/GenMode/Minecraft/wiki     #
#                                                        #
#%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%#

# Initialize
$tellraw @p[tag=private.vesture.user] {\
    "clickEvent":{"action":"run_command","value":"/trigger vesture.trigger set $(score)"}, \
    "font": "$(font)", \
    "hoverEvent": {"action": "show_text", "value": $(hover)}, \
    "text": "$(value)"}