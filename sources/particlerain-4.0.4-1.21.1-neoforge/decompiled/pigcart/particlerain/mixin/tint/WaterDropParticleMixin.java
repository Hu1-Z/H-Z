package pigcart.particlerain.mixin.tint;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.WaterDropParticle;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.particlerain.ParticleRain;
import pigcart.particlerain.TextureUtil;
import pigcart.particlerain.VersionUtil;
import pigcart.particlerain.config.ConfigManager;

@Mixin(WaterDropParticle.class)
public abstract class WaterDropParticleMixin extends TextureSheetParticleMixin {
   protected WaterDropParticleMixin(ClientLevel clientLevel, double d, double e, double f) {
      super(clientLevel, d, e, f);
   }

   @Override
   public void pickSprite(SpriteSet spriteSet, CallbackInfo ci) {
      if (ConfigManager.getConfig().compat.waterTint) {
         try {
            this.setSprite(VersionUtil.getSprite(VersionUtil.getId("splash_" + this.random.nextInt(4))));
         } catch (IllegalStateException e) {
            ParticleRain.LOGGER.error(e.getMessage());
            this.remove();
         }

         TextureUtil.copyRainTint(this, this.level, BlockPos.containing(this.x, this.y, this.z));
      }
   }
}
