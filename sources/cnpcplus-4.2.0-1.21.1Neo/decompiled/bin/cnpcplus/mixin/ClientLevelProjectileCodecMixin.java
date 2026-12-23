package bin.cnpcplus.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import noppes.npcs.entity.EntityProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelProjectileCodecMixin {
   @Inject(method = "addEntity(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), remap = false)
   private void cnpcplus$seedProjectilePositionCodec(Entity entity, CallbackInfo ci) {
      if (entity instanceof EntityProjectile) {
         entity.syncPacketPositionCodec(entity.getX(), entity.getY(), entity.getZ());
      }
   }
}
