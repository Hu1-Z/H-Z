package com.raiiiden.fracturepoint.pack;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public record ArmorDefinition(
   ItemInfo info,
   GearCategory category,
   GearSlot slot,
   List<String> curios,
   RenderPart renderAs,
   ResourceLocation model,
   ResourceLocation texture,
   ResourceLocation animation,
   String idleAnimation,
   ArmorDefinition.Stats stats,
   Boolean hideSkinLayer,
   List<String> hiddenBones,
   ArmorDefinition.Toggle toggle,
   ArmorDefinition.GoggleMount goggles,
   ArmorDefinition.Plates plates,
   ArmorDefinition.Storage storage,
   ArmorDefinition.Overlay overlay,
   List<ArmorDefinition.PatchSlot> patchSlots,
   ArmorDefinition.Respirator respirator,
   List<ArmorDefinition.AccessorySlot> accessories
) {
   public ResourceLocation registryName() {
      return this.info.registryName();
   }

   public boolean wornInCurios() {
      return !this.curios.isEmpty();
   }

   public record AccessorySlot(String id, String mountBone, Map<String, List<String>> accepts, String requires) {
      public Set<String> bones() {
         Set<String> bones = new LinkedHashSet<>();
         this.accepts.values().forEach(bones::addAll);
         return bones;
      }
   }

   public record Attribute(ResourceLocation attribute, double amount, Operation operation) {
   }

   public record GoggleMount(
      String mountBone,
      float[] offset,
      float[] rotation,
      List<String> showBones,
      List<String> hideBones,
      float[] flipRotation,
      List<String> accepts,
      TubeGlow tubeGlow
   ) {
   }

   public record Overlay(ResourceLocation texture, boolean hideWhenOpen, float opacity, boolean glass, int tint, float tintStrength) {
   }

   public record PatchSlot(String id, String bone, float[] offset, float[] rotation, float width, float height) {
   }

   public record Plates(boolean front, boolean back, List<ResourceLocation> acceptedTiers) {
   }

   public record Respirator(List<ResourceLocation> blocksEffects, List<String> filterBones, int capacity) {
   }

   public record Stats(
      int armor,
      float toughness,
      float knockbackResistance,
      int durability,
      int enchantability,
      String repairIngredient,
      ResourceLocation equipSound,
      boolean fireResistant,
      List<ArmorDefinition.Attribute> attributes
   ) {
   }

   public record Storage(ArmorDefinition.StorageStyle style, int[] slotsPerTier, int maxStack, boolean ammoSource) {
      public int slots(int tier) {
         return this.slotsPerTier[Math.max(0, Math.min(tier, this.slotsPerTier.length) - 1)];
      }

      public int maxTier() {
         return this.slotsPerTier.length;
      }

      public int capacity() {
         return this.slotsPerTier[this.slotsPerTier.length - 1];
      }
   }

   public enum StorageStyle {
      POUCH,
      BACKPACK;
   }

   public record Toggle(
      String openAnimation,
      String closedAnimation,
      int toggleTick,
      ResourceLocation openSound,
      ResourceLocation closeSound,
      boolean disablesVisionWhenOpen,
      ResourceLocation handItem,
      String handOpenAnimation,
      String handCloseAnimation
   ) {
   }
}
