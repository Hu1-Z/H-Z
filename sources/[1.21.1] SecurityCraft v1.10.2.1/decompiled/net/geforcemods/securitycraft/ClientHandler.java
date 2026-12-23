package net.geforcemods.securitycraft;

import com.google.common.base.Suppliers;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blockentities.AlarmBlockEntity;
import net.geforcemods.securitycraft.blockentities.FrameBlockEntity;
import net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity;
import net.geforcemods.securitycraft.blockentities.LaserBlockBlockEntity;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.blockentities.SecretHangingSignBlockEntity;
import net.geforcemods.securitycraft.blockentities.SecretSignBlockEntity;
import net.geforcemods.securitycraft.blockentities.SecureRedstoneInterfaceBlockEntity;
import net.geforcemods.securitycraft.blockentities.SonicSecuritySystemBlockEntity;
import net.geforcemods.securitycraft.blockentities.UsernameLoggerBlockEntity;
import net.geforcemods.securitycraft.blocks.InventoryScannerFieldBlock;
import net.geforcemods.securitycraft.blocks.LaserFieldBlock;
import net.geforcemods.securitycraft.blocks.SecureRedstoneInterfaceBlock;
import net.geforcemods.securitycraft.blocks.SecurityCameraBlock;
import net.geforcemods.securitycraft.components.SavedBlockState;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.geforcemods.securitycraft.items.CodebreakerItem;
import net.geforcemods.securitycraft.items.KeycardHolderItem;
import net.geforcemods.securitycraft.items.LensItem;
import net.geforcemods.securitycraft.items.properties.BlockLinked;
import net.geforcemods.securitycraft.items.properties.CodebreakerState;
import net.geforcemods.securitycraft.items.properties.HitCheck;
import net.geforcemods.securitycraft.items.properties.SentryLinked;
import net.geforcemods.securitycraft.misc.LayerToggleHandler;
import net.geforcemods.securitycraft.misc.TintMode;
import net.geforcemods.securitycraft.models.BlockMineModel;
import net.geforcemods.securitycraft.models.BulletModel;
import net.geforcemods.securitycraft.models.DisguisableDynamicBakedModel;
import net.geforcemods.securitycraft.models.IMSBombModel;
import net.geforcemods.securitycraft.models.SecureRedstoneInterfaceBakedModel;
import net.geforcemods.securitycraft.models.SecureRedstoneInterfaceDishModel;
import net.geforcemods.securitycraft.models.SecurityCameraModel;
import net.geforcemods.securitycraft.models.SentryModel;
import net.geforcemods.securitycraft.models.SonicSecuritySystemModel;
import net.geforcemods.securitycraft.particle.FloorTrapCloudParticle;
import net.geforcemods.securitycraft.particle.InterfaceHighlightParticle;
import net.geforcemods.securitycraft.renderers.BlockPocketManagerRenderer;
import net.geforcemods.securitycraft.renderers.BouncingBettyRenderer;
import net.geforcemods.securitycraft.renderers.BulletRenderer;
import net.geforcemods.securitycraft.renderers.ClaymoreRenderer;
import net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer;
import net.geforcemods.securitycraft.renderers.DisplayCaseItemRenderer;
import net.geforcemods.securitycraft.renderers.DisplayCaseRenderer;
import net.geforcemods.securitycraft.renderers.FrameBlockEntityRenderer;
import net.geforcemods.securitycraft.renderers.IMSBombRenderer;
import net.geforcemods.securitycraft.renderers.KeypadChestItemRenderer;
import net.geforcemods.securitycraft.renderers.KeypadChestRenderer;
import net.geforcemods.securitycraft.renderers.ProjectorRenderer;
import net.geforcemods.securitycraft.renderers.ReinforcedPistonHeadRenderer;
import net.geforcemods.securitycraft.renderers.RetinalScannerRenderer;
import net.geforcemods.securitycraft.renderers.SecretHangingSignRenderer;
import net.geforcemods.securitycraft.renderers.SecretSignRenderer;
import net.geforcemods.securitycraft.renderers.SecureRedstoneInterfaceRenderer;
import net.geforcemods.securitycraft.renderers.SecureTradingStationRenderer;
import net.geforcemods.securitycraft.renderers.SecurityCameraItemRenderer;
import net.geforcemods.securitycraft.renderers.SecurityCameraRenderer;
import net.geforcemods.securitycraft.renderers.SecuritySeaBoatRenderer;
import net.geforcemods.securitycraft.renderers.SentryRenderer;
import net.geforcemods.securitycraft.renderers.SonicSecuritySystemRenderer;
import net.geforcemods.securitycraft.renderers.TrophySystemRenderer;
import net.geforcemods.securitycraft.screen.AlarmScreen;
import net.geforcemods.securitycraft.screen.BlockChangeDetectorScreen;
import net.geforcemods.securitycraft.screen.BlockPocketManagerScreen;
import net.geforcemods.securitycraft.screen.BlockReinforcerScreen;
import net.geforcemods.securitycraft.screen.BriefcasePasscodeScreen;
import net.geforcemods.securitycraft.screen.CameraMonitorScreen;
import net.geforcemods.securitycraft.screen.CheckPasscodeScreen;
import net.geforcemods.securitycraft.screen.CustomizeBlockScreen;
import net.geforcemods.securitycraft.screen.DisguiseModuleScreen;
import net.geforcemods.securitycraft.screen.EditModuleScreen;
import net.geforcemods.securitycraft.screen.FrameScreen;
import net.geforcemods.securitycraft.screen.InventoryScannerScreen;
import net.geforcemods.securitycraft.screen.ItemInventoryScreen;
import net.geforcemods.securitycraft.screen.KeyChangerScreen;
import net.geforcemods.securitycraft.screen.KeycardReaderScreen;
import net.geforcemods.securitycraft.screen.KeypadBlastFurnaceScreen;
import net.geforcemods.securitycraft.screen.KeypadFurnaceScreen;
import net.geforcemods.securitycraft.screen.KeypadSmokerScreen;
import net.geforcemods.securitycraft.screen.LaserBlockScreen;
import net.geforcemods.securitycraft.screen.MineRemoteAccessToolScreen;
import net.geforcemods.securitycraft.screen.ProjectorScreen;
import net.geforcemods.securitycraft.screen.ReinforcedLecternScreen;
import net.geforcemods.securitycraft.screen.RiftStabilizerScreen;
import net.geforcemods.securitycraft.screen.SCManualScreen;
import net.geforcemods.securitycraft.screen.SSSItemScreen;
import net.geforcemods.securitycraft.screen.SecureRedstoneInterfaceScreen;
import net.geforcemods.securitycraft.screen.SecureTradingStationScreen;
import net.geforcemods.securitycraft.screen.SentryRemoteAccessToolScreen;
import net.geforcemods.securitycraft.screen.SetPasscodeScreen;
import net.geforcemods.securitycraft.screen.SingleLensScreen;
import net.geforcemods.securitycraft.screen.SonicSecuritySystemScreen;
import net.geforcemods.securitycraft.screen.TrophySystemScreen;
import net.geforcemods.securitycraft.screen.UsernameLoggerScreen;
import net.geforcemods.securitycraft.util.BlockEntityRenderDelegate;
import net.geforcemods.securitycraft.util.ClientUtils;
import net.geforcemods.securitycraft.util.Reinforced;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.RenderStateShard.LineStateShard;
import net.minecraft.client.renderer.RenderType.CompositeRenderType;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.client.renderer.blockentity.LecternRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.AtlasSet.StitchResult;
import net.minecraft.client.resources.model.ModelBakery.ModelBakerImpl;
import net.minecraft.client.resources.model.ModelBakery.TextureGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.registries.DeferredBlock;

