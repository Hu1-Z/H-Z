package com.tacz.guns;

import com.tacz.guns.api.resource.ResourceManager;
import com.tacz.guns.config.ClientConfig;
import com.tacz.guns.config.CommonConfig;
import com.tacz.guns.config.PreLoadConfig;
import com.tacz.guns.config.ServerConfig;
import com.tacz.guns.init.CapabilityRegistry;
import com.tacz.guns.init.ModAttributes;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.init.ModCreativeTabs;
import com.tacz.guns.init.ModEntities;
import com.tacz.guns.init.ModIngredientTypes;
import com.tacz.guns.init.ModItems;
import com.tacz.guns.init.ModLootModifiers;
import com.tacz.guns.init.ModPainting;
import com.tacz.guns.init.ModParticles;
import com.tacz.guns.init.ModRecipe;
import com.tacz.guns.init.ModSounds;
import com.tacz.guns.resource.GunPackLoader;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import net.minecraft.server.packs.PackType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.loading.FMLLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("tacz")
public class GunMod {
   public static final String MOD_ID = "tacz";
   public static final Logger LOGGER = LogManager.getLogger("tacz");
   public static final String DEFAULT_GUN_PACK_NAME = "tacz_default_gun";
   public static ModContainer container;

   public GunMod(IEventBus bus, ModContainer container) {
      GunMod.container = container;
      container.registerConfig(Type.STARTUP, PreLoadConfig.spec, "tacz-pre.toml");
      container.registerConfig(Type.COMMON, CommonConfig.init());
      container.registerConfig(Type.SERVER, ServerConfig.spec);
      container.registerConfig(Type.CLIENT, ClientConfig.init());
      Dist side = FMLLoader.getDist();
      GunPackLoader.INSTANCE.packType = side.isClient() ? PackType.CLIENT_RESOURCES : PackType.SERVER_DATA;
      CapabilityRegistry.ATTACHMENT_TYPES.register(bus);
      ModBlocks.BLOCKS.register(bus);
      ModBlocks.TILE_ENTITIES.register(bus);
      ModCreativeTabs.TABS.register(bus);
      ModItems.ITEMS.register(bus);
      ModEntities.ENTITY_TYPES.register(bus);
      ModIngredientTypes.INGREDIENT_TYPES.register(bus);
      ModRecipe.RECIPE_SERIALIZERS.register(bus);
      ModRecipe.RECIPE_TYPES.register(bus);
      ModLootModifiers.LOOT_MODIFIER_SERIALIZERS.register(bus);
      com.tacz.guns.init.ModContainer.CONTAINER_TYPE.register(bus);
      ModSounds.SOUNDS.register(bus);
      ModParticles.PARTICLE_TYPES.register(bus);
      ModAttributes.ATTRIBUTES.register(bus);
      ModPainting.PAINTINGS.register(bus);
      registerDefaultExtraGunPack();
      AttachmentPropertyManager.registerModifier();
   }

   private static void registerDefaultExtraGunPack() {
      String jarDefaultPackPath = String.format("/assets/%s/custom/%s", "tacz", "tacz_default_gun");
      ResourceManager.registerExportResource(GunMod.class, jarDefaultPackPath);
   }
}
