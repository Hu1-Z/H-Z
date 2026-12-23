package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.RenderType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Team
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleTeamOverlay : CommonOverlay("vehicle_team") {
   public override fun shouldRender(): Boolean {
      return super.shouldRender() && DisplayConfig.VEHICLE_INFO.get() as java.lang.Boolean && !MiscConfig.HIDE_COMBAT_HUD.get() as java.lang.Boolean
   }

   public override fun RenderContext.render() {
      val var4: Entity = OverlayTraceHandler.cameraEntity
      val var10000: VehicleEntity = OverlayTraceHandler.cameraEntity as? VehicleEntity
      if ((OverlayTraceHandler.cameraEntity as? VehicleEntity) != null) {
         var entityRange: Double
         run label198@{
            entityRange = `$this$render`.player.distanceTo(var10000)
            val stack: ItemStack = `$this$render`.player.getMainHandItem()
            if (stack.is(ModItems.MONITOR.get() as Item)) {
               if (NBTTool.getTag(stack).getBoolean("Using") && NBTTool.getTag(stack).getBoolean("Linked")) {
                  var45 = true
                  return@label198
               }
            }

            var45 = false
         }

         val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
         if (!var45) {
            val pos: Vec3 = VectorTool.lerpGetEntityBoundingBoxCenter(var10000, `$this$render`.partialTick)
               .add(Vec3(0.0, (double)(var10000.getBbHeight() / (float)2) + 0.5, 0.0))
               val centerPos: Vec3 = VectorTool.lerpGetEntityBoundingBoxCenter(var10000, `$this$render`.partialTick)
            if (VectorToolKt.canSee(pos)) {
               val point: Vec3 = VectorToolKt.worldToScreen(pos)
               val x: Float = (float)point.x
               val y: Float = (float)point.y
               poseStack.pushPose()
               poseStack.translate(x, y - (float)12, 0.0F)
               val font: Float = (float)(
                  30 / ClientEventHandler.fov * 0.9F * RangesKt.coerceIn(Math.max(((double)512 - entityRange) / (double)512, 0.1), 0.4, 1.0)
               )
               poseStack.scale(font, font, font)
               val owner: Font = `$this$render`.mc.font
               var color: Int = -1
               if (var10000 is DroneEntity) {
                  val var46: Level = var10000.level()
                  val var10001: Any = var10000.getEntityData().get(DroneEntity.CONTROLLER)
                  val active: Player = EntityFindUtil.findPlayer(var46, var10001 as java.lang.String)
                  if (active != null) {
                     color = active.getTeamColor()
                     val info: Team = active.getTeam() as Team
                     if (info is PlayerTeam) {
                        val var47: Component = (var10000 as DroneEntity).getDisplayName()
                        val var48: java.lang.String = if (var47 != null) var47.getString() else null
                        val var65: Component = active.getDisplayName()
                        val component: java.lang.String = "$var48 ${if (var65 != null) var65.getString() else null}${if (active.getTeam() == null)
                           ""
                           else
                           " <${(info as PlayerTeam).getDisplayName().getString()}>"}"
                        `$this$render`.guiGraphics.drawString(owner, Component.literal(component) as Component, -owner.width(component) / 2, -13, color, false)
                     } else {
                        val var49: Component = (var10000 as DroneEntity).getDisplayName()
                        val var50: java.lang.String = if (var49 != null) var49.getString() else null
                        val var66: Component = active.getDisplayName()
                        val var37: java.lang.String = "$var50 ${if (var66 != null) var66.getString() else null}"
                        `$this$render`.guiGraphics.drawString(owner, Component.literal(var37) as Component, -owner.width(var37) / 2, -13, color, false)
                     }
                  } else {
                     val var51: Component = (var10000 as DroneEntity).getDisplayName()
                     val var30: java.lang.String = var51.getString()
                     `$this$render`.guiGraphics.drawString(owner, Component.literal(var30) as Component, -owner.width(var30) / 2, -13, -1, false)
                  }
               } else if (var10000 is OwnableEntity) {
                  val var26: LivingEntity = (var10000 as OwnableEntity).getOwner()
                  if (var26 is Player) {
                     color = (var26 as Player).getTeamColor()
                     val var31: Team = (var26 as Player).getTeam() as Team
                     if (var31 is PlayerTeam) {
                        val var52: Component = var10000.getDisplayName()
                        val var53: java.lang.String = if (var52 != null) var52.getString() else null
                        val var67: Component = (var26 as Player).getDisplayName()
                        val var38: java.lang.String = "$var53 ${if (var67 != null) var67.getString() else null}${if ((var26 as Player).getTeam() == null)
                           ""
                           else
                           " <${(var31 as PlayerTeam).getDisplayName().getString()}>"}"
                        `$this$render`.guiGraphics.drawString(owner, Component.literal(var38) as Component, -owner.width(var38) / 2, -13, color, false)
                     } else {
                        val var54: Component = var10000.getDisplayName()
                        val var55: java.lang.String = if (var54 != null) var54.getString() else null
                        val var68: Component = (var26 as Player).getDisplayName()
                        val var39: java.lang.String = "$var55 ${if (var68 != null) var68.getString() else null}"
                        `$this$render`.guiGraphics.drawString(owner, Component.literal(var39) as Component, -owner.width(var39) / 2, -13, color, false)
                     }
                  } else {
                     val var56: Component = var10000.getDisplayName()
                     val var32: java.lang.String = var56.getString()
                     `$this$render`.guiGraphics.drawString(owner, Component.literal(var32) as Component, -owner.width(var32) / 2, -13, -1, false)
                  }
               } else {
                  val var27: Entity = var10000.getFirstPassenger()
                  if (var10000.maxPassengers > 0 && var27 is Player) {
                     color = (var27 as Player).getTeamColor()
                     val var34: Team = (var27 as Player).getTeam() as Team
                     if (var34 is PlayerTeam) {
                        val var58: Component = var10000.getDisplayName()
                        val var59: java.lang.String = if (var58 != null) var58.getString() else null
                        val var69: Component = (var27 as Player).getDisplayName()
                        val var40: java.lang.String = "$var59 ${if (var69 != null) var69.getString() else null}${if ((var27 as Player).getTeam() == null)
                           ""
                           else
                           " <${(var34 as PlayerTeam).getDisplayName().getString()}>"}"
                        `$this$render`.guiGraphics.drawString(owner, Component.literal(var40) as Component, -owner.width(var40) / 2, -13, color, false)
                     } else {
                        val var60: Component = var10000.getDisplayName()
                        val var61: java.lang.String = if (var60 != null) var60.getString() else null
                        val var70: Component = (var27 as Player).getDisplayName()
                        val var41: java.lang.String = "$var61 ${if (var70 != null) var70.getString() else null}"
                        `$this$render`.guiGraphics.drawString(owner, Component.literal(var41) as Component, -owner.width(var41) / 2, -13, color, false)
                     }
                  } else {
                     val var57: Component = var10000.getDisplayName()
                     val var33: java.lang.String = var57.getString()
                     `$this$render`.guiGraphics.drawString(owner, Component.literal(var33) as Component, -owner.width(var33) / 2, -13, -1, false)
                  }
               }

               val var28: java.lang.String = FormatTool.format1D(entityRange, "M")
               val var35: Int = -16777216 or color
               `$this$render`.guiGraphics.drawString(owner, Component.literal(var28) as Component, -owner.width(var28) / 2, 7, color, false)
               RenderHelper.fill(`$this$render`.guiGraphics, RenderType.guiOverlay(), -40.5F, -2.0F, 40.5F, 2.0F, 0.0F, Integer.MIN_VALUE)
               RenderHelper.fill(`$this$render`.guiGraphics, RenderType.guiOverlay(), -41.5F, -3.0F, -40.5F, 3.0F, 0.0F, var35)
               RenderHelper.fill(`$this$render`.guiGraphics, RenderType.guiOverlay(), -40.5F, -3.0F, 40.5F, -2.0F, 0.0F, var35)
               RenderHelper.fill(`$this$render`.guiGraphics, RenderType.guiOverlay(), -40.5F, 2.0F, 40.5F, 3.0F, 0.0F, var35)
               RenderHelper.fill(`$this$render`.guiGraphics, RenderType.guiOverlay(), 40.5F, -3.0F, 41.5F, 3.0F, 0.0F, var35)
               val var42: Float = var10000.health
               val ownerInfo: Float = var10000.getMaxHealth()
               RenderHelper.fill(
                  `$this$render`.guiGraphics,
                  RenderType.guiOverlay(),
                  -40.0F,
                  -1.5F,
                  (float)-40 + (float)80 * ((if (var10000.isWreck) var42 + ownerInfo else var42) / ownerInfo),
                  1.5F,
                  0.0F,
                  var35
               )
               poseStack.popPose()
            }

            if (var10000 is AutoAimableEntity && VectorToolKt.canSee(centerPos) && `$this$render`.player.distanceTo(var10000) < 4.0F) {
               val var20: Vec3 = VectorToolKt.worldToScreen(centerPos)
               val var21: Float = (float)var20.x
               val var22: Float = (float)var20.y
               poseStack.pushPose()
               poseStack.translate(var21, var22 - (float)12, 0.0F)
               val var23: Font = `$this$render`.mc.font
               val var24: Entity = (var10000 as AutoAimableEntity).getOwner() as Entity
               if (var24 != null) {
                  val var25: Int = var24.getTeamColor()
                  val var62: MutableComponent = Component.translatable(
                     if ((var10000 as AutoAimableEntity).active)
                        "tips.superbwarfare.auto_aimable_entity.active"
                        else
                        "tips.superbwarfare.auto_aimable_entity.inactive"
                  )
                  `$this$render`.guiGraphics.drawString(var23, var62 as Component, -var23.width((var62 as Component) as FormattedText) / 2, -5, var25, false)
                  val var63: Component = var24.getDisplayName()
                  val var64: MutableComponent = Component.literal("[${if (var63 != null) var63.getString() else null}]")
                  `$this$render`.guiGraphics.drawString(var23, var64 as Component, -var23.width((var64 as Component) as FormattedText) / 2, 5, var25, false)
               }

               poseStack.popPose()
            }
         }
      }
   }
}
