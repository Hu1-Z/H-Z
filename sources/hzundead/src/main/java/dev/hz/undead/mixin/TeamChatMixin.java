package dev.hz.undead.mixin;

import dev.hz.undead.HZTeams;
import dev.hz.undead.TeamPresentation;
import net.minecraft.network.chat.ChatType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Decorate the chat sender, not the signed message or the player's nameplate. */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class TeamChatMixin {
    @Shadow public ServerPlayer player;
    @ModifyArg(method="broadcastChatMessage",at=@At(value="INVOKE",target="Lnet/minecraft/server/players/PlayerList;broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V"),index=2,require=1)
    private ChatType.Bound hzundead$teamName(ChatType.Bound bound){
        String tag=HZTeams.tag(player);
        return tag==null?bound:new ChatType.Bound(bound.chatType(),TeamPresentation.withTag(bound.name(),tag),bound.targetName());
    }
}
