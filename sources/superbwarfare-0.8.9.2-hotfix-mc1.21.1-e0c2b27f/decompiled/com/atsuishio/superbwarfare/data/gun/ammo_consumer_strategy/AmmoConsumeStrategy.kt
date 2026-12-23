package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.entity.Entity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.items.IItemHandler

public abstract class AmmoConsumeStrategy {
   public abstract val defaultType: AmmoConsumeType

   public abstract fun match(ammo: String): Boolean {
   }

   public open fun init(consumer: AmmoConsumer, count: Int, matchedString: String) {
   }

   public open fun create(): AmmoConsumeStrategy {
      return this
   }

   public abstract fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
   }

   public abstract fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
   }

   public abstract fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
   }

   public abstract fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
   }

   public abstract fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
   }

   public abstract fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
   }

   @OnlyIn(Dist.CLIENT)
   public open fun getDisplayName(consumer: AmmoConsumer): String {
      return "Invalid"
   }

   @SourceDebugExtension(["SMAP\nAmmoConsumeStrategy.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AmmoConsumeStrategy.kt\ncom/atsuishio/superbwarfare/data/gun/ammo_consumer_strategy/AmmoConsumeStrategy$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,94:1\n295#2,2:95\n*S KotlinDebug\n*F\n+ 1 AmmoConsumeStrategy.kt\ncom/atsuishio/superbwarfare/data/gun/ammo_consumer_strategy/AmmoConsumeStrategy$Companion\n*L\n90#1:95,2\n*E\n"])
   public companion object {
      public final val strategies: List<AmmoConsumeStrategy>

      public fun match(ammo: String): AmmoConsumeStrategy {
         val var4: java.util.Iterator = this.strategies.iterator()

         var var10000: Any
         while (true) {
            if (var4.hasNext()) {
               val `element$iv`: Any = var4.next()
               if (!(`element$iv` as AmmoConsumeStrategy).match(ammo)) {
                  continue
               }

               var10000 = (AmmoConsumeStrategy)`element$iv`
               break
            }

            var10000 = null
            break
         }

         var10000 = var10000
         if (var10000 == null) {
            var10000 = InvalidAmmoStrategy.INSTANCE
         }

         return var10000
      }
   }
}
