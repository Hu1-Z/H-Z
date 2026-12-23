@file:SourceDebugExtension(["SMAP\nBvrSyncExclusion.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BvrSyncExclusion.kt\ncom/atsuishio/superbwarfare/tools/BvrSyncExclusionKt\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,113:1\n1#2:114\n*E\n"])

package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.entity.IBvrSyncableEntity
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

public fun Entity.getBvrSyncNbt(): CompoundTag {
   val tag: CompoundTag = CompoundTag()
   if (`$this$getBvrSyncNbt` is IBvrSyncableEntity) {
      (`$this$getBvrSyncNbt` as IBvrSyncableEntity).buildBvrSyncNbt(tag)
      return tag
   } else if (`$this$getBvrSyncNbt` is Player) {
      val var10000: java.lang.String = (`$this$getBvrSyncNbt` as Player).getEncodeId()
      if (var10000 == null) {
         return tag
      } else {
         tag.putString("id", var10000)
         tag.putInt("EntityId", (`$this$getBvrSyncNbt` as Player).getId())
         tag.putDouble("PosX", (`$this$getBvrSyncNbt` as Player).getX())
         tag.putDouble("PosY", (`$this$getBvrSyncNbt` as Player).getY())
         tag.putDouble("PosZ", (`$this$getBvrSyncNbt` as Player).getZ())
         tag.putFloat("Yaw", (`$this$getBvrSyncNbt` as Player).getYRot())
         tag.putFloat("Pitch", (`$this$getBvrSyncNbt` as Player).getXRot())
         tag.putUUID("UUID", (`$this$getBvrSyncNbt` as Player).getUUID())
         return tag
      }
   } else {
      val var3: CompoundTag = CompoundTag()
      `$this$getBvrSyncNbt`.saveWithoutId(var3)
      BvrSyncExclusion.INSTANCE.stripExcludedKeys(var3, (Class<? extends Entity>)`$this$getBvrSyncNbt`.getClass())
      return var3
   }
}
