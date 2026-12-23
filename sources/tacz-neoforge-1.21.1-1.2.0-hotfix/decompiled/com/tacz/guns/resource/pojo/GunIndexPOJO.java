package com.tacz.guns.resource.pojo;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

public class GunIndexPOJO {
   @SerializedName("name")
   private String name;
   @SerializedName("tooltip")
   @Nullable
   private String tooltip;
   @SerializedName("display")
   private ResourceLocation display;
   @SerializedName("data")
   private ResourceLocation data;
   @SerializedName("type")
   private String type;
   @SerializedName("item_type")
   private String itemType = "modern_kinetic";
   @SerializedName("sort")
   private int sort;
   @SerializedName("has_unload_ammo_script")
   private boolean hasUnloadAmmoScript;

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

   public String getType() {
      return this.type;
   }

   public String getItemType() {
      return this.itemType;
   }

   public int getSort() {
      return this.sort;
   }

   public boolean hasUnloadAmmoScript() {
      return this.hasUnloadAmmoScript;
   }
}
