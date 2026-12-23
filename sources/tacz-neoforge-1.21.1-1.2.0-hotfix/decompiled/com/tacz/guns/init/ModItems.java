package com.tacz.guns.init;

import com.tacz.guns.api.item.gun.GunItemManager;
import com.tacz.guns.item.AmmoBoxItem;
import com.tacz.guns.item.AmmoItem;
import com.tacz.guns.item.AmmoStorageBlockItem;
import com.tacz.guns.item.AttachmentItem;
import com.tacz.guns.item.DefaultTableItem;
import com.tacz.guns.item.GunPegboardItem;
import com.tacz.guns.item.GunSmithTableItem;
import com.tacz.guns.item.ModernKineticGunItem;
import com.tacz.guns.item.TargetMinecartItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

@EventBusSubscriber(bus = Bus.MOD)
public class ModItems {
   public static final Items ITEMS = DeferredRegister.createItems("tacz");
   public static DeferredItem<ModernKineticGunItem> MODERN_KINETIC_GUN = ITEMS.register("modern_kinetic_gun", ModernKineticGunItem::new);
   public static DeferredItem<Item> AMMO = ITEMS.register("ammo", AmmoItem::new);
   public static DeferredItem<AttachmentItem> ATTACHMENT = ITEMS.register("attachment", AttachmentItem::new);
   public static DeferredItem<GunSmithTableItem> GUN_SMITH_TABLE = ITEMS.register(
      "gun_smith_table", () -> new DefaultTableItem((Block)ModBlocks.GUN_SMITH_TABLE.get())
   );
   public static DeferredItem<GunSmithTableItem> WORKBENCH_111 = ITEMS.register(
      "workbench_a", () -> new GunSmithTableItem((Block)ModBlocks.WORKBENCH_111.get())
   );
   public static DeferredItem<GunSmithTableItem> WORKBENCH_211 = ITEMS.register(
      "workbench_b", () -> new GunSmithTableItem((Block)ModBlocks.WORKBENCH_211.get())
   );
   public static DeferredItem<GunSmithTableItem> WORKBENCH_121 = ITEMS.register(
      "workbench_c", () -> new GunSmithTableItem((Block)ModBlocks.WORKBENCH_121.get())
   );
   public static DeferredItem<Item> TARGET = ITEMS.register("target", () -> new BlockItem((Block)ModBlocks.TARGET.get(), new Properties()));
   public static DeferredItem<Item> STATUE = ITEMS.register("statue", () -> new BlockItem((Block)ModBlocks.STATUE.get(), new Properties()));
   public static DeferredItem<Item> GUN_PEGBOARD = ITEMS.register(
      "gun_pegboard", () -> new GunPegboardItem((Block)ModBlocks.GUN_PEGBOARD.get(), new Properties())
   );
   public static DeferredItem<Item> GLOW_GUN_PEGBOARD = ITEMS.register(
      "glow_gun_pegboard", () -> new GunPegboardItem((Block)ModBlocks.GLOW_GUN_PEGBOARD.get(), new Properties())
   );
   public static DeferredItem<Item> AMMO_STORAGE = ITEMS.register("ammo_storage", () -> new AmmoStorageBlockItem((Block)ModBlocks.AMMO_STORAGE.get()));
   public static DeferredItem<Item> AMMO_STORAGE_GOLD = ITEMS.register(
      "ammo_storage_gold", () -> new AmmoStorageBlockItem((Block)ModBlocks.AMMO_STORAGE_GOLD.get())
   );
   public static DeferredItem<Item> AMMO_STORAGE_DIAMOND = ITEMS.register(
      "ammo_storage_diamond", () -> new AmmoStorageBlockItem((Block)ModBlocks.AMMO_STORAGE_DIAMOND.get())
   );
   public static DeferredItem<Item> GUN_DISPLAY_CASE = ITEMS.register(
      "gun_display_case", () -> new BlockItem((Block)ModBlocks.GUN_DISPLAY_CASE.get(), new Properties()) {
         public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("tooltip.tacz.gun_display_case").withStyle(ChatFormatting.GRAY));
         }
      }
   );
   public static DeferredItem<Item> AMMO_BOX = ITEMS.register("ammo_box", AmmoBoxItem::new);
   public static DeferredItem<Item> TARGET_MINECART = ITEMS.register("target_minecart", TargetMinecartItem::new);

   @SubscribeEvent
   public static void onItemRegister(RegisterEvent event) {
      if (event.getRegistryKey().equals(BuiltInRegistries.ITEM.key())) {
         GunItemManager.registerGunItem("modern_kinetic", MODERN_KINETIC_GUN);
      }
   }
}
