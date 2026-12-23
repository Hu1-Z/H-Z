package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.SoundToolKt
import java.util.Arrays
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class EditMessage(type: Int, add: Boolean, isVehicle: Boolean) : ServerPacketPayload {
   public final val type: Int
   public final val add: Boolean
   public final val isVehicle: Boolean

   init {
      this.type = type
      this.add = add
      this.isVehicle = isVehicle
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val vehicle: Entity = player.getVehicle()
      if (this.isVehicle && vehicle is VehicleEntity) {
         if (this.type != 5) {
            return
         }

         (vehicle as VehicleEntity)
            .modifyGunData(
               (vehicle as VehicleEntity).getSeatIndex(player as Entity),
               { data: GunData ->
                  // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
                  // java.lang.NullPointerException: Cannot invoke "java.util.List.stream()" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.stats.Statement.getExprents()" is null
                  //   at org.vineflower.kotlin.expr.KNewExprent.lambda$toJava$0(KNewExprent.java:128)
                  //   at java.base/java.util.stream.ReferencePipeline$7$1.accept(ReferencePipeline.java:273)
                  //   at java.base/java.util.ArrayList$ArrayListSpliterator.forEachRemaining(ArrayList.java:1708)
                  //   at java.base/java.util.stream.AbstractPipeline.copyInto(AbstractPipeline.java:509)
                  //   at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(AbstractPipeline.java:499)
                  //   at java.base/java.util.stream.AbstractPipeline.evaluate(AbstractPipeline.java:575)
                  //   at java.base/java.util.stream.AbstractPipeline.evaluateToArrayNode(AbstractPipeline.java:260)
                  //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:616)
                  //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:622)
                  //   at java.base/java.util.stream.ReferencePipeline.toList(ReferencePipeline.java:627)
                  //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:131)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
               }
            )
         } else {
         val stack: ItemStack = player.getMainHandItem()
         val item: Item = stack.getItem()
         if (item !is GunItem) {
            return
         }

         val var10000: GunData.Companion = GunData.Companion
val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
         when (this.type) {
            0 -> data.attachment
                  .set(AttachmentType.BARREL, this.setAttachment((item as GunItem).validBarrels, data.attachment.get(AttachmentType.BARREL), this.add))
               1 -> data.attachment
                  .set(AttachmentType.SCOPE, this.setAttachment((item as GunItem).validScopes, data.attachment.get(AttachmentType.SCOPE), this.add))
               2 -> data.attachment
                  .set(AttachmentType.GRIP, this.setAttachment((item as GunItem).validGrips, data.attachment.get(AttachmentType.GRIP), this.add))
               3 -> data.attachment
                  .set(AttachmentType.STOCK, this.setAttachment((item as GunItem).validStocks, data.attachment.get(AttachmentType.STOCK), this.add))
               4 -> {
               val var9: Int = this.setAttachment((item as GunItem).validMagazines, data.attachment.get(AttachmentType.MAGAZINE), this.add)
               data.withdrawAmmo(player as Entity)
               data.attachment.set(AttachmentType.MAGAZINE, var9)
            }
            5 -> {
               val size: Int = data.get(GunProp.AMMO_CONSUMER).size()
               data.changeAmmoConsumer((data.selectedAmmoType.get() + (if (this.add) 1 else -1) + size) % size, player as Entity)
            }
            else -> {}
         }

         data.save()
         val var18: Player = player as Player
         val var10001: Any = ModSounds.EDIT.get()
         SoundToolKt.playLocalSound(var18, var10001 as SoundEvent, 1.0F, 1.0F)
      }
   }

   private fun setAttachment(arr: IntArray, value: Int, add: Boolean): Int {
      if (arr.length == 0) {
         return 0
      } else {
         val var10000: IntArray = Arrays.copyOf(arr, arr.length)
         val sorted: java.util.List = ArraysKt.sorted(var10000)
         var index: Int = CollectionsKt.binarySearch$default(sorted, value, 0, 0, 6, null)
         if (index < 0) {
            index = -index - 1
         }

         return (sorted.get((if (add) index + 1 else index + arr.length - 1) % arr.length) as java.lang.Number).intValue()
      }
   }

   public operator fun component1(): Int {
      return this.type
   }

   public operator fun component2(): Boolean {
      return this.add
   }

   public operator fun component3(): Boolean {
      return this.isVehicle
   }

   public fun copy(type: Int = this.type, add: Boolean = this.add, isVehicle: Boolean = this.isVehicle): EditMessage {
      return EditMessage(type, add, isVehicle)
   }

   public override fun toString(): String {
      return "EditMessage(type=${this.type}, add=${this.add}, isVehicle=${this.isVehicle})"
   }

   public override fun hashCode(): Int {
      return (Integer.hashCode(this.type) * 31 + java.lang.Boolean.hashCode(this.add)) * 31 + java.lang.Boolean.hashCode(this.isVehicle)
   }

   public override operator fun equals(other: Any?): Boolean {
      label34@
      if (this === other) {
         return true
      } else {
         return other is EditMessage
            && this.type == (other as EditMessage).type
            && this.add == (other as EditMessage).add
            && this.isVehicle == (other as EditMessage).isVehicle
         }
   }

   public companion object {
      public fun serializer(): KSerializer<EditMessage> {
         return EditMessage.$serializer.INSTANCE as KSerializer<EditMessage>
      }
   }
}
