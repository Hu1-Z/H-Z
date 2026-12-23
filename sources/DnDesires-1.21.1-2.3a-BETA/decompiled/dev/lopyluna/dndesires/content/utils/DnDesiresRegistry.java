package dev.lopyluna.dndesires.content.utils;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.DataComponents;

public record DnDesiresRegistry(String modID) {
   public static final DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents("dndesires");
   public static final DeferredRegister<DamageType> DAMAGES = DeferredRegister.create(Registries.DAMAGE_TYPE, "dndesires");
   public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "dndesires");
   public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, "dndesires");
   public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "dndesires");
   public static final DeferredRegister<RecipeType<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_TYPE, "dndesires");
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "dndesires");
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "dndesires");
   public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "dndesires");
   public static final DeferredRegister<Level> DIMENSIONS = DeferredRegister.create(Registries.DIMENSION, "dndesires");

   public DataComponents components() {
      return DATA_COMPONENTS;
   }

   public DeferredRegister<CreativeModeTab> creativeTab() {
      return CREATIVE_MODE_TABS;
   }

   public DeferredRegister<DamageType> damages() {
      return DAMAGES;
   }

   public DeferredRegister<MobEffect> mobEffects() {
      return MOB_EFFECTS;
   }

   public DeferredRegister<ParticleType<?>> particles() {
      return PARTICLES;
   }

   public DeferredRegister<RecipeSerializer<?>> recipe_ser() {
      return RECIPE_SERIALIZERS;
   }

   public DeferredRegister<RecipeType<?>> recipes() {
      return RECIPES;
   }

   public DeferredRegister<MenuType<?>> menus() {
      return MENUS;
   }

   public DeferredRegister<SoundEvent> sounds() {
      return SOUNDS;
   }

   public DeferredRegister<Level> dimensions() {
      return DIMENSIONS;
   }

   public void register(IEventBus bus) {
      System.out.println("Registering DnDesires Data Components...");
      DATA_COMPONENTS.register(bus);
      System.out.println("Registering DnDesires Creative Tabs...");
      CREATIVE_MODE_TABS.register(bus);
      System.out.println("Registering DnDesires Damage Types...");
      DAMAGES.register(bus);
      System.out.println("Registering DnDesires Mob Effects...");
      MOB_EFFECTS.register(bus);
      System.out.println("Registering DnDesires Particles...");
      PARTICLES.register(bus);
      System.out.println("Registering DnDesires Recipes Serializers...");
      RECIPE_SERIALIZERS.register(bus);
      System.out.println("Registering DnDesires Recipes...");
      RECIPES.register(bus);
      System.out.println("Registering DnDesires Menus...");
      MENUS.register(bus);
      System.out.println("Registering DnDesires Sounds...");
      SOUNDS.register(bus);
      System.out.println("Registering DnDesires Dimensions...");
      DIMENSIONS.register(bus);
      System.out.println("Registering DnDesires Done");
   }
}
