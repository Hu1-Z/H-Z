package com.concorddeco.compat;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

public final class GunMods {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String TACZ = "tacz";
   private static List<Class<?>> gunTypes;
   private static List<String> gunMods;

   private GunMods() {
   }

   private static List<Class<?>> gunTypes() {
      if (gunTypes == null) {
         List<Class<?>> found = new ArrayList<>();
         List<String> mods = new ArrayList<>();

         for (GunMods.Mod mod : GunMods.Mod.values()) {
            if (ModList.get().isLoaded(mod.id)) {
               try {
                  found.add(Class.forName(mod.gunType, false, GunMods.class.getClassLoader()));
                  mods.add(mod.id);
                  LOGGER.info("Weapon crates take guns from {}", mod.id);
               } catch (ClassNotFoundException | LinkageError e) {
                  LOGGER.warn("{} is loaded but has no {}; its guns go in weapon crates as plain items", mod.id, mod.gunType);
               }
            }
         }

         gunMods = List.copyOf(mods);
         gunTypes = List.copyOf(found);
      }

      return gunTypes;
   }

   public static boolean anyLoaded() {
      return !gunTypes().isEmpty();
   }

   public static boolean isGun(ItemStack stack) {
      return modOf(stack) != null;
   }

   public static boolean isTaczGun(ItemStack stack) {
      return "tacz".equals(modOf(stack));
   }

   @Nullable
   public static String modOf(ItemStack stack) {
      if (stack.isEmpty()) {
         return null;
      }

      List<Class<?>> types = gunTypes();

      for (int i = 0; i < types.size(); i++) {
         if (types.get(i).isInstance(stack.getItem())) {
            return gunMods.get(i);
         }
      }

      return null;
   }

   private enum Mod {
      TACZ("tacz", "com.tacz.guns.api.item.IGun"),
      SUPERB_WARFARE("superbwarfare", "com.atsuishio.superbwarfare.item.gun.GunItem");

      private final String id;
      private final String gunType;

      Mod(String id, String gunType) {
         this.id = id;
         this.gunType = gunType;
      }
   }
}
