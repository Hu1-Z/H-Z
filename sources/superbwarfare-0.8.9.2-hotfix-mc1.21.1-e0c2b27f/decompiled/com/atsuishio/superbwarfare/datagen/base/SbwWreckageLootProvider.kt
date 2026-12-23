package com.atsuishio.superbwarfare.datagen.base

import com.atsuishio.superbwarfare.data.loot.WreckageLootData
import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Builder
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.JsonUtil
import java.nio.file.Path
import java.util.ArrayList
import java.util.Arrays
import java.util.concurrent.CompletableFuture
import kotlin.jvm.functions.Function1
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackType
import net.minecraft.world.entity.EntityType
import net.neoforged.neoforge.common.data.ExistingFileHelper

@SourceDebugExtension(["SMAP\nSbwWreckageLootProvider.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SbwWreckageLootProvider.kt\ncom/atsuishio/superbwarfare/datagen/base/SbwWreckageLootProvider\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n+ 3 Json.kt\nkotlinx/serialization/json/JsonKt\n*L\n1#1,49:1\n37#2,2:50\n324#3:52\n*S KotlinDebug\n*F\n+ 1 SbwWreckageLootProvider.kt\ncom/atsuishio/superbwarfare/datagen/base/SbwWreckageLootProvider\n*L\n47#1:50,2\n40#1:52\n*E\n"])
public abstract class SbwWreckageLootProvider : DataProvider {
   public final val output: PackOutput
   public final val existingFileHelper: ExistingFileHelper
   protected final val lootData: MutableList<WreckageLootData>

   open fun SbwWreckageLootProvider(output: PackOutput, existingFileHelper: ExistingFileHelper) {
      this.output = output
      this.existingFileHelper = existingFileHelper
      this.lootData = ArrayList<>()
   }

   public abstract fun generate() {
   }

   public fun add(type: EntityType<out VehicleEntity>, builder: Builder) {
      val var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(type)
      this.lootData.add(builder.build(var10000))
   }

   public open fun run(pOutput: CachedOutput): CompletableFuture<*> {
      this.generate()
      val list: java.util.List = ArrayList()
      val consumer: Function1 = { data: WreckageLootData ->
         val id: ResourceLocation = data.id
         if (`this$0`.existingFileHelper.exists(id, PackType.SERVER_DATA, ".json", "sbw/loot")) {
            throw IllegalArgumentException("Duplicate wreckage loot data: $id")
         } else {
            val path: Path = `$pathProvider`.json(id)
            val `$this$encodeToJsonElement$iv`: Json = Json.Default as Json
            (Json.Default as Json).getSerializersModule()
            val var10001: CompletableFuture = DataProvider.saveStable(
               `$pOutput`,
               JsonUtil.toGson(`$this$encodeToJsonElement$iv`.encodeToJsonElement(WreckageLootData.Companion.serializer() as SerializationStrategy, data)),
               path
            )
            `$list`.add(var10001)
         }
      }

      for (loot in this.lootData) {
         consumer(loot)
      }

      val var10: Array<CompletableFuture> = list.toArray(arrayOfNulls(0))
      val var10000: CompletableFuture = CompletableFuture.allOf(Arrays.copyOf(var10, var10.length))
      return var10000
   }
}
