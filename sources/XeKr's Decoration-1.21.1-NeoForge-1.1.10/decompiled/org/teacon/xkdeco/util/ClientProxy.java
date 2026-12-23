package org.teacon.xkdeco.util;

import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.util.Map;
import java.util.Optional;
import javax.annotation.ParametersAreNonnullByDefault;
import net.fabricmc.fabric.api.client.model.loading.v1.BlockStateResolver;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelResolver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import org.teacon.xkdeco.XKDeco;
import org.teacon.xkdeco.block.MimicWallBlock;
import org.teacon.xkdeco.client.model.AirDuctModel;
import org.teacon.xkdeco.client.model.MimicWallModel;
import org.teacon.xkdeco.client.renderer.BlockDisplayRenderer;
import org.teacon.xkdeco.client.renderer.HologramRenderer;
import org.teacon.xkdeco.client.renderer.ItemDisplayRenderer;
import org.teacon.xkdeco.init.MimicWallsLoader;
import org.teacon.xkdeco.init.XKDecoEntityTypes;

@Mod(value = "xkdeco", dist = Dist.CLIENT)
@ParametersAreNonnullByDefault
public final class ClientProxy {
   public static void setEntityRenderers(RegisterRenderers event) {
      event.registerBlockEntityRenderer((BlockEntityType)XKDecoEntityTypes.ITEM_DISPLAY.getOrCreate(), ItemDisplayRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)XKDecoEntityTypes.ITEM_PROJECTOR.getOrCreate(), ItemDisplayRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)XKDecoEntityTypes.BLOCK_DISPLAY.getOrCreate(), BlockDisplayRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)XKDecoEntityTypes.HOLOGRAM.getOrCreate(), HologramRenderer::new);
   }

   public ClientProxy(IEventBus modEventBus) {
      modEventBus.addListener(ClientProxy::setEntityRenderers);
      ModelLoadingPlugin.register(
         ctx -> {
            ResourceLocation airDuctModel = XKDeco.id("block/air_duct");
            ctx.resolveModel()
               .register(
                  (ModelResolver)context -> {
                     if (!context.id().equals(airDuctModel)) {
                        return null;
                     }

                     ResourceLocation file = ModelBakery.MODEL_LISTER.idToFile(context.id());
                     Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(file);
                     if (resource.isEmpty()) {
                        return null;
                     }

                     try (BufferedReader reader = resource.get().openAsReader()) {
                        JsonObject jsonObject = GsonHelper.parse(reader);
                        return !GsonHelper.getAsString(jsonObject, "xkdeco:loader").equals("xkdeco:air_duct")
                           ? null
                           : new AirDuctModel(
                              ResourceLocation.parse(GsonHelper.getAsString(jsonObject, "straight")),
                              ResourceLocation.parse(GsonHelper.getAsString(jsonObject, "corner")),
                              ResourceLocation.parse(GsonHelper.getAsString(jsonObject, "cover")),
                              ResourceLocation.parse(GsonHelper.getAsString(jsonObject, "frame"))
                           );
                     } catch (Exception e) {
                        XKDeco.LOGGER.error("Failed to load air duct model", e);
                        return null;
                     }
                  }
               );
            Map<WallBlock, MimicWallModel> wallModels = Maps.newHashMap();
            BlockStateResolver resolver = context -> {
               MimicWallModel wallModel = wallModels.computeIfAbsent(((MimicWallBlock)context.block()).getWallDelegate(), MimicWallModel::new);
               UnmodifiableIterator var3x = context.block().getStateDefinition().getPossibleStates().iterator();

               while (var3x.hasNext()) {
                  BlockState blockState = (BlockState)var3x.next();
                  context.setModel(blockState, wallModel);
               }
            };
            UnmodifiableIterator var4 = MimicWallsLoader.mimicWalls().iterator();

            while (var4.hasNext()) {
               MimicWallBlock block = (MimicWallBlock)var4.next();
               ctx.registerBlockStateResolver(block, resolver);
            }

            ctx.resolveModel().register((ModelResolver)context -> {
               ResourceLocation modelId = context.id();
               if (!modelId.getNamespace().equals("xkdeco")) {
                  return null;
               }

               if (!modelId.getPath().startsWith("block/mimic/") && !modelId.getPath().startsWith("item/mimic/")) {
                  return null;
               }

               ResourceLocation id = XKDeco.id(modelId.getPath().substring(modelId.getPath().indexOf(47) + 1));
               Block blockx = (Block)BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
               return blockx instanceof MimicWallBlock mimicWallBlock
                  ? wallModels.computeIfAbsent(mimicWallBlock.getWallDelegate(), MimicWallModel::new)
                  : null;
            });
         }
      );
   }
}
