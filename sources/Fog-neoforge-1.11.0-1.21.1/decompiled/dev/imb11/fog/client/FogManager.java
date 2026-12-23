package dev.imb11.fog.client;

import dev.imb11.fog.api.CustomFogDefinition;
import dev.imb11.fog.api.FogColors;
import dev.imb11.fog.client.compat.polytone.PolytoneCompat;
import dev.imb11.fog.client.registry.FogRegistry;
import dev.imb11.fog.client.util.TickUtil;
import dev.imb11.fog.client.util.color.Color;
import dev.imb11.fog.client.util.math.DarknessCalculation;
import dev.imb11.fog.client.util.math.InterpolatedValue;
import dev.imb11.fog.client.util.math.MathUtil;
import dev.imb11.fog.client.util.player.PlayerUtil;
import dev.imb11.fog.client.util.world.ClientWorldUtil;
import dev.imb11.fog.config.FogConfig;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.DimensionSpecialEffects.OverworldEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class FogManager {
   public static FogManager INSTANCE = new FogManager();
   public final InterpolatedValue raininess;
   public final InterpolatedValue undergroundness;
   public final InterpolatedValue fogStart;
   public final InterpolatedValue fogEnd;
   public final InterpolatedValue darkness;
   public final InterpolatedValue fogColorRed;
   public final InterpolatedValue fogColorGreen;
   public final InterpolatedValue fogColorBlue;
   public final InterpolatedValue currentSkyLight;
   public final InterpolatedValue currentBlockLight;
   public final InterpolatedValue currentLight;
   public final InterpolatedValue currentStartMultiplier;
   public final InterpolatedValue currentEndMultiplier;
   public boolean hasSetup = false;

   public FogManager() {
      FogConfig config = FogConfig.getInstance();
      this.raininess = new InterpolatedValue(0.0F, config.raininessTransitionSpeed);
      this.undergroundness = new InterpolatedValue(0.0F, config.undergroundnessTransitionSpeed);
      this.fogStart = new InterpolatedValue(config.initialFogStart, config.fogStartTransitionSpeed);
      this.fogEnd = new InterpolatedValue(config.initialFogEnd, config.fogEndTransitionSpeed);
      this.darkness = new InterpolatedValue(0.0F, config.darknessTransitionSpeed);
      this.fogColorRed = new InterpolatedValue(-1.0F, config.fogColorTransitionSpeed);
      this.fogColorGreen = new InterpolatedValue(-1.0F, config.fogColorTransitionSpeed);
      this.fogColorBlue = new InterpolatedValue(-1.0F, config.fogColorTransitionSpeed);
      this.currentSkyLight = new InterpolatedValue(16.0F);
      this.currentBlockLight = new InterpolatedValue(16.0F);
      this.currentLight = new InterpolatedValue(16.0F);
      this.currentStartMultiplier = new InterpolatedValue(1.0F, config.startMultiplierTransitionSpeed);
      this.currentEndMultiplier = new InterpolatedValue(1.0F, config.endMultiplierTransitionSpeed);
      this.fogStart.resetTo(config.initialFogStart);
      this.fogEnd.resetTo(config.initialFogEnd);
   }

   @NotNull
   public static FogManager getInstance() {
      return INSTANCE;
   }

   public static boolean isInDisabledBiome() {
      Minecraft client = Minecraft.getInstance();
      ClientLevel world = client.level;
      LocalPlayer player = client.player;
      return world != null && player != null
         ? FogConfig.getInstance().disabledBiomes.contains(world.getBiomeManager().getBiome(player.blockPosition()).getRegisteredName())
         : false;
   }

   private static float getBlendFactor(@NotNull ClientLevel world) {
      long time = world.getDayTime() % 24000L;
      float blendFactor;
      if (time < 11000L) {
         blendFactor = 1.0F;
      } else if (time < 13000L) {
         blendFactor = MathUtil.lerp(1.0F, 0.0F, (float)(time - 11000L) / 2000.0F);
      } else if (time < 22000L) {
         blendFactor = 0.0F;
      } else if (time < 23000L) {
         blendFactor = MathUtil.lerp(0.0F, 1.0F, (float)(time - 22000L) / 1000.0F);
      } else {
         blendFactor = 1.0F;
      }

      return blendFactor;
   }

   public void onEndTick(@NotNull ClientLevel clientWorld) {
      Minecraft client = Minecraft.getInstance();
      LocalPlayer clientPlayer = client.player;
      if (clientPlayer != null) {
         BlockPos clientPlayerBlockPosition = clientPlayer.blockPosition();
         if (clientPlayerBlockPosition != null) {
            boolean isClientPlayerAboveGround = PlayerUtil.isPlayerAboveGround(clientPlayer);
            if (isClientPlayerAboveGround) {
               this.undergroundness.interpolate(0.0F);
            } else {
               this.undergroundness.interpolate(1.0F);
            }

            if (isClientPlayerAboveGround && ((Biome)clientWorld.getBiome(clientPlayer.blockPosition()).value()).hasPrecipitation() && clientWorld.isRaining()) {
               this.raininess.interpolate(clientWorld.isThundering() ? 1.0F : 0.5F);
            } else {
               this.raininess.interpolate(0.0F);
            }

            float density = ClientWorldUtil.isFogDenseAtPosition(clientWorld, clientPlayerBlockPosition) ? 0.9F : 1.0F;
            float tickDelta = TickUtil.getTickDelta();
            DarknessCalculation darknessCalculation = DarknessCalculation.of(
               client, this.fogStart.getDefaultValue(), this.fogEnd.getDefaultValue() * density, tickDelta
            );
            Holder<Biome> biomeKey = clientWorld.getBiome(clientPlayer.blockPosition());
            Optional<ResourceKey<Biome>> clientPlayerBiomeKeyOptional = biomeKey.unwrapKey();
            if (!clientPlayerBiomeKeyOptional.isEmpty()) {
               CustomFogDefinition fogDefinition = FogRegistry.getFogDefinitionOrDefault(clientPlayerBiomeKeyOptional.get().location(), clientWorld);
               FogColors colors = fogDefinition.colors();
               if (colors == null || !FogConfig.getInstance().enableBiomeSpecificFogColors) {
                  colors = FogColors.getDefault(clientWorld);
               }

               if (PolytoneCompat.shouldUsePolytone()) {
                  colors = PolytoneCompat.getFogColorsFromPolytone(clientPlayerBiomeKeyOptional.get(), colors);
               }

               float blendFactor = getBlendFactor(clientWorld);
               Color finalNightColor = this.getFinalNightColor(clientWorld, colors);
               float red = Mth.lerp(blendFactor, finalNightColor.red / 255.0F, colors.getDayColor().red / 255.0F);
               float green = Mth.lerp(blendFactor, finalNightColor.green / 255.0F, colors.getDayColor().green / 255.0F);
               float blue = Mth.lerp(blendFactor, finalNightColor.blue / 255.0F, colors.getDayColor().blue / 255.0F);
               if (!this.hasSetup) {
                  this.fogColorRed.set(red);
                  this.fogColorGreen.set(green);
                  this.fogColorBlue.set(blue);
                  this.hasSetup = true;
               } else {
                  this.fogColorRed.interpolate(red);
                  this.fogColorGreen.interpolate(green);
                  this.fogColorBlue.interpolate(blue);
               }

               this.currentStartMultiplier.interpolate(fogDefinition.startMultiplier());
               this.currentEndMultiplier.interpolate(fogDefinition.endMultiplier());
               this.fogStart.interpolate(darknessCalculation.fogStart());
               this.fogEnd.interpolate(darknessCalculation.fogEnd());
               this.darkness.interpolate(darknessCalculation.darknessValue());
               this.currentSkyLight.interpolate(clientWorld.getBrightness(LightLayer.SKY, clientPlayerBlockPosition));
               this.currentBlockLight.interpolate(clientWorld.getBrightness(LightLayer.BLOCK, clientPlayerBlockPosition));
               this.currentLight.interpolate(clientWorld.getRawBrightness(clientPlayerBlockPosition, 0));
            }
         }
      }
   }

   @NotNull
   private Color getFinalNightColor(@NotNull ClientLevel world, FogColors fogColors) {
      if (!FogConfig.getInstance().enableMoonFogColorInfluence) {
         return fogColors.getNightColor();
      }

      Color newMoonColor = Color.from(FogConfig.getInstance().newMoonColor);

      float blendFactor = switch (world.getMoonPhase()) {
         case 0 -> 0.0F;
         case 1, 7 -> 0.25F;
         case 2, 6 -> 0.5F;
         case 3, 5 -> 0.75F;
         case 4 -> 1.0F;
         default -> 1.0F;
      };
      return fogColors.getNightColor().lerp(newMoonColor, blendFactor);
   }

   public float getUndergroundFactor(@NotNull Minecraft client, float tickDelta) {
      Entity clientCamera = client.getCameraEntity();
      ClientLevel clientWorld = client.level;
      if (clientCamera != null && clientWorld != null) {
         float clientCameraYPosition = (float)clientCamera.getY();
         float seaLevel = clientWorld.getSeaLevel();
         float yFactor = Mth.clamp(MathUtil.mapRange(seaLevel - 32.0F, seaLevel + 32.0F, 1.0F, 0.0F, clientCameraYPosition), 0.0F, 1.0F);
         float undergroundnessValue = this.undergroundness.get(tickDelta);
         float skyLight = this.currentSkyLight.get(tickDelta);
         return Mth.lerp(yFactor, 1.0F - undergroundnessValue, skyLight / 16.0F);
      } else {
         return 0.0F;
      }
   }

   @NotNull
   public FogManager.FogSettings getFogSettings(float tickDelta, float viewDistance) {
      FogConfig fogConfig = FogConfig.getInstance();
      float fogStart = this.fogStart.get(tickDelta) * this.currentStartMultiplier.get(tickDelta);
      float fogEnd = this.fogEnd.get(tickDelta) * this.currentEndMultiplier.get(tickDelta);
      float fogRed = this.fogColorRed.get(tickDelta);
      float fogGreen = this.fogColorGreen.get(tickDelta);
      float fogBlue = this.fogColorBlue.get(tickDelta);
      float[] sunriseSunsetAdjustedFogColors = this.blendFogColorWithSunriseSunsetColors(Minecraft.getInstance(), fogRed, fogGreen, fogBlue, tickDelta);
      fogRed = sunriseSunsetAdjustedFogColors[0];
      fogGreen = sunriseSunsetAdjustedFogColors[1];
      fogBlue = sunriseSunsetAdjustedFogColors[2];
      float darknessFogColorMultiplier = 1.0F - this.darkness.get(tickDelta);
      fogRed *= darknessFogColorMultiplier;
      fogGreen *= darknessFogColorMultiplier;
      fogBlue *= darknessFogColorMultiplier;
      float undergroundness = this.undergroundness.get(tickDelta);
      float undergroundFogMultiplier = 1.0F - undergroundness * fogConfig.undergroundFogMultiplier;
      fogStart *= undergroundFogMultiplier;
      fogEnd *= undergroundFogMultiplier;
      float rainFogMultiplier = 1.0F - Math.clamp(this.raininess.get(tickDelta) - undergroundness, 0.0F, 1.0F) * fogConfig.rainFogMultiplier;
      fogStart *= rainFogMultiplier;
      fogEnd *= Math.clamp(rainFogMultiplier, 0.5F, 1.0F);
      fogRed *= rainFogMultiplier;
      fogGreen *= rainFogMultiplier;
      fogBlue *= rainFogMultiplier;
      return new FogManager.FogSettings(fogStart * viewDistance, fogEnd * viewDistance, fogRed, fogGreen, fogBlue);
   }

   private float[] blendFogColorWithSunriseSunsetColors(@NotNull Minecraft client, float red, float green, float blue, float tickDelta) {
      if (FogConfig.getInstance().enableSunFogColorInfluence && client.level != null) {
         float skyAngle = client.level.getTimeOfDay(tickDelta);
         boolean isSunset;
         Vec3 sunColor;
         if (client.level.effects() instanceof OverworldEffects) {
            float cosAngle = Mth.cos(skyAngle * (float) (Math.PI * 2));
            isSunset = cosAngle >= -0.4F && cosAngle <= 0.4F;
            float g = Math.max(cosAngle, 0.0F) / 0.4F * 0.5F + 0.5F;
            float h = 1.0F - (1.0F - Mth.sin(g * (float) Math.PI)) * 0.99F;
            h *= h;
            int color = (Mth.floor(h * 255.0F) & 0xFF) << 24
               | (Mth.floor((g * 0.3F + 0.7F) * 255.0F) & 0xFF) << 16
               | (Mth.floor((g * g * 0.7F + 0.2F) * 255.0F) & 0xFF) << 8
               | Mth.floor(51.0F) & 0xFF;
            sunColor = Vec3.fromRGB24(color);
         } else {
            isSunset = false;
            sunColor = Vec3.ZERO;
         }

         if (isSunset) {
            float cosAngle = Mth.cos(skyAngle * (float) (Math.PI * 2));
            float blendIntensity = 1.0F - Math.abs(cosAngle) / 0.4F;
            blendIntensity = Mth.clamp(blendIntensity * blendIntensity * (3.0F - 2.0F * blendIntensity), 0.0F, 1.0F);
            if (blendIntensity > 0.0F) {
               float sunR = (float)sunColor.x;
               float sunG = (float)sunColor.y;
               float sunB = (float)sunColor.z;
               red = Mth.lerp(blendIntensity * 0.7F, red, sunR);
               green = Mth.lerp(blendIntensity * 0.7F, green, sunG);
               blue = Mth.lerp(blendIntensity * 0.7F, blue, sunB);
            }
         }

         return new float[]{red, green, blue};
      } else {
         return new float[]{red, green, blue};
      }
   }

   public record FogSettings(double fogStart, double fogEnd, float fogRed, float fogGreen, float fogBlue) {
   }
}
