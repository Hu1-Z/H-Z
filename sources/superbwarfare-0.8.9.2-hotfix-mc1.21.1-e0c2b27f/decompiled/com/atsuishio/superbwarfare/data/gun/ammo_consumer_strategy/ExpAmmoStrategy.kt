package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import java.util.Locale
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.items.IItemHandler

public class ExpAmmoStrategy : AmmoConsumeStrategy {
   public open val defaultType: AmmoConsumeType = AmmoConsumer.AmmoConsumeType.ITEM

   public final var ammoPerXp: Float = 1.0F
      internal set

   public override fun create(): AmmoConsumeStrategy {
      return ExpAmmoStrategy()
   }

   public override fun match(ammo: String): Boolean {
      var var10000: java.lang.String = ammo.toLowerCase(Locale.ROOT)
      if (StringsKt.startsWith(var10000, "exp", true)) {
         var10000 = ammo.toLowerCase(Locale.ROOT)
         if (var10000 == "exp") {
            return true
         }
      }

      var10000 = ammo.toLowerCase(Locale.ROOT)
      return StringsKt.toFloatOrNull(StringsKt.trimEnd(StringsKt.substringAfter$default(var10000, "exp", null, 2, null)).toString()) != null
   }

   public override fun init(consumer: AmmoConsumer, count: Int, matchedString: String) {
      super.init(consumer, count, matchedString)
      val var10000: java.lang.String = matchedString.toLowerCase(Locale.ROOT)
      val var5: java.lang.Float = StringsKt.toFloatOrNull(StringsKt.trimEnd(StringsKt.substringAfter$default(var10000, "exp", null, 2, null)).toString())
      val extracted: Float = if (var5 != null) RangesKt.coerceAtLeast(var5, 0.0F) else 1.0F
      this.ammoPerXp = if (!java.lang.Float.isNaN(extracted) && extracted != 0.0F && !java.lang.Float.isInfinite(extracted)) extracted else 1.0F
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
      val var10000: Player = shooter as? Player
      if ((shooter as? Player) == null) {
         return 0
      } else {
         val xpToConsume: Int = (int)(count / this.ammoPerXp)
         var10000.totalExperience = RangesKt.coerceAtLeast(var10000.totalExperience - (int)((float)count / this.ammoPerXp), 0)
         return xpToConsume
      }
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
      return (int)((float)Math.floor((double)((if ((entity as? Player) != null) (float)(entity as? Player).totalExperience else 0.0F) * this.ammoPerXp)))
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
      val var10000: Player = ammoSupplier as? Player
      if ((ammoSupplier as? Player) == null) {
         return 0
      } else {
         val xpToRestore: Int = RangesKt.coerceAtLeast((int)((float)count / this.ammoPerXp), 1)
         var10000.giveExperiencePoints(xpToRestore)
         return xpToRestore
      }
   }

   public override fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getDisplayName(consumer: AmmoConsumer): String {
      return "Experience"
   }
}
