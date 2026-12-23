package bin.cnpcplus.mixin.container;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import noppes.npcs.containers.ContainerNPCFollowerSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ContainerNPCFollowerSetup.class, remap = false)
abstract class MixinContainerNPCFollowerSetupNull {
   @Inject(method = "<init>", at = @At("HEAD"), remap = false)
   private static void cnpcplus$nullGuard(int containerId, Inventory playerInventory, int entityId, CallbackInfo ci) {
      Entity entity = playerInventory.player.level().getEntity(entityId);
      if (entity == null) {
         throw new IllegalStateException("CNPC: ContainerNPCFollowerSetup 实体 " + entityId + " 未加载，无法打开容器");
      }
   }
}
