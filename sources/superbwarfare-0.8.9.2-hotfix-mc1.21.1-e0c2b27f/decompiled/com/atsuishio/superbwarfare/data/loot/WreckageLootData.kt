package com.atsuishio.superbwarfare.data.loot

import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool##Lambda_0_199
import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool##Lambda_1_199
import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Type##Lambda_0_132
import java.util.ArrayList
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.item.Item

@Serializable
public class WreckageLootData(id: ResourceLocation, pools: List<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool>) {
   @SerialName("ID")
   public final val id: ResourceLocation

   @SerialName("Pools")
   public final val pools: List<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool>

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/loot/WreckageLootData##Lambda_0_139())
   );

   init {
      this.id = id
      this.pools = pools
   }

   @SourceDebugExtension(["SMAP\nWreckageLootData.kt\nKotlin\n*S Kotlin\n*F\n+ 1 WreckageLootData.kt\ncom/atsuishio/superbwarfare/data/loot/WreckageLootData$Builder\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,109:1\n13805#2,2:110\n*S KotlinDebug\n*F\n+ 1 WreckageLootData.kt\ncom/atsuishio/superbwarfare/data/loot/WreckageLootData$Builder\n*L\n100#1:110,2\n*E\n"])
   public class Builder {
      public final val pools: MutableList<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool> = ArrayList() as java.util.List

      public fun addPool(pool: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Builder {
         this.pools.add(pool)
         return this
      }

      public fun addPool(pool: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Builder {
         this.pools.add(pool.build())
         return this
      }

      public fun addPool(vararg pool: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Builder {
         CollectionsKt.addAll(this.pools, pool)
         return this
      }

      public fun addPool(vararg pool: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Builder {
         for (`element$iv` in pool) {
            this.pools.add(((WreckageLootData.Pool.Builder)`element$iv`).build())
         }

         return this
      }

      public fun build(id: ResourceLocation): WreckageLootData {
         return WreckageLootData(id, this.pools)
      }
   }

   public companion object {
      public fun serializer(): KSerializer<WreckageLootData> {
         return WreckageLootData.$serializer.INSTANCE as KSerializer<WreckageLootData>
      }
   }

   @Serializable
   public class Entry(name: String, count: Int = 1, chance: Double = 1.0) {
      @SerialName("Name")
      public final val name: String

      @SerialName("Count")
      public final val count: Int

      @SerialName("Chance")
      public final val chance: Double

      init {
         this.name = name
         this.count = count
         this.chance = chance
      }

      public constructor(item: Item, count: Int = 1, chance: Double = 1.0)  {
         val var10001: java.lang.String = BuiltInRegistries.ITEM.getKey(item).toString()
         this(var10001, count, chance)
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Entry> {
            return WreckageLootData.Entry.$serializer.INSTANCE as KSerializer<WreckageLootData.Entry>
         }
      }
   }

   @Serializable
   public class Pool(entries: List<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Entry> = CollectionsKt.emptyList(),
      rolls: Int = 1,
      source: String = "@Default",
      type: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Type = WreckageLootData.Pool.Type.DEFAULT
   ) {
      @SerialName("Entries")
      public final val entries: List<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Entry>

      @SerialName("Rolls")
      public final val rolls: Int

      @SerialName("Source")
      public final val source: String

      @SerialName("Type")
      public final val type: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Type

      @JvmField
      @JvmStatic
      private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, Pool##Lambda_0_199()),
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, Pool##Lambda_1_199())
      );

      init {
         this.entries = entries
         this.rolls = rolls
         this.source = source
         this.type = type
      }

      fun Pool() {
         this(null, 0, null, null, 15, null)
      }

      public class Builder(rolls: Int = 1,
         source: String = "@Default",
         type: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Type = WreckageLootData.Pool.Type.DEFAULT
      ) {
         public final val rolls: Int

         public final var source: String
            internal set

         public final var type: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Type
            internal set

         public final val entries: MutableList<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Entry>

         init {
            this.rolls = rolls
            this.source = source
            this.type = type
            this.entries = ArrayList<>()
         }

         public fun addEntry(entry: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Entry): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder {
            this.entries.add(entry)
            return this
         }

         public fun addEntry(vararg entry: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Entry): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder {
            CollectionsKt.addAll(this.entries, entry)
            return this
         }

         public fun source(source: ResourceKey<DamageType>): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder {
            val var10001: java.lang.String = source.location().toString()
            this.source = var10001
            return this
         }

         public fun type(type: com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Type): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder {
            this.type = type
            return this
         }

         public fun build(): com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool {
            return WreckageLootData.Pool(this.entries, this.rolls, this.source, this.type)
         }

         fun Builder() {
            this(0, null, null, 7, null)
         }
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool> {
            return WreckageLootData.Pool.$serializer.INSTANCE as KSerializer<WreckageLootData.Pool>
         }
      }

      @Serializable
      public enum class Type {
         @SerialName("turret_only")
         TURRET_ONLY,
         @SerialName("vehicle_only")
         VEHICLE_ONLY,
         @SerialName("complete")
         COMPLETE,
         @SerialName("default")
         DEFAULT;

         @JvmStatic
         private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, Type##Lambda_0_132());

         @JvmStatic
         fun getEntries(): EnumEntries<WreckageLootData.Pool.Type> {
            $ENTRIES
         }

         public companion object {
            public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Type> {
               return this.get$cachedSerializer()
            }
         }
      }
   }
}
