package frontline.combat.fcp.init;

import frontline.combat.fcp.item.FcpMineItem;
import frontline.combat.fcp.item.varies.CamoNetItem;
import frontline.combat.fcp.item.varies.SprayItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
   public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(Registries.ITEM, "fcp");
   public static final DeferredHolder<Item, Item> TERRORIST_TAB_ICON = REGISTRY.register("terrorist_tab_icon", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> RUSSIAN_TAB_ICON = REGISTRY.register("russian_tab_icon", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> AMERICAN_TAB_ICON = REGISTRY.register("american_tab_icon", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> FC_TAB_ICON = REGISTRY.register("fc_tab_icon", () -> new Item(new Properties()));
   public static final DeferredHolder<Item, Item> DELICIOUS_SNACK = REGISTRY.register(
      "delicious_snack", () -> new Item(new Properties().food(ModFoods.DELICIOUS_SNACK))
   );
   public static final DeferredHolder<Item, Item> REDBULL = REGISTRY.register("redbull", () -> new Item(new Properties().food(ModFoods.REDBULL).stacksTo(1)));
   public static final DeferredHolder<Item, Item> MINE = REGISTRY.register("mine", FcpMineItem::new);
   public static final DeferredHolder<Item, Item> SPRAY = REGISTRY.register("spray", () -> new SprayItem());
   public static final DeferredHolder<Item, Item> CAMO_NET = REGISTRY.register("camo_net", () -> new CamoNetItem());
}
