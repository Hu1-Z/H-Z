package com.atsuishio.superbwarfare.resource.model

import com.github.mcmodderanchor.simplebedrockmodel.v1.common.BoneIndexProvider
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockAnimationFile
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockModelPOJO
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.profiling.ProfilerFiller

@SourceDebugExtension(["SMAP\nBasicModelReloadListener.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BasicModelReloadListener.kt\ncom/atsuishio/superbwarfare/resource/model/BasicModelReloadListener\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n*L\n1#1,32:1\n216#2,2:33\n216#2,2:35\n*S KotlinDebug\n*F\n+ 1 BasicModelReloadListener.kt\ncom/atsuishio/superbwarfare/resource/model/BasicModelReloadListener\n*L\n20#1:33,2\n23#1:35,2\n*E\n"])
public open class BasicModelReloadListener(path: String) : BedrockModelReloadListener("models/bedrock/$path", "animations/bedrock/$path") {
   public override fun apply(map: Map<ResourceLocation, BedrockModelPOJO>, resourceManager: ResourceManager, profiler: ProfilerFiller) {
      super.apply(map, resourceManager, profiler)

      for (`element$iv` in map.entrySet()) {
         this.getModels().put(`element$iv`.getKey() as ResourceLocation, BakedBedrockModel.bake(`element$iv`.getValue() as BedrockModelPOJO))
      }

      for (var18 in this.getAnimFiles().entrySet()) {
         val var21: ResourceLocation = var18.getKey() as ResourceLocation
         val var22: BedrockAnimationFile = var18.getValue() as BedrockAnimationFile
         var var10000: ResourceLocation = this.getAnimPathToIds().get(var21)
         if (var10000 != null) {
            var10000 = this.getIdToModelPaths().get(var10000)
            if (var10000 != null) {
               val var24: BakedBedrockModel = this.getModels().get(var10000)
               if (var24 != null) {
                  this.getAnimations().put(var21, BedrockAnimation.createAnimation(var22, var24 as BoneIndexProvider))
               }
            }
         }
      }

      this.getAnimFiles().clear()
   }
}
