package pigcart.particlerain.config;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import pigcart.particlerain.ParticleLoader;
import pigcart.particlerain.VersionUtil;
import pigcart.particlerain.config.gui.ConfigScreen;
import pigcart.particlerain.mixin.access.ParticleEngineAccessor;

public class ConfigResponders {
   public static List<String> getRegistryEntries(Registry<?> registry) {
      List<String> list = new ArrayList<>();
      registry.keySet().forEach(id -> list.add(id.toString()));
      VersionUtil.getTagIds(registry).forEach(tag -> list.add("#" + tag.location()));
      return list;
   }

   public static class ClearParticles implements Runnable {
      @Override
      public void run() {
         ((ParticleEngineAccessor)Minecraft.getInstance().particleEngine).callClearParticles();
      }
   }

   public static class DistanceInBlocks implements Function<Object, Component> {
      public Component apply(Object stringValue) {
         return Component.translatable("particlerain.distanceInblocks", new Object[]{stringValue});
      }
   }

   public static class ParticleIsBlock implements Function<Object, Boolean> {
      public Boolean apply(Object context) {
         ParticleData ctx = (ParticleData)context;
         return ctx.particleStyle == ParticleData.ParticleStyle.BLOCK_MODEL;
      }
   }

   public static class ParticleIsCustom implements Function<Object, Boolean> {
      public Boolean apply(Object context) {
         ParticleData ctx = (ParticleData)context;
         return ctx.particleStyle == ParticleData.ParticleStyle.CUSTOM;
      }
   }

   public static class ParticleIsRegistered implements Function<Object, Boolean> {
      public Boolean apply(Object context) {
         ParticleData ctx = (ParticleData)context;
         return ctx.particleStyle == ParticleData.ParticleStyle.REGISTERED;
      }
   }

   public static class ParticleNotCustom implements Function<Object, Boolean> {
      public Boolean apply(Object context) {
         ParticleData ctx = (ParticleData)context;
         return ctx.particleStyle != ParticleData.ParticleStyle.CUSTOM;
      }
   }

   public static class ParticleNotDefault implements Function<Object, Boolean> {
      public Boolean apply(Object context) {
         ParticleData ctx = (ParticleData)context;
         return !ParticleLoader.packParticles.containsKey(ctx.id);
      }
   }

   public static class ParticleNotRegistered implements Function<Object, Boolean> {
      public Boolean apply(Object context) {
         ParticleData ctx = (ParticleData)context;
         return ctx.particleStyle != ParticleData.ParticleStyle.REGISTERED;
      }
   }

   public static class ParticleUsesCustomTint implements Function<Object, Boolean> {
      public Boolean apply(Object context) {
         ParticleData ctx = (ParticleData)context;
         return ctx.tintType.equals(ParticleData.TintType.CUSTOM);
      }
   }

   public static class Percent implements Function<Object, Component> {
      public Component apply(Object value) {
         return Component.literal(NumberFormat.getPercentInstance().format(value));
      }
   }

   public static class PercentOrOff implements Function<Object, Component> {
      public Component apply(Object value) {
         return ((Number)value).floatValue() == 0.0F
            ? CommonComponents.OPTION_OFF.copy().withStyle(ChatFormatting.RED)
            : Component.literal(NumberFormat.getPercentInstance().format(value));
      }
   }

   public static class RefreshScreen implements Runnable {
      @Override
      public void run() {
         ((ConfigScreen)Minecraft.getInstance().screen).refresh();
      }
   }

   public static class ReloadResources implements Runnable {
      @Override
      public void run() {
         ConfigScreen.shouldReloadResources = true;
      }
   }

   public static class SupplyBiomes implements Supplier<List<String>> {
      public List<String> get() {
         return Minecraft.getInstance().level == null
            ? List.of("[!] §e§l" + Component.translatable("particlerain.suggest").getString())
            : ConfigResponders.getRegistryEntries(VersionUtil.getRegistry(Registries.BIOME));
      }
   }

   public static class SupplyBlocks implements Supplier<List<String>> {
      public List<String> get() {
         return Minecraft.getInstance().level == null
            ? List.of("[!] §e§l" + Component.translatable("particlerain.suggest").getString())
            : ConfigResponders.getRegistryEntries(BuiltInRegistries.BLOCK);
      }
   }

   public static class SupplyParticleTypes implements Supplier<List<String>> {
      public List<String> get() {
         List<String> list = new ArrayList<>();

         for (Entry<ResourceKey<ParticleType<?>>, ParticleType<?>> entry : BuiltInRegistries.PARTICLE_TYPE.entrySet()) {
            if (entry.getValue() instanceof SimpleParticleType) {
               list.add(VersionUtil.getKeyId(entry.getKey()).toString());
            }
         }

         return list;
      }
   }

   public static class TimeInTicks implements Function<Object, Component> {
      public Component apply(Object stringValue) {
         try {
            int i = Integer.parseInt((String)stringValue);
            return Component.translatable("particlerain.timeInTicks", new Object[]{stringValue, i / 20.0F});
         } catch (NumberFormatException e) {
            return Component.literal((String)stringValue);
         }
      }
   }

   public static class ZeroIsAutomatic implements Function<Object, Component> {
      public Component apply(Object stringValue) {
         int value = Integer.parseInt((String)stringValue);
         return value == 0 ? Component.translatable("particlerain.auto") : Component.literal((String)stringValue);
      }
   }
}
