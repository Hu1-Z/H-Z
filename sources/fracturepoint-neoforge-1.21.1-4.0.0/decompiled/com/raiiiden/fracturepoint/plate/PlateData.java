package com.raiiiden.fracturepoint.plate;

import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.PlateMaterial;
import com.raiiiden.fracturepoint.pack.PlateTier;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public record PlateData(ResourceLocation tier, ResourceLocation material, float durability, float maxDurability, ResourceLocation item) {
   public PlateTier tierDefinition() {
      return PackContent.tier(this.tier);
   }

   public PlateMaterial materialDefinition() {
      return PackContent.material(this.material);
   }

   public boolean isBroken() {
      return this.durability <= 0.0F;
   }

   public float integrity() {
      return this.maxDurability <= 0.0F ? 0.0F : this.durability / this.maxDurability;
   }

   public PlateData withDurability(float value) {
      return new PlateData(this.tier, this.material, Math.max(0.0F, Math.min(value, this.maxDurability)), this.maxDurability, this.item);
   }

   public float reduction(float damage) {
      PlateTier definition = this.tierDefinition();
      if (definition != null && !this.isBroken()) {
         float protection = definition.protectionAgainst(damage);
         return this.integrity() >= 0.05F ? protection : protection * 0.2F;
      } else {
         return 0.0F;
      }
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.putString("Tier", this.tier.toString());
      tag.putString("Material", this.material.toString());
      tag.putFloat("CurrentDurability", this.durability);
      tag.putFloat("MaxDurability", this.maxDurability);
      if (this.item != null) {
         tag.putString("Item", this.item.toString());
      }

      return tag;
   }

   public static PlateData load(CompoundTag tag) {
      ResourceLocation tier = legacyId(tag.getString("Tier"));
      ResourceLocation material = legacyId(tag.getString("Material"));
      ResourceLocation item = tag.contains("Item") ? ResourceLocation.tryParse(tag.getString("Item")) : null;
      if (item == null) {
         item = PlateActions.itemFor(tier, material);
      }

      return new PlateData(tier, material, tag.getFloat("CurrentDurability"), tag.getFloat("MaxDurability"), item);
   }

   private static ResourceLocation legacyId(String raw) {
      String lower = raw.toLowerCase(Locale.ROOT);
      ResourceLocation parsed = lower.indexOf(58) >= 0 ? ResourceLocation.tryParse(lower) : null;
      return parsed != null ? parsed : ResourceLocation.fromNamespaceAndPath("fracturepoint", lower.isEmpty() ? "level_iii" : lower);
   }
}
