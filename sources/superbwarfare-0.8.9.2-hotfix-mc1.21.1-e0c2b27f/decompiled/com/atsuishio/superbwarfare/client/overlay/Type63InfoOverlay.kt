package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.entity.vehicle.Type63Entity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.TrajectoryCalculator
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object Type63InfoOverlay : CommonOverlay("type_63_info") {
   private final val AP: ItemStack by LazyKt.lazy({ 
      ItemStack(ModItems.MEDIUM_ROCKET_AP.get() as ItemLike)
   })
      private final get() {
         return AP$delegate.getValue() as ItemStack
      }


   private final val HE: ItemStack by LazyKt.lazy({ 
      ItemStack(ModItems.MEDIUM_ROCKET_HE.get() as ItemLike)
   })
      private final get() {
         return HE$delegate.getValue() as ItemStack
      }


   private final val CM: ItemStack by LazyKt.lazy({ 
      ItemStack(ModItems.MEDIUM_ROCKET_CM.get() as ItemLike)
   })
      private final get() {
         return CM$delegate.getValue() as ItemStack
      }


   public override fun RenderContext.render() {
      val items: Entity = OverlayTraceHandler.playerReachEntity
      val var10000: Type63Entity = OverlayTraceHandler.playerReachEntity as? Type63Entity
      if ((OverlayTraceHandler.playerReachEntity as? Type63Entity) != null) {
         val lookingEntity: Type63Entity = var10000
         val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
         `$this$render`.guiGraphics
            .drawString(
               Minecraft.getInstance().font,
               Component.translatable("tips.superbwarfare.mortar.pitch")
                  .append(
                     Component.literal(
                        FormatTool.format2D((double)(var10000.getEntityData().get(Type63Entity.SHOOT_PITCH) as java.lang.Number).floatValue(), "°")
                     ) as Component
                  ) as Component,
               `$this$render`.screenWidth / 2 - 130,
               `$this$render`.screenHeight / 2 - 26,
               -1,
               false
            )
            `$this$render`.guiGraphics
            .drawString(
               Minecraft.getInstance().font,
               Component.translatable("tips.superbwarfare.mortar.yaw")
                  .append(
                     Component.literal(
                        FormatTool.format2D((double)(var10000.getEntityData().get(Type63Entity.SHOOT_YAW) as java.lang.Number).floatValue(), "°")
                     ) as Component
                  ) as Component,
               `$this$render`.screenWidth / 2 - 130,
               `$this$render`.screenHeight / 2 - 16,
               -1,
               false
            )
            `$this$render`.guiGraphics
            .drawString(
               Minecraft.getInstance().font,
               Component.translatable("tips.superbwarfare.mortar.range")
                  .append(
                     Component.literal(
                        FormatTool.format1D(
                           (double)Math.max(
                              (int)RangeTool.getRange(
                                 (double)(var10000.getEntityData().get(Type63Entity.SHOOT_PITCH) as java.lang.Number).floatValue(),
                                 (double)var10000.getProjectileVelocity("Main"),
                                 (double)var10000.getProjectileGravity("Main")
                              ),
                              0
                           ),
                           "m"
                        )
                     ) as Component
                  ) as Component,
               `$this$render`.screenWidth / 2 - 130,
               `$this$render`.screenHeight / 2 - 6,
               -1,
               false
            )
            val var25: java.util.List = var10000.getEntityData().get(Type63Entity.LOADED_AMMO) as java.util.List
         var stack: Int = 0

         for (parameters in var10000.barrelObbs.size()..stack) {
            if (OBB.Companion.getLookingObb(`$this$render`.player as Player, `$this$render`.player.entityInteractionRange()) === lookingEntity.barrelObbs
               .get(stack)) {
               var var37: ItemStack
               when ((var25.get(stack) as java.lang.Number).intValue()) {
                  0 -> var37 = this.AP
                  1 -> var37 = this.HE
                  2 -> var37 = this.CM
                  else -> var37 = ItemStack.EMPTY
               }

               val point: Vec3 = VectorToolKt.worldToScreen(OBB.Companion.vector3dToVec3(lookingEntity.barrelObbs.get(stack).center))
               poseStack.pushPose()
               val targetZ: Float = (float)point.x
               val y: Float = (float)point.y
               var isDepressed: Component = var37.getHoverName()
               if (var37.isEmpty()) {
                  isDepressed = Component.translatable("tips.superbwarfare.barrel_empty") as Component
                  poseStack.translate(targetZ - (float)Minecraft.getInstance().font.width(isDepressed as FormattedText) / 2.0F, y, 0.0F)
                  `$this$render`.guiGraphics.drawString(Minecraft.getInstance().font, isDepressed, 0, 0, -1, false)
               } else {
                  val var34: Int = Minecraft.getInstance().font.width(isDepressed as FormattedText) + 20
                  poseStack.pushPose()
                  poseStack.translate(targetZ - (float)var34 / 2.0F, y, 0.0F)
                  `$this$render`.guiGraphics.renderFakeItem(var37, 0, 0)
                  poseStack.translate(20.0F, 4.0F, 0.0F)
                  `$this$render`.guiGraphics.drawString(Minecraft.getInstance().font, isDepressed, 0, 0, -1, false)
               }

               poseStack.popPose()
            }
         }

         var var26: ItemStack = `$this$render`.player.getOffhandItem()
         if (`$this$render`.player.getMainHandItem().getItem() is FiringParametersItem) {
            var26 = `$this$render`.player.getMainHandItem()
         }

         if (var26.getItem() is FiringParametersItem) {
            val var27: FiringParametersItem.Parameters = firingParameters
            val var29: Double = var27.pos.getX()
            val var30: Double = var27.pos.getY() - 1
            val var31: Double = var27.pos.getZ()
            val var33: Boolean = var27.isDepressed
            val var35: Vec3 = Vec3(var29, var30, var31)
            val launchVector: Vec3 = TrajectoryCalculator.calculateLaunchVector(
               lookingEntity.getShootPos(`$this$render`.partialTick),
               var35,
               (double)lookingEntity.getProjectileVelocity("Main"),
               (double)lookingEntity.getProjectileGravity("Main"),
               var33
            )
            val vec3: Vec3 = Anchor.EYES.apply(lookingEntity)
            val targetYaw: Double = Mth.wrapDegrees((float)(Mth.atan2((var35.z - vec3.z) * 0.2, (var35.x - vec3.x) * 0.2) * 180.0F / (float)Math.PI) - 90.0F)
            var angle: Float = 0.0F
            if (launchVector == null) {
               `$this$render`.guiGraphics
                  .drawString(
                     Minecraft.getInstance().font,
                     Component.translatable("tips.superbwarfare.mortar.out_of_range").withStyle(ChatFormatting.RED) as Component,
                     `$this$render`.screenWidth / 2 + 90,
                     `$this$render`.screenHeight / 2 - 26,
                     -1,
                     false
                  )
                  return
            }

            angle = (float)VehicleVecUtils.getXRotFromVector(launchVector)
            `$this$render`.guiGraphics
               .drawString(
                  Minecraft.getInstance().font,
                  Component.translatable("tips.superbwarfare.target.pitch").append(Component.literal(FormatTool.format2D((double)angle, "°")) as Component) as Component,
                  `$this$render`.screenWidth / 2 + 90,
                  `$this$render`.screenHeight / 2 - 26,
                  -1,
                  false
               )
               `$this$render`.guiGraphics
               .drawString(
                  Minecraft.getInstance().font,
                  Component.translatable("tips.superbwarfare.target.yaw").append(Component.literal(FormatTool.format2D(targetYaw, "°")) as Component) as Component,
                  `$this$render`.screenWidth / 2 + 90,
                  `$this$render`.screenHeight / 2 - 16,
                  -1,
                  false
               )
               `$this$render`.guiGraphics
               .drawString(
                  Minecraft.getInstance().font,
                  Component.translatable("tips.superbwarfare.mortar.target_pos")
                     .append(
                        Component.literal(
                           "${FormatTool.format0D$default(var29, null, 2, null)} ${FormatTool.format0D$default(var30, null, 2, null)} ${FormatTool.format0D$default(
                              var31, null, 2, null
                           )}"
                        ) as Component
                     ) as Component,
                  `$this$render`.screenWidth / 2 + 90,
                  `$this$render`.screenHeight / 2 - 6,
                  -1,
                  false
               )
               if (angle < -5.0F || angle > 60.0F) {
               `$this$render`.guiGraphics
                  .drawString(
                     Minecraft.getInstance().font,
                     Component.translatable("tips.superbwarfare.mortar.warn", arrayOf(lookingEntity.getDisplayName())).withStyle(ChatFormatting.RED) as Component,
                     `$this$render`.screenWidth / 2 + 90,
                     `$this$render`.screenHeight / 2 + 4,
                     -1,
                     false
                  )
                  if (angle > 60.0F && !var33) {
                  `$this$render`.guiGraphics
                     .drawString(
                        Minecraft.getInstance().font,
                        Component.translatable("tips.superbwarfare.ballistics.warn").withStyle(ChatFormatting.RED) as Component,
                        `$this$render`.screenWidth / 2 + 90,
                        `$this$render`.screenHeight / 2 + 14,
                        -1,
                        false
                     )
                  }
            }
         }
      }
   }
}
