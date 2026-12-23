package net.mcreator.createstuffadditions.item;

import com.google.common.collect.Iterables;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.mcreator.createstuffadditions.procedures.LocalizationHandlerProcedure;
import net.mcreator.createstuffadditions.procedures.SlimeBootsTickEventProcedure;
import net.mcreator.createstuffadditions.procedures.SlimeHelmetTickEventProcedure;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(bus = Bus.MOD)
public abstract class SlimeItem extends ArmorItem {
   public static Holder<ArmorMaterial> ARMOR_MATERIAL = null;

   @SubscribeEvent
   public static void registerArmorMaterial(RegisterEvent event) {
      event.register(
         Registries.ARMOR_MATERIAL,
         registerHelper -> {
            ArmorMaterial armorMaterial = new ArmorMaterial(
               (Map)Util.make(new EnumMap(Type.class), map -> {
                  map.put(Type.BOOTS, 2);
                  map.put(Type.LEGGINGS, 5);
                  map.put(Type.CHESTPLATE, 6);
                  map.put(Type.HELMET, 2);
                  map.put(Type.BODY, 6);
               }),
               9,
               DeferredHolder.create(Registries.SOUND_EVENT, ResourceLocation.parse("block.slime_block.place")),
               () -> Ingredient.of(new ItemStack[]{new ItemStack(Items.SLIME_BALL)}),
               List.of(new Layer(ResourceLocation.parse("create_sa:slime"))),
               0.0F,
               0.0F
            );
            registerHelper.register(ResourceLocation.parse("create_sa:slime"), armorMaterial);
            ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
         }
      );
   }

   public SlimeItem(Type type, Properties properties) {
      super(ARMOR_MATERIAL, type, properties);
   }

   public static class Boots extends SlimeItem {
      public Boots() {
         super(Type.BOOTS, new Properties().durability(Type.BOOTS.getDurability(5)));
      }

      @OnlyIn(Dist.CLIENT)
      public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
         super.appendHoverText(itemstack, context, list, flag);
         if (Screen.hasShiftDown()) {
            list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("§7", "§f") + ""));
            list.add(Component.literal(" "));
            list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.slime_boots.desc").getString(), 0));
         } else {
            list.add(Component.literal(Component.translatable("item_desc.holdshift").getString() + ""));
         }
      }

      public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
         super.inventoryTick(itemstack, world, entity, slot, selected);
         if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
            SlimeBootsTickEventProcedure.execute(world, entity);
         }
      }
   }

   public static class Helmet extends SlimeItem {
      public Helmet() {
         super(Type.HELMET, new Properties().durability(Type.HELMET.getDurability(5)));
      }

      @OnlyIn(Dist.CLIENT)
      public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
         super.appendHoverText(itemstack, context, list, flag);
         if (Screen.hasShiftDown()) {
            list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("§7", "§f") + ""));
            list.add(Component.literal(" "));
            list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.slime_helmet.desc").getString(), 0));
         } else {
            list.add(Component.literal(Component.translatable("item_desc.holdshift").getString() + ""));
         }
      }

      public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
         super.inventoryTick(itemstack, world, entity, slot, selected);
         if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
            SlimeHelmetTickEventProcedure.execute(world, entity);
         }
      }
   }
}
