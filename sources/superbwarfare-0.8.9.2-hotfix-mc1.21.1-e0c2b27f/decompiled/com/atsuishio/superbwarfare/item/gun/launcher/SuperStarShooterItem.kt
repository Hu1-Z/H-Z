package com.atsuishio.superbwarfare.item.gun.launcher

import com.atsuishio.superbwarfare.client.GunRendererBuilder
import com.atsuishio.superbwarfare.client.model.item.SuperStarShooterItemModel
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.init.ModEnumExtensions
import com.atsuishio.superbwarfare.init.ModRarities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.gun.GunGeoItem
import com.atsuishio.superbwarfare.tools.SoundToolKt
import java.util.function.Supplier
import net.minecraft.client.model.HumanoidModel.ArmPose
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.Level
import software.bernie.geckolib.model.GeoModel
import software.bernie.geckolib.renderer.GeoItemRenderer

public class SuperStarShooterItem : GunGeoItem(Properties().rarity(ModRarities.SUPERB)) {
   public override fun getRenderer(): Supplier<out GeoItemRenderer<*>> {
      val var10000: Supplier = GunRendererBuilder.simple({ 
         SuperStarShooterItemModel() as GeoModel
      })
      return var10000
   }

   public override fun tick(shooter: Entity?, data: GunData, inMainHand: Boolean) {
      if (shooter != null) {
         val var10000: Level = shooter.level()
         if (var10000 != null) {
            if (var10000.isNight() && var10000.getGameTime() % 84L == 0L && data.ammo.get() < data.get(GunProp.MAGAZINE).intValue()) {
               data.ammo.add(1)
               if (inMainHand && shooter is ServerPlayer) {
                  val var5: ServerPlayer = shooter as ServerPlayer
                  val var10001: Any = ModSounds.STAR_RECOVER.get()
                  SoundToolKt.playLocalSound(var5, var10001 as SoundEvent, SoundSource.PLAYERS, 0.5F, 1.0F)
               }
            }

            return
         }
      }
   }

   public override fun getArmPose(entityLiving: LivingEntity, hand: InteractionHand, stack: ItemStack): ArmPose {
      return if (!stack.isEmpty() && entityLiving.getUsedItemHand() === hand) ModEnumExtensions.Client.INSTANCE.superStarShooterPose else ArmPose.EMPTY
   }
}
