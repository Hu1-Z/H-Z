package top.cnpcplus.mixin;

import bin.cnpcplus.craftingview.RecipeAccess;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.packets.client.PacketSync;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PacketSync.class, remap = false)
public abstract class MixinPacketSyncRecipeList {
   @Shadow
   @Final
   private int type;
   @Shadow
   @Final
   private CompoundTag data;
   @Shadow
   @Final
   private boolean syncEnd;

   @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$recipes(CallbackInfo ci) {
      if (this.type == 6 || this.type == 7) {
         RecipeAccess.acceptList(this.type, this.data, this.syncEnd);
         ci.cancel();
      }
   }
}
