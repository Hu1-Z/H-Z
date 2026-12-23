package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance
import com.atsuishio.superbwarfare.client.model.entity.VehicleModelBoneGroups
import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes
import com.atsuishio.superbwarfare.client.renderer.SmartTextureBrightener
import com.atsuishio.superbwarfare.client.renderer.TextureBrightnessHandler
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.ObjectToList
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileDummyInfo
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.data.vehicle_skin.SkinInfo
import com.atsuishio.superbwarfare.data.vehicle_skin.VehicleSkin
import com.atsuishio.superbwarfare.entity.vehicle.BasicGeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.VehicleModelEntry
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.script.VehicleScriptManager
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.RenderDistanceHelper
import com.atsuishio.superbwarfare.tools.SpritePixelHelper
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneDefinition
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneTreeInstance
import com.maydaymemory.mae.blend.EulerAdditiveBlender
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import org.joml.Quaternionf

@SourceDebugExtension(["SMAP\nGeoVehicleRenderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GeoVehicleRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/GeoVehicleRenderer\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,815:1\n1869#2,2:816\n1740#2,3:818\n1869#2,2:822\n1869#2,2:824\n1869#2,2:826\n1869#2,2:828\n1878#2,3:830\n1878#2,3:833\n1878#2,3:836\n1878#2,3:839\n1#3:821\n*S KotlinDebug\n*F\n+ 1 GeoVehicleRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/GeoVehicleRenderer\n*L\n159#1:816,2\n281#1:818,3\n481#1:822,2\n484#1:824,2\n487#1:826,2\n491#1:828,2\n496#1:830,3\n504#1:833,3\n511#1:836,3\n516#1:839,3\n*E\n"])
public open class GeoVehicleRenderer<T extends VehicleEntity & BasicGeoVehicleEntity>(manager: Context) : EntityRenderer(manager) {
   public final var pitch: Float
      internal set

   public final var yaw: Float
      internal set

   public final var roll: Float
      internal set

   public final var leftWheelRot: Float
      internal set

   public final var rightWheelRot: Float
      internal set

   public final var leftTrack: Float
      internal set

   public final var rightTrack: Float
      internal set

   public final var turretYRot: Float
      internal set

   public final var turretXRot: Float
      internal set

   public final var turretYaw: Float
      internal set

   public final var recoilShake: Float
      internal set

   public final var hideForTurretControllerWhileZooming: Boolean
      internal set

   public final var hideForPassengerWeaponStationControllerWhileZooming: Boolean
      internal set

   public final var hideFlare: Boolean
      internal set

   private final var seatsCache: MutableList<SeatInfo>?

