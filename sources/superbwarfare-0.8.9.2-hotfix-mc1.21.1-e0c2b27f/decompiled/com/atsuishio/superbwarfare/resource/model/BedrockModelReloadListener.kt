package com.atsuishio.superbwarfare.resource.model

import com.atsuishio.superbwarfare.Mod
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.GsonUtil
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockAnimationFile
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockModelPOJO
import com.google.gson.Gson
import java.io.BufferedReader
import java.io.Closeable
import java.util.HashMap
import net.minecraft.resources.FileToIdConverter
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimplePreparableReloadListener
import net.minecraft.util.GsonHelper
import net.minecraft.util.profiling.ProfilerFiller

public abstract class BedrockModelReloadListener<T> : SimplePreparableReloadListener<java.util.Map<ResourceLocation, ? extends BedrockModelPOJO>> {
   public final val modelPath: String
   public final val animPath: String
   public final val gson: Gson
   public final val models: MutableMap<ResourceLocation, Any>
   public final val animFiles: MutableMap<ResourceLocation, BedrockAnimationFile>
   public final val animations: MutableMap<ResourceLocation, List<BedrockAnimation>>
   public final val idToModelPaths: MutableMap<ResourceLocation, ResourceLocation>
   public final val animPathToIds: MutableMap<ResourceLocation, ResourceLocation>

   @JvmOverloads
   open fun BedrockModelReloadListener(modelPath: java.lang.String, animPath: java.lang.String) {
      this.modelPath = modelPath
      this.animPath = animPath
      val var10001: Gson = GsonUtil.CLIENT_GSON
      this.gson = var10001
      this.models = HashMap<>()
      this.animFiles = HashMap<>()
      this.animations = HashMap<>()
      this.idToModelPaths = HashMap<>()
      this.animPathToIds = HashMap<>()
   }

   public open fun prepare(resourceManager: ResourceManager, profiler: ProfilerFiller): Map<ResourceLocation, BedrockModelPOJO> {
      val map: HashMap = HashMap()
      val modelConverter: FileToIdConverter = FileToIdConverter.json(this.modelPath)

      for (var6 in modelConverter.listMatchingResources(resourceManager).entrySet()) {
         val location: ResourceLocation = var6.getKey() as ResourceLocation
         val locationx: Resource = var6.getValue() as Resource
         var var39: ResourceLocation = modelConverter.fileToId(location)
         val var10000: java.lang.String = var39.getNamespace()
         val var10001: java.lang.String = var39.getPath()
         var39 = ResourceLocation.fromNamespaceAndPath(var10000, StringsKt.removeSuffix(var10001, ".geo"))

         try {
            val id: Closeable = locationx.openAsReader()
            var e: java.lang.Throwable = null

            try {
               val file: BedrockModelPOJO = map.put(location, GsonHelper.fromJson(this.gson, id as BufferedReader, BedrockModelPOJO.class) as BedrockModelPOJO) as BedrockModelPOJO
               this.idToModelPaths.put(var39, location)
               if (file != null) {
                  throw IllegalStateException("Duplicate model resource $location")
               }
            } catch (var32: java.lang.Throwable) {
               e = var32
               throw var32
            } finally {
               CloseableKt.closeFinally(id, e)
            }
         } catch (var34: Exception) {
            Mod.LOGGER.error("Error while reading model $location", var34)
         }
      }

      if (this.animPath.length() > 0) {
         val var35: FileToIdConverter = FileToIdConverter.json(this.animPath)

         for (var37 in var35.listMatchingResources(resourceManager).entrySet()) {
            val var38: ResourceLocation = var37.getKey() as ResourceLocation
            val var41: Resource = var37.getValue() as Resource
            var var43: ResourceLocation = var35.fileToId(var38)
            val var52: java.lang.String = var43.getNamespace()
            val var54: java.lang.String = var43.getPath()
            var43 = ResourceLocation.fromNamespaceAndPath(var52, StringsKt.removeSuffix(var54, ".animation"))

            try {
               val var45: Closeable = var41.openAsReader()
               var var47: java.lang.Throwable = null

               try {
                  val var51: BedrockAnimationFile = GsonHelper.fromJson(this.gson, var45 as BufferedReader, BedrockAnimationFile.class) as BedrockAnimationFile
                  val var53: java.util.Map = this.animFiles
                  val existed: BedrockAnimationFile = var53.put(var38, var51)
                  this.animPathToIds.put(var38, var43)
                  if (existed != null) {
                     throw IllegalStateException("Duplicate animation resource $var38")
                  }
               } catch (var29: java.lang.Throwable) {
                  var47 = var29
                  throw var29
               } finally {
                  CloseableKt.closeFinally(var45, var47)
               }
            } catch (var31: Exception) {
               Mod.LOGGER.error("Error while reading animation $var38", var31)
            }
         }
      }

      return map
   }

   public open fun apply(map: Map<ResourceLocation, BedrockModelPOJO>, resourceManager: ResourceManager, profiler: ProfilerFiller) {
      this.models.clear()
      this.animations.clear()
   }

   public fun getModel(path: ResourceLocation): Any? {
      return this.models.get(path)
   }

   public fun getAnimation(path: ResourceLocation): List<BedrockAnimation>? {
      return this.animations.get(path)
   }

   @JvmOverloads
   open fun BedrockModelReloadListener(modelPath: java.lang.String) {
      this(modelPath, null, 2, null)
   }
}
