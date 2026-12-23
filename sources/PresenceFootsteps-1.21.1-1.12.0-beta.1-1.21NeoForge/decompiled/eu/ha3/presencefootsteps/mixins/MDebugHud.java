package eu.ha3.presencefootsteps.mixins;

import eu.ha3.presencefootsteps.PresenceFootsteps;
import java.util.List;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
public abstract class MDebugHud {
   @Shadow
   private HitResult block;
   @Shadow
   private HitResult liquid;

   @Inject(method = "getSystemInformation", at = @At("RETURN"))
   protected void onGetRightText(CallbackInfoReturnable<List<String>> info) {
      PresenceFootsteps.getInstance().debugHud.render(this.block, this.liquid, (List<String>)info.getReturnValue());
   }
}
