package com.tacz.guns.resource.pojo.data.attachment;

import com.google.gson.annotations.SerializedName;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class EffectData {
   @SerializedName("id")
   @Nullable
   private ResourceLocation effectId;
   @SerializedName("time")
   private int time = 0;
   @SerializedName("amplifier")
   private int amplifier = 0;
   @SerializedName("hide_particles")
   private boolean hideParticles = false;

   @Nullable
   public ResourceLocation getEffectId() {
      return this.effectId;
   }

   public int getTime() {
      return this.time;
   }

   public int getAmplifier() {
      return this.amplifier;
   }

   public boolean isHideParticles() {
      return this.hideParticles;
   }
}