@EventBusSubscriber(modid = "securitycraft", value = Dist.CLIENT)
public class ClientHandler {
   public static final ModelLayerLocation BULLET_LOCATION = new ModelLayerLocation(SecurityCraft.resLoc("bullet"), "main");
   public static final ModelLayerLocation IMS_BOMB_LOCATION = new ModelLayerLocation(SecurityCraft.resLoc("ims_bomb"), "main");
   public static final ModelLayerLocation DISPLAY_CASE_LOCATION = new ModelLayerLocation(SecurityCraft.resLoc("display_case"), "main");
   public static final ModelLayerLocation GLOW_DISPLAY_CASE_LOCATION = new ModelLayerLocation(SecurityCraft.resLoc("glow_display_case"), "main");
   public static final ModelLayerLocation SENTRY_LOCATION = new ModelLayerLocation(SecurityCraft.resLoc("sentry"), "main");
   public static final ModelLayerLocation SECURE_REDSTONE_INTERFACE_DISH_LAYER_LOCATION = new ModelLayerLocation(
      SecurityCraft.resLoc("secure_redstone_interface_dish"), "main"
   );
   public static final ModelLayerLocation SECURITY_CAMERA_LOCATION = new ModelLayerLocation(SecurityCraft.resLoc("security_camera"), "main");
   public static final ModelLayerLocation SONIC_SECURITY_SYSTEM_LOCATION = new ModelLayerLocation(SecurityCraft.resLoc("sonic_security_system"), "main");
   public static final BlockEntityRenderDelegate DISGUISED_BLOCK_RENDER_DELEGATE = new BlockEntityRenderDelegate();
   public static final BlockEntityRenderDelegate PROJECTOR_RENDER_DELEGATE = new BlockEntityRenderDelegate();
   public static final ResourceLocation CAMERA_LAYER = SecurityCraft.resLoc("camera_overlay");
   private static Map<Block, Integer> blocksWithReinforcedTint = new HashMap<>();
   private static Map<Block, Integer> blocksWithCustomTint = new HashMap<>();
   private static Supplier<Block[]> disguisableBlocks = Suppliers.memoize(
      () -> new Block[]{
         (Block)SCContent.BLOCK_CHANGE_DETECTOR.get(),
         (Block)SCContent.CAGE_TRAP.get(),
         (Block)SCContent.FLOOR_TRAP.get(),
         (Block)SCContent.INVENTORY_SCANNER.get(),
         (Block)SCContent.KEYCARD_READER.get(),
         (Block)SCContent.KEYPAD.get(),
         (Block)SCContent.KEYPAD_BARREL.get(),
         (Block)SCContent.KEYPAD_BLAST_FURNACE.get(),
         (Block)SCContent.KEYPAD_CHEST.get(),
         (Block)SCContent.KEYPAD_DOOR.get(),
         (Block)SCContent.KEYPAD_FURNACE.get(),
         (Block)SCContent.KEYPAD_SMOKER.get(),
         (Block)SCContent.KEYPAD_TRAPDOOR.get(),
         (Block)SCContent.LASER_BLOCK.get(),
         (Block)SCContent.PROJECTOR.get(),
         (Block)SCContent.PROTECTO.get(),
         (Block)SCContent.REINFORCED_DISPENSER.get(),
         (Block)SCContent.REINFORCED_DROPPER.get(),
         (Block)SCContent.REINFORCED_HOPPER.get(),
         (Block)SCContent.REINFORCED_OBSERVER.get(),
         (Block)SCContent.RETINAL_SCANNER.get(),
         (Block)SCContent.RIFT_STABILIZER.get(),
         (Block)SCContent.SCANNER_DOOR.get(),
         (Block)SCContent.SCANNER_TRAPDOOR.get(),
         (Block)SCContent.SECURE_TRADING_STATION.get(),
         (Block)SCContent.SECURITY_CAMERA.get(),
         (Block)SCContent.SENTRY_DISGUISE.get(),
         (Block)SCContent.SONIC_SECURITY_SYSTEM.get(),
         (Block)SCContent.TROPHY_SYSTEM.get(),
         (Block)SCContent.USERNAME_LOGGER.get()
      }
   );
   public static final CompositeRenderType OVERLAY_LINES = RenderType.create(
      "overlay_lines",
      DefaultVertexFormat.POSITION_COLOR_NORMAL,
      Mode.LINES,
      1536,
      CompositeState.builder()
         .setShaderState(RenderStateShard.RENDERTYPE_LINES_SHADER)
         .setLineState(new LineStateShard(OptionalDouble.empty()))
         .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
         .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
         .setOutputState(RenderStateShard.OUTLINE_TARGET)
         .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
         .setCullState(RenderStateShard.NO_CULL)
         .createCompositeState(false)
   );
   public static final EnumProxy<ArmPose> TASER_ARM_POSE_PARAMS = new EnumProxy(
      ArmPose.class, new Object[]{true, (IArmPoseTransformer)(model, entity, arm) -> {
         ModelPart leftArm = model.leftArm;
         ModelPart rightArm = model.rightArm;
         leftArm.yRot = 0.5F;
         rightArm.yRot = -0.5F;
         leftArm.xRot = rightArm.xRot = -1.5F;
      }}
   );
   public static final ResourceLocation LINKING_STATE_PROPERTY = SecurityCraft.resLoc("linking_state");
   private static ShaderInstance frameFeedShader;
   private static TextureGetter textureGetter;

