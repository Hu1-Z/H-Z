package bin.cnpcplus.mixin.lines;

import bin.cnpcplus.lines.MeleeHitLinesAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.controllers.data.Line;
import noppes.npcs.controllers.data.Lines;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInterfaceMeleeHitLine {
   @Inject(method = "doHurtTarget", at = @At("RETURN"), require = 1)
   private void cnpcplus$sayMeleeHitLine(Entity target, CallbackInfoReturnable<Boolean> cir) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      if ((Boolean)cir.getReturnValue() && !self.level().isClientSide && target instanceof LivingEntity living) {
         Lines lines = ((MeleeHitLinesAccess)self.advanced).cnpcplus$getMeleeHitLines();
         Line line = lines.getLine(!self.advanced.orderedLines);
         if (line != null) {
            self.saySurrounding(Line.formatTarget(line, living));
         }
      }
   }
}
