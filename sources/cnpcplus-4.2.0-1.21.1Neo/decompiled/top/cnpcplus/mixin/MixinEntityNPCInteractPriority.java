package top.cnpcplus.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.interact.InteractPriority;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInteractPriority {
   @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$letItemWin(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      if (InteractPriority.itemWins(player, self, hand)) {
         cir.setReturnValue(InteractionResult.PASS);
      }
   }
}
