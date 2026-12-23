package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.client.overlay.components.AnchorPoint
import com.atsuishio.superbwarfare.client.overlay.components.StringComponent
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.RangeTool
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object MortarInfoOverlay : CommonOverlay("mortar_info") {
   public final val BASE_POINT: AnchorPoint = CENTER.offset(-90.0F, -26.0F)
   public final val PITCH: StringComponent = StringComponent(BASE_POINT, null, null, null, 0, false, 62, null)
   public final val YAW: StringComponent = StringComponent(BASE_POINT.offsetY(10.0F), null, null, null, 0, false, 62, null)
   public final val RANGE: StringComponent = StringComponent(BASE_POINT.offsetY(20.0F), null, null, null, 0, false, 62, null)

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && OverlayTraceHandler.playerReachEntity is MortarEntity
   }

   public override fun RenderContext.preRender() {
      val var3: Entity = OverlayTraceHandler.playerReachEntity
      val var10000: MortarEntity = OverlayTraceHandler.playerReachEntity as? MortarEntity
      if ((OverlayTraceHandler.playerReachEntity as? MortarEntity) != null) {
         val var4: StringComponent = PITCH
         var var10001: MutableComponent = Component.translatable("tips.superbwarfare.mortar.pitch")
         var4.component = MinecraftUtil.plus(var10001, FormatTool.format1D(-((double)var10000.getXRot()), "°"))
         val var5: StringComponent = YAW
         var10001 = Component.translatable("tips.superbwarfare.mortar.yaw")
         var5.component = MinecraftUtil.plus(var10001, FormatTool.format1D((double)var10000.getYRot(), "°"))
         val var6: StringComponent = RANGE
         var10001 = Component.translatable("tips.superbwarfare.mortar.range")
         var6.component = MinecraftUtil.plus(
            var10001,
            FormatTool.format1D(
               (double)(
                  (int)RangeTool.getRange(
                     -((double)var10000.getXRot()), (double)var10000.getProjectileVelocity("Main"), (double)var10000.getProjectileGravity("Main")
                  )
               ),
               "m"
            )
         )
      }
   }

   @JvmStatic
   fun {
      INSTANCE.registerComponents(PITCH, YAW, RANGE)
   }
}
