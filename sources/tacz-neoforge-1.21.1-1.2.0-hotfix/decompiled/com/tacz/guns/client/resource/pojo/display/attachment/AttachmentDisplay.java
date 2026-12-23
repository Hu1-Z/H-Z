package com.tacz.guns.client.resource.pojo.display.attachment;

import com.google.common.collect.Maps;
import com.google.gson.annotations.SerializedName;
import com.tacz.guns.client.resource.pojo.display.IDisplay;
import com.tacz.guns.client.resource.pojo.display.LaserConfig;
import com.tacz.guns.client.resource.pojo.display.SoundData;
import com.tacz.guns.client.resource.pojo.display.gun.TextShow;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public class AttachmentDisplay implements IDisplay {
   @SerializedName("laser")
   private LaserConfig laserConfig;
   @SerializedName("slot")
   private ResourceLocation slotTextureLocation;
   @SerializedName("model")
   private ResourceLocation model;
   @SerializedName("texture")
   private ResourceLocation texture;
   @SerializedName("lod")
   @Nullable
   private AttachmentLod attachmentLod;
   @SerializedName("adapter")
   @Nullable
   private String adapterNodeName;
   @SerializedName("show_muzzle")
   private boolean showMuzzle = false;
   @SerializedName("show_mount")
   private boolean showMount = true;
   @SerializedName("muzzle_flash_offset")
   private float muzzleFlashOffset = 0.0F;
   @SerializedName("text_show")
   private Map<String, TextShow> textShows = Maps.newHashMap();
   @SerializedName("zoom")
   @Nullable
   private float[] zoom;
   @SerializedName("views")
   @Nullable
   private int[] views;
   @SerializedName("scope")
   private boolean isScope = false;
   @SerializedName("scope_lens")
   private ScopeLensConfig scopeLens = new ScopeLensConfig();
   @SerializedName("sight")
   private boolean isSight = false;
   @SerializedName("fov")
   private float fov = 70.0F;
   @SerializedName("views_fov")
   @Nullable
   private float[] viewsFov;
   @SerializedName("idle_scope_height_adjust")
   private float idleScopeHeightAdjust = 0.0F;
   @SerializedName("sounds")
   private Map<String, SoundData> sounds = Maps.newHashMap();
   @SerializedName("mode")
   private String variantMode = "replace";
   @SerializedName("mount_offset")
   @Nullable
   private Vector3f mountOffset;

   public ResourceLocation getSlotTextureLocation() {
      return this.slotTextureLocation;
   }

   public ResourceLocation getModel() {
      return this.model;
   }

   public ResourceLocation getTexture() {
      return this.texture;
   }

   @Nullable
   public AttachmentLod getAttachmentLod() {
      return this.attachmentLod;
   }

   @Nullable
   public String getAdapterNodeName() {
      return this.adapterNodeName;
   }

   public boolean isShowMuzzle() {
      return this.showMuzzle;
   }

   public boolean isShowMount() {
      return this.showMount;
   }

   public float getMuzzleFlashOffset() {
      return this.muzzleFlashOffset;
   }

   public Map<String, TextShow> getTextShows() {
      return this.textShows;
   }

   @Nullable
   public float[] getZoom() {
      return this.zoom;
   }

   @Nullable
   public int[] getViews() {
      return this.views;
   }

   public boolean isScope() {
      return this.isScope;
   }

   public ScopeLensConfig getScopeLens() {
      return this.scopeLens;
   }

   public boolean isSight() {
      return this.isSight;
   }

   public float getFov() {
      return this.fov;
   }

   @Nullable
   public float[] getViewsFov() {
      return this.viewsFov;
   }

   public float getIdleScopeHeightAdjust() {
      return this.idleScopeHeightAdjust;
   }

   public Map<String, SoundData> getSounds() {
      return this.sounds;
   }

   public String getVariantMode() {
      return this.variantMode == null ? "replace" : this.variantMode;
   }

   @Nullable
   public Vector3f getMountOffset() {
      return this.mountOffset;
   }

   @Nullable
   public LaserConfig getLaserConfig() {
      return this.laserConfig;
   }

   @Override
   public void init() {
      if (this.scopeLens == null) {
         this.scopeLens = new ScopeLensConfig();
      }

      this.scopeLens.init();
      if (!Float.isFinite(this.muzzleFlashOffset) || this.muzzleFlashOffset < 0.0F) {
         this.muzzleFlashOffset = 0.0F;
      }

      if (this.slotTextureLocation != null) {
         this.slotTextureLocation = converter.idToFile(this.slotTextureLocation);
      }

      if (this.texture != null) {
         this.texture = converter.idToFile(this.texture);
      }

      if (this.attachmentLod != null && this.attachmentLod.modelTexture != null) {
         this.attachmentLod.modelTexture = converter.idToFile(this.attachmentLod.modelTexture);
      }
   }
}
