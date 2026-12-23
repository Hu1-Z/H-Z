package com.raiiiden.fracturepoint.plate;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;

public final class PlateCarrier {
   public static final TagKey<Item> PLATE_COMPATIBLE = TagKey.create(Registries.ITEM, FracturePoint.id("plate_compatible"));
   private static final String ROOT = "PlateData";
   private static final String FRONT = "FrontPlate";
   private static final String BACK = "BackPlate";

   private PlateCarrier() {
   }

   public static boolean isCarrier(ItemStack chest) {
      if (chest.isEmpty()) {
         return false;
      }

      ArmorDefinition gear = Gear.of(chest);
      return gear != null
         ? gear.plates() != null
         : chest.getItem() instanceof ArmorItem armor && armor.getType() == Type.CHESTPLATE && chest.is(PLATE_COMPATIBLE);
   }

   public static boolean hasSide(ItemStack chest, PlateCarrier.Side side) {
      if (!isCarrier(chest)) {
         return false;
      }

      ArmorDefinition armor = Gear.of(chest);
      if (armor == null) {
         return true;
      }

      ArmorDefinition.Plates plates = armor.plates();
      return side == PlateCarrier.Side.FRONT ? plates.front() : plates.back();
   }

   public static boolean acceptsTier(ItemStack chest, ResourceLocation tier) {
      ArmorDefinition armor = Gear.of(chest);
      if (armor == null) {
         return true;
      }

      ArmorDefinition.Plates plates = armor.plates();
      return plates == null || plates.acceptedTiers().isEmpty() || plates.acceptedTiers().contains(tier);
   }

   public static PlateData get(ItemStack chest, PlateCarrier.Side side) {
      CompoundTag tag = StackData.tag(chest);
      return tag != null && tag.getCompound("PlateData").contains(side.key()) ? PlateData.load(tag.getCompound("PlateData").getCompound(side.key())) : null;
   }

   public static boolean hasIntact(ItemStack chest, PlateCarrier.Side side) {
      PlateData plate = get(chest, side);
      return plate != null && !plate.isBroken();
   }

   public static void set(ItemStack chest, PlateCarrier.Side side, PlateData plate) {
      StackData.edit(chest, tag -> {
         CompoundTag root = tag.getCompound("PlateData");
         if (plate == null) {
            root.remove(side.key());
         } else {
            root.put(side.key(), plate.save());
         }

         if (root.isEmpty()) {
            tag.remove("PlateData");
         } else {
            tag.put("PlateData", root);
         }
      });
   }

   public static PlateCarrier.Side freeSide(ItemStack chest) {
      for (PlateCarrier.Side side : PlateCarrier.Side.values()) {
         if (hasSide(chest, side) && !hasIntact(chest, side)) {
            return side;
         }
      }

      return null;
   }

   public enum Side {
      FRONT,
      BACK;

      String key() {
         return this == FRONT ? "FrontPlate" : "BackPlate";
      }
   }
}
