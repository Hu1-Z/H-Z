package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.mixin.CupidLove
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.google.common.collect.ImmutableList
import com.mojang.datafixers.util.Pair
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.level.Level

@SourceDebugExtension(["SMAP\nCupidArrow.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CupidArrow.kt\ncom/atsuishio/superbwarfare/perk/ammo/CupidArrow\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,73:1\n1869#2,2:74\n*S KotlinDebug\n*F\n+ 1 CupidArrow.kt\ncom/atsuishio/superbwarfare/perk/ammo/CupidArrow\n*L\n30#1:74,2\n*E\n"])
public object CupidArrow : AmmoPerk(AmmoPerk.Builder("cupid_arrow", Perk.Type.AMMO).damageRate(0.0).slug().rgb(255, 185, 215)) {
   public override fun onHit(attacker: LivingEntity, data: GunData, instance: PerkInstance, target: Entity) {
      val perkLevel: Short = instance.level
      val list: java.util.List = target.level().getEntities(null, target.getBoundingBox().inflate((double)perkLevel * 0.25), { p0: Any ->
         `$tmp0`(p0)
      })

      for (`element$iv` in list) {
         val it: Entity = `element$iv` as Entity
         if (`element$iv` as Entity is Animal && ((`element$iv` as Entity) as Animal).canFallInLove() && attacker is Player) {
            (it as Animal).setInLove(attacker as Player)
         }

         if (it is Villager && !(it as Villager).isBaby()) {
            CupidLove.Companion.getInstance(it as Villager).superbwarfare$setCupidLove(true)
            if ((it as Villager).canBreed()) {
               (it as Villager).getBrain().setActiveActivityIfPossible(Activity.IDLE)
               (it as Villager).getBrain().addActivity(Activity.IDLE, ImmutableList.of(Pair.of(1, VillagerMakeLove())))
            }
         }

         if (perkLevel >= 10 && it is AgeableMob && (it as AgeableMob).isBaby()) {
            (it as AgeableMob)
               .ageUp(
                  AgeableMob.getSpeedUpSecondsWhenFeeding(-(it as AgeableMob).getAge())
                     * (int)(RangesKt.coerceAtLeast(1.0, (double)perkLevel - 10.0) / (double)5),
                  true
               )
            }

         val var20: Level = it.level()
         if (var20 is ServerLevel) {
            val d0: Double = (var20 as ServerLevel).random.nextGaussian() * 0.02
            val d1: Double = (var20 as ServerLevel).random.nextGaussian() * 0.02
            val d2: Double = (var20 as ServerLevel).random.nextGaussian() * 0.02
            val var10000: ServerLevel = var20 as ServerLevel
            val var10001: SimpleParticleType = ParticleTypes.HEART
            ParticleTool.sendParticle(
               var10000, var10001 as ParticleOptions, it.getRandomX(1.0), it.getRandomY() + 0.5, it.getRandomZ(1.0), 5, d0, d1, d2, 0.1, false
            )
         }
      }
   }
}
