package com.raiiiden.fracturepoint.pack;

import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.pack.definition.ArmorDefinition.Attribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Gear {
   private static final Map<Object, Optional<ArmorDefinition>> CACHE = Collections.synchronizedMap(new IdentityHashMap<>());

   private Gear() {
   }

   public static ArmorDefinition of(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? of(stack.getItem()) : null;
   }

   public static ArmorDefinition of(Item item) {
      return item instanceof PackEngineArmorItem armor ? of(armor.definition()) : null;
   }

   public static ArmorDefinition of(com.raiiiden.packengine.pack.definition.ArmorDefinition definition) {
      return definition == null ? null : CACHE.computeIfAbsent(definition, key -> Optional.ofNullable(build(definition))).orElse(null);
   }

   public static boolean is(ItemStack stack) {
      return of(stack) != null;
   }

   private static ArmorDefinition build(com.raiiiden.packengine.pack.definition.ArmorDefinition def) {
      GearSpec spec = (GearSpec)def.extension("fracturepoint", GearSpec.class);
      if (spec == null) {
         return null;
      }

      ResourceLocation tab = def.creativeTab();
      ItemInfo info = new ItemInfo(
         def.namespace(),
         def.id(),
         ResourceLocation.fromNamespaceAndPath("packengine", def.registryPath()),
         def.displayName(),
         def.translationKey(),
         def.lore(),
         def.loreTranslationKeys(),
         def.icon(),
         tab == null ? "" : tab.getPath(),
         def.stackSize(),
         spec.recipe(),
         spec.tags()
      );
      List<ArmorDefinition.Attribute> attributes = new ArrayList<>();

      for (Attribute attribute : def.attributes()) {
         attributes.add(new ArmorDefinition.Attribute(attribute.attribute(), attribute.amount(), PackEngineArmorItem.operation(attribute.operation())));
      }

      ArmorDefinition.Stats stats = new ArmorDefinition.Stats(
         def.armor(),
         def.toughness(),
         def.knockbackResistance(),
         def.durability(),
         def.enchantability(),
         def.repairIngredient(),
         def.equipSound(),
         def.fireResistant(),
         List.copyOf(attributes)
      );
      return new ArmorDefinition(
         info,
         spec.category(),
         GearSlot.valueOf(def.slot().name()),
         spec.curios(),
         RenderPart.valueOf(def.renderAs().name()),
         def.model(),
         def.texture(),
         def.animation(),
         def.idleAnimation(),
         stats,
         def.hideSkinLayer().isEmpty() ? null : Boolean.TRUE,
         def.hiddenBones(),
         toggle(spec.toggle(), def.animation() != null),
         spec.goggles(),
         spec.plates(),
         spec.storage(),
         spec.overlay(),
         spec.patchSlots(),
         spec.respirator(),
         spec.accessories()
      );
   }

   private static ArmorDefinition.Toggle toggle(ArmorDefinition.Toggle toggle, boolean animated) {
      if (toggle == null) {
         return null;
      }

      String open = animated ? (toggle.openAnimation().isBlank() ? "helmet_open" : toggle.openAnimation()) : "";
      String closed = animated ? (toggle.closedAnimation().isBlank() ? "helmet_closed" : toggle.closedAnimation()) : "";
      return new ArmorDefinition.Toggle(
         open,
         closed,
         toggle.toggleTick(),
         toggle.openSound(),
         toggle.closeSound(),
         toggle.disablesVisionWhenOpen(),
         toggle.handItem(),
         toggle.handOpenAnimation(),
         toggle.handCloseAnimation()
      );
   }
}
