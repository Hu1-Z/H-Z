package com.euphoriapatches.euphoria_patcher.neoforge.mixin;

import com.euphoriapatches.euphoria_patcher.integration.iris.DimensionWildcardMap;
import com.euphoriapatches.euphoria_patcher.integration.iris.EuphoriaShaderPackCache;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.function.BiConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.ShaderPack", remap = false)
public class IrisModernShaderPackMixin {
   @Inject(method = "<init>(Ljava/nio/file/Path;Ljava/util/Map;Lcom/google/common/collect/ImmutableList;Z)V", at = @At("RETURN"), remap = false, require = 0)
   private void euphoriaPatcher$captureShaderPackBuild(
      Path root, Map<String, String> changedConfigs, @Coerce Object environmentDefines, boolean isZip, CallbackInfo ci
   ) {
      EuphoriaShaderPackCache.onGenuineShaderPackBuilt(root, changedConfigs, isZip, this);
   }

   @Inject(method = "<init>(Ljava/nio/file/Path;Ljava/util/Map;Lcom/google/common/collect/ImmutableList;)V", at = @At("RETURN"), remap = false, require = 0)
   private void euphoriaPatcher$captureShaderPackBuildNoZip(Path root, Map<String, String> changedConfigs, @Coerce Object environmentDefines, CallbackInfo ci) {
      EuphoriaShaderPackCache.onGenuineShaderPackBuilt(root, changedConfigs, false, this);
   }

   @Inject(method = "parseDimensionMap", at = @At("HEAD"), remap = false, require = 0)
   private static void euphoriaPatcher$beginDimensionParsing(
      Properties properties, String keyPrefix, String fileName, CallbackInfoReturnable<Map<Object, Object>> cir
   ) {
      DimensionWildcardMap.beginBuilding();
   }

   @ModifyArg(
      method = "parseDimensionMap",
      at = @At(value = "INVOKE", target = "Ljava/util/Properties;forEach(Ljava/util/function/BiConsumer;)V"),
      index = 0,
      remap = false,
      require = 0
   )
   private static BiConsumer<Object, Object> euphoriaPatcher$captureDimensionEntries(BiConsumer<Object, Object> originalConsumer) {
      return (keyObject, valueObject) -> {
         originalConsumer.accept(keyObject, valueObject);
         DimensionWildcardMap builder = DimensionWildcardMap.currentBuilder();
         if (builder != null && keyObject instanceof String && valueObject instanceof String) {
            String key = (String)keyObject;
            String value = (String)valueObject;
            if (key.startsWith("dimension.")) {
               key = key.substring("dimension.".length());

               for (String part : value.split("\\s+")) {
                  if (part.equals("*")) {
                     builder.registerEntry("*", "*", key);
                  } else {
                     builder.registerEntry(part, key);
                  }
               }
            }
         }
      };
   }

   @Inject(method = "parseDimensionMap", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
   private static void euphoriaPatcher$finishDimensionParsing(
      Properties properties, String keyPrefix, String fileName, CallbackInfoReturnable<Map<Object, Object>> cir
   ) {
      DimensionWildcardMap builder = DimensionWildcardMap.currentBuilder();
      if (builder != null) {
         cir.setReturnValue(builder);
      }

      DimensionWildcardMap.finishBuilding();
   }
}
