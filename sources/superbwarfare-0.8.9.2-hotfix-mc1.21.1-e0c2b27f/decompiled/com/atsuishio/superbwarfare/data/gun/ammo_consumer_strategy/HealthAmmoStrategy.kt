package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import java.util.Locale
import net.minecraft.core.RegistryAccess
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.items.IItemHandler

public class HealthAmmoStrategy : AmmoConsumeStrategy {
   public open val defaultType: AmmoConsumeType = AmmoConsumer.AmmoConsumeType.ITEM

   public final var ammoPerHealth: Float = 1.0F
      internal set

   public override fun create(): AmmoConsumeStrategy {
      return HealthAmmoStrategy()
   }

   public override fun match(ammo: String): Boolean {
      var var10000: java.lang.String = ammo.toLowerCase(Locale.ROOT)
      if (StringsKt.startsWith(var10000, "health", true)) {
         var10000 = ammo.toLowerCase(Locale.ROOT)
         if (var10000 == "health") {
            return true
         }
      }

      var10000 = ammo.toLowerCase(Locale.ROOT)
      return StringsKt.toFloatOrNull(StringsKt.trimEnd(StringsKt.substringAfter$default(var10000, "health", null, 2, null)).toString()) != null
   }

   public override fun init(consumer: AmmoConsumer, count: Int, matchedString: String) {
      super.init(consumer, count, matchedString)
      val var10000: java.lang.String = matchedString.toLowerCase(Locale.ROOT)
      val var5: java.lang.Float = StringsKt.toFloatOrNull(StringsKt.trimEnd(StringsKt.substringAfter$default(var10000, "health", null, 2, null)).toString())
      val extracted: Float = if (var5 != null) RangesKt.coerceAtLeast(var5, 0.0F) else 1.0F
      this.ammoPerHealth = if (!java.lang.Float.isNaN(extracted) && extracted != 0.0F && !java.lang.Float.isInfinite(extracted)) extracted else 1.0F
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
      shooter.invulnerableTime = 0
      val var10001: RegistryAccess = shooter.level().registryAccess()
      DamageHandlerKt.forceHurt(shooter, ModDamageTypes.causeAmmoConsumptionDamage(var10001, shooter), (float)count / this.ammoPerHealth)
      return 1
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
      return (int)Math.floor((double)((if ((entity as? LivingEntity) != null) (entity as? LivingEntity).getHealth() else 0.0F) * this.ammoPerHealth) - 1.0E-5)
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
      val var10000: LivingEntity = ammoSupplier as? LivingEntity
      if ((ammoSupplier as? LivingEntity) != null) {
         var10000.heal((float)count / this.ammoPerHealth)
         return count
      } else {
         return 0
      }
   }

   public override fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getDisplayName(consumer: AmmoConsumer): String {
      return "Health"
   }
}