   private ClientHandler() {
   }

   @SubscribeEvent
   public static void onModelRegisterAdditional(RegisterAdditional event) {
      ResourceLocation sriName = Utils.getRegistryName((Block)SCContent.SECURE_REDSTONE_INTERFACE.get()).withPrefix("block/");
      event.register(ModelResourceLocation.standalone(sriName.withSuffix("_sender_on")));
      event.register(ModelResourceLocation.standalone(sriName.withSuffix("_receiver_on")));
   }

   @SubscribeEvent
   public static void onModelModifyBakingResult(ModifyBakingResult event) {
      String[] mines = new String[]{
         "ancient_debris",
         "blast_furnace",
         "coal_ore",
         "cobbled_deepslate",
         "cobblestone",
         "copper_ore",
         "deepslate",
         "deepslate_coal_ore",
         "deepslate_copper_ore",
         "deepslate_diamond_ore",
         "deepslate_emerald_ore",
         "deepslate_gold_ore",
         "deepslate_iron_ore",
         "deepslate_lapis_ore",
         "deepslate_redstone_ore",
         "diamond_ore",
         "dirt",
         "emerald_ore",
         "gravel",
         "gold_ore",
         "gilded_blackstone",
         "furnace",
         "iron_ore",
         "lapis_ore",
         "nether_gold_ore",
         "redstone_ore",
         "sand",
         "smoker",
         "stone",
         "suspicious_gravel",
         "suspicious_sand"
      };
      Map<ModelResourceLocation, BakedModel> modelRegistry = event.getModels();
      Block sri = (Block)SCContent.SECURE_REDSTONE_INTERFACE.get();
      ResourceLocation sriName = Utils.getRegistryName(sri);
      ResourceLocation modelBase = sriName.withPrefix("block/");
      ModelResourceLocation poweredSriSenderLocation = ModelResourceLocation.standalone(modelBase.withSuffix("_sender_on"));
      ModelResourceLocation poweredSriReceiverLocation = ModelResourceLocation.standalone(modelBase.withSuffix("_receiver_on"));
      ModelBakery modelBakery = event.getModelBakery();
      Map<ModelResourceLocation, UnbakedModel> standaloneModels = modelBakery.topLevelModels;
      UnbakedModel poweredSriSender = standaloneModels.get(poweredSriSenderLocation);
      UnbakedModel poweredSriReceiver = standaloneModels.get(poweredSriReceiverLocation);

      for (Block block : disguisableBlocks.get()) {
         UnmodifiableIterator var16 = block.getStateDefinition().getPossibleStates().iterator();

         while (var16.hasNext()) {
            BlockState state = (BlockState)var16.next();
            registerDisguisedModel(modelRegistry, state, DisguisableDynamicBakedModel::new);
         }
      }

      UnmodifiableIterator var18 = sri.getStateDefinition().getPossibleStates().iterator();

      while (var18.hasNext()) {
         BlockState state = (BlockState)var18.next();
         if ((Boolean)state.getValue(SecureRedstoneInterfaceBlock.SENDER)) {
            registerDisguisedModel(
               modelRegistry,
               state,
               oldModel -> new SecureRedstoneInterfaceBakedModel(
                  bakeDirectionalModel(modelBakery, poweredSriSenderLocation, poweredSriSender, (Direction)state.getValue(SecureRedstoneInterfaceBlock.FACING)),
                  oldModel
               )
            );
         } else {
            registerDisguisedModel(
               modelRegistry,
               state,
               oldModel -> new SecureRedstoneInterfaceBakedModel(
                  bakeDirectionalModel(
                     modelBakery, poweredSriReceiverLocation, poweredSriReceiver, (Direction)state.getValue(SecureRedstoneInterfaceBlock.FACING)
                  ),
                  oldModel
               )
            );
         }
      }

      for (String mine : mines) {
         registerBlockMineModel(event, SecurityCraft.resLoc(mine.replace("_ore", "") + "_mine"), SecurityCraft.mcResLoc(mine));
      }

      registerBlockMineModel(event, SecurityCraft.resLoc("quartz_mine"), SecurityCraft.mcResLoc("nether_quartz_ore"));
   }

