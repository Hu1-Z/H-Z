package com.tacz.guns.resource.pojo;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

public class AttachmentVariantIndexPOJO {
   @SerializedName("name")
   private String name;
   @SerializedName("tooltip")
   @Nullable
   private String tooltip;
   @SerializedName("display")
   private ResourceLocation display;
   @SerializedName("data")
   private ResourceLocation data;
   @SerializedName("targets")
   private List<ResourceLocation> targets = new ArrayList<>();
   @SerializedName("target_tags")
   private List<ResourceLocation> targetTags = new ArrayList<>();
   @SerializedName("sort")
   private int sort;

   public String getName() {
      return this.name;
   }

   @Nullable
   public String getTooltip() {
      return this.tooltip;
   }

   public ResourceLocation getDisplay() {
      return this.display;
   }

   public ResourceLocation getData() {
      return this.data;
   }

   public List<ResourceLocation> getTargets() {
      return this.targets == null ? List.of() : this.targets;
   }

   public List<ResourceLocation> getTargetTags() {
      return this.targetTags == null ? List.of() : this.targetTags;
   }

   public int getSort() {
      return this.sort;
   }
}
