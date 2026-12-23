package com.atsuishio.superbwarfare.client.lighting

import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.item.gun.special.BocekItem
import java.util.concurrent.ThreadLocalRandom
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.lighting.LevelLightEngine
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.registries.DeferredHolder

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nMuzzleFlashHelper.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MuzzleFlashHelper.kt\ncom/atsuishio/superbwarfare/client/lighting/MuzzleFlashHelper\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,246:1\n1761#2,3:247\n*S KotlinDebug\n*F\n+ 1 MuzzleFlashHelper.kt\ncom/atsuishio/superbwarfare/client/lighting/MuzzleFlashHelper\n*L\n234#1:247,3\n*E\n"])
public object MuzzleFlashHelper {
   private final val NO_FLASH_ITEMS: Set<DeferredHolder<Item, BocekItem>> = SetsKt.setOf(ModItems.BOCEK)

   @JvmStatic
   public fun spawnFlashCone(origin: Vec3, direction: Vec3, params: com.atsuishio.superbwarfare.client.lighting.MuzzleFlashHelper.FlashParams) {
      if (DisplayConfig.ENABLE_FIRE_FLASH_LIGHT.get() as java.lang.Boolean) {
         if (params.maxLevel > 0) {
            val var10000: ClientLevel = clientLevel
            if (var10000 != null) {
               val engine: LevelLightEngine = var10000.getLightEngine()
               val dir: Vec3 = direction.normalize()
               val random: ThreadLocalRandom = ThreadLocalRandom.current()
               val muzzlePoint: Vec3 = origin.add(dir.scale(0.35 + random.nextDouble() * 0.1))
               val muzzleBp: BlockPos = BlockPos.containing(muzzlePoint.x, muzzlePoint.y, muzzlePoint.z)
               val juicedMax: Int = RangesKt.coerceIn(params.maxLevel + random.nextInt(3) - 1, 1, 15)
               val juicedMin: Int = RangesKt.coerceIn(params.minLevel + random.nextInt(2) - 1, 1, juicedMax)
               if (juicedMax >= 10) {
                  LightPositionRegistry.putSparkRadius(muzzleBp, juicedMax, juicedMin, params.duration, 1)
               } else {
                  LightPositionRegistry.putSpark(muzzleBp.asLong(), juicedMax, juicedMin, params.duration)
               }

               engine.checkBlock(muzzleBp)
            }
         }
      }
   }

   @JvmStatic
   public fun spawnToolFlash(player: Player, stack: ItemStack) {
      if (stack.is(ModItems.REPAIR_TOOL.get() as Item) || stack.is(ModItems.TASER.get() as Item)) {
         val var10000: MuzzleFlashHelper.FlashParams = calculateFromStack(stack)
         if (var10000 != null) {
            val var3: Vec3 = player.getEyePosition()
            val var10001: Vec3 = player.getLookAngle()
            spawnFlashCone(var3, var10001, var10000)
         }
      }
   }

   @JvmStatic
   public fun calculateFromGunData(data: GunData): com.atsuishio.superbwarfare.client.lighting.MuzzleFlashHelper.FlashParams {
      val barrelType: Int = data.attachment.get(AttachmentType.BARREL)
      return calculateFromStats(
         data.get(GunProp.DAMAGE).doubleValue(),
         data.get(GunProp.RPM).intValue(),
         data.get(GunProp.BOLT_ACTION_TIME).intValue(),
         barrelType == 2,
         barrelType == 1,
         data.get(GunProp.PROJECTILE_AMOUNT).intValue(),
         data.stack
      )
   }