   private static void registerDisguisedModel(
      Map<ModelResourceLocation, BakedModel> modelRegistry, BlockState state, Function<BakedModel, IDynamicBakedModel> modelFunction
   ) {
      ResourceLocation rl = Utils.getRegistryName(state.getBlock());
      String stateString = state.getValues()
         .entrySet()
         .stream()
         .<CharSequence>map(StateHolder.PROPERTY_ENTRY_TO_STRING_FUNCTION)
         .collect(Collectors.joining(","));
      ModelResourceLocation mrl = new ModelResourceLocation(rl, stateString);
      modelRegistry.put(mrl, (BakedModel)modelFunction.apply(modelRegistry.get(mrl)));
   }

   private static BakedModel bakeDirectionalModel(ModelBakery modelBakery, ModelResourceLocation location, UnbakedModel model, Direction facing) {
      try {
         Objects.requireNonNull(modelBakery);
         return new ModelBakerImpl(modelBakery, textureGetter(), location).bakeUncached(model, modelRotationFromDirection(facing));
      } catch (Exception exception) {
         SecurityCraft.LOGGER.warn("Unable to bake standalone model: '{}': {}", location, exception);
         return null;
      }
   }

   private static void registerBlockMineModel(ModifyBakingResult event, ResourceLocation mineRl, ResourceLocation realBlockRl) {
      ModelResourceLocation mineMrl = new ModelResourceLocation(mineRl, "inventory");
      event.getModels()
         .put(
            mineMrl,
            new BlockMineModel(
               (BakedModel)event.getModels().get(new ModelResourceLocation(realBlockRl, "inventory")), (BakedModel)event.getModels().get(mineMrl)
            )
         );
   }

   @SubscribeEvent
   public static void onFMLClientSetup(FMLClientSetupEvent event) {
      RenderType translucent = RenderType.translucent();
      ItemBlockRenderTypes.setRenderLayer((Fluid)SCContent.FAKE_WATER.get(), translucent);
      ItemBlockRenderTypes.setRenderLayer((Fluid)SCContent.FLOWING_FAKE_WATER.get(), translucent);
      event.enqueueWork(
         () -> {
            BlockLinked cameraProperty = new BlockLinked((DataComponentType<?>)SCContent.BOUND_CAMERAS.get(), HitCheck.SECURITY_CAMERA);
            BlockLinked mineProperty = new BlockLinked((DataComponentType<?>)SCContent.BOUND_MINES.get(), HitCheck.EXPLOSIVE_BLOCK);
            BlockLinked sssProperty = new BlockLinked((DataComponentType<?>)SCContent.SSS_LINKED_BLOCKS.get(), HitCheck.LOCKABLE);
            CodebreakerState codebreakerProperty = new CodebreakerState(HitCheck.CODEBREAKABLE);
            ItemProperties.register(
               (Item)SCContent.KEYCARD_HOLDER.get(),
               KeycardHolderItem.COUNT_PROPERTY,
               (stack, level, entity, id) -> KeycardHolderItem.getCardCount(stack) / 5.0F
            );
            ItemProperties.register(
               (Item)SCContent.LENS.get(), LensItem.COLOR_PROPERTY, (stack, level, entity, id) -> stack.has(DataComponents.DYED_COLOR) ? 1.0F : 0.0F
            );
            ItemProperties.register((Item)SCContent.CAMERA_MONITOR.get(), LINKING_STATE_PROPERTY, cameraProperty::get);
            ItemProperties.register((Item)SCContent.MINE_REMOTE_ACCESS_TOOL.get(), LINKING_STATE_PROPERTY, mineProperty::get);
            ItemProperties.register((Item)SCContent.SENTRY_REMOTE_ACCESS_TOOL.get(), LINKING_STATE_PROPERTY, SentryLinked::get);
            ItemProperties.register((Item)SCContent.SONIC_SECURITY_SYSTEM_ITEM.get(), LINKING_STATE_PROPERTY, sssProperty::get);
            ItemProperties.register((Item)SCContent.CODEBREAKER.get(), CodebreakerItem.STATE_PROPERTY, codebreakerProperty::get);
         }
      );
   }

