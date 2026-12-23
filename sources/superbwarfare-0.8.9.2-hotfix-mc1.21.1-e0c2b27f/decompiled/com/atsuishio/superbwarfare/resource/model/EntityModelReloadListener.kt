package com.atsuishio.superbwarfare.resource.model

import com.github.mcmodderanchor.simplebedrockmodel.v1.common.BoneIndexProvider
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockAnimationFile
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockModelPOJO
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakerOptions
import java.util.Map.Entry
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.profiling.ProfilerFiller

@SourceDebugExtension(["SMAP\nEntityModelReloadListener.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EntityModelReloadListener.kt\ncom/atsuishio/superbwarfare/resource/model/EntityModelReloadListener\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,42:1\n216#2:43\n217#2:49\n216#2,2:50\n295#3,2:44\n295#3,2:47\n1#4:46\n*S KotlinDebug\n*F\n+ 1 EntityModelReloadListener.kt\ncom/atsuishio/superbwarfare/resource/model/EntityModelReloadListener\n*L\n20#1:43\n20#1:49\n33#1:50,2\n22#1:44,2\n23#1:47,2\n*E\n"])
public object EntityModelReloadListener : BasicModelReloadListener("entity") {
   public override fun apply(map: Map<ResourceLocation, BedrockModelPOJO>, resourceManager: ResourceManager, profiler: ProfilerFiller) {
      this.getModels().clear()
      this.getAnimations().clear()

      for (`element$iv` in map.entrySet()) {
         val location: ResourceLocation = `element$iv`.getKey() as ResourceLocation
         val file: BedrockModelPOJO = `element$iv`.getValue() as BedrockModelPOJO
         val model: java.util.Iterator = INSTANCE.getIdToModelPaths().entrySet().iterator()

         var var10000: Any
         while (true) {
            if (!model.hasNext()) {
               var10000 = null
               break
            }

            val `element$ivx`: Any = model.next()
            if ((`element$ivx` as Entry).getValue() == location) {
               var10000 = `element$ivx`
               break
            }
         }

         val id: ResourceLocation = if (var10000 as Entry != null) (var10000 as Entry).getKey() as ResourceLocation else null
         val var44: ResourceLocation
         if (id == null) {
            var44 = null
         } else {
            val var33: ResourceLocation = id
            val var42: java.util.Iterator = INSTANCE.getAnimPathToIds().entrySet().iterator()

            while (true) {
               if (var42.hasNext()) {
                  val `element$ivx`: Any = var42.next()
                  if (!((`element$ivx` as Entry).getValue() == var33)) {
                     continue
                  }

                  var43 = `element$ivx`
                  break
               }

               var43 = null
               break
            }

            var44 = if (var43 as Entry != null) (var43 as Entry).getKey() as ResourceLocation else null
         }

         val var45: BedrockAnimationFile = if (var44 != null) INSTANCE.getAnimFiles().get(var44) else null
         INSTANCE.getModels()
            .put(
               location,
               BakedBedrockModel.bake(
                  file,
                  (if (var45 != null) BakerOptions.ofAnimationFile(var45) else BakerOptions.defaults()).withPreservedBoneRegexes(SetsKt.setOf("^move_.*"))
               )
            )
         }

      for (var26 in this.getAnimFiles().entrySet()) {
         val var29: ResourceLocation = var26.getKey() as ResourceLocation
         val var30: BedrockAnimationFile = var26.getValue() as BedrockAnimationFile
         var var46: ResourceLocation = INSTANCE.getAnimPathToIds().get(var29)
         if (var46 != null) {
            var46 = INSTANCE.getIdToModelPaths().get(var46)
            if (var46 != null) {
               val var48: BakedBedrockModel = INSTANCE.getModels().get(var46)
               if (var48 != null) {
                  INSTANCE.getAnimations().put(var29, BedrockAnimation.createAnimation(var30, var48 as BoneIndexProvider))
               }
            }
         }
      }

      this.getAnimFiles().clear()
   }
}
