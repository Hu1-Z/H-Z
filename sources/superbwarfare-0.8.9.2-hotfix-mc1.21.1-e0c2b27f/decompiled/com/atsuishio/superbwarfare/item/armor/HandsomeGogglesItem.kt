package com.atsuishio.superbwarfare.item.armor

import com.atsuishio.superbwarfare.client.renderer.armor.HandsomeGogglesRenderer
import com.atsuishio.superbwarfare.entity.vehicle.HappiestGhastEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.resource.model.ArmorModelReloadListener
import com.atsuishio.superbwarfare.tiers.ModArmorMaterial
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.tree.TreeBedrockModel
import java.util.Arrays
import net.minecraft.ChatFormatting
import net.minecraft.client.model.HumanoidModel
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.monster.Ghast
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.ArmorItem.Type
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.component.Unbreakable
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

public class HandsomeGogglesItem : ArmorItem(
      ModArmorMaterial.STEEL as Holder, Type.HELMET, Properties().rarity(Rarity.EPIC).fireResistant().component(DataComponents.UNBREAKABLE, Unbreakable(false))
   ) {
   public open fun isDamageable(stack: ItemStack): Boolean {
      return false
   }

   public open fun use(pLevel: Level, pPlayer: Player, pUsedHand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = pPlayer.getItemInHand(pUsedHand)
      if (Companion.findGhastInSight(pPlayer) != null) {
         pPlayer.startUsingItem(pUsedHand)
         val var5: InteractionResultHolder = InteractionResultHolder.consume(stack)
         return var5
      } else {
         val var10000: InteractionResultHolder = InteractionResultHolder.pass(stack)
         return var10000
      }
   }

   public open fun onUseTick(pLevel: Level, pLivingEntity: LivingEntity, pStack: ItemStack, pRemainingUseDuration: Int) {
      if (pLivingEntity is Player) {
         val target: Ghast = Companion.findGhastInSight(pLivingEntity as Player)
         if (target == null) {
            pLivingEntity.stopUsingItem()
         } else {
            val useTick: Int = pStack.getUseDuration(pLivingEntity) - pRemainingUseDuration
            if (!pLevel.isClientSide) {
               val pos: Double = RangesKt.coerceAtLeast(100 - useTick, 0) / 20.0
               val var10000: Player = pLivingEntity as Player
               val var26: Array<Any> = arrayOf(pos)
               val var10001: java.lang.String = java.lang.String.format("%.1fs", Arrays.copyOf(var26, var26.length))
               var10000.displayClientMessage(Component.literal(var10001).withStyle(ChatFormatting.GREEN) as Component, true)
            }

            if (useTick >= 100 && pLevel is ServerLevel) {
               pLivingEntity.stopUsingItem()
               val var23: Vec3 = target.position()
               (pLevel as ServerLevel)
                  .playSound(null, target.blockPosition(), ModSounds.DPS_GENERATOR_EVOLVE.get() as SoundEvent, SoundSource.PLAYERS, 1.5F, 1.2F)
                  val happiestGhast: Byte = 49

               repeat(happiestGhast) { var25 ->
                  val angle: Double = Math.random() * Math.PI * 2
                  val radius: Double = 1.0 + Math.random() * 2.5
                  val dx: Double = Math.cos(angle) * radius
                  val dz: Double = Math.sin(angle) * radius
                  val dy: Double = (Math.random() - 0.5) * 5.0
                  val var27: ServerLevel = pLevel as ServerLevel
                  val var31: SimpleParticleType = ParticleTypes.REVERSE_PORTAL
                  ParticleTool.sendParticle(var27, var31 as ParticleOptions, var23.x + dx, var23.y + dy + 2.0, var23.z + dz, 0, 0.0, 0.0, 0.0, 0.3, true)
               }

               var var28: ServerLevel = pLevel as ServerLevel
               var var32: SimpleParticleType = ParticleTypes.FLASH
               ParticleTool.sendParticle(var28, var32 as ParticleOptions, var23.x, var23.y + 2.0, var23.z, 3, 0.2, 0.2, 0.2, 1.0, true)
               var28 = pLevel as ServerLevel
               var32 = ParticleTypes.END_ROD
               ParticleTool.sendParticle(var28, var32 as ParticleOptions, var23.x, var23.y + 1.5, var23.z, 40, 1.5, 2.5, 1.5, 0.15, true)
               val var30: HappiestGhastEntity = (ModEntities.HAPPIEST_GHAST.get() as EntityType).create(pLevel) as HappiestGhastEntity
               if (var30 == null) {
                  return
               }

               var30.moveTo(target.getX(), target.getY(), target.getZ(), target.getYRot(), target.getXRot())
               target.discard()
               (pLevel as ServerLevel).addFreshEntity(var30)
               if (!(pLivingEntity as Player).isCreative()) {
                  pStack.shrink(1)
               }
            }
         }
      }
   }

   public open fun getUseDuration(stack: ItemStack, entity: LivingEntity): Int {
      return 72000
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      var var10001: MutableComponent = Component.translatable("des.superbwarfare.handsome_goggles").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
      var10001 = Component.translatable("des.superbwarfare.handsome_goggles.warn").withStyle(ChatFormatting.RED)
      tooltipComponents.add(var10001)
   }

   @EventBusSubscriber
   public companion object {
      public final val MODEL: ResourceLocation

      @SubscribeEvent
      public fun registerRender(event: RegisterClientExtensionsEvent) {
         event.registerItem(
            object : IClientItemExtensions {
               private final var renderer: HandsomeGogglesRenderer?

               public open fun getHumanoidArmorModel(livingEntity: LivingEntity, itemStack: ItemStack, equipmentSlot: EquipmentSlot, original: HumanoidModel<*>): HumanoidModel<
                     *
                  > {
                  if (this.renderer == null) {
                     val var10003: Any = ArmorModelReloadListener.INSTANCE.getModel(HandsomeGogglesItem.Companion.MODEL)
                     this.renderer = HandsomeGogglesRenderer(var10003 as TreeBedrockModel, equipmentSlot)
                  }

                  var var10000: HandsomeGogglesRenderer = this.renderer
                  var10000.preparePose(livingEntity, itemStack, equipmentSlot, original)
                  var10000 = this.renderer
                  return var10000 as HumanoidModel<*>
               }
            },
            arrayOf(ModItems.HANDSOME_GOGGLES)
         )
      }

      private fun findGhastInSight(player: Player): Ghast? {
         val target: Entity = TraceTool.findLookingEntity(player as Entity, 5.0)
         return target as? Ghast
      }
   }
}
