package net.geforcemods.securitycraft.mixin.passcode;

import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
   @ModifyVariable(
      method = "handleSetCreativeModeSlot",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;registryAccess()Lnet/minecraft/core/RegistryAccess;")
   )
   private BlockEntity securitycraft$markBlockEntityForSaltSaving(BlockEntity original) {
      if (original instanceof IPasscodeProtected passcodeProtected) {
         passcodeProtected.setSaveSalt(true);
      }

      return original;
   }
}
