package com.macatmovie.livingwind.client.access;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public interface WindParticleAccess {
   void livingwind$setParticleType(@Nullable ResourceLocation var1);

   void livingwind$setScorchfulStormDust(boolean var1);

   boolean livingwind$isScorchfulStormDust();

   @Nullable
   ResourceLocation livingwind$getParticleType();

   double livingwind$getPositionX();

   double livingwind$getPositionY();

   double livingwind$getPositionZ();

   double livingwind$getVelocityX();

   double livingwind$getVelocityZ();

   boolean livingwind$isOnGround();

   void livingwind$setHorizontalVelocity(double var1, double var3);

   void livingwind$setSkylandsSourceAnchored(boolean var1);

   boolean livingwind$isSkylandsSourceAnchored();

   int livingwind$getLastShelteredTick();

   int livingwind$getLastShelteredX();

   int livingwind$getLastShelteredY();

   int livingwind$getLastShelteredZ();

   void livingwind$rememberSheltered(int var1, int var2, int var3, int var4);

   float livingwind$cachedExposure(int var1, double var2, double var4, double var6);

   void livingwind$storeExposure(int var1, double var2, double var4, double var6, float var8);

   float livingwind$easeExposure(float var1, int var2);
}
