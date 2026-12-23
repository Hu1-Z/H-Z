package pigcart.particlerain.mixin.render;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.particlerain.ParticleSpawner;
import pigcart.particlerain.WindManager;
import pigcart.particlerain.particle.BlockDisplayParticle;
import pigcart.particlerain.particle.render.BlendedParticleRenderType;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
   @Mutable
   @Final
   @Shadow
   private static List<ParticleRenderType> RENDER_ORDER;

   @Inject(method = "clearParticles", at = @At("HEAD"))
   public void clearParticles(CallbackInfo ci) {
      BlockDisplayParticle.clearAll();
      WindManager.clear();
      ParticleSpawner.particleCount = 0;
   }

   @Inject(at = @At("RETURN"), method = "<clinit>")
   private static void addTypes(CallbackInfo ci) {
      RENDER_ORDER = ImmutableList.builder().addAll(RENDER_ORDER).add(BlendedParticleRenderType.INSTANCE).build();
   }
}
