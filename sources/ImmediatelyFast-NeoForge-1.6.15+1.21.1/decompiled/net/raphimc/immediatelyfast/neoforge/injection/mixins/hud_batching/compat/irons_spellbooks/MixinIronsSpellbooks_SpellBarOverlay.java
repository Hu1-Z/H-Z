package net.raphimc.immediatelyfast.neoforge.injection.mixins.hud_batching.compat.irons_spellbooks;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.client.gui.GuiGraphics;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "io/redspace/ironsspellbooks/gui/overlays/SpellBarOverlay", remap = false)
@Pseudo
public abstract class MixinIronsSpellbooks_SpellBarOverlay {
   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getSpellIconResource()Lnet/minecraft/resources/ResourceLocation;"
      ),
      remap = true
   )
   private void forceDrawBatch(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics drawContext, @Share("hasDrawn") LocalBooleanRef hasDrawn) {
      if (ImmediatelyFast.runtimeConfig.hud_batching && !hasDrawn.get()) {
         hasDrawn.set(true);
         drawContext.flush();
      }
   }
}
