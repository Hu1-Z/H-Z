package com.tacz.guns.resource.pojo;

import com.google.gson.annotations.SerializedName;
import com.tacz.guns.api.item.attachment.AttachmentType;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

public class AttachmentIndexPOJO {
   @SerializedName("name")
   private String name;
   @SerializedName("tooltip")
   @Nullable
   private String tooltip;
   @SerializedName("builtin_attachment")
   private boolean builtinAttachment = false;
   @SerializedName("display")
   private ResourceLocation display;
   @SerializedName("data")
   private ResourceLocation data;
   @SerializedName("type")
   private AttachmentType type;
   @SerializedName("sort")
   private int sort;
   @SerializedName("hidden")
   private boolean hidden = false;

   public String getName() {
      return this.name;
   }

   @Nullable
   public String getTooltip() {
      return this.tooltip;
   }

   public boolean isBuiltinAttachment() {
      return this.builtinAttachment;
   }

   public ResourceLocation getDisplay() {
      return this.display;
   }

   public ResourceLocation getData() {
      return this.data;
   }

   public AttachmentType getType() {
      return this.type;
   }

   public boolean isHidden() {
      return this.hidden;
   }

   public int getSort() {
      return this.sort;
   }
}
