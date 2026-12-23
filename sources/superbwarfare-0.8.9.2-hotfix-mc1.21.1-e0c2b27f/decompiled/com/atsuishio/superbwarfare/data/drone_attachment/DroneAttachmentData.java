package com.atsuishio.superbwarfare.data.drone_attachment;

import com.atsuishio.superbwarfare.data.IDBasedData;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import org.jetbrains.annotations.NotNull;

public class DroneAttachmentData implements IDBasedData<DroneAttachmentData> {
   @SerializedName("Item")
   public String itemID = "";
   @SerializedName("Entity")
   private String entity = "";
   @SerializedName("DisplayEntity")
   private String displayEntity = "";
   @SerializedName("DropEntity")
   private String dropEntity = "";
   @SerializedName("DropPosition")
   private float[] dropPosition = new float[]{0.0F, -0.09F, 0.0F};
   @SerializedName("Data")
   public JsonObject data;
   @SerializedName("DisplayData")
   private JsonObject displayData;
   @SerializedName("DropData")
   private JsonObject dropData;
   @SerializedName("Count")
   private int count = 1;
   @SerializedName("IsKamikaze")
   public boolean isKamikaze = true;
   @SerializedName("HitDamage")
   public float hitDamage = 0.0F;
   @SerializedName("ExplosionDamage")
   public float explosionDamage = 0.0F;
   @SerializedName("ExplosionRadius")
   public float explosionRadius = 0.0F;
   @SerializedName("Scale")
   private float[] scale = new float[]{1.0F, 1.0F, 1.0F};
   @SerializedName("Offset")
   private float[] offset = new float[]{0.0F, 0.0F, 0.0F};
   @SerializedName("Rotation")
   private float[] rotation = new float[]{0.0F, 0.0F, 0.0F};
   @SerializedName("XLength")
   public float xLength = 0.1F;
   @SerializedName("ZLength")
   public float zLength = 0.35F;
   @SerializedName("TickCount")
   public int tickCount = -1;

   public String displayEntity() {
      if (!this.entity.isEmpty()) {
         return this.entity;
      } else {
         return this.displayEntity.isEmpty() ? this.dropEntity : this.displayEntity;
      }
   }

   public String dropEntity() {
      if (!this.entity.isEmpty()) {
         return this.entity;
      } else {
         return this.dropEntity.isEmpty() ? this.displayEntity : this.dropEntity;
      }
   }

   public float[] dropPosition() {
      return this.dropPosition != null && this.dropPosition.length < 3 ? new float[]{0.0F, -0.09F, 0.0F} : this.dropPosition;
   }

   public JsonObject displayData() {
      if (this.data != null) {
         return this.data;
      } else {
         return this.displayData != null ? this.displayData : this.dropData;
      }
   }

   public JsonObject dropData() {
      if (this.data != null) {
         return this.data;
      } else {
         return this.dropData != null ? this.dropData : this.displayData;
      }
   }

   @NotNull
   @Override
   public String getId() {
      return this.itemID;
   }

   @Override
   public void setId(@NotNull String id) {
      this.itemID = id;
   }

   public int count() {
      return this.isKamikaze ? 1 : Math.max(1, this.count);
   }

   public float[] scale() {
      return this.scale != null && this.scale.length < 3 ? new float[]{1.0F, 1.0F, 1.0F} : this.scale;
   }

   public float[] offset() {
      return this.offset != null && this.offset.length < 3 ? new float[]{0.0F, 0.0F, 0.0F} : this.offset;
   }

   public float[] rotation() {
      return this.rotation != null && this.rotation.length < 3 ? new float[]{0.0F, 0.0F, 0.0F} : this.rotation;
   }
}
