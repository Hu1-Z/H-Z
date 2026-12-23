@file:SourceDebugExtension(["SMAP\nSerializersModule.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SerializersModule.kt\ncom/atsuishio/superbwarfare/serialization/SerializersModuleKt\n+ 2 SerializersModuleBuilders.kt\nkotlinx/serialization/modules/SerializersModuleBuildersKt\n*L\n1#1,21:1\n31#2,2:22\n234#2:24\n234#2:25\n234#2:26\n234#2:27\n234#2:28\n234#2:29\n234#2:30\n234#2:31\n234#2:32\n234#2:33\n234#2:34\n33#2:35\n*S KotlinDebug\n*F\n+ 1 SerializersModule.kt\ncom/atsuishio/superbwarfare/serialization/SerializersModuleKt\n*L\n9#1:22,2\n10#1:24\n11#1:25\n12#1:26\n13#1:27\n14#1:28\n15#1:29\n16#1:30\n17#1:31\n18#1:32\n19#1:33\n20#1:34\n9#1:35\n*E\n"])

package com.atsuishio.superbwarfare.serialization

import com.atsuishio.superbwarfare.data.ModColor
import com.atsuishio.superbwarfare.data.ModColorSerializer
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel
import com.atsuishio.superbwarfare.serialization.kserializer.BlockPosSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.SoundEventSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.TagSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.Vec2Serializer
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer
import com.atsuishio.superbwarfare.serialization.kserializer.Vector3fSerializer
import com.google.gson.JsonObject
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.SerializersModuleBuilder
import net.minecraft.core.BlockPos
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f

public final val serializersModule: SerializersModule

fun {
   val `builder$iv`: SerializersModuleBuilder = SerializersModuleBuilder()
   var `serializer$iv`: KSerializer = BlockPosSerializer.INSTANCE
   `builder$iv`.contextual(BlockPos::class, `serializer$iv`)
   `serializer$iv` = ResourceLocationSerializer.INSTANCE
   `builder$iv`.contextual(ResourceLocation::class, `serializer$iv`)
   `serializer$iv` = GsonObjectSerializer.INSTANCE
   `builder$iv`.contextual(JsonObject::class, `serializer$iv`)
   `serializer$iv` = SoundEventSerializer.INSTANCE
   `builder$iv`.contextual(SoundEvent::class, `serializer$iv`)
   `serializer$iv` = TagSerializer.INSTANCE
   `builder$iv`.contextual(Tag::class, `serializer$iv`)
   `serializer$iv` = UUIDSerializer.INSTANCE
   `builder$iv`.contextual(UUID::class, `serializer$iv`)
   `serializer$iv` = Vec3Serializer.INSTANCE
   `builder$iv`.contextual(Vec3::class, `serializer$iv`)
   `serializer$iv` = Vector3fSerializer.INSTANCE
   `builder$iv`.contextual(Vector3f::class, `serializer$iv`)
   `serializer$iv` = Vec2Serializer.INSTANCE
   `builder$iv`.contextual(Vec2::class, `serializer$iv`)
   `serializer$iv` = CollisionLevel.LimitSerializer.INSTANCE
   `builder$iv`.contextual(CollisionLevel.Limit::class, `serializer$iv`)
   `serializer$iv` = ModColorSerializer.INSTANCE
   `builder$iv`.contextual(ModColor::class, `serializer$iv`)
   serializersModule = `builder$iv`.build()
}
