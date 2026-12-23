package net.karto.mc2.mc2_interactivefoliage.platform.neoforge;

import com.github.razorplay01.sway.api.SwayAPI;
import com.github.razorplay01.sway.platform.neoforge.util.SwayModel;
import com.google.common.collect.UnmodifiableIterator;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer;
import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageSplit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.event.level.ChunkEvent.Load;
import net.neoforged.neoforge.event.level.ChunkEvent.Unload;

@EventBusSubscriber(modid = "mc2_interactivefoliage", value = Dist.CLIENT)
public final class NeoforgeFoliageHooks {
   private static final Map<ModelResourceLocation, BakedModel> PLAIN_MODELS = new HashMap<>();
   private static Field swayParent;
   private static boolean swayParentMissing;

   private NeoforgeFoliageHooks() {
   }

   @SubscribeEvent
   public static void onRenderLevelStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_CUTOUT_BLOCKS) {
         GpuFoliageRenderer.draw(event.getCamera().getPosition(), event.getFrustum(), event.getModelViewMatrix(), event.getProjectionMatrix());
      }
   }

   @SubscribeEvent
   public static void onChunkLoad(Load event) {
      if (event.getLevel() instanceof ClientLevel level && event.getChunk() instanceof LevelChunk chunk) {
         GpuFoliageRenderer.discoverChunk(level, chunk);
      }
   }

   @SubscribeEvent
   public static void onChunkUnload(Unload event) {
      if (event.getLevel() instanceof ClientLevel level && event.getChunk() instanceof LevelChunk chunk) {
         GpuFoliageRenderer.forgetChunk(level, chunk);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void keepPlainModels(ModifyBakingResult event) {
      PLAIN_MODELS.clear();

      for (Entry<ModelResourceLocation, BakedModel> entry : event.getModels().entrySet()) {
         if (isFoliageBlockModel(entry.getKey())) {
            PLAIN_MODELS.put(entry.getKey(), entry.getValue());
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void wrapModels(ModifyBakingResult event) {
      Map<ModelResourceLocation, BakedModel> models = event.getModels();

      for (ModelResourceLocation id : PLAIN_MODELS.keySet()) {
         BakedModel model = models.get(id);
         if (model != null) {
            models.put(id, new NeoforgeFoliageModel(model));
         }
      }

      for (Block block : BuiltInRegistries.BLOCK) {
         if (GpuFoliageSplit.mayWave(block)) {
            UnmodifiableIterator var11 = block.getStateDefinition().getPossibleStates().iterator();

            while (var11.hasNext()) {
               BlockState state = (BlockState)var11.next();
               BakedModel plain = PLAIN_MODELS.get(BlockModelShaper.stateToModelLocation(state));
               if (plain != null) {
                  GpuFoliageSplit.registerGpuModel(state, plain);
               }
            }
         }
      }

      PLAIN_MODELS.clear();

      for (Entry<ModelResourceLocation, BakedModel> entry : models.entrySet()) {
         if (entry.getValue() instanceof SwayModel sway && isPushedOnlyBlockModel(entry.getKey())) {
            BakedModel inside = insideSway(sway);
            if (inside != null) {
               entry.setValue(inside);
            }
         }
      }
   }

   private static BakedModel insideSway(SwayModel sway) {
      if (swayParentMissing) {
         return null;
      }

      try {
         if (swayParent == null) {
            swayParent = SwayModel.class.getDeclaredField("parent");
            swayParent.setAccessible(true);
         }

         return (BakedModel)swayParent.get(sway);
      } catch (ReflectiveOperationException | RuntimeException e) {
         swayParentMissing = true;
         ModTemplate.LOGGER.warn("Could not unwrap Sway's model of a block it only pushes; Snow! Real Magic's snow may not be drawn", e);
         return null;
      }
   }

   private static boolean isPushedOnlyBlockModel(ModelResourceLocation id) {
      return "inventory".equals(id.variant())
         ? false
         : BuiltInRegistries.BLOCK.getOptional(id.id()).map(block -> SwayAPI.isInteractive(block) && !GpuFoliageSplit.bends(block)).orElse(false);
   }

   @SubscribeEvent
   public static void registerShaders(RegisterShadersEvent event) throws IOException {
      event.registerShader(
         new ShaderInstance(
            event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath("mc2_interactivefoliage", "foliage_legacy"),
            GpuFoliageRenderer.legacyVertexFormat()
         ),
         GpuFoliageRenderer::onLegacyShaderLoaded
      );
   }

   private static boolean isFoliageBlockModel(ModelResourceLocation id) {
      return "inventory".equals(id.variant()) ? false : BuiltInRegistries.BLOCK.getOptional(id.id()).map(GpuFoliageSplit::mayWave).orElse(false);
   }
}
