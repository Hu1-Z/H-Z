package com.raiiiden.packengine.common.armor;

import com.raiiiden.packengine.api.PackEngineArmorApi;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Builder;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.level.Level;

public class PackEngineArmorItem extends ArmorItem {
   private final ArmorDefinition definition;
   private ItemAttributeModifiers modifiers;

   public PackEngineArmorItem(ArmorDefinition definition) {
      this(definition, buildProperties(definition));
   }

   public PackEngineArmorItem(ArmorDefinition definition, Properties properties) {
      super(PackEngineArmorMaterial.of(definition), definition.slot().armorType, properties);
      this.definition = definition;
   }

   public static Properties buildProperties(ArmorDefinition definition) {
      Properties properties = new Properties();
      if (definition.durability() > 0) {
         properties.durability(definition.durability());
      } else {
         properties.stacksTo(definition.stackSize());
      }

      if (definition.fireResistant()) {
         properties.fireResistant();
      }

      return properties;
   }

   public ArmorDefinition definition() {
      return this.definition;
   }

   public EquipmentSlot getEquipmentSlot() {
      return this.definition.slot() == ArmorDefinition.Slot.NONE ? EquipmentSlot.MAINHAND : super.getEquipmentSlot();
   }

   public Component getName(ItemStack stack) {
      return this.definition.translationKey().isBlank()
         ? Component.literal(this.definition.displayName())
         : Component.translatable(this.definition.translationKey());
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, tooltip, flag);

      for (String line : this.definition.lore()) {
         tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
      }

      for (String key : this.definition.loreTranslationKeys()) {
         tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
      }

      for (ArmorBehavior behavior : PackEngineArmorApi.behaviors()) {
         behavior.appendHoverText(this, stack, context, tooltip, flag);
      }
   }

   public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
      for (ArmorBehavior behavior : PackEngineArmorApi.behaviors()) {
         Optional<TooltipComponent> image = behavior.tooltipImage(this, stack);
         if (image.isPresent()) {
            return image;
         }
      }

      return Optional.empty();
   }

   public boolean canFitInsideContainerItems() {
      for (ArmorBehavior behavior : PackEngineArmorApi.behaviors()) {
         if (!behavior.canFitInsideContainerItems(this)) {
            return false;
         }
      }

      return true;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      for (ArmorBehavior behavior : PackEngineArmorApi.behaviors()) {
         InteractionResultHolder<ItemStack> result = behavior.use(this, level, player, hand);
         if (result != null) {
            return result;
         }
      }

      return this.definition.slot() == ArmorDefinition.Slot.NONE ? InteractionResultHolder.pass(player.getItemInHand(hand)) : super.use(level, player, hand);
   }

   public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
      for (ArmorBehavior behavior : PackEngineArmorApi.behaviors()) {
         if (behavior.stackedOnOther(this, stack, slot, action, player)) {
            return true;
         }
      }

      return false;
   }

   public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess access) {
      for (ArmorBehavior behavior : PackEngineArmorApi.behaviors()) {
         if (behavior.otherStackedOnMe(this, stack, carried, slot, action, player, access)) {
            return true;
         }
      }

      return false;
   }

   public ItemAttributeModifiers getDefaultAttributeModifiers() {
      if (this.definition.slot() == ArmorDefinition.Slot.NONE) {
         return ItemAttributeModifiers.EMPTY;
      }

      if (this.modifiers == null) {
         EquipmentSlot slot = this.definition.slot().equipmentSlot;
         Builder builder = ItemAttributeModifiers.builder();

         for (Entry entry : super.getDefaultAttributeModifiers().modifiers()) {
            builder.add(entry.attribute(), entry.modifier(), entry.slot());
         }

         List<ArmorDefinition.Attribute> extras = this.definition.attributes();

         for (int i = 0; i < extras.size(); i++) {
            ArmorDefinition.Attribute extra = extras.get(i);
            Optional<Reference<Attribute>> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(extra.attribute());
            if (!attribute.isEmpty()) {
               builder.add(
                  (Holder)attribute.get(),
                  new AttributeModifier(this.extraAttributeId(slot.getName(), i), extra.amount(), operation(extra.operation())),
                  EquipmentSlotGroup.bySlot(slot)
               );
            }
         }

         this.modifiers = builder.build();
      }

      return this.modifiers;
   }

   public ResourceLocation extraAttributeId(String slotKey, int index) {
      return ResourceLocation.fromNamespaceAndPath(
         this.definition.namespace(), "armor/" + this.definition.id() + "/" + slotKey.toLowerCase(Locale.ROOT) + "/" + index
      );
   }

   public static Operation operation(ArmorDefinition.Operation operation) {
      return switch (operation) {
         case ADD -> Operation.ADD_VALUE;
         case MULTIPLY_BASE -> Operation.ADD_MULTIPLIED_BASE;
         case MULTIPLY_TOTAL -> Operation.ADD_MULTIPLIED_TOTAL;
      };
   }
}
