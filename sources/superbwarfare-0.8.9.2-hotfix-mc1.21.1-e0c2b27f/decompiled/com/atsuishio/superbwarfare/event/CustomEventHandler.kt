package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent.HitBlock
import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent.HitEntity
import com.atsuishio.superbwarfare.api.event.ReloadEvent.Post
import com.atsuishio.superbwarfare.api.event.ReloadEvent.Pre
import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo
import com.atsuishio.superbwarfare.entity.projectile.GrapeshotEntity
import com.atsuishio.superbwarfare.entity.projectile.IAdvancedHitDetection
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SuperStarProjectileEntity
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.BellBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.TargetBlock
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber

@EventBusSubscriber
@SourceDebugExtension(["SMAP\nCustomEventHandler.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CustomEventHandler.kt\ncom/atsuishio/superbwarfare/event/CustomEventHandler\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,100:1\n1869#2,2:101\n1869#2,2:103\n1869#2,2:105\n*S KotlinDebug\n*F\n+ 1 CustomEventHandler.kt\ncom/atsuishio/superbwarfare/event/CustomEventHandler\n*L\n33#1:101,2\n46#1:103,2\n66#1:105,2\n*E\n"])
public object CustomEventHandler {
   @SubscribeEvent
   public fun onPreReload(event: Pre) {
      val var10000: Entity = event.getEntity()
      if (var10000 != null) {
         val shooter: Entity = var10000
         val stack: ItemStack = event.getStack()
         if (stack.getItem() is GunItem && !var10000.level().isClientSide) {
            val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)

            for (type in Perk.Type.getEntries()) {
               for (`element$iv` in data.perk.getInstances(type)) {
                  (`element$iv` as PerkInstance).perk.preReload(data, `element$iv` as PerkInstance, shooter)
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onPostReload(event: Post) {
      val var10000: Entity = event.getEntity()
      if (var10000 != null) {
         val shooter: Entity = var10000
         val stack: ItemStack = event.getStack()
         if (stack.getItem() is GunItem && !var10000.level().isClientSide) {
            val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)

            for (type in Perk.Type.getEntries()) {
               for (`element$iv` in data.perk.getInstances(type)) {
                  (`element$iv` as PerkInstance).perk.postReload(data, `element$iv` as PerkInstance, shooter)
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onProjectileHitEntity(event: HitEntity) {
      val entity: Entity = event.getOwner()
      if (entity is LivingEntity) {
         val stack: ItemStack = (entity as LivingEntity).getMainHandItem()
         if (stack.getItem() is GunItem) {
            val projectile: Projectile = event.getProjectile()
            val var10000: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
            val var16: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType())
            if ((data.get(GunProp.PROJECTILE) as ProjectileInfo).itemId == var16.toString()) {
               for (type in Perk.Type.getEntries()) {
                  for (`element$iv` in data.perk.getInstances(type)) {
                     (`element$iv` as PerkInstance).perk.onHit(entity as LivingEntity, data, `element$iv` as PerkInstance, event.target)
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onProjectileHitBlock(event: HitBlock) {
      val projectile: Projectile = event.getProjectile()
      val state: BlockState = event.state
      val pos: BlockPos = event.pos
      val face: Direction = event.face
      val block: Block = state.getBlock()
      if (block is BellBlock && (projectile is ProjectileEntity || projectile is GrapeshotEntity || projectile is SuperStarProjectileEntity)) {
         (block as BellBlock).attemptToRing(projectile.level(), pos, face)
      }

      if (projectile is IAdvancedHitDetection && block is TargetBlock) {
         (projectile as IAdvancedHitDetection).recordHitScore(face, event.getHitVec())
      }

      if (projectile is ProjectileEntity
         && ProjectileConfig.PROJECTILE_DESTROY_BLOCKS.get() as java.lang.Boolean
         && state.is(ModTags.Blocks.BULLET_CAN_DESTROY)) {
         projectile.level().destroyBlock(pos, false, (projectile as ProjectileEntity).getOwner())
      }

      if (projectile is GrapeshotEntity
         && ProjectileConfig.PROJECTILE_DESTROY_BLOCKS.get() as java.lang.Boolean
         && state.is(ModTags.Blocks.CANNON_SHOT_CAN_DESTROY)) {
         projectile.level().destroyBlock(pos, false, (projectile as GrapeshotEntity).getOwner())
      }
   }
}
