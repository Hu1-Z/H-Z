@file:JvmName(name = "MinecraftUtil")
@file:SourceDebugExtension(["SMAP\nMinecraftUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MinecraftUtil.kt\ncom/atsuishio/superbwarfare/tools/MinecraftUtil\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,175:1\n12970#2,2:176\n12970#2,2:178\n*S KotlinDebug\n*F\n+ 1 MinecraftUtil.kt\ncom/atsuishio/superbwarfare/tools/MinecraftUtil\n*L\n144#1:176,2\n148#1:178,2\n*E\n"])

package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.Mod
import com.mojang.blaze3d.vertex.PoseStack
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Minecraft
import net.minecraft.client.Options
import net.minecraft.client.gui.Font
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.Event
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.network.PacketDistributor
import net.neoforged.neoforge.registries.DeferredHolder
import org.joml.Matrix4f

public final val mc: Minecraft
   public final get() {
      val var10000: Minecraft = Minecraft.getInstance()
      return var10000
   }


public final val localPlayer: LocalPlayer?
   public final get() {
      return mc.player
   }


public final val clientLevel: ClientLevel?
   public final get() {
      return mc.level
   }


public final val font: Font
   public final get() {
      val var10000: Font = mc.font
      return var10000
   }


public final val options: Options
   public final get() {
      val var10000: Options = mc.options
      return var10000
   }


public final val notInGame: Boolean
   public final get() {
      return mc.player == null || mc.getOverlay() != null || mc.screen != null || !mc.mouseHandler.isMouseGrabbed() || !mc.isWindowActive()
   }


public operator fun BlockPos.component1(): Int {
   return `$this$component1`.getX()
}

public operator fun BlockPos.component2(): Int {
   return `$this$component2`.getY()
}

public operator fun BlockPos.component3(): Int {
   return `$this$component3`.getZ()
}

public operator fun MutableComponent.plus(other: Component): MutableComponent {
   val var10000: MutableComponent = `$this$plus`.append(other)
   return var10000
}

public operator fun MutableComponent.plus(other: String): MutableComponent {
   val var10000: MutableComponent = `$this$plus`.append(Component.literal(other) as Component)
   return var10000
}

public fun Player?.isNullOrSpector(): Boolean {
   contract {
      returns(false) implies (this != null)
   }

   return `$this$isNullOrSpector` == null || `$this$isNullOrSpector`.isSpectator()
}

public fun Vec3?.toFormattedString(): String {
   return if (`$this$toFormattedString` == null)
      "[ ---, ---, --- ]"
      else
      "[ ${FormatTool.format0D$default(`$this$toFormattedString`.x, null, 2, null)}, ${FormatTool.format0D$default(`$this$toFormattedString`.y, null, 2, null)}, ${FormatTool.format0D$default(
         `$this$toFormattedString`.z, null, 2, null
      )} ]"
   }

public infix fun ItemStack.sameWith(that: ItemStack?): Boolean {
   return that != null && ItemStack.isSameItemSameComponents(`$this$sameWith`, that)
}

public fun isSameItemStack(a: ItemStack, b: ItemStack): Boolean {
   return a sameWith b
}

public fun Player.sendPacket(packet: CustomPacketPayload) {
   sendPacketTo(`$this$sendPacket`, packet)
}

public fun Player.sendPacket(packet: Packet<*>) {
   sendPacketTo(`$this$sendPacket`, packet)
}

public fun sendPacketTo(player: Player, packet: Packet<*>) {
   if (player is ServerPlayer) {
      (player as ServerPlayer).connection.send(packet)
   }
}

public fun sendPacketTo(player: Player, packet: CustomPacketPayload) {
   if (player is ServerPlayer) {
      PacketDistributor.sendToPlayer(player as ServerPlayer, packet, arrayOfNulls(0))
   }
}

public fun sendPacketToAll(packet: CustomPacketPayload) {
   PacketDistributor.sendToAllPlayers(packet, arrayOfNulls(0))
}

public fun sendPacketToServer(packet: CustomPacketPayload) {
   PacketDistributor.sendToServer(packet, arrayOfNulls(0))
}

public fun sendPacketToTrackingEntity(entity: Entity, packet: CustomPacketPayload) {
   PacketDistributor.sendToPlayersTrackingEntity(entity, packet, arrayOfNulls(0))
}

public fun Entity.sendPacketToTrackingThis(packet: CustomPacketPayload) {
   sendPacketToTrackingEntity(`$this$sendPacketToTrackingThis`, packet)
}

public fun <T : Event> postEvent(event: T): T {
   val var10000: Event = NeoForge.EVENT_BUS.post(event)
   return (T)var10000
}

