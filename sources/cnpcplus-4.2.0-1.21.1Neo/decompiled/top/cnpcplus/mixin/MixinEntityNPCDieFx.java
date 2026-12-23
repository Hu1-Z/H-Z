package top.cnpcplus.mixin;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.runtime.DropFxEngine;
import top.cnpcplus.stats.DeathFxStore;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCDieFx {
   @Inject(method = "die", at = @At("RETURN"), remap = false)
   private void cnpcplus$deathFx(DamageSource source, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (npc.level() instanceof ServerLevel level) {
         if (npc.stats != null) {
            List<DropFxConfig> fxs = DeathFxStore.peek(npc.stats);
            if (fxs != null && !fxs.isEmpty()) {
               DropFxEngine.spawn(level, npc.getX(), npc.getY(), npc.getZ(), fxs);
            }
         }
      }
   }
}
