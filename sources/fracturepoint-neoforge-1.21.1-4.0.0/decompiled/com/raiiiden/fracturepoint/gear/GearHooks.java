package com.raiiiden.fracturepoint.gear;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.raiiiden.fracturepoint.init.FPItems;
import com.raiiiden.fracturepoint.item.BatteryItem;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.GearSlot;
import com.raiiiden.fracturepoint.workstation.WorkstationBlockEntity;
import com.raiiiden.packengine.api.PackEngineArmorApi;
import com.raiiiden.packengine.common.armor.ArmorBehavior;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.common.init.PackEngineItems;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICurio.SoundInfo;

public final class GearHooks {
   private GearHooks() {
   }

   public static void register() {
      PackEngineArmorApi.addBehavior(new GearHooks.Behavior());
   }

   public static void registerCurios() {
      for (PackEngineArmorItem item : PackEngineItems.getArmorItems()) {
         ArmorDefinition gear = Gear.of(item);
         if (gear != null && gear.wornInCurios()) {
            CuriosApi.registerCurio(item, new GearHooks.Curio(item, gear));
         }
      }
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      WorkstationBlockEntity.registerCapabilities(event);
      BatteryItem.registerCapabilities(event, (Item)FPItems.BATTERY.get());

      for (PackEngineArmorItem item : PackEngineItems.getArmorItems()) {
         ArmorDefinition gear = Gear.of(item);
         if (gear != null && gear.storage() != null) {
            event.registerItem(ItemHandler.ITEM, (stack, context) -> new GearStorage(stack, gear.storage()), new ItemLike[]{item});
         }
      }
   }

   private static final class Behavior implements ArmorBehavior {
      @Nullable
      public InteractionResultHolder<ItemStack> use(PackEngineArmorItem item, Level level, Player player, InteractionHand hand) {
         ArmorDefinition gear = Gear.of(item);
         if (gear == null) {
            return null;
         }

         ItemStack stack = player.getItemInHand(hand);
         ArmorDefinition.Storage storage = gear.storage();
         if (storage != null && storage.style() == ArmorDefinition.StorageStyle.BACKPACK && !player.isShiftKeyDown()) {
            if (!level.isClientSide) {
               GearMenus.open(player, stack);
            }

            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
         } else {
            return null;
         }
      }

      public boolean stackedOnOther(PackEngineArmorItem item, ItemStack stack, Slot slot, ClickAction action, Player player) {
         return Gear.of(item) != null && action == ClickAction.SECONDARY && GearInteractions.gearOntoSlot(stack, slot, player);
      }

      public boolean otherStackedOnMe(
         PackEngineArmorItem item, ItemStack stack, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess access
      ) {
         return Gear.of(item) != null
            && action == ClickAction.SECONDARY
            && slot.allowModification(player)
            && GearInteractions.cursorOntoGear(stack, carried, access, player);
      }

      public void appendHoverText(PackEngineArmorItem item, ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
         if (Gear.of(item) != null) {
            GearTooltips.appendGear(stack, tooltip);
         }
      }

      public Optional<TooltipComponent> tooltipImage(PackEngineArmorItem item, ItemStack stack) {
         return Gear.of(item) != null ? GearTooltips.image(stack) : Optional.empty();
      }

      public boolean canFitInsideContainerItems(PackEngineArmorItem item) {
         ArmorDefinition gear = Gear.of(item);
         return gear == null || gear.storage() == null;
      }
   }

   private record Curio(PackEngineArmorItem item, ArmorDefinition gear) implements ICurioItem {
      public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext context, ResourceLocation id, ItemStack stack) {
         Multimap<Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
         ArmorDefinition.Stats stats = this.gear.stats();
         if (stats.armor() != 0) {
            modifiers.put(Attributes.ARMOR, new AttributeModifier(id, stats.armor(), Operation.ADD_VALUE));
         }

         if (stats.toughness() != 0.0F) {
            modifiers.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, stats.toughness(), Operation.ADD_VALUE));
         }

         if (stats.knockbackResistance() != 0.0F) {
            modifiers.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, stats.knockbackResistance(), Operation.ADD_VALUE));
         }

         List<ArmorDefinition.Attribute> extras = stats.attributes();

         for (int i = 0; i < extras.size(); i++) {
            ArmorDefinition.Attribute extra = extras.get(i);
            Optional<Reference<Attribute>> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(extra.attribute());
            if (!attribute.isEmpty()) {
               modifiers.put(
                  attribute.get(),
                  new AttributeModifier(this.item.extraAttributeId(context.identifier() + context.index(), i), extra.amount(), extra.operation())
               );
            }
         }

         return modifiers;
      }

      public boolean canEquip(SlotContext context, ItemStack stack) {
         return this.gear.curios().contains(context.identifier());
      }

      public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
         return this.gear.slot() == GearSlot.NONE
            ? true
            : this.gear.storage() != null && this.gear.storage().style() == ArmorDefinition.StorageStyle.BACKPACK && context.entity().isShiftKeyDown();
      }

      public SoundInfo getEquipSound(SlotContext context, ItemStack stack) {
         return new SoundInfo((SoundEvent)((ArmorMaterial)this.item.getMaterial().value()).equipSound().value(), 1.0F, 1.0F);
      }
   }
}
