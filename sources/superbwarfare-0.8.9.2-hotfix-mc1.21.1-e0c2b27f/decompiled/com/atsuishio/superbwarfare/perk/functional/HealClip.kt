package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player

@SourceDebugExtension(["SMAP\nHealClip.kt\nKotlin\n*S Kotlin\n*F\n+ 1 HealClip.kt\ncom/atsuishio/superbwarfare/perk/functional/HealClip\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,77:1\n774#2:78\n865#2,2:79\n1869#2,2:81\n*S KotlinDebug\n*F\n+ 1 HealClip.kt\ncom/atsuishio/superbwarfare/perk/functional/HealClip\n*L\n73#1:78\n73#1:79,2\n74#1:81,2\n*E\n"])
public object HealClip : Perk("heal_clip", Perk.Type.FUNCTIONAL) {
   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      data.perk.reduceCooldown(this, "HealClipTime")
   }

   public override fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (DamageTypeTool.isGunDamage(source)) {
            val healClipLevel: Short = instance.level
            if (healClipLevel != 0) {
               var10000.putInt("HealClipTime", 80 + healClipLevel * 20)
            }
         }
      }
   }

   public override fun preReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("HealClipTime") > 0) {
            var10000.remove("HealClipTime")
            var10000.putBoolean("HealClip", true)
         } else {
            var10000.remove("HealClip")
         }
      }
   }

   public override fun postReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      if (entity is LivingEntity) {
         val var10000: CompoundTag = data.perk.getTag(this)
         if (var10000 != null) {
            if (!var10000.contains("HealClip")) {
               var var17: Short = instance.level
               if (var17 == 0) {
                  var17 = 1
               }

               val absorption: Float = 12 * (0.8F + 0.2F * var17) - (entity as LivingEntity).getMaxHealth() + (entity as LivingEntity).getHealth()
               (entity as LivingEntity).heal((float)12 * (0.8F + 0.2F * (float)var17))
               if (absorption > 0.0F) {
                  (entity as LivingEntity).setAbsorptionAmount(absorption * 0.3F)
               }

               val var24: java.util.List = (entity as LivingEntity)
                  .level()
                  .getEntitiesOfClass(Player.class, (entity as LivingEntity).getBoundingBox().inflate(5.0))
                  val `$this$filterTo$iv$iv`: java.lang.Iterable = var24
               val `element$iv`: java.util.Collection = ArrayList()

               for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
                  if ((`element$iv$iv` as Player).isAlliedTo(entity)
                     || entity is OwnableEntity && (entity as OwnableEntity).getOwner() == `element$iv$iv` as Player) {
                     `element$iv`.add(`element$iv$iv`)
                  }
               }

               for (var21 in `element$iv` as java.util.List) {
                  (var21 as Player).heal(6.0F * (0.8F + 0.2F * (float)var17))
               }
            }
         }
      }
   }
}
