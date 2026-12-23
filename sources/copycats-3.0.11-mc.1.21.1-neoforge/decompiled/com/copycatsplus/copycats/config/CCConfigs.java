package com.copycatsplus.copycats.config;

import com.copycatsplus.copycats.config.neoforge.CCConfigsImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.createmod.catnip.config.ConfigBase;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import org.apache.commons.lang3.tuple.Pair;

public class CCConfigs {
   public static final Map<Type, ConfigBase> CONFIGS = new EnumMap<>(Type.class);
   protected static CClient client;
   protected static CCommon common;
   protected static CServer server;

   public static CClient client() {
      return client;
   }

   public static CCommon common() {
      return common;
   }

   public static CServer server() {
      return server;
   }

   public static <T> Supplier<T> safeGetter(Supplier<T> getter, T defaultValue) {
      return () -> {
         try {
            return getter.get();
         } catch (IllegalStateException | NullPointerException ex) {
            return defaultValue;
         }
      };
   }

   public static ConfigBase byType(Type type) {
      return CONFIGS.get(type);
   }

   public static <T extends ConfigBase> T register(Supplier<T> factory, Type side) {
      Pair<T, ModConfigSpec> specPair = new Builder().configure(builder -> {
         T configx = factory.get();
         configx.registerAll(builder);
         return configx;
      });
      T config = (T)specPair.getLeft();
      config.specification = (ModConfigSpec)specPair.getRight();
      CONFIGS.put(side, config);
      return config;
   }

   @ExpectPlatform
   @Transformed
   public static void register() {
      CCConfigsImpl.register();
   }
}
