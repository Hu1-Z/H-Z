package dev.fieldmed.mixin;

import dev.fieldmed.Stamina;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class LoadChangeMixin {
    @Shadow public ServerPlayer player;
    // Container clicks can change FP storage components without advancing Inventory.timesChanged.
    @Inject(method="handleContainerClick",at=@At("RETURN"))
    private void hzsurvival$inventory(ServerboundContainerClickPacket packet,CallbackInfo ci){
        Stamina.invalidate(player);
    }
}
