package com.raiiiden.packengine.client.armor;

import com.raiiiden.packengine.api.PackEngineArmorClientApi;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class SkinLayers {
   private static final Map<String, ArmorDefinition.SkinRegion> BONE_REGIONS = Map.ofEntries(
      Map.entry("bipedHead", ArmorDefinition.SkinRegion.HEAD),
      Map.entry("armorHead", ArmorDefinition.SkinRegion.HEAD),
      Map.entry("bipedBody", ArmorDefinition.SkinRegion.CHEST),
      Map.entry("armorBody", ArmorDefinition.SkinRegion.CHEST),
      Map.entry("bipedRightArm", ArmorDefinition.SkinRegion.CHEST),
      Map.entry("armorRightArm", ArmorDefinition.SkinRegion.CHEST),
      Map.entry("bipedLeftArm", ArmorDefinition.SkinRegion.CHEST),
      Map.entry("armorLeftArm", ArmorDefinition.SkinRegion.CHEST),
      Map.entry("bipedRightLeg", ArmorDefinition.SkinRegion.LEGS),
      Map.entry("armorRightLeg", ArmorDefinition.SkinRegion.LEGS),
      Map.entry("armorRightBoot", ArmorDefinition.SkinRegion.LEGS),
      Map.entry("bipedLeftLeg", ArmorDefinition.SkinRegion.LEGS),
      Map.entry("armorLeftLeg", ArmorDefinition.SkinRegion.LEGS),
      Map.entry("armorLeftBoot", ArmorDefinition.SkinRegion.LEGS)
   );
   private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private static final Map<Item, Set<ArmorDefinition.SkinRegion>> COVERAGE = new IdentityHashMap<>();
   private static final boolean[] SAVED = new boolean[6];

   private SkinLayers() {
   }

   public static void clearCache() {
      COVERAGE.clear();
   }

   public static void hide(Player player, PlayerModel<?> model) {
      SAVED[0] = model.hat.visible;
      SAVED[1] = model.jacket.visible;
      SAVED[2] = model.leftSleeve.visible;
      SAVED[3] = model.rightSleeve.visible;
      SAVED[4] = model.leftPants.visible;
      SAVED[5] = model.rightPants.visible;
      Set<ArmorDefinition.SkinRegion> hidden = EnumSet.noneOf(ArmorDefinition.SkinRegion.class);

      for (EquipmentSlot slot : ARMOR_SLOTS) {
         addHiddenBy(player.getItemBySlot(slot), hidden);
      }

      for (PackEngineArmorClientApi.WornStacks worn : PackEngineArmorClientApi.wornStacks()) {
         worn.collect(player, stack -> addHiddenBy(stack, hidden));
      }

      for (PackEngineArmorClientApi.SkinLayerRule rule : PackEngineArmorClientApi.skinLayerRules()) {
         rule.addHidden(player, hidden);
      }

      if (!hidden.isEmpty()) {
         if (hidden.contains(ArmorDefinition.SkinRegion.HEAD)) {
            model.hat.visible = false;
         }

         if (hidden.contains(ArmorDefinition.SkinRegion.CHEST)) {
            model.jacket.visible = false;
            model.leftSleeve.visible = false;
            model.rightSleeve.visible = false;
         }

         if (hidden.contains(ArmorDefinition.SkinRegion.LEGS)) {
            model.leftPants.visible = false;
            model.rightPants.visible = false;
         }
      }
   }

   public static void restore(PlayerModel<?> model) {
      model.hat.visible = SAVED[0];
      model.jacket.visible = SAVED[1];
      model.leftSleeve.visible = SAVED[2];
      model.rightSleeve.visible = SAVED[3];
      model.leftPants.visible = SAVED[4];
      model.rightPants.visible = SAVED[5];
   }

   private static void addHiddenBy(ItemStack stack, Set<ArmorDefinition.SkinRegion> out) {
      if (stack.getItem() instanceof PackEngineArmorItem armor) {
         Set<ArmorDefinition.SkinRegion> wanted = armor.definition().hideSkinLayer();
         if (!wanted.isEmpty()) {
            for (ArmorDefinition.SkinRegion region : coverage(armor)) {
               if (wanted.contains(region)) {
                  out.add(region);
               }
            }
         }
      }
   }

   private static Set<ArmorDefinition.SkinRegion> coverage(PackEngineArmorItem armor) {
      return COVERAGE.computeIfAbsent(armor, item -> {
         Set<ArmorDefinition.SkinRegion> regions = EnumSet.noneOf(ArmorDefinition.SkinRegion.class);
         GeoModel model = GeoAssets.model(armor.definition().model());
         if (model != null) {
            for (int root : model.roots()) {
               collect(model, root, null, regions);
            }
         }

         return regions;
      });
   }

   private static void collect(GeoModel model, int index, @Nullable ArmorDefinition.SkinRegion inherited, Set<ArmorDefinition.SkinRegion> regions) {
      GeoBone bone = model.bone(index);
      ArmorDefinition.SkinRegion region = BONE_REGIONS.getOrDefault(bone.name, inherited);
      if (region != null && bone.cubes.length > 0) {
         regions.add(region);
      }

      for (int child : bone.children()) {
         collect(model, child, region, regions);
      }
   }
}