   public open fun getTextureLocation(entity: Any): ResourceLocation {
      val var10000: java.lang.String = entity.getType().getDescriptionId()
      val var2: java.util.List = StringsKt.split$default(var10000, arrayOf("."), false, 0, 6, null)
      val var7: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
         var2.get(1) as java.lang.String, "textures/bedrock/vehicle/${var2.get(2) as java.lang.String}.png"
      )
      return var7
   }

   public open fun getEmissiveTextureLocation(poseStack: PoseStack, entity: Any): ResourceLocation? {
      val var10000: VehicleModelEntry = this.getCurrentModelEntry(poseStack, (T)entity)
      return if (var10000 != null) var10000.emissiveTexture else null
   }

   public open fun renderScale(): Float {
      return 1.0F
   }

   protected open fun shouldShowName(pEntity: Any): Boolean {
      return false
   }

   public open fun render(entity: Any, yaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val var10000: VehicleModelEntry = this.getCurrentModelEntry(poseStack, (T)entity)
      if (var10000 != null) {
         val instance: VehicleModelInstance = var10000.instance
         var texture: ResourceLocation = var10000.texture
         val isLOD: Boolean = var10000.isLOD()
         if (!isLOD) {
            val waterMask: SkinInfo = VehicleSkin.Companion.getSkin(entity)
            if (waterMask != null) {
               val waterFlag: ResourceLocation = ResourceLocation.tryParse(waterMask.texture)
               if (waterFlag != null) {
                  texture = waterFlag
               }
            }
         }

         texture = if (ClientEventHandler.activeThermalImaging)
            SmartTextureBrightener.getSmartBrightenedTexture(texture, 3.0F)
            else
            (
               if (entity.isWreck)
                  (
                     if (entity.vehicleType != VehicleType.AIRPLANE
                           && entity.vehicleType != VehicleType.HELICOPTER
                           && entity.vehicleType != VehicleType.AIRSHIP)
                        TextureBrightnessHandler.INSTANCE.getBrightenedTexture(texture, 0.3F)
                        else
                        (if (entity.sympatheticDetonated) TextureBrightnessHandler.INSTANCE.getBrightenedTexture(texture, 0.3F) else texture)
                  )
                  else
                  texture
            )
            poseStack.pushPose()
         this.rotateVehicleAxis((T)entity, poseStack, yaw, partialTick)
         poseStack.scale(this.renderScale(), this.renderScale(), this.renderScale())
         if (entity.getAnimationInstance() != null && !isLOD && !entity.sympatheticDetonated) {
            val var78: VehicleAnimationInstance = entity.getAnimationInstance()
            var78.context.partialTick = partialTick
            var78.tick()
            instance.resetPose()
            instance.applyPose(BLENDER.blend(instance.getBindPose(), var78.getPose()))
         } else {
            instance.resetPose()
         }

         this.tickVariables((T)entity, yaw, partialTick)
         this.transformCustomModelPart((T)entity, instance, poseStack, yaw, partialTick)
         val var37: BoneState = instance.getBone("waterMask")
         val var38: Boolean = var37 != null
         if (var37 != null) {
            var37.visible = false
         }

         val boneGroups: VehicleModelBoneGroups = var10000.instance.boneGroups
         val dogTagBones: java.util.List = boneGroups.dogTagBones
         val dogTagFlag: Boolean = !dogTagBones.isEmpty()
         if (dogTagFlag) {
            for (laserFlag in dogTagBones) {
               (laserFlag as BoneState).visible = false
            }
         }

         val var39: java.util.List = boneGroups.flareBones
         val var40: Boolean = !var39.isEmpty()
         if (var40) {
            for (var45 in var39) {
               var45.visible = false
               var45.rotation.rotateZ((float)(0.15 * (Math.random() - 0.5)))
            }
         }

         instance.renderToBuffer(
            poseStack, buffer, RenderType.entityTranslucent(texture), BedrockModelRenderTypes.polyMeshCutout(texture), packedLight, OverlayTexture.NO_OVERLAY
         )
         this.renderEmissive((T)entity, instance, yaw, partialTick, poseStack, buffer, packedLight)
         if (var38) {
            var37.visible = true
            instance.renderSingleBonePass(
               poseStack,
               instance.getIndex("waterMask"),
               buffer.getBuffer(RenderType.waterMask()),
               packedLight,
               OverlayTexture.NO_OVERLAY,
               1.0F,
               1.0F,
               1.0F,
               1.0F,
               true,
               false
            )
         }

         if (!isLOD
            && !this.hideFlare
            && !entity.sympatheticDetonated
            && var40
            && (!ClientEventHandler.zoomVehicle || !this.hideForTurretControllerWhileZooming && !this.hideForPassengerWeaponStationControllerWhileZooming)) {
            val var43: BakedModelInstance = Companion.flareModelInstance
            if (var43 != null) {
               for (var48 in var39) {
                  poseStack.pushPose()
                  val var10001: Matrix4f = var48.getGlobalTransform(instance as BoneTreeInstance)
                  MinecraftUtil.mulPoseMatrix(poseStack, var10001)
                  val var51: BoneDefinition = var48.definition()
                  poseStack.translate(var51.pivotX(), var51.pivotY(), var51.pivotZ())
                  poseStack.translate(0.0F, 0.0F, (float)(0.01 * (Math.random() - 0.5)))
                  poseStack.scale(
                     (float)1 + (float)(0.02 * (Math.random() - 0.5)),
                     (float)1 + (float)(0.02 * (Math.random() - 0.5)),
                     (float)1 + (float)(0.02 * (Math.random() - 0.5))
                  )
                  var43.renderToBuffer(
                     poseStack,
                     buffer,
                     RenderType.entityTranslucentEmissive(MUZZLE_FLARE),
                     ModRenderTypes.POLY_MESH_TRANSLUCENT_EMISSIVE.apply(MUZZLE_FLARE),
                     packedLight,
                     OverlayTexture.NO_OVERLAY,
                     1.0F,
                     1.0F,
                     1.0F,
                     1.0F
                  )
                  poseStack.popPose()
               }
            }
         }

         val var44: java.util.List = boneGroups.laserBones
         val var47: Boolean = !var44.isEmpty()
         if (var47) {
            this.customLaserLength(var44, (T)entity, partialTick)
         }

         if (!entity.sympatheticDetonated && var47) {
            for (var52 in var44) {
               poseStack.pushPose()
               val var85: Matrix4f = var52.getGlobalTransform(instance as BoneTreeInstance)
               MinecraftUtil.mulPoseMatrix(poseStack, var85)
               val dogTagTexture: BoneDefinition = var52.definition()
               poseStack.translate(dogTagTexture.pivotX(), dogTagTexture.pivotY(), dogTagTexture.pivotZ())
               val `$i$f$all`: Pose = poseStack.last()
               val bone: Matrix4f = `$i$f$all`.pose()
               val size: Int = entity.laserColor
               val def: Quaternionf = Quaternionf(size shr 16 and 255, size shr 8 and 255, size and 255, 255.0F)
               val pose: Quaternionf = Quaternionf(255.0F, 255.0F, 255.0F, 255.0F)
               val lastMatrix: Float = (float)entity.laserBaseScale
               val vertexConsumer: VertexConsumer = buffer.getBuffer(RenderType.eyes(LASER_TEX))
               val xSize: Byte = 6

               repeat(xSize) { ySize ->
                  this.renderLaser(vertexConsumer, bone, `$i$f$all`, lastMatrix, def)
                  poseStack.mulPose(Axis.ZP.rotationDegrees(60.0F))
               }

               val var70: VertexConsumer = buffer.getBuffer(RenderType.eyes(LASER_TEX_IN))
               val var73: Byte = 6

               repeat(var73) {
                  this.renderLaser(var70, bone, `$i$f$all`, lastMatrix, pose)
                  poseStack.mulPose(Axis.ZP.rotationDegrees(60.0F))
               }

               poseStack.popPose()
            }
         }

         if (dogTagFlag && entity.health > 0.0F) {
            val var50: java.util.List = entity.dogTagIcon
            val var54: java.lang.Iterable = var50
            var var80: Boolean
            if (var50 is java.util.Collection && (var50 as java.util.Collection).isEmpty()) {
               var80 = true
            } else {
               val var58: java.util.Iterator = var54.iterator()

               while (true) {
                  if (!var58.hasNext()) {
                     var80 = true
                     break
                  }

                  val `$this$all$ivx`: java.lang.Iterable = var58.next() as java.util.List
                  var var79: Boolean
                  if (`$this$all$ivx` is java.util.Collection && (`$this$all$ivx` as java.util.Collection).isEmpty()) {
                     var79 = true
                  } else {
                     run label272@{
                        for (var74 in `$this$all$ivx`) {
                           if ((var74 as java.lang.Number).shortValue() != -1) {
                              var79 = false
                              return@label272
                           }
                        }

                        var79 = true
                     }
                  }

                  if (!var79) {
                     var80 = false
                     break
                  }
               }
            }

            if (DisplayConfig.DOG_TAG_ICON_VISIBLE.get() as java.lang.Boolean && !var80) {
               val var81: SpritePixelHelper = SpritePixelHelper.INSTANCE
               val var10002: java.lang.String = entity.getUUID().toString()
               val var55: ResourceLocation = var81.getDogTagIcon(var50, var10002)

               for (var59 in dogTagBones) {
                  val var82: VehicleModelBoneGroups.Companion = VehicleModelBoneGroups.Companion
                  val var86: java.lang.String = var59.name()
                  val var83: Pair = var82.parseDogTagSize(var86)
                  if (var83 != null) {
                     poseStack.pushPose()
                     val var87: Matrix4f = var59.getGlobalTransform(instance as BoneTreeInstance)
                     MinecraftUtil.mulPoseMatrix(poseStack, var87)
                     val var63: BoneDefinition = var59.definition()
                     poseStack.translate(var63.pivotX() + var59.xScale / (float)2, var63.pivotY() + var59.yScale / (float)4, var63.pivotZ())
                     val var65: Pose = poseStack.last()
                     val var67: Matrix4f = var65.pose()
                     val var69: VertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(var55))
                     val var72: Float = (var83.component1() as java.lang.Number).floatValue()
                     val var75: Float = (var83.component2() as java.lang.Number).floatValue()
                     val var84: GeoVehicleRenderer.Companion = Companion
                     var84.vertex(var69, var67, var65, packedLight, -0.5F * var72, -0.5F * var75, 0, 1)
                     Companion.vertex(var69, var67, var65, packedLight, 0.5F * var72, -0.5F * var75, 1, 1)
                     Companion.vertex(var69, var67, var65, packedLight, 0.5F * var72, 0.5F * var75, 1, 0)
                     Companion.vertex(var69, var67, var65, packedLight, -0.5F * var72, 0.5F * var75, 0, 0)
                     poseStack.popPose()
                  }
               }

               buffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation((T)entity)))
            }
         }

         this.renderCustomPart((T)entity, instance, poseStack, yaw, partialTick, buffer, packedLight)
         poseStack.popPose()
      }
   }

   public open fun renderEmissive(
      entity: Any,
      instance: VehicleModelInstance,
      yaw: Float,
      partialTick: Float,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      val emissiveTexture: ResourceLocation = this.getEmissiveTextureLocation(poseStack, (T)entity)
      if (emissiveTexture != null) {
         instance.renderToBuffer(
            poseStack,
            buffer,
            RenderType.eyes(emissiveTexture),
            BedrockModelRenderTypes.polyMeshCutout(emissiveTexture),
            packedLight,
            OverlayTexture.NO_OVERLAY
         )
      }
   }

   public open fun customLaserLength(laserBones: List<BoneState>, entity: Any, partialTicks: Float) {
      for (laser in laserBones) {
         laser.visible = false
         laser.zScale = 10 * entity.laserLength
         val scale: Float = RangesKt.coerceAtMost(Mth.lerp(partialTicks, entity.laserScaleO, entity.laserScale), 1.2F)
         laser.xScale = scale
         laser.yScale = scale
      }
   }

   public fun renderLaser(consumer: VertexConsumer, pose: Matrix4f, normal: Pose, pX: Float, color: Quaternionf) {
      Companion.vertex(consumer, pose, normal, -pX, 0.0F, 0, 1, color)
      Companion.vertex(consumer, pose, normal, pX, 0.0F, 1, 1, color)
      Companion.vertex(consumer, pose, normal, pX, 0.1F, 1, 0, color)
      Companion.vertex(consumer, pose, normal, -pX, 0.1F, 0, 0, color)
   }

   public open fun tickVariables(entity: Any, entityYaw: Float, partialTicks: Float) {
      this.pitch = entity.getPitch(partialTicks)
      this.yaw = entity.getYaw(partialTicks)
      this.roll = entity.getRoll(partialTicks)
      this.leftWheelRot = Mth.lerp(partialTicks, entity.leftWheelRotO, entity.leftWheelRot)
      this.rightWheelRot = Mth.lerp(partialTicks, entity.rightWheelRotO, entity.rightWheelRot)
      this.leftTrack = Mth.lerp(partialTicks, entity.leftTrackO, entity.leftTrack)
      this.rightTrack = Mth.lerp(partialTicks, entity.rightTrackO, entity.rightTrack)
      this.turretYRot = Mth.lerp(partialTicks, entity.turretYRotO, entity.turretYRot)
      this.turretXRot = Mth.lerp(partialTicks, entity.turretXRotO, entity.turretXRot)
      this.turretYaw = entity.getTurretYaw(partialTicks)
      this.recoilShake = Mth.lerp(partialTicks, (float)entity.recoilShakeO, (float)entity.recoilShake)
      this.hideForTurretControllerWhileZooming = ClientEventHandler.zoomVehicle && entity.getNthEntity(entity.turretControllerIndex) === localPlayer
      this.hideForPassengerWeaponStationControllerWhileZooming = ClientEventHandler.zoomVehicle
         && entity.getNthEntity(entity.passengerWeaponStationControllerIndex) === localPlayer
      }

   public open fun renderCustomPart(
      entity: Any,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      if (entity.health >= 0.0F) {
         var var10000: java.util.List = this.seatsCache
         if (this.seatsCache == null) {
            val var10: java.util.List = entity.computed().seats()
            this.seatsCache = var10
            var10000 = var10
         }

         val var9: java.util.Iterator = var10000.iterator()
         var var20: Int = 0

         while (var9.hasNext()) {
            val var21: Int = var20++
            val var22: SeatInfo = var9.next() as SeatInfo
            var k: Int = 0

            for (var14 in var22.weapons().size()..k) {
               val var23: GunData = entity.getGunData(var21, k)
               if (var23 != null) {
                  val var24: ProjectileDummyInfo = var23.get(GunProp.PROJECTILE_DUMMY_INFO)
                  if (var24 != null) {
                     val ammo: Int = var23.ammo.get()
                     if (ammo > 0) {
                        EntityType.byString((var23.get(GunProp.PROJECTILE) as ProjectileInfo).itemId).ifPresent({ p0: Any ->
                           `$tmp0`(p0)
                        })
                     }
                  }
               }
            }
         }
      }
   }

   public open fun transformCustomModelPart(entity: Any, instance: VehicleModelInstance, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      val boneGroups: VehicleModelBoneGroups = instance.boneGroups

      for (shipYaw in boneGroups.leftWheels) {
         (shipYaw as BoneState).rotation.rotationX(1.5F * this.leftWheelRot)
      }

      for (var57 in boneGroups.rightWheels) {
         (var57 as BoneState).rotation.rotationX(1.5F * this.rightWheelRot)
      }

      for (var58 in boneGroups.leftWheelsTurn) {
         val var67: BoneState = var58 as BoneState
         (var58 as BoneState).rotation.rotationY(Mth.lerp(partialTicks, entity.rudderRotO, entity.rudderRot))
         var67.rotation.rotateX(1.5F * this.leftWheelRot)
      }

      for (var59 in boneGroups.rightWheelsTurn) {
         val var68: BoneState = var59 as BoneState
         (var59 as BoneState).rotation.rotationY(Mth.lerp(partialTicks, entity.rudderRotO, entity.rudderRot))
         var68.rotation.rotateX(1.5F * this.rightWheelRot)
      }

      var var36: java.lang.Iterable = boneGroups.leftTrackMove
      var var52: Int = 0

      for (var69 in var36) {
         val var78: Int = var52++
         if (var78 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         val passengerWeaponStationYaw: BoneState = var69 as BoneState
         val t: Float = this.wrap(this.leftTrack + this.getTrackDistance() * (float)var78, (T)entity)
         val bd: BoneDefinition = passengerWeaponStationYaw.definition()
         passengerWeaponStationYaw.y = bd.pivotY() * 16.0F + this.getBoneMoveY(t)
         passengerWeaponStationYaw.z = bd.pivotZ() * 16.0F + this.getBoneMoveZ(t)
      }

      var36 = boneGroups.rightTrackMove
      var52 = 0

      for (var70 in var36) {
         val var79: Int = var52++
         if (var79 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         val var84: BoneState = var70 as BoneState
         val var97: Float = this.wrap(this.rightTrack + this.getTrackDistance() * (float)var79, (T)entity)
         val var101: BoneDefinition = var84.definition()
         var84.y = var101.pivotY() * 16.0F + this.getBoneMoveY(var97)
         var84.z = var101.pivotZ() * 16.0F + this.getBoneMoveZ(var97)
      }

      var36 = boneGroups.leftTrackRot
      var52 = 0

      for (var71 in var36) {
         val var80: Int = var52++
         if (var80 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         (var71 as BoneState)
            .rotation
            .rotationX(-this.getBoneRotX(this.wrap(this.leftTrack + this.getTrackDistance() * (float)var80, (T)entity)) * (float) (Math.PI / 180.0))
         }

      var36 = boneGroups.rightTrackRot
      var52 = 0

      for (var72 in var36) {
         val var81: Int = var52++
         if (var81 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         (var72 as BoneState)
            .rotation
            .rotationX(-this.getBoneRotX(this.wrap(this.rightTrack + this.getTrackDistance() * (float)var81, (T)entity)) * (float) (Math.PI / 180.0))
         }

      val var40: BoneState = instance.getBone("root")
      if (var40 != null && this.hideForTurretControllerWhileZooming()) {
         var40.visible = !this.hideForTurretControllerWhileZooming
      }

      val var48: BoneState = instance.getBone("passengerWeaponStation")
      if (var48 != null && this.hideForTurretControllerWhileZooming()) {
         var48.visible = !this.hideForPassengerWeaponStationControllerWhileZooming
      }

      val var56: BoneState = instance.getBone("base")
      if (var56 != null) {
         val var64: Float = entity.yawWhileShoot
         val var73: Float = (Mth.abs(var64) - 90.0F) / 90.0F
         val var82: Float = if (Mth.abs(var64) <= 90.0F) var64 / 90.0F else (if (var64 < 0.0F) -(180.0F + var64) / 90.0F else (180.0F - var64) / 90.0F)
         var56.x = -var82 * this.recoilShake * 0.5F
         var56.z = var73 * this.recoilShake
         var56.rotation.rotationX(var73 * this.recoilShake * (float) (Math.PI / 180.0))
         var56.rotation.rotateZ(var82 * this.recoilShake * (float) (Math.PI / 180.0))
      }

      val var74: BoneState = instance.getBone("turret")
      if (var74 != null) {
         var74.rotation.rotationY((this.turretYRot + 0.0F) * (float) (Math.PI / 180.0))
         var74.visible = !entity.isWreck || !entity.hasTurret() || !entity.sympatheticDetonated
      }

      val var83: BoneState = instance.getBone("barrel")
      if (var83 != null) {
         var83.rotation.rotationX(Mth.clamp(-this.turretXRot, entity.turretMinPitch, entity.turretMaxPitch) * (float) (Math.PI / 180.0))
      }

      val var88: BoneState = instance.getBone("passengerWeaponStationYaw")
      if (var88 != null && var88.rotation != null) {
         var88.rotation
            .rotationY(Mth.lerp(partialTicks, entity.gunYRotO, entity.gunYRot) * (float) (Math.PI / 180.0) - this.turretYRot * (float) (Math.PI / 180.0))
         }

      val var92: BoneState = instance.getBone("passengerWeaponStationPitch")
      if (var92 != null && var92.rotation != null) {
         var92.rotation
            .rotationX(
               Mth.clamp(
                  -Mth.lerp(partialTicks, entity.gunXRotO, entity.gunXRot) * (float) (Math.PI / 180.0),
                  entity.passengerWeaponMinPitch * (float) (Math.PI / 180.0),
                  entity.passengerWeaponMaxPitch * (float) (Math.PI / 180.0)
               )
            )
         }

      var var117: java.util.List = this.seatsCache
      if (this.seatsCache == null) {
         val var102: java.util.List = entity.computed().seats()
         this.seatsCache = var102
         var117 = var102
      }

      val var100: java.util.Iterator = var117.iterator()
      var var103: Int = 0

      while (var100.hasNext()) {
         val var104: Int = var103++
         val var105: SeatInfo = var100.next() as SeatInfo
         var k: Int = 0

         for (var21 in var105.weapons().size()..k) {
            val var118: GunData = entity.getGunData(var104, k)
            if (var118 != null) {
               val var119: Vec3 = entity.getDefaultBarrelDirection(var104, partialTicks)
               if (var119 != null) {
                  val defaultVec: Vec3 = var119
                  val var120: Vec3 = entity.getShootVec(var104, partialTicks)
                  if (var120 != null) {
                     val targetVec: Vec3 = var120
                     if (entity.getNthEntity(var104) != null) {
                        val boundBones: ObjectToList = var118.get(GunProp.BOUND_BONES)
                        val boundBonesYaw: ObjectToList = var118.get(GunProp.BOUND_BONES_YAW)
                        val boundBonesPitch: ObjectToList = var118.get(GunProp.BOUND_BONES_PITCH)
                        if (boundBones != null) {
                           for (name in boundBones) {
                              val bone: BoneState = instance.getBone(name)
                              if (bone != null) {
                                 val diffX: Float = (float)Mth.wrapDegrees(
                                    -VehicleVecUtils.getXRotFromVector(targetVec) + VehicleVecUtils.getXRotFromVector(defaultVec)
                                 )
                                 bone.rotation
                                    .rotateY(
                                       -((float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(targetVec) + VehicleVecUtils.getYRotFromVector(defaultVec)))
                                          * (float) (Math.PI / 180.0)
                                    )
                                    bone.rotation.rotateX(-diffX * (float) (Math.PI / 180.0))
                              }
                           }
                        }

                        if (boundBonesYaw != null) {
                           for (var108 in boundBonesYaw) {
                              val var110: BoneState = instance.getBone(var108)
                              if (var110 != null) {
                                 var110.rotation
                                    .rotateY(
                                       -((float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(targetVec) + VehicleVecUtils.getYRotFromVector(defaultVec)))
                                          * (float) (Math.PI / 180.0)
                                    )
                                 }
                           }
                        }

                        if (boundBonesPitch != null) {
                           for (var109 in boundBonesPitch) {
                              val var111: BoneState = instance.getBone(var109)
                              if (var111 != null) {
                                 var111.rotation
                                    .rotationX(
                                       -((float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(targetVec) + VehicleVecUtils.getXRotFromVector(defaultVec)))
                                          * (float) (Math.PI / 180.0)
                                    )
                                 }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      this.transformCustomModelPartByScript((T)entity, instance, poseStack, entityYaw, partialTicks)
   }

   public open fun transformCustomModelPartByScript(entity: Any, model: VehicleModelInstance, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      val var10000: VehicleScriptManager.ScriptFunction = VehicleResource.Companion.getDefault(entity).getScript()
      if (var10000 != null) {
         VehicleScriptManager.INSTANCE.invokeTransform(var10000, entity, model, poseStack, entityYaw, partialTicks, this)
      }
   }

   public open fun rotateVehicleAxis(entity: Any, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      val root: Vec3 = Vec3(0.0, entity.rotateOffsetHeight, 0.0)
      poseStack.rotateAround(Axis.YP.rotationDegrees(-entityYaw + (float)180), (float)root.x, (float)root.y, (float)root.z)
      poseStack.rotateAround(
         Axis.XP.rotationDegrees(-Mth.lerp(partialTicks, entity.xRotO + entity.fakePitchO, entity.getXRot() + entity.fakePitch)),
         (float)root.x,
         (float)root.y,
         (float)root.z
      )
      poseStack.rotateAround(
         Axis.ZP.rotationDegrees(-Mth.lerp(partialTicks, entity.prevRoll + entity.fakeRollO, entity.roll + entity.fakeRoll)),
         (float)root.x,
         (float)root.y,
         (float)root.z
      )
   }

   public open fun hideForTurretControllerWhileZooming(): Boolean {
      return false
   }

   public open fun getCurrentModelEntry(poseStack: PoseStack, entity: Any): VehicleModelEntry? {
      return Companion.selectModelEntry(entity, entity.getModelEntries(), poseStack)
   }

   public open fun shouldRender(entity: Any, pCamera: Frustum, pCamX: Double, pCamY: Double, pCamZ: Double): Boolean {
      if (!entity.shouldRender(pCamX, pCamY, pCamZ)) {
         return false
      } else if (entity.noCulling) {
         return true
      } else {
         var aabb: AABB = VehicleMotionUtils.calculateCombinedAABBOptimized(entity).inflate(3.0)
         if (aabb.hasNaN() || aabb.getSize() == 0.0) {
            aabb = AABB(entity.getX() - 8.0, entity.getY() - 6.0, entity.getZ() - 8.0, entity.getX() + 8.0, entity.getY() + 6.0, entity.getZ() + 8.0)
         }

         return pCamera.isVisible(aabb)
      }
   }

   public open fun getBoneRotX(t: Float): Float {
      return t
   }

   public open fun getBoneMoveY(t: Float): Float {
      return t
   }

   public open fun getBoneMoveZ(t: Float): Float {
      return t
   }

   public open fun getTrackDistance(): Float {
      return 2.0F
   }

   public open fun wrap(value: Float, range: Int): Float {
      return (value % range + range) % range
   }

   public open fun wrap(value: Float, entity: Any): Float {
      return this.wrap(value, this.getDefaultWrapRange((T)entity))
   }

   public fun getDefaultWrapRange(entity: Any): Int {
      return entity.getTrackAnimationLength()
   }

   @SourceDebugExtension(["SMAP\nGeoVehicleRenderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GeoVehicleRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/GeoVehicleRenderer$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,815:1\n1878#2,3:816\n*S KotlinDebug\n*F\n+ 1 GeoVehicleRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/GeoVehicleRenderer$Companion\n*L\n768#1:816,3\n*E\n"])
   public companion object {
      public final val BLENDER: EulerAdditiveBlender
      public final val MUZZLE_FLARE: ResourceLocation
      public final val MUZZLE_FLARE_MODEL: ResourceLocation
      public final val LASER_TEX_IN: ResourceLocation
      public final val LASER_TEX: ResourceLocation

      public final val flareModelInstance: BakedModelInstance?
         public final get() {
            return GeoVehicleRenderer.flareModelInstance$delegate.getValue() as BakedModelInstance
         }


      public fun selectModelEntry(entity: VehicleEntity, entries: List<VehicleModelEntry>, poseStack: PoseStack): VehicleModelEntry? {
         if (entries.isEmpty()) {
            return null
         } else {
            val `$this$forEachIndexed$iv`: java.lang.Iterable = entries
            var `index$iv`: Int = 0

            for (`item$iv` in `$this$forEachIndexed$iv`) {
               val var9: Int = `index$iv`++
               if (var9 < 0) {
                  CollectionsKt.throwIndexOverflow()
               }

               val entry: VehicleModelEntry = `item$iv` as VehicleModelEntry
               if (var9 != 0 && RenderDistanceHelper.shouldRenderLOD(entity, poseStack, (double)(`item$iv` as VehicleModelEntry).lodDistance)) {
                  return entry
               }
            }

            return CollectionsKt.firstOrNull(entries) as VehicleModelEntry
         }
      }

      private fun vertex(pConsumer: VertexConsumer, pPose: Matrix4f, pNormal: Pose, pLightmapUV: Int, pX: Float, pZ: Float, pU: Int, pV: Int) {
         pConsumer.addVertex(pPose, pX, 0.0F, -pZ)
            .setColor(255, 255, 255, 255)
            .setUv((float)pU, (float)pV)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(pLightmapUV)
            .setNormal(pNormal, 0.0F, 1.0F, 0.0F)
         }

      public fun vertex(pConsumer: VertexConsumer, pPose: Matrix4f, pNormal: Pose, pX: Float, pZ: Float, pU: Int, pV: Int, color: Quaternionf) {
         pConsumer.addVertex(pPose, pX, 0.0F, -pZ)
            .setColor((int)color.x, (int)color.y, (int)color.z, (int)color.w)
            .setUv((float)pU, (float)pV)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(pNormal, 0.0F, 1.0F, 0.0F)
         }
   }
}
