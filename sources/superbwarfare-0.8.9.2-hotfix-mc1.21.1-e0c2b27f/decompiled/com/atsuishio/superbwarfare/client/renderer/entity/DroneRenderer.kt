package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.layer.vehicle.DroneLayer
import com.atsuishio.superbwarfare.client.model.entity.DroneModel
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.NBTTool
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.CameraType
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import software.bernie.geckolib.renderer.GeoEntityRenderer
import software.bernie.geckolib.renderer.GeoRenderer

public class DroneRenderer(renderManager: Context) : GeoEntityRenderer(renderManager, DroneModel()) {
   private final var entityNameCache: String = ""
   private final var entityCache: Entity?
   private final var attachedTick: Int = Integer.MAX_VALUE

   init {
      this.addRenderLayer(DroneLayer(this as GeoRenderer<DroneEntity>))
      this.shadowRadius = 0.2F
   }

   public open fun getRenderType(animatable: DroneEntity, texture: ResourceLocation?, bufferSource: MultiBufferSource?, partialTick: Float): RenderType? {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable))
   }

   public open fun render(entityIn: DroneEntity, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, bufferIn: MultiBufferSource, packedLightIn: Int) {
      poseStack.pushPose()
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityIn.getYaw(partialTicks)))
      poseStack.mulPose(Axis.XP.rotationDegrees(entityIn.getBodyPitch(partialTicks)))
      poseStack.mulPose(Axis.ZP.rotationDegrees(entityIn.getRoll(partialTicks)))
      super.render(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn)
      var flag: Boolean = true
      val player: LocalPlayer = localPlayer
      if (player != null && (mc.options.getCameraType() === CameraType.FIRST_PERSON || mc.options.getCameraType() === CameraType.THIRD_PERSON_BACK)) {
         val stack: ItemStack = player.getMainHandItem()
         val tag: CompoundTag = NBTTool.getTag(stack)
         if (stack.is(ModItems.MONITOR.get() as Item)
            && tag.getBoolean("Using")
            && tag.getBoolean("Linked")
            && entityIn.getUUID().toString() == tag.getString("LinkedDrone")) {
            flag = false
         }
      }

      if (flag) {
         this.renderAttachments(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn)
      }

      poseStack.popPose()
   }

   private fun renderAttachments(entity: DroneEntity, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val data: SynchedEntityData = entity.getEntityData()
      val attached: java.lang.String = data.get(DroneEntity.DISPLAY_ENTITY) as java.lang.String
      if (attached.length() != 0) {
         val var24: Entity
         if (this.entityNameCache == attached && this.entityCache != null) {
            var24 = this.entityCache
         } else {
            var24 = EntityType.byString(attached).map({ p0: Any ->
               `$tmp0`(p0) as Entity
            }).orElse(null)
            if (var24 == null) {
               return
            }

            val displayData: CompoundTag = data.get(DroneEntity.DISPLAY_ENTITY_TAG) as CompoundTag
            if (!displayData.isEmpty()) {
               var24.load(displayData)
            }

            this.entityNameCache = attached
            this.entityCache = var24
            this.attachedTick = entity.tickCount
         }

         if (var24 != null) {
            val var25: java.util.List = data.get(DroneEntity.DISPLAY_DATA) as java.util.List
            val entityTick: Int = if ((var25.get(11) as java.lang.Number).floatValue() >= 0.0F)
               (int)(var25.get(11) as java.lang.Number).floatValue()
               else
               entity.tickCount - this.attachedTick
               var24.tickCount = entityTick
            if (var24 is FastThrowableProjectile) {
               (var24 as FastThrowableProjectile).syncedTick = entityTick
            }

            val scale: FloatArray = floatArrayOf(
               (var25.get(0) as java.lang.Number).floatValue(),
               (var25.get(1) as java.lang.Number).floatValue(),
               (var25.get(2) as java.lang.Number).floatValue()
            )
            val var26: FloatArray = floatArrayOf(
               (var25.get(3) as java.lang.Number).floatValue(),
               (var25.get(4) as java.lang.Number).floatValue(),
               (var25.get(5) as java.lang.Number).floatValue()
            )
            val var27: FloatArray = floatArrayOf(
               (var25.get(6) as java.lang.Number).floatValue(),
               (var25.get(7) as java.lang.Number).floatValue(),
               (var25.get(8) as java.lang.Number).floatValue()
            )
            val var28: Float = (var25.get(9) as java.lang.Number).floatValue()
            val yLength: Float = (var25.get(10) as java.lang.Number).floatValue()
            var i: Int = 0

            for (var18 in entity.getAmmo()..i) {
               var x: Float = 0.0F
               var z: Float = 0.0F
               val var10000: Int = data.get(DroneEntity.MAX_AMMO) as Int
               if (var10000 != null && var10000 == 1) {
                  x = 0.0F
                  z = 0.0F
               } else {
                  x = var28 / 2 * (if (i % 2 == 0) 1 else -1)
                  val var31: Int = (data.get(DroneEntity.MAX_AMMO) as java.lang.Number).intValue() / 2
                  val row: Int = i / 2
                  if (var31 < 2) {
                     z = 0.0F
                  } else {
                     z = -yLength / 2 + yLength / var31 * row
                  }
               }

               poseStack.pushPose()
               poseStack.translate(x + var26[0], var26[1], z + var26[2])
               poseStack.scale(scale[0], scale[1], scale[2])
               poseStack.mulPose(Axis.YP.rotationDegrees(var27[2]))
               poseStack.mulPose(Axis.XP.rotationDegrees(var27[0]))
               poseStack.mulPose(Axis.ZP.rotationDegrees(var27[1]))
               this.entityRenderDispatcher.render(var24, 0.0, 0.0, 0.0, entityYaw, partialTicks, poseStack, buffer, packedLight)
               poseStack.popPose()
            }
         }
      }
   }
}
