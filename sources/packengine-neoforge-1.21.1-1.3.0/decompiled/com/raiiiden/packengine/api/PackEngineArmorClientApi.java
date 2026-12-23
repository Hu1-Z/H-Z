package com.raiiiden.packengine.api;

import com.raiiiden.packengine.client.armor.ArmorRenderHook;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class PackEngineArmorClientApi {
   private static final List<ArmorRenderHook> RENDER_HOOKS = new CopyOnWriteArrayList<>();
   private static final List<PackEngineArmorClientApi.WornStacks> WORN_STACKS = new CopyOnWriteArrayList<>();
   private static final List<PackEngineArmorClientApi.SkinLayerRule> SKIN_LAYER_RULES = new CopyOnWriteArrayList<>();

   private PackEngineArmorClientApi() {
   }

   public static void addRenderHook(ArmorRenderHook hook) {
      RENDER_HOOKS.add(hook);
   }

   public static void addWornStacks(PackEngineArmorClientApi.WornStacks provider) {
      WORN_STACKS.add(provider);
   }

   public static void addSkinLayerRule(PackEngineArmorClientApi.SkinLayerRule rule) {
      SKIN_LAYER_RULES.add(rule);
   }

   public static List<ArmorRenderHook> renderHooks() {
      return RENDER_HOOKS;
   }

   public static List<PackEngineArmorClientApi.WornStacks> wornStacks() {
      return WORN_STACKS;
   }

   public static List<PackEngineArmorClientApi.SkinLayerRule> skinLayerRules() {
      return SKIN_LAYER_RULES;
   }

   @FunctionalInterface
   public interface SkinLayerRule {
      void addHidden(Player var1, Set<ArmorDefinition.SkinRegion> var2);
   }

   @FunctionalInterface
   public interface WornStacks {
      void collect(LivingEntity var1, Consumer<ItemStack> var2);
   }
}
