package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object DroneHudOverlay : CommonOverlay("drone_hud") {
   private final val FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame.png")
   private final val TV_FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/tv_frame.png")
   private final val CROSSHAIR: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera.png")
   private final val DRONE_FOV: ResourceLocation = Mod.Companion.loc("textures/overlay/drone/drone_fov.png")
   private final val DRONE_FOV_MOVE: ResourceLocation = Mod.Companion.loc("textures/overlay/drone/drone_fov_move.png")
   private final val INDICATOR: ResourceLocation = Mod.Companion.loc("textures/overlay/spyglass/indicator.png")

   public final val maxDistance: Int
      public final get() {
         val var10000: ClientPacketListener = mc.getConnection()
         return (if (var10000 != null) var10000.serverSimulationDistance else 16) * 16
      }


   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      val stack: ItemStack = `$this$render`.player.getMainHandItem()
      poseStack.pushPose()
      RenderSystem.disableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.enableBlend()
      RenderSystem.setShader({ 
         GameRenderer.getPositionTexShader()
      })
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      val tag: CompoundTag = NBTTool.getTag(stack)
      val firstPerson: Boolean = Minecraft.getInstance().options.getCameraType() === CameraType.FIRST_PERSON
         || Minecraft.getInstance().options.getCameraType() === CameraType.THIRD_PERSON_BACK
         if (stack.is(ModItems.MONITOR.get() as Item) && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
         if (firstPerson) {
            `$this$render`.guiGraphics.blit(CROSSHAIR, `$this$render`.screenWidth / 2 - 16, `$this$render`.screenHeight / 2 - 16, 0.0F, 0.0F, 32, 32, 32, 32)
            `$this$render`.guiGraphics
               .blit(DRONE_FOV, `$this$render`.screenWidth / 2 + 100, `$this$render`.screenHeight / 2 - 64, 0.0F, 0.0F, 64, 129, 64, 129)
               val team: Int = `$this$render`.screenWidth / `$this$render`.screenHeight * 48
            val pos: Int = `$this$render`.screenWidth / `$this$render`.screenHeight * 27
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics,
               TV_FRAME,
               -((float)team) / (float)2,
               -((float)pos) / (float)2,
               10.0F,
               0.0F,
               0.0F,
               (float)(`$this$render`.screenWidth + team),
               (float)(`$this$render`.screenHeight + pos),
               (float)(`$this$render`.screenWidth + team),
               (float)(`$this$render`.screenHeight + pos)
            )
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics,
               DRONE_FOV_MOVE,
               (float)`$this$render`.screenWidth / (float)2 + (float)100,
               (float)((double)((float)`$this$render`.screenHeight / 2.0F - (float)64) - (ClientEventHandler.droneFovLerp - (double)1) * 23.8),
               0.0F,
               0.0F,
               64.0F,
               129.0F,
               64.0F,
               129.0F
            )
            `$this$render`.guiGraphics
               .drawString(
                  `$this$render`.mc.font,
                  Component.literal(FormatTool.format1D(ClientEventHandler.droneFovLerp, "x")) as Component,
                  `$this$render`.screenWidth / 2 + 144,
                  `$this$render`.screenHeight / 2 + 56 - (int)((ClientEventHandler.droneFovLerp - (double)1) * 23.8),
                  -1,
                  false
               )
               var var10000: Level = `$this$render`.player.level()
            val var10001: java.lang.String = tag.getString("LinkedDrone")
            val point: DroneEntity = EntityFindUtil.findDrone(var10000, var10001)
            if (point != null) {
               var xf: Boolean = false
               val yf: Double = `$this$render`.player.position().subtract(point.position()).horizontalDistance()
               val targetY: Double = `$this$render`.cameraPos
                  .distanceTo(
                     point.level()
                        .clip(
                           ClipContext(
                              `$this$render`.cameraPos, `$this$render`.cameraPos.add(point.getViewVector(1.0F).scale(512.0)), Block.OUTLINE, Fluid.NONE, point
                           )
                        )
                        .getLocation()
                  )
                  var targetZ: Double = 0.0
               val posx: Entity = TraceTool.droneFindLookingEntity(point, `$this$render`.cameraPos, 512.0, `$this$render`.partialTick)
               if (posx != null) {
                  xf = true
                  targetZ = point.distanceTo(posx)
               }

               var tags: Int = -1
               if (yf > this.maxDistance - 48) {
                  `$this$render`.guiGraphics
                     .drawString(
                        `$this$render`.mc.font,
                        Component.translatable("tips.superbwarfare.drone.warning") as Component,
                        `$this$render`.screenWidth / 2 - 18,
                        `$this$render`.screenHeight / 2 - 47,
                        -65536,
                        false
                     )
                     tags = -65536
               }

               `$this$render`.guiGraphics
                  .drawString(
                     `$this$render`.mc.font,
                     Component.translatable("tips.superbwarfare.drone.distance").append(Component.literal(FormatTool.format1D(yf, "m")) as Component) as Component,
                     `$this$render`.screenWidth / 2 + 10,
                     `$this$render`.screenHeight / 2 + 33,
                     tags,
                     false
                  )
                  `$this$render`.guiGraphics
                  .drawString(
                     `$this$render`.mc.font,
                     Component.translatable("tips.superbwarfare.drone.health")
                        .append(
                           Component.literal(
                              "${FormatTool.format1D$default((double)point.getHealth(), null, 2, null)} / ${FormatTool.format1D$default(
                                 (double)point.getMaxHealth(), null, 2, null
                              )}"
                           ) as Component
                        ) as Component,
                     `$this$render`.screenWidth / 2 - 77,
                     `$this$render`.screenHeight / 2 + 33,
                     -1,
                     false
                  )
                  if (!point.getEntityData().get(DroneEntity.IS_KAMIKAZE) as java.lang.Boolean) {
                  `$this$render`.guiGraphics
                     .drawString(
                        `$this$render`.mc.font,
                        Component.translatable("tips.superbwarfare.drone.ammo")
                           .append(Component.literal("${point.getAmmo()} / ${point.getEntityData().get(DroneEntity.MAX_AMMO)}") as Component) as Component,
                        `$this$render`.screenWidth / 2 + 12,
                        `$this$render`.screenHeight / 2 - 37,
                        -1,
                        false
                     )
                  } else {
                  `$this$render`.guiGraphics
                     .drawString(
                        `$this$render`.mc.font,
                        Component.translatable("tips.superbwarfare.drone.kamikaze") as Component,
                        `$this$render`.screenWidth / 2 + 12,
                        `$this$render`.screenHeight / 2 - 37,
                        -65536,
                        false
                     )
                  }

               if (xf) {
                  val var51: GuiGraphics = `$this$render`.guiGraphics
                  val var55: Font = `$this$render`.mc.font
                  val var10002: MutableComponent = Component.translatable("tips.superbwarfare.drone.range")
                  val var10003: java.lang.String = FormatTool.format1D(targetZ, "m ")
                  val var10004: Component = posx.getDisplayName()
                  var51.drawString(
                     var55,
                     var10002.append(Component.literal("$var10003${var10004.getString()}") as Component) as Component,
                     `$this$render`.screenWidth / 2 + 12,
                     `$this$render`.screenHeight / 2 - 28,
                     tags,
                     false
                  )
               } else if (targetY > 500.0) {
                  `$this$render`.guiGraphics
                     .drawString(
                        `$this$render`.mc.font,
                        Component.translatable("tips.superbwarfare.drone.range").append(Component.literal("---m") as Component) as Component,
                        `$this$render`.screenWidth / 2 + 12,
                        `$this$render`.screenHeight / 2 - 28,
                        tags,
                        false
                     )
                  } else {
                  `$this$render`.guiGraphics
                     .drawString(
                        `$this$render`.mc.font,
                        Component.translatable("tips.superbwarfare.drone.range").append(Component.literal(FormatTool.format1D(targetY, "m")) as Component) as Component,
                        `$this$render`.screenWidth / 2 + 12,
                        `$this$render`.screenHeight / 2 - 28,
                        tags,
                        false
                     )
                  }

               for (tagx in SeekTool.seekLivingEntities(point, 256.0, 30.0)) {
                  val posF: Vec3 = VectorToolKt.worldToScreen(
                     Vec3(
                        Mth.lerp((double)`$this$render`.partialTick, tagx.xo, tagx.getX()),
                        Mth.lerp((double)`$this$render`.partialTick, tagx.yo + (double)tagx.getEyeHeight(), tagx.getEyeY()),
                        Mth.lerp((double)`$this$render`.partialTick, tagx.zo, tagx.getZ())
                     )
                  )
                  poseStack.pushPose()
                  val pointF: Float = (float)posF.x
                  val xfx: Float = (float)posF.y
                  RenderHelper.preciseBlit(
                     `$this$render`.guiGraphics, FRAME, pointF - (float)12, xfx - (float)12, 24.0F, 24.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F
                  )
                  poseStack.popPose()
               }
            }

            val var31: ItemStack = `$this$render`.player.getOffhandItem()
            if (MinecraftUtil.is(var31, ModItems.FIRING_PARAMETERS, ModItems.ARTILLERY_INDICATOR)) {
               val blockPos: BlockPos = firingParameters.pos
               val var36: Double = blockPos.getX()
               val var37: Double = blockPos.getY()
               val var38: Double = blockPos.getZ()
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader({ 
                  GameRenderer.getPositionTexShader()
               })
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               val var39: Vec3 = Vec3(var36, var37, var38)
               if (VectorToolKt.canSee(var39)) {
                  val var40: Vec3 = VectorToolKt.worldToScreen(var39)
                  val var42: Float = (float)var40.x
                  val var44: Float = (float)var40.y
                  RenderHelper.preciseBlit(
                     `$this$render`.guiGraphics,
                     INDICATOR,
                     Mth.clamp(var42 - (float)6, 0.0F, (float)(`$this$render`.screenWidth - 12)),
                     Mth.clamp(var44 - (float)6, 0.0F, (float)(`$this$render`.screenHeight - 12)),
                     0.0F,
                     0.0F,
                     12.0F,
                     12.0F,
                     12.0F,
                     12.0F
                  )
               }

               if (var31.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                  val var41: ListTag = NBTTool.getTag(var31).getList("Cannons", 10)
                  var var43: Int = 0

                  for (var45 in (var41 as java.util.Collection).size()..var43) {
                     val tagx: CompoundTag = var41.getCompound(var43)
                     var10000 = `$this$render`.player.level()
                     val var47: Entity = EntityFindUtil.findEntity(var10000, tagx.getString("UUID"))
                     if (var47 != null) {
                        val var53: Vec3 = var47.position()
                        if (VectorToolKt.canSee(var53)) {
                           val var49: Vec3 = VectorToolKt.worldToScreen(VectorTool.lerpGetEntityBoundingBoxCenter(var47, `$this$render`.partialTick))
                           val var50: Float = (float)var49.x
                           val yfx: Float = (float)var49.y
                           RenderHelper.preciseBlit(
                              `$this$render`.guiGraphics,
                              IFFOverlay.INSTANCE.FRIENDLY_ARTILLERY,
                              Mth.clamp(var50 - (float)6, 0.0F, (float)(`$this$render`.screenWidth - 12)),
                              Mth.clamp(yfx - (float)6, 0.0F, (float)(`$this$render`.screenHeight - 12)),
                              0.0F,
                              0.0F,
                              12.0F,
                              12.0F,
                              12.0F,
                              12.0F
                           )
                        }
                     }
                  }
               }
            }
         } else {
            val var54: Vec3 = `$this$render`.player.position()
            if (VectorToolKt.canSee(var54)) {
               var var28: Entity = `$this$render`.player as Entity
               if (`$this$render`.player.getVehicle() != null) {
                  var28 = `$this$render`.player.getVehicle()
               }

               val var30: Vec3 = VectorToolKt.worldToScreen(VectorTool.lerpGetEntityBoundingBoxCenter(var28, `$this$render`.partialTick))
               val var32: Float = (float)var30.x
               val var35: Float = (float)var30.y
               RenderHelper.preciseBlit(
                  `$this$render`.guiGraphics,
                  IFFOverlay.INSTANCE.FRIENDLY_INDICATOR,
                  Mth.clamp(var32 - (float)6, 0.0F, (float)(`$this$render`.screenWidth - 12)),
                  Mth.clamp(var35 - (float)6, 0.0F, (float)(`$this$render`.screenHeight - 12)),
                  0.0F,
                  0.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  12.0F
               )
            }
         }
      }

      RenderSystem.depthMask(true)
      RenderSystem.defaultBlendFunc()
      RenderSystem.enableDepthTest()
      RenderSystem.disableBlend()
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      poseStack.popPose()
   }
}
