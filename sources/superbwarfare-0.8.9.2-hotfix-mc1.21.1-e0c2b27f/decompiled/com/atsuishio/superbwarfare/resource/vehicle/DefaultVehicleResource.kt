package com.atsuishio.superbwarfare.resource.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.IDBasedData
import com.atsuishio.superbwarfare.data.ObjectToList
import com.atsuishio.superbwarfare.resource.ModelResource
import com.atsuishio.superbwarfare.script.ScriptMath
import com.atsuishio.superbwarfare.script.VehicleScriptManager
import com.atsuishio.superbwarfare.script.VehicleScriptManager.ScriptFunction
import java.io.BufferedReader
import java.io.Closeable
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource
import org.apache.logging.log4j.Marker
import org.apache.logging.log4j.MarkerManager
import org.joml.Quaterniond
import org.joml.Quaternionf
import org.mozillaa.javascript.NativeJavaClass
import org.mozillaa.javascript.Script
import org.mozillaa.javascript.Scriptable
import org.mozillaa.javascript.ScriptableObject

@Serializable
@SourceDebugExtension(["SMAP\nDefaultVehicleResource.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DefaultVehicleResource.kt\ncom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,103:1\n1011#2,2:104\n1#3:106\n*S KotlinDebug\n*F\n+ 1 DefaultVehicleResource.kt\ncom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource\n*L\n62#1:104,2\n*E\n"])
public class DefaultVehicleResource : IDBasedData<DefaultVehicleResource> {
   @Transient
   private final var id: String = ""

   @Deprecated(message = "Use models instead", replaceWith = @ReplaceWith(expression = "getModels()", imports = {}))
   @SerialName("Model")
   private final val model: ModelResource?

   @Deprecated(message = "Use models instead", replaceWith = @ReplaceWith(expression = "getModels()", imports = {}))
   @SerialName("LODDistance")
   public final var lodDistance: ObjectToList<Double> = ObjectToList(48.0, 96.0)

   @SerialName("Animation")
   public final val animation: ResourceLocation?

   @SerialName("Models")
   private final val models: ObjectToList<VehicleModelPojo> = ObjectToList()

   @SerialName("Script")
   private final val script: ResourceLocation?

   @SerialName("Sponsor")
   public final val sponsor: SponsorInfo?

   @Transient
   private final var scriptCache: ScriptFunction?

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource##Lambda_2_477()),
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource##Lambda_3_477()),
      null,
      null
   );

   public override fun getId(): String {
      return this.id
   }

   public override fun setId(id: String) {
      this.id = id
   }

   @Deprecated(message = "Use models instead", replaceWith = @ReplaceWith(expression = "getModels()", imports = []))
   public fun getModel(): ModelResource {
      var var10000: ModelResource = this.model
      if (this.model == null) {
         var10000 = ModelResource()
      }

      return var10000
   }

   public fun getModels(): List<VehicleModelPojo> {
      val list: java.util.List = this.models.list
      val `$this$sortBy$iv`: java.util.List = this.models.list
      if (this.models.list.size() > 1) {
         CollectionsKt.sortWith(`$this$sortBy$iv`, DefaultVehicleResource$getModels$$inlined$sortBy$1())
      }

      return list
   }

   public fun getScript(): ScriptFunction? {
      if (this.scriptCache != null) {
         val var10000: VehicleScriptManager.ScriptFunction = this.scriptCache
         return var10000
      } else if (this.script == null) {
         return null
      } else {
         var resource: VehicleScriptManager.ScriptFunction
         try {
            val var13: Optional = mc.getResourceManager().getResource(this.script)
            if (var13.isEmpty()) {
               return null
            }

            val script: Closeable = (var13.get() as Resource).openAsReader()
            var scope: java.lang.Throwable = null

            var var16: java.lang.String
            try {
               val func: BufferedReader = script as BufferedReader
               var16 = StringsKt.trim(TextStreamsKt.readText(func)).toString()
            } catch (var10: java.lang.Throwable) {
               scope = var10
               throw var10
            } finally {
               CloseableKt.closeFinally(script, scope)
            }

            if (!VehicleScriptManager.INSTANCE.RHINO_CONTEXT.stringIsCompilableUnit(var16)) {
               Mod.LOGGER.error(MARKER, "Failed to compile script: $var16")
               return null
            }

            val var14: Script = VehicleScriptManager.INSTANCE.RHINO_CONTEXT.compileString(var16, this.script.toString(), 1, null)
            val var15: Scriptable = VehicleScriptManager.INSTANCE.RHINO_CONTEXT.newObject(VehicleScriptManager.INSTANCE.SHARED_SCOPE as Scriptable)
            var15.setParentScope(VehicleScriptManager.INSTANCE.SHARED_SCOPE as Scriptable)
            ScriptableObject.putProperty(var15, "JsMath", ScriptMath.INSTANCE)
            ScriptableObject.putProperty(var15, "Quaterniond", NativeJavaClass(var15, Quaterniond::class.java))
            ScriptableObject.putProperty(var15, "Quaternionf", NativeJavaClass(var15, Quaternionf::class.java))
            var14.exec(VehicleScriptManager.INSTANCE.RHINO_CONTEXT, var15, var15)
            val var17: VehicleScriptManager.ScriptFunction = VehicleScriptManager.ScriptFunction(var14, var15)
            this.scriptCache = var17
            resource = var17
         } catch (var12: Exception) {
            Mod.LOGGER.error(MARKER, "Failed to load script: ${this.script}", var12)
            resource = null
         }

         return resource
      }
   }

   @JvmStatic
   fun {
      val var10000: Marker = MarkerManager.getMarker("VehicleResource")
      MARKER = var10000
   }

   public companion object {
      private final val MARKER: Marker

      public fun serializer(): KSerializer<DefaultVehicleResource> {
         return DefaultVehicleResource.$serializer.INSTANCE as KSerializer<DefaultVehicleResource>
      }
   }
}
