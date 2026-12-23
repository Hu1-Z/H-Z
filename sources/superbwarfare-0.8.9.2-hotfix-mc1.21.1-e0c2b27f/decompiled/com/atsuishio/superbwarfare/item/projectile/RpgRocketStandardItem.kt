package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.RpgRocketStandardEntity
import com.atsuishio.superbwarfare.init.ModCriteriaTriggers
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import com.atsuishio.superbwarfare.tools.ParticleTool
import java.util.ArrayList
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry
import net.minecraft.world.level.Level
import net.minecraft.world.level.Level.ExplosionInteraction
import net.minecraft.world.phys.Vec3

public open class RpgRocketStandardItem : Item(Properties().stacksTo(16)), DispenserLaunchable {
   public open fun getDefaultAttributeModifiers(stack: ItemStack): ItemAttributeModifiers {
      val list: ArrayList = ArrayList(super.getDefaultAttributeModifiers(stack).modifiers())
      list.addAll(
         CollectionsKt.listOf(
            arrayOf(
               Entry(Attributes.ATTACK_DAMAGE, AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 5.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND),
               Entry(Attributes.ATTACK_SPEED, AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            )
         )
      )
      return ItemAttributeModifiers(list, true)
   }

   public open fun hurtEnemy(stack: ItemStack, entity: LivingEntity, source: LivingEntity): Boolean {
      val level: Level = entity.level()
      if (level is ServerLevel && Math.random() < 0.25) {
         (level as ServerLevel).explode(source as Entity, source.getX(), source.getY() + (double)1, source.getZ(), 5.0F, ExplosionInteraction.NONE)
         (level as ServerLevel).explode(null, source.getX(), source.getY() + (double)1, source.getZ(), 5.0F, ExplosionInteraction.NONE)
         if (!source.level().isClientSide() && source.getServer() != null) {
            val var10000: Level = source.level()
            val var10001: Vec3 = source.position()
            ParticleTool.spawnMediumExplosionParticles(var10000, var10001)
         }

         if (source is ServerPlayer) {
            ModCriteriaTriggers.RPG_MELEE_EXPLOSION.get().trigger(source as ServerPlayer)
            if (!(source as ServerPlayer).isCreative()) {
               stack.shrink(1)
            }
         } else {
            stack.shrink(1)
         }
      }

      return super.hurtEnemy(stack, entity, source)
   }

   public open fun getLaunchBehavior(): AbstractProjectileDispenseBehavior {
      return object : AbstractProjectileDispenseBehavior {
         protected override fun getPower(): Float {
            return 2.0F
         }

         protected override fun getProjectile(level: Level, position: Position, stack: ItemStack): Projectile {
            val var10002: Any = ModEntities.RPG_ROCKET_STANDARD.get()
            return RpgRocketStandardEntity(
               var10002 as EntityType<out RpgRocketStandardEntity>, position.x(), position.y(), position.z(), level, 340.0F, 80.0F, 5.0F
            ) as Projectile
         }

         protected override fun playSound(source: BlockSource) {
            source.level().playSound(null, source.pos(), ModSounds.RPG_FIRE_3P.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
         }
      }
   }
}
