package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

public interface BasicGeoProjectileEntity {
   @Deprecated(message = "Model location is auto loaded now")
   public open fun getModel(): ResourceLocation {
   }

   @Deprecated(message = "Animation location is auto loaded now")
   public open fun getAnimation(): ResourceLocation? {
   }

   public open fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
   }

   public open fun getEmissiveTexture(): ResourceLocation? {
   }

   public open fun getHiddenTicks(): Int {
   }

   public open fun getFlareHiddenTicks(): Int {
   }

   public open fun getModelInstance(): BakedModelInstance? {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      /** @deprecated */
      @Deprecated(message = "Model location is auto loaded now")
      @JvmStatic
      fun getModel(`$this`: BasicGeoProjectileEntity): ResourceLocation {
         Mod.Companion.loc("projectile/projectile")
      }

      /** @deprecated */
      @Deprecated(message = "Animation location is auto loaded now")
      @JvmStatic
      fun getAnimation(`$this`: BasicGeoProjectileEntity): ResourceLocation {
         null
      }

      @JvmStatic
      fun getAnimationInstance(`$this`: BasicGeoProjectileEntity): BasicProjectileAnimationInstance<*>? {
         null
      }

      @JvmStatic
      fun getEmissiveTexture(`$this`: BasicGeoProjectileEntity): ResourceLocation? {
         null
      }

      @JvmStatic
      fun getHiddenTicks(`$this`: BasicGeoProjectileEntity): Int {
         0
      }

      @JvmStatic
      fun getFlareHiddenTicks(`$this`: BasicGeoProjectileEntity): Int {
         3
      }

      @JvmStatic
      fun getModelInstance(`$this`: BasicGeoProjectileEntity): BakedModelInstance? {
         val var10000: java.lang.String = (`$this` as Entity).getType().getDescriptionId()
         val var2: java.util.List = StringsKt.split$default(var10000, arrayOf("."), false, 0, 6, null)
         val var6: java.lang.String = var2.get(1) as java.lang.String
         val id: java.lang.String = var2.get(2) as java.lang.String
         val var8: ProjectileModelReloadListener = ProjectileModelReloadListener.INSTANCE
         val var10001: ResourceLocation = ResourceLocation.fromNamespaceAndPath(var6, "models/bedrock/projectile/$id.geo.json")
         val var5: BakedBedrockModel = var8.getModel(var10001)
         if (var5 != null) var5.createInstance() else null
      }
   }
}
