package com.alcatrazescapee.primalwinter.mixin.client;

import com.alcatrazescapee.primalwinter.client.PrimalWinterAmbience;
import com.alcatrazescapee.primalwinter.client.ReloadableLevelRenderer;
import com.alcatrazescapee.primalwinter.platform.XPlatform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements ReloadableLevelRenderer {
   @Shadow
   @Final
   private static ResourceLocation SNOW_LOCATION;
   @Shadow
   private ClientLevel level;
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   private int ticks;
   @Shadow
   private int rainSoundTime;
   @Shadow
   @Final
   private float[] rainSizeX;
   @Shadow
   @Final
   private float[] rainSizeZ;
   @Unique
   private int primalWinter$windSoundTime;
   @Unique
   private boolean primalWinter$isWinterDimension;

   @Override
   public void primalWinter$reload() {
      this.primalWinter$isWinterDimension = this.level != null && XPlatform.INSTANCE.config().isWinterDimension(this.level.dimension());
   }

   @Inject(method = "setLevel", at = @At("RETURN"))
   private void checkIfLevelIsWinter(@Nullable ClientLevel level, CallbackInfo ci) {
      this.primalWinter$reload();
   }

   @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
   private void renderFastSnow(LightTexture lightTexture, float partialTick, double srcCamX, double srcCamY, double srcCamZ, CallbackInfo ci) {
      if (this.primalWinter$isWinterDimension) {
         Tesselator tesselator = Tesselator.getInstance();
         Level level = this.minecraft.level;
         float camX = (float)srcCamX;
         float camY = (float)srcCamY;
         float camZ = (float)srcCamZ;
         int blockX = Mth.floor(camX);
         int blockY = Mth.floor(camY);
         int blockZ = Mth.floor(camZ);
         int particleAmount = XPlatform.INSTANCE.config().snowDensity.getAsInt();
         MutableBlockPos cursor = new MutableBlockPos();
         assert level != null;
         BufferBuilder buffer = null;
         boolean renderedAny = false;
         lightTexture.turnOnLightLayer();
         RenderSystem.disableCull();
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(Minecraft.useShaderTransparency());
         RenderSystem.setShader(GameRenderer::getParticleShader);

         for (int z = blockZ - particleAmount; z <= blockZ + particleAmount; z++) {
            for (int x = blockX - particleAmount; x <= blockX + particleAmount; x++) {
               int rainSizeIndex = (z - blockZ + 16) * 32 + x - blockX + 16;
               float rainSizeX = this.rainSizeX[rainSizeIndex] * 0.5F;
               float rainSizeZ = this.rainSizeZ[rainSizeIndex] * 0.5F;
               int y = level.getHeight(Types.MOTION_BLOCKING, x, z);
               int minY = blockY - particleAmount;
               int maxY = blockY + particleAmount;
               if (minY < y) {
                  minY = y;
               }

               if (maxY < y) {
                  maxY = y;
               }

               int targetY = Math.max(y, blockY);
               if (minY != maxY) {
                  if (!renderedAny) {
                     renderedAny = true;
                     RenderSystem.setShaderTexture(0, SNOW_LOCATION);
                     buffer = tesselator.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
                  }

                  RandomSource random = RandomSource.create(x * x * 3121L + x * 45238971L ^ z * z * 418711L + z * 13761L);
                  int tickOffset = this.ticks & 131071;
                  int posOffset = x * x * 3121 + x * 45238971 + z * z * 418711 + z * 13761 & 0xFF;
                  float textureV = -(tickOffset + posOffset + partialTick) / 32.0F * (3.0F + random.nextFloat()) % 32.0F;
                  double offsetX = x + 0.5 - camX;
                  double offsetZ = z + 0.5 - camZ;
                  float offsetXZ = (float)Math.sqrt(offsetX * offsetX + offsetZ * offsetZ) / particleAmount;
                  float alpha = (1.0F - offsetXZ * offsetXZ) * 0.5F + 0.5F;
                  cursor.set(x, targetY, z);
                  int packedLight = LevelRenderer.getLightColor(level, cursor);
                  int lightU = packedLight & 65535;
                  int lightV = packedLight >> 16 & 65535;
                  int brightLightU = (lightU * 3 + 240) / 4;
                  int brightLightV = (lightV * 3 + 240) / 4;
                  buffer.addVertex(x - camX - rainSizeX + 0.5F, maxY - camY, z - camZ - rainSizeZ + 0.5F)
                     .setUv(0.0F, minY * 0.25F + textureV)
                     .setColor(1.0F, 1.0F, 1.0F, alpha)
                     .setUv2(brightLightU, brightLightV);
                  buffer.addVertex(x - camX + rainSizeX + 0.5F, maxY - camY, z - camZ + rainSizeZ + 0.5F)
                     .setUv(1.0F, minY * 0.25F + textureV)
                     .setColor(1.0F, 1.0F, 1.0F, alpha)
                     .setUv2(brightLightU, brightLightV);
                  buffer.addVertex(x - camX + rainSizeX + 0.5F, minY - camY, z - camZ + rainSizeZ + 0.5F)
                     .setUv(1.0F, maxY * 0.25F + textureV)
                     .setColor(1.0F, 1.0F, 1.0F, alpha)
                     .setUv2(brightLightU, brightLightV);
                  buffer.addVertex(x - camX - rainSizeX + 0.5F, minY - camY, z - camZ - rainSizeZ + 0.5F)
                     .setUv(0.0F, maxY * 0.25F + textureV)
                     .setColor(1.0F, 1.0F, 1.0F, alpha)
                     .setUv2(brightLightU, brightLightV);
               }
            }
         }

         if (renderedAny) {
            BufferUploader.drawWithShader(buffer.buildOrThrow());
         }

         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         lightTexture.turnOffLightLayer();
         ci.cancel();
      }
   }

   @Inject(method = "tickRain", at = @At("HEAD"))
   private void addExtraSnowParticlesAndSounds(Camera camera, CallbackInfo ci) {
      if (this.primalWinter$isWinterDimension) {
         RandomSource random = RandomSource.create(this.ticks * 312987231L);
         ClientLevel level = this.minecraft.level;
         BlockPos origin = BlockPos.containing(camera.getPosition());
         int particleAmount = 100 / (this.minecraft.options.particles().get() == ParticleStatus.DECREASED ? 2 : 1);
         BlockPos pos = null;
         assert level != null;

         for (int iparticle = 0; iparticle < particleAmount; iparticle++) {
            int particleX = random.nextInt(21) - 10;
            int particleZ = random.nextInt(21) - 10;
            BlockPos particlePos = level.getHeightmapPos(Types.MOTION_BLOCKING, origin.offset(particleX, 0, particleZ));
            if (particlePos.getY() > level.getMinBuildHeight() && particlePos.getY() <= origin.getY() + 10 && particlePos.getY() >= origin.getY() - 10) {
               pos = particlePos.below();
               if (this.minecraft.options.particles().get() == ParticleStatus.MINIMAL) {
                  break;
               }

               BlockState state = level.getBlockState(pos);
               FluidState fluid = level.getFluidState(pos);
               double particleY = Math.max(
                  state.getCollisionShape(level, pos).max(Axis.Y, random.nextDouble(), random.nextDouble()), fluid.getHeight(level, pos)
               );
               ParticleOptions options = (ParticleOptions)(!fluid.is(FluidTags.LAVA) && !state.is(Blocks.MAGMA_BLOCK) && !CampfireBlock.isLitCampfire(state)
                  ? (ParticleOptions)PrimalWinterAmbience.SNOW.get()
                  : ParticleTypes.SMOKE);
               level.addParticle(options, pos.getX() + random.nextDouble(), pos.getY() + particleY, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
            }
         }

         if (pos != null && random.nextInt(3) < this.rainSoundTime++ && XPlatform.INSTANCE.config().snowSounds.getAsBoolean()) {
            this.rainSoundTime = 0;
            if (pos.getY() > origin.getY() + 1 && level.getHeightmapPos(Types.MOTION_BLOCKING, origin).getY() > Mth.floor(origin.getY())) {
               level.playLocalSound(pos, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.05F, 0.2F, false);
            } else {
               level.playLocalSound(pos, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.1F, 0.5F, false);
            }
         }

         if (this.primalWinter$windSoundTime-- < 0 && pos != null && XPlatform.INSTANCE.config().windSounds.getAsBoolean()) {
            int light = level.getBrightness(LightLayer.SKY, pos);
            if (light > 3) {
               float volumeModifier = 0.2F + (light - 3) * 0.01F;
               float pitchModifier = 0.7F;
               if (camera.getFluidInCamera() != FogType.NONE) {
                  pitchModifier = 0.3F;
               }

               this.primalWinter$windSoundTime = 60 + random.nextInt(30);
               this.level.playLocalSound(pos, PrimalWinterAmbience.WIND.get(), SoundSource.WEATHER, volumeModifier, pitchModifier, false);
            } else {
               this.primalWinter$windSoundTime += 5;
            }
         }
      }
   }
}
