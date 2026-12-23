package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.geckolib.ModGeckolibAxeItem;
import com.tryken.trydeas_meleez.geckolib.ModGeckolibShovelItem;
import com.tryken.trydeas_meleez.geckolib.ModGeckolibSwordItem;
import com.tryken.trydeas_meleez.util.ModToolTiers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModWeaponsGeckolib {
   public static final DeferredRegister<Item> GECKOLIB_WEAPONS = DeferredRegister.createItems("trydeas_meleez");
   public static final DeferredHolder<Item, Item> FIREFIGHTER_AXE = GECKOLIB_WEAPONS.register(
      "firefighter_axe",
      () -> new ModGeckolibAxeItem(
         ModToolTiers.FIREFIGHTER_AXE,
         0.0F,
         -3.1F,
         new Properties(),
         "trydeas_meleez:geo/firefighter_axe.geo.json",
         "trydeas_meleez:textures/item/firefighter_axe.png",
         "trydeas_meleez:animations/firefighter_axe.json"
      )
   );
   public static final DeferredHolder<Item, Item> LUMBERJACK_AXE = GECKOLIB_WEAPONS.register(
      "lumberjack_axe",
      () -> new ModGeckolibAxeItem(
         ModToolTiers.LUMBERJACK_AXE,
         0.0F,
         -3.2F,
         new Properties(),
         "trydeas_meleez:geo/lumberjack_axe.geo.json",
         "trydeas_meleez:textures/item/lumberjack_axe.png",
         "trydeas_meleez:animations/lumberjack_axe.json"
      )
   );
   public static final DeferredHolder<Item, Item> SCYTHE = GECKOLIB_WEAPONS.register(
      "scythe",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.SCYTHE,
         0,
         -3.1F,
         new Properties(),
         "trydeas_meleez:geo/scythe.geo.json",
         "trydeas_meleez:textures/item/scythe.png",
         "trydeas_meleez:animations/scythe.json"
      )
   );
   public static final DeferredHolder<Item, Item> IMPROVISED_HALBERD = GECKOLIB_WEAPONS.register(
      "improvised_halberd",
      () -> new ModGeckolibAxeItem(
         ModToolTiers.IMPROVISED_HALBERD,
         0.0F,
         -3.2F,
         new Properties(),
         "trydeas_meleez:geo/improvised_halberd.geo.json",
         "trydeas_meleez:textures/item/improvised_halberd.png",
         "trydeas_meleez:animations/improvised_halberd.json"
      )
   );
   public static final DeferredHolder<Item, Item> MACUAHUITL = GECKOLIB_WEAPONS.register(
      "macuahuitl",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.MACUAHUITL,
         0,
         -2.6F,
         new Properties(),
         "trydeas_meleez:geo/macuahuitl.geo.json",
         "trydeas_meleez:textures/item/macuahuitl.png",
         "trydeas_meleez:animations/macuahuitl.json"
      )
   );
   public static final DeferredHolder<Item, Item> HANDSAW = GECKOLIB_WEAPONS.register(
      "handsaw",
      () -> new ModGeckolibAxeItem(
         ModToolTiers.HANDSAW,
         0.0F,
         -2.6F,
         new Properties(),
         "trydeas_meleez:geo/handsaw.geo.json",
         "trydeas_meleez:textures/item/handsaw.png",
         "trydeas_meleez:animations/handsaw.json"
      )
   );
   public static final DeferredHolder<Item, Item> BUTCHER_KNIFE = GECKOLIB_WEAPONS.register(
      "butcher_knife",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.BUTCHER_KNIFE,
         0,
         -2.3F,
         new Properties(),
         "trydeas_meleez:geo/butcher_knife.geo.json",
         "trydeas_meleez:textures/item/butcher_knife.png",
         "trydeas_meleez:animations/butcher_knife.json"
      )
   );
   public static final DeferredHolder<Item, Item> KATANA = GECKOLIB_WEAPONS.register(
      "katana",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.KATANA,
         0,
         -2.2F,
         new Properties(),
         "trydeas_meleez:geo/katana.geo.json",
         "trydeas_meleez:textures/item/katana.png",
         "trydeas_meleez:animations/katana.json"
      )
   );
   public static final DeferredHolder<Item, Item> HOCKEY_STICK = GECKOLIB_WEAPONS.register(
      "hockey_stick",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.HOCKEY_STICK,
         0,
         -2.3F,
         new Properties(),
         "trydeas_meleez:geo/hockey_stick.geo.json",
         "trydeas_meleez:textures/item/hockey_stick.png",
         "trydeas_meleez:animations/hockey_stick.json"
      )
   );
   public static final DeferredHolder<Item, Item> TACTICAL_SHOVEL = GECKOLIB_WEAPONS.register(
      "tactical_shovel",
      () -> new ModGeckolibShovelItem(
         ModToolTiers.TACTICAL_SHOVEL,
         0.0F,
         -2.9F,
         new Properties(),
         "trydeas_meleez:geo/tactical_shovel.geo.json",
         "trydeas_meleez:textures/item/tactical_shovel.png",
         "trydeas_meleez:animations/tactical_shovel.json"
      )
   );
   public static final DeferredHolder<Item, Item> TOMAHAWK = GECKOLIB_WEAPONS.register(
      "tomahawk", () -> new TomahawkItem(ModToolTiers.TOMAHAWK, 0.0F, -2.3F, new Properties())
   );
   public static final DeferredHolder<Item, Item> KUKRI = GECKOLIB_WEAPONS.register(
      "kukri",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.KUKRI,
         0,
         -2.6F,
         new Properties(),
         "trydeas_meleez:geo/kukri.geo.json",
         "trydeas_meleez:textures/item/kukri.png",
         "trydeas_meleez:animations/kukri.json"
      )
   );
   public static final DeferredHolder<Item, Item> KA_BAR = GECKOLIB_WEAPONS.register(
      "ka-bar",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.KA_BAR,
         0,
         -2.2F,
         new Properties(),
         "trydeas_meleez:geo/ka-bar.geo.json",
         "trydeas_meleez:textures/item/ka-bar.png",
         "trydeas_meleez:animations/ka-bar.json"
      )
   );
   public static final DeferredHolder<Item, Item> TACTICAL_KAMA = GECKOLIB_WEAPONS.register(
      "tactical_kama",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.TACTICAL_KAMA,
         0,
         -2.2F,
         new Properties(),
         "trydeas_meleez:geo/tactical_kama.geo.json",
         "trydeas_meleez:textures/item/tactical_kama.png",
         "trydeas_meleez:animations/tactical_kama.json"
      )
   );
   public static final DeferredHolder<Item, Item> FIRST_BLOOD = GECKOLIB_WEAPONS.register(
      "first_blood",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.FIRST_BLOOD,
         0,
         -2.2F,
         new Properties(),
         "trydeas_meleez:geo/first_blood.geo.json",
         "trydeas_meleez:textures/item/first_blood.png",
         "trydeas_meleez:animations/first_blood.json"
      )
   );
   public static final DeferredHolder<Item, Item> FIRST_BLOOD_2 = GECKOLIB_WEAPONS.register(
      "first_blood_2",
      () -> new ModGeckolibSwordItem(
         ModToolTiers.FIRST_BLOOD,
         0,
         -2.2F,
         new Properties(),
         "trydeas_meleez:geo/first_blood_2.geo.json",
         "trydeas_meleez:textures/item/first_blood_2.png",
         "trydeas_meleez:animations/first_blood_2.json"
      )
   );
   public static final DeferredHolder<Item, Item> SAW = GECKOLIB_WEAPONS.register("saw", () -> new SawItem(ModToolTiers.SAW, 1.0F, -3.4F, new Properties()));

   public static void register(IEventBus eventBus) {
      GECKOLIB_WEAPONS.register(eventBus);
   }
}