   @SubscribeEvent
   public static void registerMenuScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)SCContent.BLOCK_REINFORCER_MENU.get(), BlockReinforcerScreen::new);
      event.register((MenuType)SCContent.BRIEFCASE_INVENTORY_MENU.get(), ItemInventoryScreen.Briefcase::new);
      event.register((MenuType)SCContent.CUSTOMIZE_BLOCK_MENU.get(), CustomizeBlockScreen::new);
      event.register((MenuType)SCContent.CUSTOMIZE_ENTITY_MENU.get(), CustomizeBlockScreen::new);
      event.register((MenuType)SCContent.DISGUISE_MODULE_MENU.get(), DisguiseModuleScreen::new);
      event.register((MenuType)SCContent.INVENTORY_SCANNER_MENU.get(), InventoryScannerScreen::new);
      event.register((MenuType)SCContent.KEYPAD_FURNACE_MENU.get(), KeypadFurnaceScreen::new);
      event.register((MenuType)SCContent.KEYPAD_SMOKER_MENU.get(), KeypadSmokerScreen::new);
      event.register((MenuType)SCContent.KEYPAD_BLAST_FURNACE_MENU.get(), KeypadBlastFurnaceScreen::new);
      event.register((MenuType)SCContent.KEYCARD_READER_MENU.get(), KeycardReaderScreen::new);
      event.register((MenuType)SCContent.BLOCK_POCKET_MANAGER_MENU.get(), BlockPocketManagerScreen::new);
      event.register((MenuType)SCContent.PROJECTOR_MENU.get(), ProjectorScreen::new);
      event.register((MenuType)SCContent.BLOCK_CHANGE_DETECTOR_MENU.get(), BlockChangeDetectorScreen::new);
      event.register((MenuType)SCContent.KEYCARD_HOLDER_MENU.get(), ItemInventoryScreen.KeycardHolder::new);
      event.register((MenuType)SCContent.TROPHY_SYSTEM_MENU.get(), TrophySystemScreen::new);
      event.register((MenuType)SCContent.SINGLE_LENS_MENU.get(), SingleLensScreen::new);
      event.register((MenuType)SCContent.LASER_BLOCK_MENU.get(), LaserBlockScreen::new);
      event.register((MenuType)SCContent.REINFORCED_LECTERN_MENU.get(), ReinforcedLecternScreen::new);
      event.register((MenuType)SCContent.SECURE_TRADING_STATION_MENU.get(), SecureTradingStationScreen::new);
   }

   @SubscribeEvent
   public static void registerGuiLayers(RegisterGuiLayersEvent event) {
      event.registerAboveAll(CAMERA_LAYER, SCClientEventHandler::cameraOverlay);
      LayerToggleHandler.disable(CAMERA_LAYER);
   }

   @SubscribeEvent
   public static void registerEntityRenderers(RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)SCContent.BOUNCING_BETTY_ENTITY.get(), BouncingBettyRenderer::new);
      event.registerEntityRenderer((EntityType)SCContent.IMS_BOMB_ENTITY.get(), IMSBombRenderer::new);
      event.registerEntityRenderer((EntityType)SCContent.SECURITY_CAMERA_ENTITY.get(), NoopRenderer::new);
      event.registerEntityRenderer((EntityType)SCContent.SENTRY_ENTITY.get(), SentryRenderer::new);
      event.registerEntityRenderer((EntityType)SCContent.BULLET_ENTITY.get(), BulletRenderer::new);
      event.registerEntityRenderer((EntityType)SCContent.SECURITY_SEA_BOAT_ENTITY.get(), SecuritySeaBoatRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.BLOCK_POCKET_MANAGER_BLOCK_ENTITY.get(), BlockPocketManagerRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.CLAYMORE_BLOCK_ENTITY.get(), ClaymoreRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYPAD_CHEST_BLOCK_ENTITY.get(), KeypadChestRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.DISPLAY_CASE_BLOCK_ENTITY.get(), ctx -> new DisplayCaseRenderer(ctx, false));
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.GLOW_DISPLAY_CASE_BLOCK_ENTITY.get(), ctx -> new DisplayCaseRenderer(ctx, true));
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.FRAME_BLOCK_ENTITY.get(), FrameBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.REINFORCED_LECTERN_BLOCK_ENTITY.get(), LecternRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.PROJECTOR_BLOCK_ENTITY.get(), ProjectorRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.REINFORCED_PISTON_BLOCK_ENTITY.get(), ReinforcedPistonHeadRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.RETINAL_SCANNER_BLOCK_ENTITY.get(), RetinalScannerRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.SECURE_REDSTONE_INTERFACE_BLOCK_ENTITY.get(), SecureRedstoneInterfaceRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.SECURE_TRADING_STATION_BLOCK_ENTITY.get(), SecureTradingStationRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.SECURITY_CAMERA_BLOCK_ENTITY.get(), SecurityCameraRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.SECRET_HANGING_SIGN_BLOCK_ENTITY.get(), SecretHangingSignRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.SECRET_SIGN_BLOCK_ENTITY.get(), SecretSignRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.SONIC_SECURITY_SYSTEM_BLOCK_ENTITY.get(), SonicSecuritySystemRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.TROPHY_SYSTEM_BLOCK_ENTITY.get(), TrophySystemRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.BLOCK_CHANGE_DETECTOR_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.CAGE_TRAP_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.DISGUISABLE_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.FLOOR_TRAP_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.INVENTORY_SCANNER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYCARD_READER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYPAD_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYPAD_BARREL_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYPAD_BLAST_FURNACE_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYPAD_DOOR_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYPAD_TRAPDOOR_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYPAD_FURNACE_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.KEYPAD_SMOKER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.LASER_BLOCK_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.OBSERVER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.PROTECTO_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.REINFORCED_DISPENSER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.REINFORCED_DROPPER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.REINFORCED_HOPPER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.RIFT_STABILIZER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.SCANNER_DOOR_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.SCANNER_TRAPDOOR_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)SCContent.USERNAME_LOGGER_BLOCK_ENTITY.get(), DisguisableBlockEntityRenderer::new);
   }

   @SubscribeEvent
   public static void registerEntityRenderers(RegisterLayerDefinitions event) {
      event.registerLayerDefinition(BULLET_LOCATION, BulletModel::createLayer);
      event.registerLayerDefinition(IMS_BOMB_LOCATION, IMSBombModel::createLayer);
      event.registerLayerDefinition(DISPLAY_CASE_LOCATION, DisplayCaseRenderer::createModelLayer);
      event.registerLayerDefinition(GLOW_DISPLAY_CASE_LOCATION, DisplayCaseRenderer::createModelLayer);
      event.registerLayerDefinition(SENTRY_LOCATION, SentryModel::createLayer);
      event.registerLayerDefinition(SECURITY_CAMERA_LOCATION, SecurityCameraModel::createLayer);
      event.registerLayerDefinition(SONIC_SECURITY_SYSTEM_LOCATION, SonicSecuritySystemModel::createLayer);
      event.registerLayerDefinition(SECURE_REDSTONE_INTERFACE_DISH_LAYER_LOCATION, SecureRedstoneInterfaceDishModel::createLayer);
   }

   @SubscribeEvent
   public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)SCContent.FLOOR_TRAP_CLOUD.get(), FloorTrapCloudParticle.Provider::new);
      event.registerSpriteSet((ParticleType)SCContent.INTERFACE_HIGHLIGHT.get(), InterfaceHighlightParticle.Provider::new);
   }

   @SubscribeEvent
   public static void onRegisterShaders(RegisterShadersEvent event) {
      ShaderInstance shader;
      try {
         shader = new ShaderInstance(event.getResourceProvider(), SecurityCraft.resLoc("frame_draw_fb_in_area"), DefaultVertexFormat.POSITION_TEX);
      } catch (IOException e) {
         throw new IllegalStateException("Camera feed shader does not exist", e);
      }

      event.registerShader(shader, loadedShader -> frameFeedShader = loadedShader);
   }

   @SubscribeEvent
   public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
      final BlockEntityWithoutLevelRenderer displayCaseItemRenderer = new DisplayCaseItemRenderer(false);
      final BlockEntityWithoutLevelRenderer glowDisplayCaseItemRenderer = new DisplayCaseItemRenderer(true);
      final BlockEntityWithoutLevelRenderer keypadChestItemRenderer = new KeypadChestItemRenderer();
      final BlockEntityWithoutLevelRenderer securityCameraItemRenderer = new SecurityCameraItemRenderer();
      event.registerItem(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return displayCaseItemRenderer;
         }
      }, new Item[]{(Item)SCContent.DISPLAY_CASE_ITEM.get()});
      event.registerItem(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return glowDisplayCaseItemRenderer;
         }
      }, new Item[]{(Item)SCContent.GLOW_DISPLAY_CASE_ITEM.get()});
      event.registerItem(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return keypadChestItemRenderer;
         }
      }, new Item[]{(Item)SCContent.KEYPAD_CHEST_ITEM.get()});
      event.registerItem(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return securityCameraItemRenderer;
         }
      }, new Item[]{((SecurityCameraBlock)SCContent.SECURITY_CAMERA.get()).asItem()});
      event.registerItem(
         new IClientItemExtensions() {
            private static final ArmPose TASER_ARM_POSE = (ArmPose)ClientHandler.TASER_ARM_POSE_PARAMS.getValue();

            public boolean applyForgeHandTransform(
               PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equippedProgress, float swingProgress
            ) {
               if (swingProgress < 0.001F) {
                  pose.translate(0.02F, -0.4F, -0.5F);
                  return true;
               } else {
                  return false;
               }
            }

            public ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
               return TASER_ARM_POSE;
            }
         },
         new Item[]{(Item)SCContent.TASER.get(), (Item)SCContent.TASER_POWERED.get()}
      );
   }

   private static void initTint() {
      for (Field field : SCContent.class.getFields()) {
         if (field.isAnnotationPresent(Reinforced.class)) {
            try {
               Block block = (Block)((DeferredBlock)field.get(null)).get();
               int customTint = field.getAnnotation(Reinforced.class).customTint();
               if (field.getAnnotation(Reinforced.class).hasReinforcedTint()) {
                  blocksWithReinforcedTint.put(block, customTint);
               } else if (customTint != -1) {
                  blocksWithCustomTint.put(block, customTint);
               }
            } catch (IllegalArgumentException | IllegalAccessException e) {
               e.printStackTrace();
            }
         }
      }

      blocksWithReinforcedTint.put((Block)SCContent.BLOCK_POCKET_MANAGER.get(), -15354974);
      blocksWithReinforcedTint.put((Block)SCContent.BLOCK_POCKET_WALL.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.CRYSTAL_QUARTZ_SLAB.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.SMOOTH_CRYSTAL_QUARTZ.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.CHISELED_CRYSTAL_QUARTZ.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.CRYSTAL_QUARTZ_BLOCK.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.CRYSTAL_QUARTZ_BRICKS.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.CRYSTAL_QUARTZ_PILLAR.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.CRYSTAL_QUARTZ_STAIRS.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.SMOOTH_CRYSTAL_QUARTZ_SLAB.get(), -15354974);
      blocksWithCustomTint.put((Block)SCContent.SMOOTH_CRYSTAL_QUARTZ_STAIRS.get(), -15354974);
   }

   @SubscribeEvent
   public static void onRegisterColorHandlersBlock(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
      initTint();
      blocksWithReinforcedTint.forEach(
         (block, tint) -> event.register(
            (state, level, pos, tintIndex) -> tintIndex == 0
               ? mixWithReinforcedTintIfEnabled(tint, level.getBlockEntity(pos) instanceof IOwnable ownable ? ownable : null)
               : -1,
            new Block[]{block}
         )
      );
      blocksWithCustomTint.forEach((block, tint) -> event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? tint : -1, new Block[]{block}));
      BlockColor disguisableBlockColor = (state, level, pos, tintIndex) -> {
         Block block = state.getBlock();
         if (block instanceof IDisguisable disguisedBlock) {
            Block blockFromItem = Block.byItem(disguisedBlock.getDisguisedStack(level, pos).getItem());
            BlockState defaultBlockState = blockFromItem.defaultBlockState();
            if (!defaultBlockState.isAir() && !(blockFromItem instanceof IDisguisable)) {
               return Minecraft.getInstance().getBlockColors().getColor(defaultBlockState, level, pos, tintIndex);
            }
         }

         return block instanceof IReinforcedBlock
            ? mixWithReinforcedTintIfEnabled(-1, level.getBlockEntity(pos) instanceof IOwnable ownable ? ownable : null)
            : -1;
      };
      event.register(disguisableBlockColor, disguisableBlocks.get());
      event.register(disguisableBlockColor, new Block[]{(Block)SCContent.SECURE_REDSTONE_INTERFACE.get()});
      event.register((state, level, pos, tintIndex) -> {
         if (tintIndex == 1 && !(Boolean)state.getValue(SnowyDirtBlock.SNOWY)) {
            int grassTint = level != null && pos != null ? BiomeColors.getAverageGrassColor(level, pos) : GrassColor.get(0.5, 1.0);
            return mixWithReinforcedTintIfEnabled(grassTint, level.getBlockEntity(pos) instanceof IOwnable ownable ? ownable : null);
         } else {
            return mixWithReinforcedTintIfEnabled(-1, level.getBlockEntity(pos) instanceof IOwnable ownable ? ownable : null);
         }
      }, new Block[]{(Block)SCContent.REINFORCED_GRASS_BLOCK.get()});
      event.register((state, level, pos, tintIndex) -> {
         if (tintIndex != 1) {
            return mixWithReinforcedTintIfEnabled(-1, level.getBlockEntity(pos) instanceof IOwnable ownable ? ownable : null);
         } else {
            return level != null && pos != null ? BiomeColors.getAverageWaterColor(level, pos) : -1;
         }
      }, new Block[]{(Block)SCContent.REINFORCED_WATER_CAULDRON.get()});
      event.register(
         (state, level, pos, tintIndex) -> {
            Direction direction = LaserFieldBlock.getFieldDirection(state);
            return iterateFields(
               level,
               pos,
               direction,
               (Integer)ConfigHandler.SERVER.laserBlockRange.get(),
               (Block)SCContent.LASER_BLOCK.get(),
               LaserBlockBlockEntity.class::isInstance,
               be -> ((LaserBlockBlockEntity)be).getLensContainer().getItem(direction.getOpposite().ordinal())
            );
         },
         new Block[]{(Block)SCContent.LASER_FIELD.get()}
      );
      event.register(
         (state, level, pos, tintIndex) -> {
            Direction direction = (Direction)state.getValue(InventoryScannerFieldBlock.FACING);
            return iterateFields(
               level,
               pos,
               direction,
               (Integer)ConfigHandler.SERVER.inventoryScannerRange.get(),
               (Block)SCContent.INVENTORY_SCANNER.get(),
               InventoryScannerBlockEntity.class::isInstance,
               be -> ((InventoryScannerBlockEntity)be).getLensContainer().getItem(0)
            );
         },
         new Block[]{(Block)SCContent.INVENTORY_SCANNER_FIELD.get()}
      );
   }

   public static int iterateFields(
      BlockAndTintGetter level,
      BlockPos pos,
      Direction direction,
      int range,
      Block block,
      Predicate<BlockEntity> beTest,
      Function<BlockEntity, ItemStack> lensGetter
   ) {
      try {
         return iterateFieldsInternal(level, pos, direction, range, block, beTest, lensGetter);
      } catch (Exception e1) {
         direction = direction.getOpposite();

         try {
            return iterateFieldsInternal(level, pos, direction, range, block, beTest, lensGetter);
         } catch (Exception var9) {
            return -1;
         }
      }
   }

   private static int iterateFieldsInternal(
      BlockAndTintGetter level,
      BlockPos pos,
      Direction direction,
      int range,
      Block block,
      Predicate<BlockEntity> beTest,
      Function<BlockEntity, ItemStack> lensGetter
   ) throws ArrayIndexOutOfBoundsException {
      MutableBlockPos mutablePos = new MutableBlockPos(pos.getX(), pos.getY(), pos.getZ());

      for (int i = 0; i < range; i++) {
         if (level.getBlockState(mutablePos).is(block)) {
            BlockEntity be = level.getBlockEntity(mutablePos);
            if (beTest.test(be)) {
               ItemStack stack = lensGetter.apply(be);
               if (stack.has(DataComponents.DYED_COLOR)) {
                  return ((DyedItemColor)stack.get(DataComponents.DYED_COLOR)).rgb();
               }
               break;
            }
         }

         mutablePos.move(direction);
      }

      return -1;
   }

   @SubscribeEvent
   public static void onRegisterColorHandlersItem(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) {
      blocksWithReinforcedTint.forEach(
         (item, tint) -> event.register((stack, tintIndex) -> tintIndex == 0 ? mixWithReinforcedTintIfEnabled(tint, null) : -1, new ItemLike[]{item})
      );
      blocksWithCustomTint.forEach((item, tint) -> event.register((stack, tintIndex) -> tintIndex == 0 ? tint : -1, new ItemLike[]{item}));
      event.register(
         (stack, tintIndex) -> tintIndex > 0 ? -1 : DyedItemColor.getOrDefault(stack, -13421773), new ItemLike[]{(ItemLike)SCContent.BRIEFCASE.get()}
      );
      event.register((stack, tintIndex) -> tintIndex > 0 ? -1 : DyedItemColor.getOrDefault(stack, -1), new ItemLike[]{(ItemLike)SCContent.LENS.get()});
      event.register((stack, tintIndex) -> {
         if (tintIndex == 1) {
            int grassTint = GrassColor.get(0.5, 1.0);
            return mixWithReinforcedTintIfEnabled(grassTint, null);
         } else {
            return (Integer)ConfigHandler.CLIENT.reinforcedBlockTintColor.get();
         }
      }, new ItemLike[]{(ItemLike)SCContent.REINFORCED_GRASS_BLOCK.get()});
      blocksWithReinforcedTint = null;
      blocksWithCustomTint = null;
   }

   public static int mixWithReinforcedTintIfEnabled(int tint, IOwnable ownable) {
      return ownable == null ? ARGB32.multiply(tint, 0xFF000000 | TintMode.color()) : TintMode.tint(Minecraft.getInstance().player, tint, ownable);
   }

   public static Player getClientPlayer() {
      return Minecraft.getInstance().player;
   }

   public static Level getClientLevel() {
      return Minecraft.getInstance().level;
   }

   public static void displayMRATScreen(ItemStack stack) {
      Minecraft.getInstance().setScreen(new MineRemoteAccessToolScreen(stack));
   }

   public static void displaySRATScreen(ItemStack stack) {
      Minecraft.getInstance().setScreen(new SentryRemoteAccessToolScreen(stack));
   }

   public static void displayEditModuleScreen(ItemStack stack) {
      Minecraft.getInstance().setScreen(new EditModuleScreen(stack));
   }

   public static void displayCameraMonitorScreen(ItemStack stack) {
      Minecraft.getInstance().setScreen(new CameraMonitorScreen(stack));
   }

   public static void displayFrameScreen(FrameBlockEntity be, boolean readOnly) {
      Minecraft.getInstance().setScreen(new FrameScreen(readOnly, be));
   }

   public static void displaySCManualScreen() {
      Minecraft.getInstance().setScreen(new SCManualScreen());
   }

   public static void displayEditSecretSignScreen(SecretSignBlockEntity be, boolean isFront) {
      Minecraft.getInstance().setScreen(new SignEditScreen(be, isFront, Minecraft.getInstance().isTextFilteringEnabled()));
   }

   public static void displayEditSecretHangingSignScreen(SecretHangingSignBlockEntity be, boolean isFront) {
      Minecraft.getInstance().setScreen(new HangingSignEditScreen(be, isFront, Minecraft.getInstance().isTextFilteringEnabled()));
   }

   public static void displaySonicSecuritySystemScreen(SonicSecuritySystemBlockEntity be) {
      Minecraft.getInstance().setScreen(new SonicSecuritySystemScreen(be));
   }

   public static void displayBriefcasePasscodeScreen(Component title) {
      Minecraft.getInstance().setScreen(new BriefcasePasscodeScreen(title, false));
   }

   public static void displayBriefcaseSetupScreen(Component title) {
      Minecraft.getInstance().setScreen(new BriefcasePasscodeScreen(title, true));
   }

   public static void displayUsernameLoggerScreen(UsernameLoggerBlockEntity be) {
      Minecraft.getInstance().setScreen(new UsernameLoggerScreen(be));
   }

   public static void displayUniversalKeyChangerScreen(BlockEntity be) {
      Minecraft.getInstance().setScreen(new KeyChangerScreen((IPasscodeProtected)be));
   }

   public static void displayUniversalKeyChangerScreen(Entity entity) {
      Minecraft.getInstance().setScreen(new KeyChangerScreen((IPasscodeProtected)entity));
   }

   public static void displayCheckPasscodeScreen(BlockEntity be) {
      Component displayName = (Component)(be instanceof Nameable nameable
         ? nameable.getDisplayName()
         : Component.translatable(be.getBlockState().getBlock().getDescriptionId()));
      Minecraft.getInstance().setScreen(new CheckPasscodeScreen((IPasscodeProtected)be, displayName));
   }

   public static void displayCheckPasscodeScreen(Entity entity) {
      Minecraft.getInstance().setScreen(new CheckPasscodeScreen((IPasscodeProtected)entity, entity.getDisplayName()));
   }

   public static void displaySetPasscodeScreen(BlockEntity be) {
      Component displayName = (Component)(be instanceof Nameable nameable
         ? nameable.getDisplayName()
         : Component.translatable(be.getBlockState().getBlock().getDescriptionId()));
      Minecraft.getInstance().setScreen(new SetPasscodeScreen((IPasscodeProtected)be, displayName));
   }

   public static void displaySetPasscodeScreen(Entity entity) {
      Minecraft.getInstance().setScreen(new SetPasscodeScreen((IPasscodeProtected)entity, entity.getDisplayName()));
   }

   public static void displaySSSItemScreen(ItemStack stack) {
      Minecraft.getInstance().setScreen(new SSSItemScreen(stack));
   }

   public static void displayRiftStabilizerScreen(RiftStabilizerBlockEntity be) {
      Minecraft.getInstance().setScreen(new RiftStabilizerScreen(be));
   }

   public static void displaySecureRedstoneInterfaceScreen(SecureRedstoneInterfaceBlockEntity be) {
      Minecraft.getInstance().setScreen(new SecureRedstoneInterfaceScreen(be));
   }

   public static void displayAlarmScreen(AlarmBlockEntity be) {
      Minecraft.getInstance().setScreen(new AlarmScreen(be, be.getSound().getLocation()));
   }

   public static void refreshModelData(BlockEntity be) {
      BlockPos pos = be.getBlockPos();
      be.requestModelDataUpdate();
      be.getLevel().getModelData(pos);
      ClientUtils.recompileChunk(pos);
   }

   public static boolean isPlayerMountedOnCamera() {
      return Minecraft.getInstance().cameraEntity instanceof SecurityCamera;
   }

   public static void putDisguisedBeRenderer(BlockEntity disguisableBlockEntity, ItemStack stack) {
      DISGUISED_BLOCK_RENDER_DELEGATE.putDelegateFor(
         disguisableBlockEntity,
         ((SavedBlockState)stack.getOrDefault(SCContent.SAVED_BLOCK_STATE, SavedBlockState.EMPTY)).state(),
         ((ItemContainerContents)stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)).copyOne()
      );
   }

   public static void updateBlockColorAroundPosition(BlockPos pos) {
      Minecraft.getInstance().levelRenderer.blockChanged(Minecraft.getInstance().level, pos, null, null, 0);
   }

   public static ShaderInstance getFrameFeedShader() {
      return frameFeedShader;
   }

   public static void setTextureGetter(Map<ResourceLocation, StitchResult> stitchResults) {
      textureGetter = (debugName, material) -> {
         StitchResult stitchResult = stitchResults.get(material.atlasLocation());
         TextureAtlasSprite sprite = stitchResult.getSprite(material.texture());
         return sprite != null ? sprite : stitchResult.missing();
      };
   }

   private static BlockModelRotation modelRotationFromDirection(Direction direction) {
      return switch (direction) {
         case DOWN -> BlockModelRotation.X180_Y0;
         case UP -> BlockModelRotation.X0_Y0;
         case NORTH -> BlockModelRotation.X90_Y0;
         case SOUTH -> BlockModelRotation.X90_Y180;
         case WEST -> BlockModelRotation.X90_Y270;
         case EAST -> BlockModelRotation.X90_Y90;
         default -> throw new MatchException(null, null);
      };
   }

   private static TextureGetter textureGetter() {
      return textureGetter;
   }
}
