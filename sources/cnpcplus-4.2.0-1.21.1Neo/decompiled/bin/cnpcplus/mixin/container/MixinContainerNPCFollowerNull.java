package bin.cnpcplus.mixin.container;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import noppes.npcs.containers.ContainerNPCFollower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ContainerNPCFollower.class, remap = false)
abstract class MixinContainerNPCFollowerNull {
   @Inject(method = "<init>", at = @At("HEAD"), remap = false)
   private static void cnpcplus$nullGuard(int containerId, Inventory playerInventory, int entityId, CallbackInfo ci) {
      Entity entity = playerInventory.player.level().getEntity(entityId);
      if (entity == null) {
         throw new IllegalStateException("CNPC: ContainerNPCFollower 实体 " + entityId + " 未加载，无法打开容器");
      }
   }
}