public inline fun queueClientWorkIfDelayed(delay: Int, crossinline block: () -> Unit) {
   // $VF: Couldn't be decompiled
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
   //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
   //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
   //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
   //   at org.vineflower.kotlin.expr.KFunctionExprent.toJava(KFunctionExprent.java:196)
   //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
   //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
   //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
   //
   // Bytecode:
   // 00: aload 1
   // 01: ldc_w "block"
   // 04: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
   // 07: bipush 0
   // 08: istore 2
   // 09: iload 0
   // 0a: ifle 23
   // 0d: getstatic com/atsuishio/superbwarfare/Mod.Companion Lcom/atsuishio/superbwarfare/Mod$Companion;
   // 10: iload 0
   // 11: new com/atsuishio/superbwarfare/tools/MinecraftUtil$queueClientWorkIfDelayed$1
   // 14: dup
   // 15: aload 1
   // 16: invokespecial com/atsuishio/superbwarfare/tools/MinecraftUtil$queueClientWorkIfDelayed$1.<init> (Lkotlin/jvm/functions/Function0;)V
   // 19: checkcast java/lang/Runnable
   // 1c: invokevirtual com/atsuishio/superbwarfare/Mod$Companion.queueClientWork (ILjava/lang/Runnable;)Z
   // 1f: pop
   // 20: goto 2a
   // 23: aload 1
   // 24: invokeinterface kotlin/jvm/functions/Function0.invoke ()Ljava/lang/Object; 1
   // 29: pop
   // 2a: return
}

public fun ItemStack.`is`(vararg itemsRegistry: DeferredHolder<Item, out Item>): Boolean {
   val `$this$any$iv`: Array<Any> = itemsRegistry
   var var4: Int = 0
   val var5: Int = itemsRegistry.length

   var var10000: Boolean
   while (true) {
      if (var4 >= var5) {
         var10000 = false
         break
      }

      if (`$this$is`.is(`$this$any$iv`[var4].value() as Item)) {
         var10000 = true
         break
      }

      var4++
   }

   return var10000
}

public fun ItemStack.`is`(vararg items: Item): Boolean {
   val `$this$any$iv`: Array<Any> = items
   var var4: Int = 0
   val var5: Int = items.length

   var var10000: Boolean
   while (true) {
      if (var4 >= var5) {
         var10000 = false
         break
      }

      if (`$this$is`.is((Item)`$this$any$iv`[var4])) {
         var10000 = true
         break
      }

      var4++
   }

   return var10000
}

public fun ItemStack.getOrCreateTag(): CompoundTag {
   return NBTTool.getTag(`$this$getOrCreateTag`)
}

public final var tag: CompoundTag?
   public final get() {
      val var10000: CustomData = `$this$tag`.get(DataComponents.CUSTOM_DATA) as CustomData
      return if (var10000 != null) var10000.copyTag() else null
   }

   public final set(value) {
      if (value == null) {
         val var10000: CustomData = `$this$tag`.remove(DataComponents.CUSTOM_DATA) as CustomData
      } else {
         val var2: CustomData = `$this$tag`.set(DataComponents.CUSTOM_DATA, CustomData.of(value)) as CustomData
      }
   }


public fun LivingEntity.hasEffect(effect: MobEffect): Boolean {
   return `$this$hasEffect`.hasEffect(Holder.direct(effect))
}

public final val stepHeight: Float
   public final get() {
      return `$this$stepHeight`.maxUpStep()
   }


public fun Entity.setOnGroundWithKnownMovement(onGround: Boolean, movement: Vec3) {
   `$this$setOnGroundWithKnownMovement`.setOnGroundWithMovement(onGround, movement)
}

public final val isEdible: Boolean
   public final get() {
      return `$this$isEdible`.get(DataComponents.FOOD) != null
   }


public fun Player.getEntityReach(): Double {
   return `$this$getEntityReach`.entityInteractionRange()
}

public fun Player.getBlockReach(): Double {
   return `$this$getBlockReach`.blockInteractionRange()
}

public final val latency: Int
   public final get() {
      return `$this$latency`.connection.latency()
   }


public final val deltaFrameTime: Float
   public final get() {
      return `$this$deltaFrameTime`.getTimer().getGameTimeDeltaTicks()
   }


public fun ItemStack.hasCustomHoverName(): Boolean {
   return `$this$hasCustomHoverName`.has(DataComponents.CUSTOM_NAME)
}

public fun PoseStack.mulPoseMatrix(pose: Matrix4f) {
   `$this$mulPoseMatrix`.mulPose(pose)
}
