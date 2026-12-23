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

@SourceDebugExtension(["SMAP\nProjectileModelReloadListener.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ProjectileModelReloadListener.kt\ncom/atsuishio/superbwarfare/resource/model/ProjectileModelReloadListener\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,42:1\n216#2:43\n217#2:49\n216#2,2:50\n295#3,2:44\n295#3,2:47\n1#4:46\n*S KotlinDebug\n*F\n+ 1 ProjectileModelReloadListener.kt\ncom/atsuishio/superbwarfare/resource/model/ProjectileModelReloadListener\n*L\n20#1:43\n20#1:49\n33#1:50,2\n22#1:44,2\n23#1:47,2\n*E\n"])
public object ProjectileModelReloadListener : BasicModelReloadListener("projectile") {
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
         val var45: ResourceLocation
         if (id == null) {
            var45 = null
         } else {
            val var33: ResourceLocation = id
            val var43: java.util.Iterator = INSTANCE.getAnimPathToIds().entrySet().iterator()

            while (true) {
               if (var43.hasNext()) {
                  val `element$ivx`: Any = var43.next()
                  if (!((`element$ivx` as Entry).getValue() == var33)) {
                     continue
                  }

                  var44 = `element$ivx`
                  break
               }

               var44 = null
               break
            }

            var45 = if (var44 as Entry != null) (var44 as Entry).getKey() as ResourceLocation else null
         }

         val var46: BedrockAnimationFile = if (var45 != null) INSTANCE.getAnimFiles().get(var45) else null
         INSTANCE.getModels()
            .put(
               location,
               BakedBedrockModel.bake(
                  file,
                  (if (var46 != null) BakerOptions.ofAnimationFile(var46) else BakerOptions.defaults())
                     .withPreservedBoneRegexes(SetsKt.setOf(arrayOf("^move_.*", "flare")))
               )
            )
         }

      for (var26 in this.getAnimFiles().entrySet()) {
         val var29: ResourceLocation = var26.getKey() as ResourceLocation
         val var30: BedrockAnimationFile = var26.getValue() as BedrockAnimationFile
         var var48: ResourceLocation = INSTANCE.getAnimPathToIds().get(var29)
         if (var48 != null) {
            var48 = INSTANCE.getIdToModelPaths().get(var48)
            if (var48 != null) {
               val var50: BakedBedrockModel = INSTANCE.getModels().get(var48)
               if (var50 != null) {
                  INSTANCE.getAnimations().put(var29, BedrockAnimation.createAnimation(var30, var50 as BoneIndexProvider))
               }
            }
         }
      }

      this.getAnimFiles().clear()
   }
}
