package traben.entity_model_features.mixin.mixins;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import traben.entity_model_features.EMF;
import traben.entity_model_features.EMFManager;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.utils.EMFUtils;
import traben.entity_model_features.utils.UEntityTypes;

@Mixin(BlockEntityRenderers.class)
public class MixinBlockEntityRendererFactories {
   @Unique
   private static final List<String> emf$renderers = new ArrayList<>();

   @Inject(method = "createEntityRenderers", at = @At("RETURN"))
   private static void emf$clearMarker(Context args, CallbackInfoReturnable<Map<BlockEntityType<?>, BlockEntityRenderer>> cir) {
      if (!EMF.testForForgeLoadingError()) {
         EMFManager.getInstance().currentSpecifiedModelLoading.set("");
         EMFManager.getInstance().currentBlockEntityTypeLoading = null;
         if (((EMFConfig)EMF.config().getConfig()).logModelCreationData || ((EMFConfig)EMF.config().getConfig()).automaticModelExporting) {
            EMFUtils.log("Identified block entity renderers: " + emf$renderers);
         }

         emf$renderers.clear();
      }
   }

   @ModifyArg(method = "createEntityRenderers", at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V"))
   private static BiConsumer<BlockEntityType<?>, Object> setEmf$Model(BiConsumer<BlockEntityType<?>, Object> action) {
      return (type, idk) -> {
         emf$markLoading(type);
         action.accept(type, idk);
      };
   }

   @Unique
   private static void emf$markLoading(BlockEntityType<?> type) {
      if (!EMF.testForForgeLoadingError()) {
         EMFManager.getInstance().currentBlockEntityTypeLoading = type;
         EMFManager.getInstance().currentSpecifiedModelLoading.set(UEntityTypes.getSpecifiedModel(type));
         emf$renderers.add(EMFManager.getInstance().currentSpecifiedModelLoading.get());
         if (((EMFConfig)EMF.config().getConfig()).logModelCreationData) {
            EMFUtils.log("Seeing block entity renderer init for: " + EMFManager.getInstance().currentSpecifiedModelLoading.get());
         }
      }
   }
}
