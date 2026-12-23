package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class EntityClearMessage(entityId: Int) : ServerPacketPayload {
   public final val entityId: Int

   init {
      this.entityId = entityId
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      if (player.hasPermissions(2)) {
         player.server
            .execute(
               { 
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
         }
   }

   public operator fun component1(): Int {
      return this.entityId
   }

   public fun copy(entityId: Int = this.entityId): EntityClearMessage {
      return EntityClearMessage(entityId)
   }

   public override fun toString(): String {
      return "EntityClearMessage(entityId=${this.entityId})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.entityId)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is EntityClearMessage && this.entityId == (other as EntityClearMessage).entityId
      }
   }

   public companion object {
      public fun serializer(): KSerializer<EntityClearMessage> {
         return EntityClearMessage.$serializer.INSTANCE as KSerializer<EntityClearMessage>
      }
   }
}
