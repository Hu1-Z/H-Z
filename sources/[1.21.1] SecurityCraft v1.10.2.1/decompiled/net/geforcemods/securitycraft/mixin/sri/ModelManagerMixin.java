package net.geforcemods.securitycraft.mixin.sri;

import com.google.common.collect.HashMultimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Map;
import net.geforcemods.securitycraft.ClientHandler;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.AtlasSet.StitchResult;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelManager.class)
public class ModelManagerMixin {
   @WrapOperation(
      method = "loadModels",
      at = @At(value = "INVOKE", target = "Lcom/google/common/collect/HashMultimap;create()Lcom/google/common/collect/HashMultimap;")
   )
   private static HashMultimap<ModelResourceLocation, Material> securitycraft$captureAtlasPreparations(
      Operation<HashMultimap<ModelResourceLocation, Material>> original,
      ProfilerFiller profiler,
      Map<ResourceLocation, StitchResult> stitchResults,
      ModelBakery modelBakery
   ) {
      ClientHandler.setTextureGetter(stitchResults);
      return (HashMultimap<ModelResourceLocation, Material>)original.call(new Object[0]);
   }
}
