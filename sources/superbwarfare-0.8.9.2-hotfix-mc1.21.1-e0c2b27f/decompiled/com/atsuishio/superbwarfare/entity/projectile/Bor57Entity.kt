package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.init.ModItems
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level

public open class Bor57Entity(type: EntityType<out Bor57Entity>, level: Level) : AerialBombEntity(type, level), BasicGeoProjectileEntity {
   init {
      this.noCulling = true
      this.setExplosionRadiusValue(42.0F)
      this.setExplosionDamageValue(2200.0F)
   }

   protected override fun getDefaultItem(): Item {
      val var10000: Any = ModItems.LARGE_AERIAL_BOMB.get()
      return var10000 as Item
   }

   public open val maxHealth: Float
      public open get() {
         return 400.0F
      }


   /** @deprecated */
   @Deprecated(message = "Model location is auto loaded now")
   override fun getModel(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getModel(this)
   }

   /** @deprecated */
   @Deprecated(message = "Animation location is auto loaded now")
   override fun getAnimation(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getAnimation(this)
   }

   override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this)
   }

   override fun getEmissiveTexture(): ResourceLocation? {
      BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this)
   }

   override fun getHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this)
   }

   override fun getFlareHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }
}
