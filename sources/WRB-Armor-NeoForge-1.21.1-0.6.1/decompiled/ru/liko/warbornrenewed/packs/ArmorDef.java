package ru.liko.warbornrenewed.packs;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class ArmorDef {
   @SerializedName("id")
   private String id;
   @SerializedName("type")
   private String type = "helmet";
   @SerializedName("model_id")
   private String modelId;
   @SerializedName("texture_id")
   private String textureId;
   @SerializedName("animation_id")
   private String animationId;
   @SerializedName("material")
   private String material;
   @SerializedName("name")
   private String name;
   @SerializedName("names")
   private Map<String, String> names;
   @SerializedName("defense")
   private int defense = 0;
   @SerializedName("toughness")
   private float toughness = 0.0F;
   @SerializedName("knockback_resistance")
   private float knockbackResistance = 0.0F;
   @SerializedName("durability")
   private int durability = 0;

   public String getId() {
      return this.id;
   }

   public String getType() {
      return this.type;
   }

   public void setId(String id) {
      this.id = id;
   }

   public String getModelId() {
      return this.modelId;
   }

   public void setModelId(String modelId) {
      this.modelId = modelId;
   }

   public String getTextureId() {
      return this.textureId;
   }

   public void setTextureId(String textureId) {
      this.textureId = textureId;
   }

   public String getAnimationId() {
      return this.animationId;
   }

   public void setAnimationId(String animationId) {
      this.animationId = animationId;
   }

   public String getMaterial() {
      return this.material;
   }

   public void setMaterial(String material) {
      this.material = material;
   }

   public String getName() {
      return this.name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public Map<String, String> getNames() {
      return this.names;
   }

   public void setNames(Map<String, String> names) {
      this.names = names;
   }

   public String getDisplayName(String locale) {
      if (this.names != null && locale != null) {
         String localized = this.names.get(locale.toLowerCase());
         if (localized != null && !localized.isEmpty()) {
            return localized;
         }
      }

      return this.name != null && !this.name.isEmpty() ? this.name : this.id;
   }

   public int getDefense() {
      return this.defense;
   }

   public void setDefense(int defense) {
      this.defense = defense;
   }

   public float getToughness() {
      return this.toughness;
   }

   public void setToughness(float toughness) {
      this.toughness = toughness;
   }

   public float getKnockbackResistance() {
      return this.knockbackResistance;
   }

   public void setKnockbackResistance(float knockbackResistance) {
      this.knockbackResistance = knockbackResistance;
   }

   public int getDurability() {
      return this.durability;
   }

   public void setDurability(int durability) {
      this.durability = durability;
   }
}
