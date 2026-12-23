package com.tacz.guns.client.resource.pojo.display.ammo;

import com.google.gson.annotations.SerializedName;
import com.tacz.guns.client.resource.pojo.display.IDisplay;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

public class AmmoDisplay implements IDisplay {
   @SerializedName("model")
   private ResourceLocation modelLocation;
   @SerializedName("texture")
   private ResourceLocation modelTexture;
   @Nullable
   @SerializedName("slot")
   private ResourceLocation slotTextureLocation;
   @Nullable
   @SerializedName("entity")
   private AmmoEntityDisplay ammoEntity;
   @Nullable
   @SerializedName("shell")
   private ShellDisplay shellDisplay;
   @Nullable
   @SerializedName("particle")
   private AmmoParticle particle;
   @Nullable
   @SerializedName("hit_surface_particles")
   private List<HitSurfaceParticle> hitSurfaceParticles;
   @Nullable
   @SerializedName("hit_block_particle_count")
   private Integer hitBlockParticleCount;
   @SerializedName("enable_bullet_hole")
   private boolean bulletHoleEnabled = true;
   @SerializedName("tracer_color")
   private String tracerColor = "0xFFFFFF";
   @Nullable
   @SerializedName("transform")
   private AmmoTransform transform;

   public ResourceLocation getModelLocation() {
      return this.modelLocation;
   }

   public ResourceLocation getModelTexture() {
      return this.modelTexture;
   }

   @Nullable
   public ResourceLocation getSlotTextureLocation() {
      return this.slotTextureLocation;
   }

   @Nullable
   public AmmoEntityDisplay getAmmoEntity() {
      return this.ammoEntity;
   }

   @Nullable
   public ShellDisplay getShellDisplay() {
      return this.shellDisplay;
   }

   @Nullable
   public AmmoParticle getParticle() {
      return this.particle;
   }

   @Nullable
   public List<HitSurfaceParticle> getHitSurfaceParticles() {
      return this.hitSurfaceParticles;
   }

   @Nullable
   public Integer getHitBlockParticleCount() {
      return this.hitBlockParticleCount;
   }

   public boolean isBulletHoleEnabled() {
      return this.bulletHoleEnabled;
   }

   public String getTracerColor() {
      return this.tracerColor;
   }

   @Nullable
   public AmmoTransform getTransform() {
      return this.transform;
   }

   @Override
   public void init() {
      if (this.modelTexture != null) {
         this.modelTexture = converter.idToFile(this.modelTexture);
      }

      if (this.slotTextureLocation != null) {
         this.slotTextureLocation = converter.idToFile(this.slotTextureLocation);
      }

      if (this.ammoEntity != null && this.ammoEntity.modelTexture != null) {
         this.ammoEntity.modelTexture = converter.idToFile(this.ammoEntity.modelTexture);
      }

      if (this.shellDisplay != null && this.shellDisplay.modelTexture != null) {
         this.shellDisplay.modelTexture = converter.idToFile(this.shellDisplay.modelTexture);
      }
   }
}
