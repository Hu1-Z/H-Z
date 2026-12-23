package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.data.gun.GunData
import io.netty.buffer.ByteBuf
import java.util.HashMap
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys
import org.jetbrains.annotations.NotNull

public object ModSerializers {
   public final val REGISTRY: DeferredRegister<EntityDataSerializer<*>>

   @JvmField
   @NotNull
   public final val INT_LIST_SERIALIZER: DeferredHolder<EntityDataSerializer<*>, EntityDataSerializer<List<Int>>>

   @JvmField
   @NotNull
   public final val FLOAT_LIST_SERIALIZER: DeferredHolder<EntityDataSerializer<*>, EntityDataSerializer<List<Float>>>

   @JvmField
   @NotNull
   public final val VEC3_SERIALIZER: DeferredHolder<EntityDataSerializer<*>, EntityDataSerializer<Vec3>>

   @JvmField
   @NotNull
   public final val VEHICLE_GUN_DATA_MAP_SERIALIZER: DeferredHolder<EntityDataSerializer<*>, EntityDataSerializer<Map<String, GunData>>>

   @JvmField
   @NotNull
   public final val SHORT_LIST_LIST_SERIALIZER: DeferredHolder<EntityDataSerializer<*>, EntityDataSerializer<List<List<Short>>>>

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(Keys.ENTITY_DATA_SERIALIZERS, "superbwarfare")
      REGISTRY = var10000
      val var0: DeferredHolder = REGISTRY.register("int_list_serializer", { 
         EntityDataSerializer.forValueType(ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()))
      })
      INT_LIST_SERIALIZER = var0
      val var1: DeferredHolder = REGISTRY.register("float_list_serializer", { 
         EntityDataSerializer.forValueType(ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()))
      })
      FLOAT_LIST_SERIALIZER = var1
      val var2: DeferredHolder = REGISTRY.register("vec3_serializer", { 
         EntityDataSerializer.forValueType(object : StreamCodec<ByteBuf, Vec3> {
            public open fun decode(buf: ByteBuf): Vec3 {
               Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble())
            }

            public open fun encode(buf: ByteBuf, vec: Vec3) {
               buf.writeDouble(vec.x)
               buf.writeDouble(vec.y)
               buf.writeDouble(vec.z)
            }
         })
      })
      VEC3_SERIALIZER = var2
      val var3: DeferredHolder = REGISTRY.register("vehicle_gun_data_map_serializer", { 
         object : EntityDataSerializer<Map<String, GunData>> {
            public open fun codec(): StreamCodec<in RegistryFriendlyByteBuf, Map<String, GunData>> {
               val var10000: StreamCodec = ByteBufCodecs.map({ it: Int ->
                  HashMap(it) as java.util.Map
               }, ByteBufCodecs.STRING_UTF8, GunData.VEHICLE_GUN_STREAM_CODEC)
               var10000
            }

            public open fun copy(map: Map<String, GunData>): Map<String, GunData> {
               val newMap: HashMap = HashMap()

               for (`element$iv` in map.entrySet()) {
                  newMap.put(`element$iv`.getKey() as java.lang.String, (`element$iv`.getValue() as GunData).copy())
               }

               newMap as java.util.Map
            }
         }
      })
      VEHICLE_GUN_DATA_MAP_SERIALIZER = var3
      val var4: DeferredHolder = REGISTRY.register("short_list_serializer", { 
         EntityDataSerializer.forValueType(ByteBufCodecs.SHORT.apply(ByteBufCodecs.list()).apply(ByteBufCodecs.list()))
      })
      SHORT_LIST_LIST_SERIALIZER = var4
   }
}