   @JvmStatic
   public fun calculateFromStats(
      damage: Double,
      rpm: Int,
      boltAction: Int,
      isSilenced: Boolean,
      isFlashHider: Boolean,
      projectileAmount: Int = 1,
      stack: ItemStack = ItemStack.EMPTY
   ): com.atsuishio.superbwarfare.client.lighting.MuzzleFlashHelper.FlashParams {
      if (!stack.isEmpty()) {
         if (stack.is(ModItems.REPAIR_TOOL.get() as Item)) {
            return MuzzleFlashHelper.FlashParams(8, 3, 4)
         }

         if (stack.is(ModItems.TASER.get() as Item)) {
            return MuzzleFlashHelper.FlashParams(7, 3, 2)
         }
      }

      var minLevel: Int = 1
      val isMultiProjectile: Boolean = projectileAmount > 1
      var var12: Int
      var var13: Byte
      if (projectileAmount > 1) {
         var12 = 9
         var13 = 4
      } else if (damage >= 30.0) {
         var12 = 11
         var13 = 4
      } else if (damage >= 15.0) {
         var12 = 7
         var13 = 4
      } else if (damage >= 8.0) {
         var12 = 8
         var13 = 3
      } else {
         var12 = 6
         var13 = 3
      }

      if (boltAction > 0 && !isMultiProjectile) {
         var12 = RangesKt.coerceAtLeast(var12 * 4 / 5, 6)
         var13 = 4
      }

      if (isSilenced) {
         var12 = 4
         minLevel = 1
         var13 = 2
      } else if (isFlashHider) {
         var12 = RangesKt.coerceAtLeast(var12 * 6 / 10, 3)
         minLevel = 1
         var13 = 2
      }

      if (rpm > 600 && !isSilenced) {
         var13 = 4
         if (rpm >= 800) {
            var12 = RangesKt.coerceAtMost(var12 + 1, 10)
            minLevel = RangesKt.coerceAtLeast(var12 / 2, 3)
         }
      }

      return MuzzleFlashHelper.FlashParams(var12, minLevel, var13)
   }

   @JvmStatic
   public fun calculateFromStack(stack: ItemStack): com.atsuishio.superbwarfare.client.lighting.MuzzleFlashHelper.FlashParams? {
      if (stack.getItem() !is GunItem) {
         return null
      } else {
         val `$this$any$iv`: java.lang.Iterable = NO_FLASH_ITEMS
         var var10000: Boolean
         if (NO_FLASH_ITEMS is java.util.Collection && NO_FLASH_ITEMS.isEmpty()) {
            var10000 = false
         } else {
            val var3: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var3.hasNext()) {
                  var10000 = false
                  break
               }

               if (stack.is((var3.next() as DeferredHolder).get() as Item)) {
                  var10000 = true
                  break
               }
            }
         }

         return if (var10000) null else calculateFromGunData(GunData.Companion.from$default(GunData.Companion, stack, null, 2, null))
      }
   }

   @JvmStatic
   public fun calculateFromOwner(owner: LivingEntity): com.atsuishio.superbwarfare.client.lighting.MuzzleFlashHelper.FlashParams? {
      val var10000: ItemStack = owner.getMainHandItem()
      return calculateFromStack(var10000)
   }

   public data class FlashParams(maxLevel: Int, minLevel: Int, duration: Int) {
      public final val maxLevel: Int
      public final val minLevel: Int
      public final val duration: Int

      init {
         this.maxLevel = maxLevel
         this.minLevel = minLevel
         this.duration = duration
      }

      public operator fun component1(): Int {
         return this.maxLevel
      }

      public operator fun component2(): Int {
         return this.minLevel
      }

      public operator fun component3(): Int {
         return this.duration
      }

      public fun copy(maxLevel: Int = this.maxLevel, minLevel: Int = this.minLevel, duration: Int = this.duration): com.atsuishio.superbwarfare.client.lighting.MuzzleFlashHelper.FlashParams {
         return MuzzleFlashHelper.FlashParams(maxLevel, minLevel, duration)
      }

      public override fun toString(): String {
         return "FlashParams(maxLevel=${this.maxLevel}, minLevel=${this.minLevel}, duration=${this.duration})"
      }

      public override fun hashCode(): Int {
         return (Integer.hashCode(this.maxLevel) * 31 + Integer.hashCode(this.minLevel)) * 31 + Integer.hashCode(this.duration)
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is MuzzleFlashHelper.FlashParams
               && this.maxLevel == (other as MuzzleFlashHelper.FlashParams).maxLevel
               && this.minLevel == (other as MuzzleFlashHelper.FlashParams).minLevel
               && this.duration == (other as MuzzleFlashHelper.FlashParams).duration
            }
      }
   }
}
