package fi.dy.masa.litematica.mixin.easyplace;

import fi.dy.masa.litematica.config.Configs;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ServerGamePacketListenerImpl.class, priority = 1010)
public class MixinServerPlayNetworkHandler_easyPlace {
   @Redirect(
      method = "handleUseItemOn(Lnet/minecraft/network/protocol/game/ServerboundUseItemOnPacket;)V",
      require = 0,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;")
   )
   private Vec3 litematica_removeHitPosCheck(Vec3 hitVec, Vec3 blockCenter) {
      return Configs.Generic.ITEM_USE_PACKET_CHECK_BYPASS.getBooleanValue() ? Vec3.ZERO : hitVec.subtract(blockCenter);
   }
}
