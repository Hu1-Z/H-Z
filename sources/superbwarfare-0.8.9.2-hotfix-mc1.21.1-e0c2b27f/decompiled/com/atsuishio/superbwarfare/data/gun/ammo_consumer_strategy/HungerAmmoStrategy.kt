package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import java.util.Locale
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.food.FoodData
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.items.IItemHandler

public class HungerAmmoStrategy : AmmoConsumeStrategy {
   public open val defaultType: AmmoConsumeType = AmmoConsumer.AmmoConsumeType.ITEM

   public final var ammoPerHunger: Float = 1.0F
      internal set

   public override fun create(): AmmoConsumeStrategy {
      return HungerAmmoStrategy()
   }

   public override fun match(ammo: String): Boolean {
      var var10000: java.lang.String = ammo.toLowerCase(Locale.ROOT)
      if (StringsKt.startsWith(var10000, "hunger", true)) {
         var10000 = ammo.toLowerCase(Locale.ROOT)
         if (var10000 == "hunger") {
            return true
         }
      }

      var10000 = ammo.toLowerCase(Locale.ROOT)
      return StringsKt.toFloatOrNull(StringsKt.trimEnd(StringsKt.substringAfter$default(var10000, "hunger", null, 2, null)).toString()) != null
   }

   public override fun init(consumer: AmmoConsumer, count: Int, matchedString: String) {
      super.init(consumer, count, matchedString)
      val var10000: java.lang.String = matchedString.toLowerCase(Locale.ROOT)
      val var5: java.lang.Float = StringsKt.toFloatOrNull(StringsKt.trimEnd(StringsKt.substringAfter$default(var10000, "hunger", null, 2, null)).toString())
      val extracted: Float = if (var5 != null) RangesKt.coerceAtLeast(var5, 0.0F) else 1.0F
      this.ammoPerHunger = if (!java.lang.Float.isNaN(extracted) && extracted != 0.0F && !java.lang.Float.isInfinite(extracted)) extracted else 1.0F
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
      val var10000: Player = shooter as? Player
      if ((shooter as? Player) != null) {
         val var7: FoodData = var10000.getFoodData()
         if (var7 != null) {
            val hungerToConsume: Int = (int)(count / this.ammoPerHunger)
            var7.setFoodLevel(RangesKt.coerceAtLeast(var7.getFoodLevel() - hungerToConsume, 0))
            return hungerToConsume
         }
      }

      return 0
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
      val var10000: Player = entity as? Player
      if ((entity as? Player) != null) {
         val var4: FoodData = var10000.getFoodData()
         if (var4 != null) {
            return (int)((float)Math.floor((double)((float)var4.getFoodLevel() * this.ammoPerHunger)))
         }
      }

      return (int)((float)Math.floor((double)(0.0F * this.ammoPerHunger)))
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
      val var10000: Player = ammoSupplier as? Player
      if ((ammoSupplier as? Player) != null) {
         val var6: FoodData = var10000.getFoodData()
         if (var6 != null) {
            val hungerToRestore: Int = RangesKt.coerceAtLeast((int)((float)count / this.ammoPerHunger), 1)
            var6.setFoodLevel(RangesKt.coerceAtMost(var6.getFoodLevel() + hungerToRestore, 20))
            return hungerToRestore
         }
      }

      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getDisplayName(consumer: AmmoConsumer): String {
      return "Hunger"
   }
}
