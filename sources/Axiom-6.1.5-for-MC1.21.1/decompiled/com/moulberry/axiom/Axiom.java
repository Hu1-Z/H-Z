package com.moulberry.axiom;

import com.moulberry.axiom.block_maps.BlockColourMap;
import com.moulberry.axiom.blueprint.ServerBlueprintManager;
import com.moulberry.axiom.capabilities.BuildSymmetry;
import com.moulberry.axiom.capabilities.Tinker;
import com.moulberry.axiom.configuration.AxiomConfig;
import com.moulberry.axiom.configuration.legacy.LegacyConfiguration;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.displayentity.ItemList;
import com.moulberry.axiom.downgrade.DowngradeVersionList;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.tutorial.TutorialManager;
import com.moulberry.axiom.hooks.ServerLevelExt;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.packets.AxiomClientboundAckWorldProperties;
import com.moulberry.axiom.packets.AxiomClientboundAddServerHeightmap;
import com.moulberry.axiom.packets.AxiomClientboundAnnotationUpdate;
import com.moulberry.axiom.packets.AxiomClientboundCustomBlocks;
import com.moulberry.axiom.packets.AxiomClientboundEditorWarning;
import com.moulberry.axiom.packets.AxiomClientboundEnable;
import com.moulberry.axiom.packets.AxiomClientboundGoodbye;
import com.moulberry.axiom.packets.AxiomClientboundHello;
import com.moulberry.axiom.packets.AxiomClientboundIgnoreDisplayEntities;
import com.moulberry.axiom.packets.AxiomClientboundMarkerData;
import com.moulberry.axiom.packets.AxiomClientboundMarkerNbtResponse;
import com.moulberry.axiom.packets.AxiomClientboundRegisterCustomBlockV2;
import com.moulberry.axiom.packets.AxiomClientboundRegisterCustomItems;
import com.moulberry.axiom.packets.AxiomClientboundRegisterWorldProperties;
import com.moulberry.axiom.packets.AxiomClientboundResponseChunkData;
import com.moulberry.axiom.packets.AxiomClientboundResponseEntityData;
import com.moulberry.axiom.packets.AxiomClientboundRestrictions;
import com.moulberry.axiom.packets.AxiomClientboundSetWorldProperty;
import com.moulberry.axiom.packets.AxiomClientboundUpdateAvailableDispatchSends;
import com.moulberry.axiom.packets.AxiomServerboundAnnotationUpdate;
import com.moulberry.axiom.packets.AxiomServerboundDeleteEntity;
import com.moulberry.axiom.packets.AxiomServerboundFixArea;
import com.moulberry.axiom.packets.AxiomServerboundHello;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.moulberry.axiom.packets.AxiomServerboundMarkerNbtRequest;
import com.moulberry.axiom.packets.AxiomServerboundRequestChunkData;
import com.moulberry.axiom.packets.AxiomServerboundRequestEntityData;
import com.moulberry.axiom.packets.AxiomServerboundSetBlock;
import com.moulberry.axiom.packets.AxiomServerboundSetBuffer;
import com.moulberry.axiom.packets.AxiomServerboundSetFlySpeed;
import com.moulberry.axiom.packets.AxiomServerboundSetGameMode;
import com.moulberry.axiom.packets.AxiomServerboundSetNoPhysicalTrigger;
import com.moulberry.axiom.packets.AxiomServerboundSetTime;
import com.moulberry.axiom.packets.AxiomServerboundSetWorldProperty;
import com.moulberry.axiom.packets.AxiomServerboundSpawnEntity;
import com.moulberry.axiom.packets.AxiomServerboundTeleport;
import com.moulberry.axiom.packets.AxiomServerboundTickBlocks;
import com.moulberry.axiom.packets.AxiomServerboundTunnel;
import com.moulberry.axiom.packets.blueprint.AxiomClientboundBlueprintManifest;
import com.moulberry.axiom.packets.blueprint.AxiomClientboundResponseBlueprint;
import com.moulberry.axiom.packets.blueprint.AxiomServerboundRequestBlueprint;
import com.moulberry.axiom.packets.blueprint.AxiomServerboundUploadBlueprint;
import com.moulberry.axiom.render.BiomeOverlayRenderer;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.render.CollisionMeshOverlayRenderer;
import com.moulberry.axiom.render.ShaderManager;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.utils.DFUHelper;
import com.moulberry.axiom.utils.IrisApiWrapper;
import com.moulberry.axiom.utils.NvidiumApiWrapper;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_properties.AxiomGameRules;
import com.moulberry.axiοm.utils.Authorization;
import com.moulberry.lattice.Lattice;
import com.moulberry.lattice.element.LatticeElements;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.client.player.ClientPickBlockGatherCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndWorldTick;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3264;
import net.minecraft.class_3300;
import net.minecraft.class_3965;
import net.minecraft.class_437;
import net.minecraft.class_5321;
import net.minecraft.class_239.class_240;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Axiom implements ModInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("axiom");
   private static Axiom INSTANCE;
   private Path configDirectory;
   private Path blueprintDirectory;
   private boolean shouldInitializeServerBlueprints = false;
   public static boolean enableAssertions = FabricLoader.getInstance().isDevelopmentEnvironment();
   public static AxiomConfig configuration = null;
   private static LatticeElements configElements = null;

   public static Axiom getInstance() {
      return INSTANCE;
   }

   public Path getConfigDirectory() {
      return this.configDirectory;
   }

   public Path getBlueprintDirectory() {
      return this.blueprintDirectory;
   }

   public void onInitialize() {
      INSTANCE = this;
      LOGGER.info("Initializing " + Authorization.getUserAgent());
      AxiomGameRules.register();
      this.configDirectory = FabricLoader.getInstance().getConfigDir().resolve("axiom");
      if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
         DFUHelper.checkContainerFormat();
         IrisApiWrapper.setupIfIrisInstalled();
         NvidiumApiWrapper.setupIfNvidiumInstalled();
         ToolManager.initializeTools();
         configuration = AxiomConfig.tryLoadFromFolder(this.configDirectory);
         LegacyConfiguration.tryLoadAndApplyLegacy(
            this.configDirectory.resolve("axiom.hocon"), this.configDirectory.resolve(".axiominternal.hocon"), configuration
         );
         Keybinds.load(configuration);
         EditorWindowType.setOpenByName(configuration.internal.openEditorWindowTypes);
         configElements = configuration.createElements();
         if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            class_310.method_1551().method_18858(() -> Lattice.performTest(configElements));
         }

         this.blueprintDirectory = this.configDirectory.resolve("blueprints");
         this.clearEmptyHistory();
         String customBlueprintPath = configuration.blueprint.customPath.trim();
         if (!customBlueprintPath.isEmpty()) {
            Path path = Path.of(customBlueprintPath);
            if (Files.exists(path)) {
               if (Files.isDirectory(path)) {
                  this.blueprintDirectory = path;
               } else {
                  LOGGER.error("Unable to set custom blueprint path, {} is not a directory", path);
               }
            } else {
               LOGGER.error("Unable to set custom blueprint path, folder {} does not exist", path);
            }
         }

         try {
            Files.createDirectories(this.blueprintDirectory);
         } catch (Exception var4) {
         }

         Authorization.checkCommercial(class_310.method_1551().method_1548().method_44717());
         ClientPickBlockGatherCallback.EVENT.register((ClientPickBlockGatherCallback)(player, result) -> {
            if (result.method_17783() == class_240.field_1332 && result instanceof class_3965 blockHitResult) {
               class_2680 blockState = player.method_37908().method_8320(blockHitResult.method_17777());
               CustomBlockState customBlockState = ServerCustomBlocks.getCustomStateFor(blockState);
               if (customBlockState != null) {
                  return customBlockState.getCustomBlock().axiom$customPickBlockStack();
               }
            }

            return class_1799.field_8037;
         });
         ShaderManager.INSTANCE.register();
         ResourceManagerHelper.get(class_3264.field_14188).registerReloadListener(ShaderManager.INSTANCE);
         ResourceManagerHelper.get(class_3264.field_14188).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            public class_2960 getFabricId() {
               return class_2960.method_60654("axiom:blocklist");
            }

            public void method_14491(class_3300 resourceManager) {
               EditorUI.getBlockList().markNeedsReload();
               ItemList.INSTANCE.markDirty();
               BlockColourMap.invalidateCache();
               StaticValues.staticPackReloadIndex++;
               CollisionMeshOverlayRenderer.clearBlockStateShouldRenderCache();
               Tinker.clearRegistryDerivedData();
            }
         });
         TutorialManager.initialize();
         ClientEvents.register();
         AxiomClient.updateItemBlockRenderTypes();
         if (FabricLoader.getInstance().isDevelopmentEnvironment() && DowngradeVersionList.getVersionStrings() == null) {
            throw new RuntimeException("Missing downgrade data!");
         }
      }

      if (AxiomServer.supportsServerBlueprints()) {
         this.blueprintDirectory = this.configDirectory.resolve("blueprints");

         try {
            Files.createDirectories(this.blueprintDirectory);
         } catch (Exception var3) {
         }

         this.shouldInitializeServerBlueprints = true;
      }

      AxiomServer.register();
      ServerTickEvents.END_WORLD_TICK.register((EndWorldTick)world -> {
         ((ServerLevelExt)world).axiom$processTasks();
         if (this.shouldInitializeServerBlueprints) {
            this.shouldInitializeServerBlueprints = false;
            ServerBlueprintManager.initialize(this.blueprintDirectory);
         }
      });
      AxiomClientboundHello.register();
      AxiomClientboundGoodbye.register();
      AxiomClientboundEnable.register();
      AxiomClientboundAckWorldProperties.register();
      AxiomClientboundSetWorldProperty.register();
      AxiomClientboundCustomBlocks.register();
      AxiomClientboundRegisterCustomBlockV2.register();
      AxiomClientboundEditorWarning.register();
      AxiomClientboundIgnoreDisplayEntities.register();
      AxiomClientboundRegisterCustomItems.register();
      AxiomClientboundAnnotationUpdate.register();
      AxiomClientboundAddServerHeightmap.register();
      AxiomClientboundResponseChunkData.register();
      AxiomClientboundRegisterWorldProperties.register();
      AxiomClientboundRestrictions.register();
      AxiomClientboundMarkerData.register();
      AxiomClientboundMarkerNbtResponse.register();
      AxiomClientboundBlueprintManifest.register();
      AxiomClientboundResponseBlueprint.register();
      AxiomClientboundResponseEntityData.register();
      AxiomClientboundUpdateAvailableDispatchSends.register();
      AxiomServerboundTunnel.register();
      AxiomServerboundHello.register();
      AxiomServerboundAnnotationUpdate.register();
      AxiomServerboundSetTime.register();
      AxiomServerboundSetWorldProperty.register();
      AxiomServerboundSetGameMode.register();
      AxiomServerboundSetNoPhysicalTrigger.register();
      AxiomServerboundSetFlySpeed.register();
      AxiomServerboundTeleport.register();
      AxiomServerboundSetBlock.register();
      AxiomServerboundSetBuffer.register();
      AxiomServerboundRequestChunkData.register();
      AxiomServerboundManipulateEntity.register();
      AxiomServerboundSpawnEntity.register();
      AxiomServerboundDeleteEntity.register();
      AxiomServerboundMarkerNbtRequest.register();
      AxiomServerboundRequestBlueprint.register();
      AxiomServerboundUploadBlueprint.register();
      AxiomServerboundRequestEntityData.register();
      AxiomServerboundTickBlocks.register();
      AxiomServerboundFixArea.register();
   }

   public static class_437 createConfigScreen(class_437 oldScreen) {
      return Lattice.createConfigScreen(configElements, configuration::saveToDefaultFolder, oldScreen);
   }

   public static void openConfigScreen(class_437 oldScreen) {
      class_310.method_1551().field_1705.field_2035.method_1507(createConfigScreen(oldScreen));
   }

   private void clearEmptyHistory() {
      Path historyFolder = this.configDirectory.resolve("history");
      if (Files.exists(historyFolder)) {
         try (DirectoryStream<Path> folders = Files.newDirectoryStream(historyFolder)) {
            for (Path folder : folders) {
               boolean isEmpty;
               try (DirectoryStream<Path> children = Files.newDirectoryStream(folder)) {
                  isEmpty = !children.iterator().hasNext();
               }

               if (isEmpty) {
                  Files.delete(folder);
               }
            }
         } catch (IOException e) {
            LOGGER.error("Failed to clear empty history folders", e);
         }
      }
   }

   public void dimensionChanged(class_5321<class_1937> resourceKey) {
      ChunkRenderOverrider.clear();
      BiomeOverlayRenderer.INSTANCE.clear();
      CollisionMeshOverlayRenderer.INSTANCE.clear();
      Dispatcher.reset();
      BuildSymmetry.clear();
      MarkerEntityManipulator.clear();
   }

   public static boolean isDebugEnvironment() {
      return true;
   }

   public static void dbg(String string) {
      LOGGER.info(string);
   }

   public static boolean hasStarlight() {
      return FabricLoader.getInstance().isModLoaded("starlight") || FabricLoader.getInstance().isModLoaded("scalablelux");
   }
}
