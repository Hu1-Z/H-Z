package pigcart.particlerain.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.particlerain.ParticleRain;
import pigcart.particlerain.ParticleSpawner;
import pigcart.particlerain.config.ConfigManager;

@Mixin(LevelRenderer.class)
public class WeatherEffectRendererMixin {
   @WrapOperation(
      method = "tickRain",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"
      )
   )
   public Precipitation bypassGetBiomePrecipitation(Biome instance, BlockPos pos, Operation<Precipitation> original) {
      return Precipitation.RAIN;
   }

   @WrapOperation(
      method = "tickRain",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/LevelReader;getHeightmapPos(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"
      )
   )
   public BlockPos alterHeightmapPos(LevelReader instance, Types types, BlockPos blockPos, Operation<BlockPos> original) {
      ClientLevel level = (ClientLevel)instance;
      int newY = ParticleSpawner.getHeight(level, blockPos.getX(), blockPos.getZ());
      return new BlockPos(blockPos.getX(), newY, blockPos.getZ());
   }

   @Inject(
      method = "tickRain",
      at = @At(value = "FIELD", opcode = 181, shift = Shift.AFTER, ordinal = 1, target = "Lnet/minecraft/client/renderer/LevelRenderer;rainSoundTime:I"),
      cancellable = true
   )
   public void hookWeatherSounds(Camera camera, CallbackInfo ci, @Local(ordinal = 0) BlockPos blockPos, @Local(ordinal = 1) BlockPos blockPos2) {
      ParticleRain.doAdditionalWeatherSounds(Minecraft.getInstance().level, blockPos, blockPos2, ci);
   }

   @WrapOperation(
      method = "tickRain",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;playLocalSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"
      )
   )
   public void adjustRainVolume(
      ClientLevel instance,
      BlockPos blockPos,
      SoundEvent soundEvent,
      SoundSource soundSource,
      float volume,
      float pitch,
      boolean distanceDelay,
      Operation<Void> original
   ) {
      original.call(new Object[]{instance, blockPos, soundEvent, soundSource, ConfigManager.getConfig().sound.rainVolume, pitch, distanceDelay});
   }

   @WrapOperation(method = "tickRain", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
   public Object preventSplashParticles(OptionInstance instance, Operation<ParticleStatus> original) {
      return !ConfigManager.getConfig().compat.doDefaultSplashing ? ParticleStatus.MINIMAL : original.call(new Object[]{instance});
   }

   @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
   public void cancelRender(LightTexture lightTexture, float partialTick, double camX, double camY, double camZ, CallbackInfo ci) {
      if (!ConfigManager.getConfig().compat.renderDefaultRain && !ConfigManager.getConfig().compat.renderDefaultSnow) {
         ci.cancel();
      }
   }

   @WrapOperation(
      method = "renderSnowAndRain",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"
      )
   )
   public Precipitation nullifyRenderPrecipitation(Biome instance, BlockPos pos, Operation<Precipitation> original) {
      Precipitation originalResult = (Precipitation)original.call(new Object[]{instance, pos});
      if (originalResult == Precipitation.RAIN && !ConfigManager.getConfig().compat.renderDefaultRain) {
         return null;
      } else {
         return originalResult == Precipitation.SNOW && !ConfigManager.getConfig().compat.renderDefaultSnow ? null : originalResult;
      }
   }
}
