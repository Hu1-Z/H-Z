package bin.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DataDisplay.class, priority = 500)
public class DataDisplayMixin {
   @Shadow(remap = false)
   EntityNPCInterface npc;

   @Inject(method = "readToNBT", at = @At("HEAD"), remap = false)
   private void cnpcplus$stripEfModelWhenDead(CompoundTag nbttagcompound, CallbackInfo ci) {
      if (this.npc.isKilled() && nbttagcompound.contains("efModel")) {
         nbttagcompound.remove("efModel");
      }
   }

   @Inject(method = "isVisibleTo(Lnoppes/npcs/api/entity/IPlayer;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$fixInfiniteRecursion(IPlayer player, CallbackInfoReturnable<Boolean> cir) {
      if (player instanceof ServerPlayer sp) {
         cir.setReturnValue(((DataDisplay)this).isVisibleTo(sp));
      }
   }
}
