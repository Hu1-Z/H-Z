package com.mrcrayfish.furniture.refurbished.client;

import com.google.common.base.Preconditions;
import com.mrcrayfish.framework.api.event.ClientConnectionEvents;
import com.mrcrayfish.framework.api.event.PlayerEvents;
import com.mrcrayfish.framework.api.event.TickEvents;
import com.mrcrayfish.framework.event.IClientConnectionEvent.LoggingOut;
import com.mrcrayfish.framework.event.IPlayerEvent.ChangeDimension;
import com.mrcrayfish.framework.event.ITickEvent.EndClient;
import com.mrcrayfish.framework.event.ITickEvent.StartRender;
import com.mrcrayfish.furniture.refurbished.block.StoveBlock;
import com.mrcrayfish.furniture.refurbished.client.audio.AudioManager;
import com.mrcrayfish.furniture.refurbished.client.gui.overlay.CuttingBoardHelperOverlay;
import com.mrcrayfish.furniture.refurbished.client.gui.overlay.NodeIndicatorOverlay;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.ComputerScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.DoorMatScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.ElectricityGeneratorScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.PostBoxScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.RecyclingBinScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.WorkbenchScreen;
import com.mrcrayfish.furniture.refurbished.client.particle.BounceParticle;
import com.mrcrayfish.furniture.refurbished.client.particle.SteamParticle;
import com.mrcrayfish.furniture.refurbished.client.particle.SuperBounceParticle;
import com.mrcrayfish.furniture.refurbished.client.particle.TapWaterParticle;
import com.mrcrayfish.furniture.refurbished.client.registration.BlockColorsRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.BlockEntityRendererRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.EntityRendererRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.HudOverlayRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.ItemColorsRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.ParticleProviderRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.RecipeCategoryRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.RenderTypeRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.ScreenRegister;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.BasinBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.BathBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.CeilingFanBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.ComputerBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.CuttingBoardBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.DoorMatBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.ElectricBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.FryingPanBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.GrillBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.KitchenSinkBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.PlateBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.StorageJarRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.TelevisionBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.ToasterBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.ToiletBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.client.renderer.entity.SeatRenderer;
import com.mrcrayfish.furniture.refurbished.computer.Display;
import com.mrcrayfish.furniture.refurbished.computer.app.CoinMiner;
import com.mrcrayfish.furniture.refurbished.computer.app.HomeControl;
import com.mrcrayfish.furniture.refurbished.computer.app.Marketplace;
import com.mrcrayfish.furniture.refurbished.computer.app.PaddleBall;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.CoinMinerGraphics;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.HomeControlGraphics;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.MarketplaceGraphics;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.PaddleBallGraphics;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.core.ModBlocks;
import com.mrcrayfish.furniture.refurbished.core.ModEntities;
import com.mrcrayfish.furniture.refurbished.core.ModMenuTypes;
import com.mrcrayfish.furniture.refurbished.core.ModParticleTypes;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeBookCategories;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeBookTypes;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.crafting.ProcessingRecipe;
import com.mrcrayfish.furniture.refurbished.image.TextureCache;
import com.mrcrayfish.furniture.refurbished.platform.ClientServices;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ClientBootstrap {
   public static void init() {
      CreativeFilters.get();
      TickEvents.END_CLIENT.register((EndClient)() -> {
         TextureCache.get().tick();
         ToolAnimationRenderer.get().tick();
         AudioManager.get().update();
      });
      TickEvents.START_RENDER.register((StartRender)tracker -> {
         LinkHandler.get().beforeRender(tracker.getGameTimeDeltaPartialTick(true));
         ElectricBlockEntityRenderer.clearDrawn();
      });
      ClientConnectionEvents.LOGGING_OUT.register((LoggingOut)connection -> AudioManager.get().resetSounds());
      PlayerEvents.CHANGE_DIMENSION.register((ChangeDimension)(player, oldDimension, newDimension) -> AudioManager.get().resetSounds());
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_OAK_LIGHT.get(), ExtraModels.OAK_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_SPRUCE_LIGHT.get(), ExtraModels.SPRUCE_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_BIRCH_LIGHT.get(), ExtraModels.BIRCH_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_JUNGLE_LIGHT.get(), ExtraModels.JUNGLE_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_ACACIA_LIGHT.get(), ExtraModels.ACACIA_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_DARK_OAK_LIGHT.get(), ExtraModels.DARK_OAK_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_CHERRY_LIGHT.get(), ExtraModels.CHERRY_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_MANGROVE_LIGHT.get(), ExtraModels.MANGROVE_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_CRIMSON_LIGHT.get(), ExtraModels.CRIMSON_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_WARPED_LIGHT.get(), ExtraModels.WARPED_LIGHT_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_OAK_DARK.get(), ExtraModels.OAK_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_SPRUCE_DARK.get(), ExtraModels.SPRUCE_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_BIRCH_DARK.get(), ExtraModels.BIRCH_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_JUNGLE_DARK.get(), ExtraModels.JUNGLE_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_ACACIA_DARK.get(), ExtraModels.ACACIA_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_DARK_OAK_DARK.get(), ExtraModels.DARK_OAK_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_CHERRY_DARK.get(), ExtraModels.CHERRY_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_MANGROVE_DARK.get(), ExtraModels.MANGROVE_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_CRIMSON_DARK.get(), ExtraModels.CRIMSON_DARK_CEILING_FAN_BLADE::getModel);
      CeilingFanBlockEntityRenderer.registerFanBlade((Block)ModBlocks.CEILING_FAN_WARPED_DARK.get(), ExtraModels.WARPED_DARK_CEILING_FAN_BLADE::getModel);
      Display.get().bind(PaddleBall.class, PaddleBallGraphics::new);
      Display.get().bind(HomeControl.class, HomeControlGraphics::new);
      Display.get().bind(Marketplace.class, MarketplaceGraphics::new);
      Display.get().bind(CoinMiner.class, CoinMinerGraphics::new);
   }

   public static void registerScreens(ScreenRegister register) {
      register.apply((MenuType)ModMenuTypes.FREEZER.get(), ClientServices.PLATFORM::createFreezerScreen);
      register.apply((MenuType)ModMenuTypes.MICROWAVE.get(), ClientServices.PLATFORM::createMicrowaveScreen);
      register.apply((MenuType)ModMenuTypes.STOVE.get(), ClientServices.PLATFORM::createStoveScreen);
      register.apply((MenuType)ModMenuTypes.POST_BOX.get(), PostBoxScreen::new);
      register.apply((MenuType)ModMenuTypes.ELECTRICITY_GENERATOR.get(), ElectricityGeneratorScreen::new);
      register.apply((MenuType)ModMenuTypes.RECYCLE_BIN.get(), RecyclingBinScreen::new);
      register.apply((MenuType)ModMenuTypes.COMPUTER.get(), ComputerScreen::new);
      register.apply((MenuType)ModMenuTypes.DOOR_MAT.get(), DoorMatScreen::new);
      register.apply((MenuType)ModMenuTypes.WORKBENCH.get(), WorkbenchScreen::new);
   }

   public static void registerBlockEntityRenderers(BlockEntityRendererRegister register) {
      register.apply((BlockEntityType)ModBlockEntities.KITCHEN_SINK.get(), KitchenSinkBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.GRILL.get(), GrillBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.TOASTER.get(), ToasterBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.CUTTING_BOARD.get(), CuttingBoardBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.FRYING_PAN.get(), FryingPanBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.LIGHTSWITCH.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.LIGHTING.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.ELECTRICITY_GENERATOR.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.DOORBELL.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.FREEZER.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.MICROWAVE.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.STORAGE_JAR.get(), StorageJarRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.RECYCLE_BIN.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.CEILING_FAN.get(), CeilingFanBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.RANGE_HOOD.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.PLATE.get(), PlateBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.BASIN.get(), BasinBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.TOILET.get(), ToiletBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.BATH.get(), BathBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.TELEVISION.get(), TelevisionBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.COMPUTER.get(), ComputerBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.DOOR_MAT.get(), DoorMatBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.STOVE.get(), ElectricBlockEntityRenderer::new);
      register.apply((BlockEntityType)ModBlockEntities.WORKBENCH.get(), ElectricBlockEntityRenderer::new);
   }

   public static void registerEntityRenderers(EntityRendererRegister register) {
      register.apply((EntityType)ModEntities.SEAT.get(), SeatRenderer::new);
   }

   public static void registerRenderTypes(RenderTypeRegister register) {
      register.apply((Block)ModBlocks.GRILL_WHITE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_ORANGE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_MAGENTA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_LIGHT_BLUE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_YELLOW.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_LIME.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_PINK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_GRAY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_LIGHT_GRAY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_CYAN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_PURPLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_BLUE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_BROWN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_GREEN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_RED.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.GRILL_BLACK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MICROWAVE_LIGHT.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MICROWAVE_DARK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STOVE_LIGHT.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STOVE_DARK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_SPRUCE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_BIRCH.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_JUNGLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_ACACIA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_DARK_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_MANGROVE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_CHERRY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_CRIMSON.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.MAIL_BOX_WARPED.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.CEILING_LIGHT_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_LIGHT_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_WHITE.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_ORANGE.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_MAGENTA.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_LIGHT_BLUE.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_YELLOW.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_LIME.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_PINK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_GRAY.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_LIGHT_GRAY.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_CYAN.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_PURPLE.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_BLUE.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_BROWN.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_GREEN.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_RED.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.LAMP_BLACK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.ELECTRICITY_GENERATOR_LIGHT.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.ELECTRICITY_GENERATOR_DARK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_SPRUCE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_BIRCH.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_JUNGLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_ACACIA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_DARK_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_MANGROVE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_CHERRY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_CRIMSON.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.STORAGE_JAR_WARPED.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.CEILING_FAN_OAK_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_SPRUCE_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_BIRCH_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_JUNGLE_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_ACACIA_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_DARK_OAK_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_MANGROVE_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_CHERRY_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_CRIMSON_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_WARPED_LIGHT.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_OAK_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_SPRUCE_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_BIRCH_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_JUNGLE_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_ACACIA_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_DARK_OAK_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_MANGROVE_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_CHERRY_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_CRIMSON_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.CEILING_FAN_WARPED_DARK.get(), RenderType.translucent());
      register.apply((Block)ModBlocks.TRAMPOLINE_WHITE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_ORANGE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_MAGENTA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_LIGHT_BLUE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_YELLOW.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_LIME.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_PINK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_GRAY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_LIGHT_GRAY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_CYAN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_PURPLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_BLUE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_BROWN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_GREEN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_RED.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TRAMPOLINE_BLACK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.RANGE_HOOD_LIGHT.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.RANGE_HOOD_DARK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_SPRUCE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_BIRCH.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_JUNGLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_ACACIA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_DARK_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_MANGROVE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_CHERRY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.HEDGE_AZALEA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_SPRUCE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_BIRCH.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_JUNGLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_ACACIA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_DARK_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_MANGROVE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_CHERRY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_CRIMSON.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_WARPED.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_WHITE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_ORANGE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_MAGENTA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_LIGHT_BLUE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_YELLOW.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_LIME.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_PINK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_GRAY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_LIGHT_GRAY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_CYAN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_PURPLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_BLUE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_BROWN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_GREEN.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_RED.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TOILET_BLACK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_SPRUCE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_BIRCH.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_JUNGLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_ACACIA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_DARK_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_MANGROVE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_CHERRY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_CRIMSON.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_WARPED.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_SPRUCE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_BIRCH.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_JUNGLE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_ACACIA.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_DARK_OAK.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_MANGROVE.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_CHERRY.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_CRIMSON.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.LATTICE_FENCE_GATE_WARPED.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.TELEVISION.get(), RenderType.cutout());
      register.apply((Block)ModBlocks.WORKBENCH.get(), RenderType.cutout());
   }

   public static void registerParticleProviders(ParticleProviderRegister register) {
      register.apply((ParticleType)ModParticleTypes.BOUNCE.get(), BounceParticle.Provider::new);
      register.apply((ParticleType)ModParticleTypes.SUPER_BOUNCE.get(), SuperBounceParticle.Provider::new);
      register.apply((ParticleType)ModParticleTypes.STEAM.get(), SteamParticle.Provider::new);
      register.apply((ParticleType)ModParticleTypes.TAP_WATER.get(), TapWaterParticle.Provider::new);
   }

   public static void registerBlockColors(BlockColorsRegister register) {
      register.apply(
         (state, reader, pos, index) -> reader != null && pos != null ? BiomeColors.getAverageFoliageColor(reader, pos) : FoliageColor.getDefaultColor(),
         (Block)ModBlocks.HEDGE_OAK.get(),
         (Block)ModBlocks.HEDGE_JUNGLE.get(),
         (Block)ModBlocks.HEDGE_ACACIA.get(),
         (Block)ModBlocks.HEDGE_DARK_OAK.get()
      );
      register.apply((state, reader, pos, i) -> FoliageColor.getEvergreenColor(), (Block)ModBlocks.HEDGE_SPRUCE.get());
      register.apply((state, reader, pos, i) -> FoliageColor.getBirchColor(), (Block)ModBlocks.HEDGE_BIRCH.get());
      register.apply((state, reader, pos, i) -> FoliageColor.getMangroveColor(), (Block)ModBlocks.HEDGE_MANGROVE.get());
      register.apply(
         (state, reader, pos, i) -> state.hasProperty(StoveBlock.LIT) && state.getValue(StoveBlock.LIT) ? 16763851 : 16777215,
         (Block)ModBlocks.STOVE_LIGHT.get(),
         (Block)ModBlocks.STOVE_DARK.get()
      );
   }

   public static void registerItemColors(ItemColorsRegister register) {
      register.apply(
         (stack, index) -> {
            BlockState state = ((BlockItem)stack.getItem()).getBlock().defaultBlockState();
            return Minecraft.getInstance().getBlockColors().getColor(state, null, null, index);
         },
         (ItemLike)ModBlocks.HEDGE_OAK.get(),
         (ItemLike)ModBlocks.HEDGE_SPRUCE.get(),
         (ItemLike)ModBlocks.HEDGE_BIRCH.get(),
         (ItemLike)ModBlocks.HEDGE_JUNGLE.get(),
         (ItemLike)ModBlocks.HEDGE_ACACIA.get(),
         (ItemLike)ModBlocks.HEDGE_DARK_OAK.get(),
         (ItemLike)ModBlocks.HEDGE_MANGROVE.get()
      );
   }

   public static void registerHudOverlays(HudOverlayRegister register) {
      register.apply(Utils.resource("power_indicator"), new NodeIndicatorOverlay());
      register.apply(Utils.resource("cutting_board_helper"), new CuttingBoardHelperOverlay());
   }

   public static void registerRecipeBookCategories(RecipeCategoryRegister register) {
      registerIntoRecipeBook(
         register,
         (RecipeType<?>)ModRecipeTypes.FREEZER_SOLIDIFYING.get(),
         ModRecipeBookTypes.FREEZER.get(),
         ModRecipeBookCategories.FREEZER_SEARCH.get(),
         ModRecipeBookCategories.FREEZER_BLOCKS.get(),
         ModRecipeBookCategories.FREEZER_ITEMS.get(),
         ModRecipeBookCategories.FREEZER_FOOD.get(),
         ModRecipeBookCategories.FREEZER_MISC.get()
      );
      registerIntoRecipeBook(
         register,
         (RecipeType<?>)ModRecipeTypes.MICROWAVE_HEATING.get(),
         ModRecipeBookTypes.MICROWAVE.get(),
         ModRecipeBookCategories.MICROWAVE_SEARCH.get(),
         ModRecipeBookCategories.MICROWAVE_BLOCKS.get(),
         ModRecipeBookCategories.MICROWAVE_ITEMS.get(),
         ModRecipeBookCategories.MICROWAVE_FOOD.get(),
         ModRecipeBookCategories.MICROWAVE_MISC.get()
      );
      registerIntoRecipeBook(
         register,
         (RecipeType<?>)ModRecipeTypes.OVEN_BAKING.get(),
         ModRecipeBookTypes.OVEN.get(),
         ModRecipeBookCategories.OVEN_SEARCH.get(),
         ModRecipeBookCategories.OVEN_BLOCKS.get(),
         ModRecipeBookCategories.OVEN_ITEMS.get(),
         ModRecipeBookCategories.OVEN_FOOD.get(),
         ModRecipeBookCategories.OVEN_MISC.get()
      );
   }

   private static void registerIntoRecipeBook(
      RecipeCategoryRegister register, RecipeType<?> recipeType, RecipeBookType bookType, RecipeBookCategories... categories
   ) {
      Preconditions.checkArgument(categories.length == 5, "Invalid categories. There must be exactly five.");
      register.applyCategory(bookType, categories);
      register.applyAggregate(categories[0], categories[1], categories[2], categories[3], categories[4]);
      register.applyFinder(recipeType, recipe -> {
         if (recipe instanceof ProcessingRecipe processingRecipe) {
            return switch (processingRecipe.getCategory()) {
               case BLOCKS -> categories[1];
               case ITEMS -> categories[2];
               case FOOD -> categories[3];
               case MISC -> categories[4];
            };
         } else {
            return categories[4];
         }
      });
   }
}
