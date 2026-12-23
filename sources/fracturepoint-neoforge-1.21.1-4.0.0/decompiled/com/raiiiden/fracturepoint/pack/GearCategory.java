package com.raiiiden.fracturepoint.pack;

import java.util.List;
import java.util.Locale;

public enum GearCategory {
   HELMET(GearSlot.HEAD, RenderPart.HEAD, List.of(), 3, 3.0F, 0.1F, 440),
   HEADGEAR(GearSlot.HEAD, RenderPart.HEAD, List.of(), 1, 3.0F, 0.1F, 308),
   MASK(GearSlot.HEAD, RenderPart.HEAD, List.of("mask"), 1, 3.0F, 0.1F, 308),
   CHESTPLATE(GearSlot.CHEST, RenderPart.CHEST, List.of(), 8, 3.0F, 0.1F, 640),
   VEST(GearSlot.CHEST, RenderPart.CHEST, List.of(), 6, 2.0F, 0.0F, 560),
   UNIFORM(GearSlot.NONE, RenderPart.BODY, List.of("uniform"), 1, 3.0F, 0.1F, 480),
   LEGGINGS(GearSlot.LEGS, RenderPart.LEGS, List.of(), 6, 3.0F, 0.1F, 600),
   BOOTS(GearSlot.FEET, RenderPart.FEET, List.of(), 3, 3.0F, 0.1F, 520),
   SHOULDERPADS(GearSlot.NONE, RenderPart.CHEST, List.of("shoulderpads"), 4, 3.0F, 0.1F, 544),
   BACKPACK(GearSlot.CHEST, RenderPart.CHEST, List.of("backpack", "back"), 1, 0.0F, 0.0F, 512),
   BELT(GearSlot.NONE, RenderPart.LEGS, List.of("belt"), 1, 0.0F, 0.0F, 375),
   GLOVES(GearSlot.NONE, RenderPart.CHEST, List.of("hands"), 1, 0.0F, 0.0F, 325),
   ACCESSORY(GearSlot.NONE, RenderPart.CHEST, List.of(), 0, 0.0F, 0.0F, 0);

   public final GearSlot slot;
   public final RenderPart renderAs;
   public final List<String> curios;
   public final int armor;
   public final float toughness;
   public final float knockbackResistance;
   public final int durability;

   GearCategory(GearSlot slot, RenderPart renderAs, List<String> curios, int armor, float toughness, float knockbackResistance, int durability) {
      this.slot = slot;
      this.renderAs = renderAs;
      this.curios = curios;
      this.armor = armor;
      this.toughness = toughness;
      this.knockbackResistance = knockbackResistance;
      this.durability = durability;
   }

   public String translationKey() {
      return "category.fracturepoint." + this.name().toLowerCase(Locale.ROOT);
   }
}
