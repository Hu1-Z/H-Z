package com.raiiiden.packengine.pack.definition;

import com.raiiiden.packengine.common.item.ItemType;
import com.raiiiden.packengine.common.item.UseMode;
import com.raiiiden.packengine.common.item.UseOrder;
import com.raiiiden.packengine.common.item.UseRequirements;
import com.raiiiden.packengine.event.AnimationEvent;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public record ItemDefinition(
   String id,
   String displayName,
   String translationKey,
   List<String> lore,
   List<String> loreTranslationKeys,
   ItemType type,
   int stackSize,
   ResourceLocation model,
   ResourceLocation texture,
   ResourceLocation animation,
   float[] firstPersonOffset,
   String cameraBone,
   boolean hideSecondSkinLayer,
   boolean flipArms,
   String idleAnimation,
   String useAnimation,
   String equipAnimation,
   String unequipAnimation,
   boolean useReturnsToEquip,
   UseMode useMode,
   int uses,
   List<String> useAnimations,
   List<Integer> useDurations,
   UseOrder useOrder,
   List<String> idleAnimations,
   List<String> equipAnimations,
   List<Integer> equipDurations,
   List<String> unequipAnimations,
   List<Integer> unequipDurations,
   List<AnimationEvent> useEvents,
   List<AnimationEvent> equipEvents,
   List<AnimationEvent> unequipEvents,
   int consumeTick,
   int cooldown,
   String cooldownGroup,
   ResourceLocation resultItem,
   int resultCount,
   boolean consumeInCreative,
   boolean alwaysUse,
   UseRequirements requirements,
   int duration,
   int equipDuration,
   int unequipDuration,
   Map<String, ResourceLocation> sounds,
   Map<String, ExtraAnimation> extraAnimations,
   ResourceLocation icon,
   ResourceLocation heldIcon,
   ResourceLocation thirdPersonAnimation,
   List<String> followHead,
   BakedIcon bakedIcon,
   AutoThirdPerson autoThirdPerson,
   MeleeDefinition melee,
   boolean viewBobbing
) {
   public ItemDefinition(
      String id,
      String displayName,
      String translationKey,
      List<String> lore,
      List<String> loreTranslationKeys,
      ItemType type,
      int stackSize,
      ResourceLocation model,
      ResourceLocation texture,
      ResourceLocation animation,
      float[] firstPersonOffset,
      String cameraBone,
      boolean hideSecondSkinLayer,
      boolean flipArms,
      String idleAnimation,
      String useAnimation,
      String equipAnimation,
      String unequipAnimation,
      boolean useReturnsToEquip,
      UseMode useMode,
      int uses,
      List<String> useAnimations,
      List<Integer> useDurations,
      UseOrder useOrder,
      List<String> idleAnimations,
      List<String> equipAnimations,
      List<Integer> equipDurations,
      List<String> unequipAnimations,
      List<Integer> unequipDurations,
      List<AnimationEvent> useEvents,
      List<AnimationEvent> equipEvents,
      List<AnimationEvent> unequipEvents,
      int consumeTick,
      int cooldown,
      String cooldownGroup,
      ResourceLocation resultItem,
      int resultCount,
      boolean consumeInCreative,
      boolean alwaysUse,
      UseRequirements requirements,
      int duration,
      int equipDuration,
      int unequipDuration,
      Map<String, ResourceLocation> sounds,
      Map<String, ExtraAnimation> extraAnimations,
      ResourceLocation icon,
      ResourceLocation heldIcon,
      ResourceLocation thirdPersonAnimation,
      List<String> followHead,
      BakedIcon bakedIcon,
      AutoThirdPerson autoThirdPerson,
      MeleeDefinition melee
   ) {
      this(
         id,
         displayName,
         translationKey,
         lore,
         loreTranslationKeys,
         type,
         stackSize,
         model,
         texture,
         animation,
         firstPersonOffset,
         cameraBone,
         hideSecondSkinLayer,
         flipArms,
         idleAnimation,
         useAnimation,
         equipAnimation,
         unequipAnimation,
         useReturnsToEquip,
         useMode,
         uses,
         useAnimations,
         useDurations,
         useOrder,
         idleAnimations,
         equipAnimations,
         equipDurations,
         unequipAnimations,
         unequipDurations,
         useEvents,
         equipEvents,
         unequipEvents,
         consumeTick,
         cooldown,
         cooldownGroup,
         resultItem,
         resultCount,
         consumeInCreative,
         alwaysUse,
         requirements,
         duration,
         equipDuration,
         unequipDuration,
         sounds,
         extraAnimations,
         icon,
         heldIcon,
         thirdPersonAnimation,
         followHead,
         bakedIcon,
         autoThirdPerson,
         melee,
         true
      );
   }

   public ItemDefinition(
      String id,
      String displayName,
      String translationKey,
      List<String> lore,
      List<String> loreTranslationKeys,
      ItemType type,
      int stackSize,
      ResourceLocation model,
      ResourceLocation texture,
      ResourceLocation animation,
      float[] firstPersonOffset,
      String cameraBone,
      boolean hideSecondSkinLayer,
      boolean flipArms,
      String idleAnimation,
      String useAnimation,
      String equipAnimation,
      String unequipAnimation,
      boolean useReturnsToEquip,
      UseMode useMode,
      int uses,
      List<String> useAnimations,
      List<Integer> useDurations,
      UseOrder useOrder,
      List<String> idleAnimations,
      List<String> equipAnimations,
      List<Integer> equipDurations,
      List<String> unequipAnimations,
      List<Integer> unequipDurations,
      List<AnimationEvent> useEvents,
      List<AnimationEvent> equipEvents,
      List<AnimationEvent> unequipEvents,
      int consumeTick,
      int cooldown,
      String cooldownGroup,
      ResourceLocation resultItem,
      int resultCount,
      boolean consumeInCreative,
      boolean alwaysUse,
      UseRequirements requirements,
      int duration,
      int equipDuration,
      int unequipDuration,
      Map<String, ResourceLocation> sounds,
      Map<String, ExtraAnimation> extraAnimations,
      ResourceLocation icon,
      ResourceLocation heldIcon,
      ResourceLocation thirdPersonAnimation,
      List<String> followHead,
      BakedIcon bakedIcon,
      AutoThirdPerson autoThirdPerson
   ) {
      this(
         id,
         displayName,
         translationKey,
         lore,
         loreTranslationKeys,
         type,
         stackSize,
         model,
         texture,
         animation,
         firstPersonOffset,
         cameraBone,
         hideSecondSkinLayer,
         flipArms,
         idleAnimation,
         useAnimation,
         equipAnimation,
         unequipAnimation,
         useReturnsToEquip,
         useMode,
         uses,
         useAnimations,
         useDurations,
         useOrder,
         idleAnimations,
         equipAnimations,
         equipDurations,
         unequipAnimations,
         unequipDurations,
         useEvents,
         equipEvents,
         unequipEvents,
         consumeTick,
         cooldown,
         cooldownGroup,
         resultItem,
         resultCount,
         consumeInCreative,
         alwaysUse,
         requirements,
         duration,
         equipDuration,
         unequipDuration,
         sounds,
         extraAnimations,
         icon,
         heldIcon,
         thirdPersonAnimation,
         followHead,
         bakedIcon,
         autoThirdPerson,
         null
      );
   }

   public ItemDefinition(
      String id,
      String displayName,
      String translationKey,
      List<String> lore,
      List<String> loreTranslationKeys,
      ItemType type,
      int stackSize,
      ResourceLocation model,
      ResourceLocation texture,
      ResourceLocation animation,
      float[] firstPersonOffset,
      String cameraBone,
      boolean hideSecondSkinLayer,
      boolean flipArms,
      String idleAnimation,
      String useAnimation,
      String equipAnimation,
      String unequipAnimation,
      boolean useReturnsToEquip,
      UseMode useMode,
      int uses,
      List<String> useAnimations,
      List<Integer> useDurations,
      UseOrder useOrder,
      List<String> idleAnimations,
      List<String> equipAnimations,
      List<Integer> equipDurations,
      List<String> unequipAnimations,
      List<Integer> unequipDurations,
      List<AnimationEvent> useEvents,
      List<AnimationEvent> equipEvents,
      List<AnimationEvent> unequipEvents,
      int consumeTick,
      int cooldown,
      String cooldownGroup,
      ResourceLocation resultItem,
      int resultCount,
      boolean consumeInCreative,
      boolean alwaysUse,
      UseRequirements requirements,
      int duration,
      int equipDuration,
      int unequipDuration,
      Map<String, ResourceLocation> sounds,
      Map<String, ExtraAnimation> extraAnimations,
      ResourceLocation icon,
      ResourceLocation heldIcon,
      ResourceLocation thirdPersonAnimation,
      List<String> followHead,
      BakedIcon bakedIcon
   ) {
      this(
         id,
         displayName,
         translationKey,
         lore,
         loreTranslationKeys,
         type,
         stackSize,
         model,
         texture,
         animation,
         firstPersonOffset,
         cameraBone,
         hideSecondSkinLayer,
         flipArms,
         idleAnimation,
         useAnimation,
         equipAnimation,
         unequipAnimation,
         useReturnsToEquip,
         useMode,
         uses,
         useAnimations,
         useDurations,
         useOrder,
         idleAnimations,
         equipAnimations,
         equipDurations,
         unequipAnimations,
         unequipDurations,
         useEvents,
         equipEvents,
         unequipEvents,
         consumeTick,
         cooldown,
         cooldownGroup,
         resultItem,
         resultCount,
         consumeInCreative,
         alwaysUse,
         requirements,
         duration,
         equipDuration,
         unequipDuration,
         sounds,
         extraAnimations,
         icon,
         heldIcon,
         thirdPersonAnimation,
         followHead,
         bakedIcon,
         null,
         null
      );
   }

   public ExtraAnimation extraAnimation(String name) {
      return name != null && this.extraAnimations != null ? this.extraAnimations.get(name.toLowerCase(Locale.ROOT)) : null;
   }

   public List<AnimationEvent> useEffects() {
      return this.useEvents;
   }

   public boolean hasFirstPersonOffset() {
      return this.firstPersonOffset != null && this.firstPersonOffset.length == 3
         ? this.firstPersonOffset[0] != 0.0F || this.firstPersonOffset[1] != 0.0F || this.firstPersonOffset[2] != 0.0F
         : false;
   }

   public boolean hasCameraBone() {
      return this.cameraBone != null && !this.cameraBone.isBlank();
   }

   public ResourceLocation sound(String animationKey) {
      return this.sounds == null ? null : this.sounds.get(animationKey);
   }

   public int useAnimationCount() {
      return this.useAnimations == null ? 0 : this.useAnimations.size();
   }

   public int durationFor(int index) {
      return this.useDurations != null && index >= 0 && index < this.useDurations.size() ? this.useDurations.get(index) : this.duration;
   }

   public int animationIndexFor(int damage, int count) {
      if (count <= 1) {
         return count - 1;
      }

      int totalUses = Math.max(count, this.uses);
      int perAnim = Math.max(1, (int)Math.ceil((double)totalUses / count));
      int spent = this.useMode == UseMode.MULTIPLE ? Math.max(0, damage) : 0;
      return Math.min(spent / perAnim, count - 1);
   }

   public String idleAnimationFor(int damage) {
      return this.elementFor(this.idleAnimations, damage, this.idleAnimation);
   }

   public String equipAnimationFor(int damage) {
      return this.elementFor(this.equipAnimations, damage, this.equipAnimation);
   }

   public String unequipAnimationFor(int damage) {
      return this.elementFor(this.unequipAnimations, damage, this.unequipAnimation);
   }

   public int equipDurationFor(int damage) {
      return this.elementFor(this.equipDurations, damage, this.equipDuration);
   }

   public int unequipDurationFor(int damage) {
      return this.elementFor(this.unequipDurations, damage, this.unequipDuration);
   }

   public int stageIndexIn(List<?> list, int damage) {
      return this.animationIndexFor(damage, list == null ? 0 : list.size());
   }

   private <T> T elementFor(List<T> list, int damage, T fallback) {
      int index = this.stageIndexIn(list, damage);
      return index < 0 ? fallback : list.get(index);
   }
}
