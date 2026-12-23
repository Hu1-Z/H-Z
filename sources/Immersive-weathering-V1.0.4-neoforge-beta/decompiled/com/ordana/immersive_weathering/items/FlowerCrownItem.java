package com.ordana.immersive_weathering.items;

import com.ordana.immersive_weathering.reg.ModParticles;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FlowerCrownItem extends ArmorItem {
   private static final Map<String, FlowerCrownItem.SpecialType> SUPPORTERS_LIST = (Map<String, FlowerCrownItem.SpecialType>)Util.make(() -> {
      Map<String, FlowerCrownItem.SpecialType> map = new HashMap<>();
      map.put("ordana", new FlowerCrownItem.SpecialType("textures/models/armor/bee.png", 0.1F, ModParticles.FLOWER_BEE));
      map.put("bee", new FlowerCrownItem.SpecialType("textures/models/armor/bee.png", 0.1F, ModParticles.FLOWER_BEE));
      map.put("mehvahdjukaar", new FlowerCrownItem.SpecialType("textures/models/armor/jar.png", 0.11F, ModParticles.FLOWER_JAR));
      map.put("jar", new FlowerCrownItem.SpecialType("textures/models/armor/jar.png", 0.11F, ModParticles.FLOWER_JAR));
      map.put("bob", new FlowerCrownItem.SpecialType("textures/models/armor/bob.png", 0.12F, ModParticles.FLOWER_BOB));
      map.put("bobisnotaperson", new FlowerCrownItem.SpecialType("textures/models/armor/bob.png", 0.12F, ModParticles.FLOWER_BOB));
      map.put("asexual", new FlowerCrownItem.SpecialType("textures/models/armor/ace.png", 0.2F, ModParticles.FLOWER_ACE));
      map.put("ace", new FlowerCrownItem.SpecialType("textures/models/armor/ace.png", 0.2F, ModParticles.FLOWER_ACE));
      map.put("aromantic", new FlowerCrownItem.SpecialType("textures/models/armor/aro.png", 0.201F, ModParticles.FLOWER_ARO));
      map.put("aro", new FlowerCrownItem.SpecialType("textures/models/armor/aro.png", 0.201F, ModParticles.FLOWER_ARO));
      map.put("bisexual", new FlowerCrownItem.SpecialType("textures/models/armor/bi.png", 0.202F, ModParticles.FLOWER_BI));
      map.put("bi", new FlowerCrownItem.SpecialType("textures/models/armor/bi.png", 0.202F, ModParticles.FLOWER_BI));
      map.put("non-binary", new FlowerCrownItem.SpecialType("textures/models/armor/enby.png", 0.203F, ModParticles.FLOWER_ENBY));
      map.put("nb", new FlowerCrownItem.SpecialType("textures/models/armor/enby.png", 0.203F, ModParticles.FLOWER_ENBY));
      map.put("enby", new FlowerCrownItem.SpecialType("textures/models/armor/enby.png", 0.203F, ModParticles.FLOWER_ENBY));
      map.put("gay", new FlowerCrownItem.SpecialType("textures/models/armor/gay.png", 0.204F, ModParticles.FLOWER_GAY));
      map.put("mlm", new FlowerCrownItem.SpecialType("textures/models/armor/gay.png", 0.204F, ModParticles.FLOWER_GAY));
      map.put("lesbian", new FlowerCrownItem.SpecialType("textures/models/armor/lesbian.png", 0.205F, ModParticles.FLOWER_LESBIAN));
      map.put("wlw", new FlowerCrownItem.SpecialType("textures/models/armor/lesbian.png", 0.205F, ModParticles.FLOWER_LESBIAN));
      map.put("rainbow", new FlowerCrownItem.SpecialType("textures/models/armor/rainbow.png", 0.206F, ModParticles.FLOWER_RAINBOW));
      map.put("pride", new FlowerCrownItem.SpecialType("textures/models/armor/rainbow.png", 0.206F, ModParticles.FLOWER_RAINBOW));
      map.put("trans", new FlowerCrownItem.SpecialType("textures/models/armor/trans.png", 0.207F, ModParticles.FLOWER_TRANS));
      map.put("transgender", new FlowerCrownItem.SpecialType("textures/models/armor/trans.png", 0.207F, ModParticles.FLOWER_TRANS));
      map.put("pan", new FlowerCrownItem.SpecialType("textures/models/armor/pan.png", 0.208F, ModParticles.FLOWER_PAN));
      map.put("pansexual", new FlowerCrownItem.SpecialType("textures/models/armor/pan.png", 0.208F, ModParticles.FLOWER_PAN));
      map.put("intersex", new FlowerCrownItem.SpecialType("textures/models/armor/intersex.png", 0.209F, ModParticles.FLOWER_INTERSEX));
      map.put("genderqueer", new FlowerCrownItem.SpecialType("textures/models/armor/genderqueer.png", 0.21F, ModParticles.FLOWER_GENDERQUEER));
      map.put("genderfluid", new FlowerCrownItem.SpecialType("textures/models/armor/fluid.png", 0.211F, ModParticles.FLOWER_FLUID));
      map.put("fluid", new FlowerCrownItem.SpecialType("textures/models/armor/fluid.png", 0.211F, ModParticles.FLOWER_FLUID));
      map.put("flax", new FlowerCrownItem.SpecialType("textures/models/armor/flax.png", 0.3F, ModParticles.FLOWER_FLAX));
      map.put("neko", new FlowerCrownItem.SpecialType("textures/models/armor/nekomaster.png", 0.31F, ModParticles.FLOWER_NEKOMASTER));
      map.put("nekomaster", new FlowerCrownItem.SpecialType("textures/models/armor/nekomaster.png", 0.31F, ModParticles.FLOWER_NEKOMASTER));
      map.put("akashii", new FlowerCrownItem.SpecialType("textures/models/armor/akashii.png", 0.32F, ModParticles.FLOWER_AKASHII));
      return map;
   });

   public FlowerCrownItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
      super(material, type, properties);
   }

   private static void spawnParticles(ItemStack stack, Level level, Entity entity, Level serverLevel) {
      if (level.random.nextFloat() < 0.05) {
         Vec3 v = entity.getViewVector(1.0F).scale(entity.isSwimming() ? 1.8 : -0.15F);
         serverLevel.addParticle(
            getParticle(stack),
            v.x + entity.getRandomX(0.675),
            v.y + entity.getY() + entity.getEyeHeight() + 0.15,
            v.z + entity.getRandomZ(0.675),
            0.0,
            0.0,
            0.0
         );
      }
   }

   @Nullable
   public static String getModelTexture(ItemStack stack) {
      if (stack.has(DataComponents.CUSTOM_NAME)) {
         String name = stack.getHoverName().getString();
         FlowerCrownItem.SpecialType m = SUPPORTERS_LIST.get(name.toLowerCase(Locale.ROOT));
         if (m != null) {
            return m.textureLocation;
         }
      }

      return null;
   }

   public static SimpleParticleType getParticle(ItemStack stack) {
      FlowerCrownItem.SpecialType type = getSpecialType(stack);
      return type != null ? type.particle.get() : ModParticles.AZALEA_FLOWER.get();
   }

   public static float getItemTextureIndex(ItemStack stack) {
      FlowerCrownItem.SpecialType type = getSpecialType(stack);
      return type != null ? type.itemModelIndex : 0.0F;
   }

   @Nullable
   public static FlowerCrownItem.SpecialType getSpecialType(ItemStack stack) {
      if (stack.has(DataComponents.CUSTOM_NAME)) {
         String name = stack.getHoverName().getString();
         return SUPPORTERS_LIST.get(name.toLowerCase(Locale.ROOT));
      } else {
         return null;
      }
   }

   public record SpecialType(String textureLocation, float itemModelIndex, Supplier<SimpleParticleType> particle) {
   }
}
