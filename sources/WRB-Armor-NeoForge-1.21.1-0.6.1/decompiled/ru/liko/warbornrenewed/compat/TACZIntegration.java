package ru.liko.warbornrenewed.compat;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TACZIntegration {
   private static final Logger LOGGER = LoggerFactory.getLogger(TACZIntegration.class);
   public static final String TACZ_MOD_ID = "tacz";
   private static boolean initialized = false;
   private static Attribute taczBulletResistance = null;

   public static boolean isTACZLoaded() {
      return ModList.get().isLoaded("tacz");
   }

   public static void init() {
      if (!initialized) {
         initialized = true;
         if (!isTACZLoaded()) {
            LOGGER.info("TACZ mod not found, skipping TACZ integration");
         } else {
            try {
               ResourceLocation taczAttrId = ResourceLocation.fromNamespaceAndPath("tacz", "tacz.bullet_resistance");
               taczBulletResistance = (Attribute)BuiltInRegistries.ATTRIBUTE.get(taczAttrId);
               if (taczBulletResistance != null) {
                  LOGGER.info("Successfully integrated with TACZ bullet_resistance attribute");
               } else {
                  LOGGER.warn("TACZ mod found but bullet_resistance attribute not found in registry");
               }
            } catch (Exception e) {
               LOGGER.error("Failed to initialize TACZ integration", e);
            }
         }
      }
   }

   @Nullable
   public static Attribute getTACZBulletResistance() {
      if (!initialized) {
         init();
      }

      return taczBulletResistance;
   }

   public static boolean isIntegrationAvailable() {
      return getTACZBulletResistance() != null;
   }

   public static Supplier<Attribute> getTACZBulletResistanceSupplier() {
      return () -> {
         Attribute attr = getTACZBulletResistance();
         if (attr == null) {
            throw new IllegalStateException("TACZ bullet_resistance attribute is not available");
         } else {
            return attr;
         }
      };
   }
}
