package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.init.ModDataComponents
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import java.util.ArrayList
import java.util.Arrays
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nDogTagFinishEditMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DogTagFinishEditMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/DogTagFinishEditMessage\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,32:1\n11561#2:33\n11896#2,3:34\n*S KotlinDebug\n*F\n+ 1 DogTagFinishEditMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/DogTagFinishEditMessage\n*L\n24#1:33\n24#1:34,3\n*E\n"])
public data class DogTagFinishEditMessage(vararg colors: Any, name: String, mainHand: Boolean) : ServerPacketPayload {
   public final val colors: Array<ShortArray>
   public final val name: String
   public final val mainHand: Boolean
   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/network/message/send/DogTagFinishEditMessage##Lambda_1_306()),
      null,
      null
   );

   init {
      this.colors = colors
      this.name = name
      this.mainHand = mainHand
   }

   public override fun IPayloadContext.handler() {
      val serverPlayer: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = if (this.mainHand) serverPlayer.getMainHandItem() else serverPlayer.getOffhandItem()
      if (stack.is(ModItems.DOG_TAG.get() as Item)) {
         val `$this$mapTo$iv$iv`: Array<Any> = this.colors as Array<Any>
         val `destination$iv$iv`: java.util.Collection = ArrayList((this.colors as Array<Any>).length)

         for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
            `destination$iv$iv`.add(ArraysKt.toList(`item$iv$iv` as ShortArray))
         }

         stack.set(ModDataComponents.DOG_TAG_IMAGE as Supplier, `destination$iv$iv` as java.util.List)
         if (this.name.length() != 0) {
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(this.name))
         }
      }
   }

   public operator fun component1(): Array<ShortArray> {
      return this.colors
   }

   public operator fun component2(): String {
      return this.name
   }

   public operator fun component3(): Boolean {
      return this.mainHand
   }

   public fun copy(colors: Array<ShortArray> = this.colors, name: String = this.name, mainHand: Boolean = this.mainHand): DogTagFinishEditMessage {
      return DogTagFinishEditMessage(colors, name, mainHand)
   }

   public override fun toString(): String {
      return "DogTagFinishEditMessage(colors=${Arrays.toString(this.colors)}, name=${this.name}, mainHand=${this.mainHand})"
   }

   public override fun hashCode(): Int {
      return (Arrays.hashCode(this.colors) * 31 + this.name.hashCode()) * 31 + java.lang.Boolean.hashCode(this.mainHand)
   }

   public override operator fun equals(other: Any?): Boolean {
      label34@
      if (this === other) {
         return true
      } else {
         return other is DogTagFinishEditMessage
            && this.colors == (other as DogTagFinishEditMessage).colors
            && this.name == (other as DogTagFinishEditMessage).name
            && this.mainHand == (other as DogTagFinishEditMessage).mainHand
         }
   }

   public companion object {
      public fun serializer(): KSerializer<DogTagFinishEditMessage> {
         return DogTagFinishEditMessage.$serializer.INSTANCE as KSerializer<DogTagFinishEditMessage>
      }
   }
}
