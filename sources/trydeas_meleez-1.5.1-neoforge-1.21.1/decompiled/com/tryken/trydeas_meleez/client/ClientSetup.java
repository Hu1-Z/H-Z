package com.tryken.trydeas_meleez.client;

import com.tryken.trydeas_meleez.block.ModBlocks;
import com.tryken.trydeas_meleez.client.renderer.TomahawkProjectileRenderer;
import com.tryken.trydeas_meleez.entity.ModEntities;
import com.tryken.trydeas_meleez.particle.BloodParticle;
import com.tryken.trydeas_meleez.particle.ModParticles;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional;

public class ClientSetup {
   public static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> {
         ItemBlockRenderTypes.setRenderLayer((Block)ModBlocks.PRIED_IRON_DOOR.get(), RenderType.cutout());
         ItemBlockRenderTypes.setRenderLayer((Block)ModBlocks.PRIED_IRON_TRAPDOOR.get(), RenderType.cutout());
      });
   }

   public static void onRegisterAdditionalModels(RegisterAdditional event) {
      registerPreview(event, "baseball_bat");
      registerPreview(event, "spike_baseball_bat");
      registerPreview(event, "alloy_steel_bat");
      registerPreview(event, "golf_club");
      registerPreview(event, "hockey_stick");
      registerPreview(event, "plank");
      registerPreview(event, "plank_with_nails");
      registerPreview(event, "macuahuitl");
      registerPreview(event, "spiked_mace");
      registerPreview(event, "rolling_pin");
      registerPreview(event, "table_knife");
      registerPreview(event, "bone_dagger");
      registerPreview(event, "knife");
      registerPreview(event, "ka-bar");
      registerPreview(event, "tactical_kama");
      registerPreview(event, "butcher_knife");
      registerPreview(event, "kitchen_fork");
      registerPreview(event, "lumberjack_axe");
      registerPreview(event, "tomahawk");
      registerPreview(event, "firefighter_axe");
      registerPreview(event, "short_axe");
      registerPreview(event, "saw");
      registerPreview(event, "tactical_shovel");
      registerPreview(event, "heavy_shovel");
      registerPreview(event, "sapper_shovel");
      registerPreview(event, "bow_saw");
      registerPreview(event, "handsaw");
      registerPreview(event, "machete");
      registerPreview(event, "kukri");
      registerPreview(event, "katana");
      registerPreview(event, "longsword");
      registerPreview(event, "scythe");
      registerPreview(event, "improvised_halberd");
      registerPreview(event, "wrench");
      registerPreview(event, "f_type_wrench");
      registerPreview(event, "crowbar");
      registerPreview(event, "hooligan_tool");
      registerPreview(event, "hammer");
      registerPreview(event, "sledge_hammer");
      registerPreview(event, "metal_pipe");
      registerPreview(event, "long_metal_pipe");
      registerPreview(event, "stop_sign");
      registerPreview(event, "farm_fork");
      registerPreview(event, "oak_spear");
      registerPreview(event, "oak_spear_with_stone");
      registerPreview(event, "spruce_spear");
      registerPreview(event, "spruce_spear_with_stone");
      registerPreview(event, "birch_spear");
      registerPreview(event, "birch_spear_with_stone");
      registerPreview(event, "jungle_spear");
      registerPreview(event, "jungle_spear_with_stone");
      registerPreview(event, "acacia_spear");
      registerPreview(event, "acacia_spear_with_stone");
      registerPreview(event, "dark_oak_spear");
      registerPreview(event, "dark_oak_spear_with_stone");
      registerPreview(event, "mangrove_spear");
      registerPreview(event, "mangrove_spear_with_stone");
      registerPreview(event, "cherry_spear");
      registerPreview(event, "cherry_spear_with_stone");
      registerPreview(event, "bamboo_spear");
      registerPreview(event, "bamboo_spear_with_stone");
      registerPreview(event, "first_blood");
      registerPreview(event, "first_blood_2");
   }

   private static void registerPreview(RegisterAdditional event, String name) {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "item/inventor_table_display/" + name);
      event.register(new ModelResourceLocation(location, "standalone"));
   }

   public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)ModParticles.BLOOD_PARTICLE.get(), BloodParticle.Provider::new);
   }

   public static void onRegisterRenderers(RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)ModEntities.TOMAHAWK.get(), TomahawkProjectileRenderer::new);
   }
}
