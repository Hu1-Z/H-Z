package com.raiiiden.fracturepoint.plate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.FracturePackLoader;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.PackIds;
import com.raiiiden.fracturepoint.pack.PlateMaterial;
import com.raiiiden.packengine.common.init.PackEngineItems;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.event.AnimationEvent;
import com.raiiiden.packengine.event.UseAction;
import com.raiiiden.packengine.event.UseActionRegistry;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PlateActions {
   public static final ResourceLocation INSERT = FracturePoint.id("insert_plate");
   public static final String DURABILITY = "PlateDurability";
   private static Map<Item, PlateActions.InsertPlate> byItem;
   private static Map<PlateActions.InsertPlate, Item> byAction;

   private PlateActions() {
   }

   public static void register() {
      UseActionRegistry.register(INSERT, PlateActions.InsertPlate::parse);
   }

   public static Component checkInsert(LivingEntity wearer, PlateActions.InsertPlate plate, ItemStack plateStack) {
      ItemStack chest = wearer.getItemBySlot(EquipmentSlot.CHEST);
      if (chest.isEmpty()) {
         return failure("missing_chestplate");
      }

      if (!PlateCarrier.isCarrier(chest)) {
         return failure("incompatible_chestplate");
      }

      if (!PlateCarrier.acceptsTier(chest, plate.tier())) {
         return failure("tier_not_accepted");
      }

      if (PlateCarrier.freeSide(chest) == null) {
         return failure("slots_full");
      }

      PlateMaterial material = PackContent.material(plate.material());
      return material != null && durability(plateStack, material) <= 0.0F ? failure("is_broken") : null;
   }

   private static Component failure(String key) {
      return Component.translatable("message.fracturepoint.plate." + key).withStyle(ChatFormatting.RED);
   }

   public static float durability(ItemStack plateStack, PlateMaterial material) {
      CompoundTag tag = StackData.tag(plateStack);
      return tag != null && tag.contains("PlateDurability") ? tag.getFloat("PlateDurability") : material.durability();
   }

   public static ItemStack stackFor(PlateData plate) {
      Item item = plate.item() == null ? null : (Item)BuiltInRegistries.ITEM.get(plate.item());
      if (item != null && item != Items.AIR) {
         ItemStack stack = new ItemStack(item);
         if (plate.durability() < plate.maxDurability()) {
            StackData.edit(stack, tag -> tag.putFloat("PlateDurability", plate.durability()));
         }

         return stack;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public static PlateActions.InsertPlate plateOf(ItemStack stack) {
      return stack.isEmpty() ? null : index().get(stack.getItem());
   }

   public static ResourceLocation itemFor(ResourceLocation tier, ResourceLocation material) {
      for (Entry<Item, PlateActions.InsertPlate> entry : index().entrySet()) {
         if (entry.getValue().tier().equals(tier) && entry.getValue().material().equals(material)) {
            return BuiltInRegistries.ITEM.getKey(entry.getKey());
         }
      }

      return null;
   }

   static Item itemFor(PlateActions.InsertPlate action) {
      index();
      return byAction.get(action);
   }

   private static synchronized Map<Item, PlateActions.InsertPlate> index() {
      if (byItem != null) {
         return byItem;
      }

      Map<Item, PlateActions.InsertPlate> items = new IdentityHashMap<>();
      Map<PlateActions.InsertPlate, Item> actions = new IdentityHashMap<>();

      for (PackEngineItem item : PackEngineItems.getPackItems()) {
         for (AnimationEvent event : item.getDefinition().useEvents()) {
            if (event.action() instanceof PlateActions.InsertPlate insert) {
               items.put(item, insert);
               actions.put(insert, item);
            }
         }
      }

      byAction = actions;
      byItem = items;
      return items;
   }

   public record InsertPlate(ResourceLocation tier, ResourceLocation material) implements UseAction {
      static PlateActions.InsertPlate parse(JsonObject json) {
         ResourceLocation tier = PackIds.reference(string(json, "tier"));
         ResourceLocation material = PackIds.reference(string(json, "material"));
         List<ResourceLocation> tiers = FracturePackLoader.tiersSoFar();
         if (!tiers.contains(tier)) {
            throw new IllegalArgumentException("unknown plate tier '" + tier + "' (known: " + tiers + ")");
         } else {
            List<ResourceLocation> materials = FracturePackLoader.materialsSoFar();
            if (!materials.contains(material)) {
               throw new IllegalArgumentException("unknown plate material '" + material + "' (known: " + materials + ")");
            } else {
               return new PlateActions.InsertPlate(tier, material);
            }
         }
      }

      private static String string(JsonObject json, String field) {
         JsonElement value = json.get(field);
         if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            return value.getAsString();
         } else {
            throw new IllegalArgumentException("'" + field + "' is required and must be a string");
         }
      }

      public void execute(Player user, LivingEntity target, ItemStack stack) {
         ItemStack chest = target.getItemBySlot(EquipmentSlot.CHEST);
         Component failure = PlateActions.checkInsert(target, this, stack);
         if (failure != null) {
            user.displayClientMessage(failure, true);
            this.refund(user, stack);
         } else {
            PlateCarrier.Side side = PlateCarrier.freeSide(chest);
            PlateMaterial definition = PackContent.material(this.material);
            float max = definition.durability();
            PlateCarrier.set(
               chest,
               side,
               new PlateData(
                  this.tier, this.material, PlateActions.durability(stack, definition), max, BuiltInRegistries.ITEM.getKey(PlateActions.itemFor(this))
               )
            );
            user.displayClientMessage(
               Component.translatable(
                     side == PlateCarrier.Side.FRONT ? "message.fracturepoint.plate.front_installed" : "message.fracturepoint.plate.back_installed"
                  )
                  .withStyle(ChatFormatting.GREEN),
               true
            );
         }
      }

      private void refund(Player user, ItemStack stack) {
         if (!user.getAbilities().instabuild) {
            Item item = PlateActions.itemFor(this);
            if (item != null) {
               ItemStack refund = new ItemStack(item);
               refund.applyComponents(stack.getComponentsPatch());
               if (!user.getInventory().add(refund)) {
                  user.drop(refund, false);
               }
            }
         }
      }
   }
}
