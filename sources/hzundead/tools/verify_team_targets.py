"""Check actual pinned mapped Minecraft call sites, not just class names."""
import subprocess,sys

cp=sys.argv[1]
def javap(cls):
    return subprocess.check_output(["javap","-p","-c","-s","-classpath",cp,cls],text=True)
tab=javap("net.minecraft.client.gui.components.PlayerTabOverlay")
assert "void render(" in tab
assert "getNameForDisplay:(Lnet/minecraft/client/multiplayer/PlayerInfo;)Lnet/minecraft/network/chat/Component;" in tab, "TAB render target changed"
chat=javap("net.minecraft.server.network.ServerGamePacketListenerImpl")
assert "void broadcastChatMessage(net.minecraft.network.chat.PlayerChatMessage)" in chat
assert "net/minecraft/server/players/PlayerList.broadcastChatMessage:(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V" in chat, "chat target changed"
print("HZTeam: real TAB and signed-chat decoration call sites verified")
