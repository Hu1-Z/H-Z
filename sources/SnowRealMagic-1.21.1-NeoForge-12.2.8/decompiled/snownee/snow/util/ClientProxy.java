package snownee.snow.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.UnmodifiableIterator;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier.AfterBake;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier.OnLoad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import org.jetbrains.annotations.Nullable;
import snownee.snow.client.ClientHooks;
import snownee.snow.client.SnowVariantMetadataSectionSerializer;
import snownee.snow.client.model.ModelDefinition;
import snownee.snow.client.model.SnowCoveredModel;
import snownee.snow.client.model.SnowVariantModel;
import snownee.snow.client.model.WrapperUnbakedModel;

public class ClientProxy {
   public static BakedModel getBlockModel(BlockState state) {
      return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
   }

   public static BakedModel getBlockModel(ResourceLocation location) {
      return ((FabricBakedModelManager)Minecraft.getInstance().getModelManager()).getModel(location);
   }

   public static void onInitializeClient(IEventBus eventBus) {
      ModelLoadingPlugin.register(
         ctx -> {
            List<ResourceLocation> extraModels = Lists.newArrayList(new ResourceLocation[]{ClientHooks.OVERLAY_MODEL});
            ClientHooks.snowVariantMapping.clear();
            ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
            ModelBakery.MODEL_LISTER.listMatchingResources(resourceManager).forEach((key, resource) -> {
               ModelDefinition def;
               try {
                  def = (ModelDefinition)resource.metadata().getSection(SnowVariantMetadataSectionSerializer.SERIALIZER).orElse(null);
               } catch (IOException e) {
                  return;
               }

               addModelDefinition(ModelBakery.MODEL_LISTER.fileToId(key), def, extraModels);
            });
            FileToIdConverter srmVariantLister = new FileToIdConverter("srm_variants", ".json");
            srmVariantLister.listMatchingResources(resourceManager).forEach((key, resource) -> {
               ModelDefinition def;
               try (BufferedReader reader = resource.openAsReader()) {
                  def = SnowVariantMetadataSectionSerializer.SERIALIZER.fromJson(GsonHelper.parse(reader));
               } catch (IOException e) {
                  return;
               }

               addModelDefinition(srmVariantLister.fileToId(key), def, extraModels);
            });
            ctx.addModels(extraModels);
            Set<ModelResourceLocation> snowCoveredModelIds = Sets.newHashSet();
            Map<UnbakedModel, UnbakedModel> transform = Maps.newHashMap();

            for (Block block : CommonProxy.allSnowBlocks()) {
               UnmodifiableIterator var8 = block.getStateDefinition().getPossibleStates().iterator();

               while (var8.hasNext()) {
                  BlockState state = (BlockState)var8.next();
                  ModelResourceLocation modelId = BlockModelShaper.stateToModelLocation(BuiltInRegistries.BLOCK.getKey(block), state);
                  snowCoveredModelIds.add(modelId);
               }
            }

            ctx.modifyModelOnLoad()
               .register(
                  ModelModifier.WRAP_LAST_PHASE,
                  (OnLoad)(model, context) -> snowCoveredModelIds.contains(context.topLevelId())
                     ? transform.computeIfAbsent(model, $ -> new WrapperUnbakedModel($, SnowCoveredModel::new))
                     : model
               );
            ctx.modifyModelAfterBake().register(ModelModifier.WRAP_LAST_PHASE, (AfterBake)(model, context) -> {
               ModelState modelState = context.settings();
               if (model != null && modelState.getClass() == Variant.class) {
                  ModelDefinition def = ClientHooks.snowVariantMapping.get(context.resourceId());
                  if (def == null) {
                     return model;
                  }

                  Variant variantState = (Variant)modelState;
                  variantState = new Variant(def.model, variantState.getRotation(), variantState.isUvLocked(), variantState.getWeight());
                  BakedModel variantModel = context.baker().bake(def.model, variantState);
                  return (BakedModel)(variantModel == null ? model : new SnowVariantModel(model, variantModel, def.required));
               } else {
                  return model;
               }
            });
            ClientHooks.cachedOverlayModel = null;
            ClientHooks.cachedSnowModel = null;
         }
      );
      eventBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
         for (Block block : CommonProxy.allSnowBlocks()) {
            ItemBlockRenderTypes.setRenderLayer(block, ChunkRenderTypeSet.all());
         }
      }));
   }

   private static void addModelDefinition(ResourceLocation id, @Nullable ModelDefinition def, List<ResourceLocation> extraModels) {
      if (def != null && def.model != null) {
         ClientHooks.snowVariantMapping.put(id, def);
         extraModels.add(def.model);
         if (def.overrideBlocks != null) {
            for (ResourceLocation blockId : def.overrideBlocks) {
               Block block = (Block)BuiltInRegistries.BLOCK.get(blockId);
               if (block != Blocks.AIR) {
                  ClientHooks.overrideBlocks.add(block);
                  if (def.required) {
                     ClientHooks.requiredOverrideBlocks.add(block);
                  }
               }
            }
         }
      }
   }
}
