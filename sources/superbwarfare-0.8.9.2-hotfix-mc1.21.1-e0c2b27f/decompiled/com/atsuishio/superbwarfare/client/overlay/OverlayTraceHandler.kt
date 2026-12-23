package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.TraceTool
import net.minecraft.client.Camera
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientTickEvent.Post
import org.jetbrains.annotations.Nullable

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber([Dist.CLIENT])
public object OverlayTraceHandler {
   @JvmField
   @Nullable
   public final var playerReachEntity: Entity?
      private set

   @JvmField
   @Nullable
   public final var maxRangeEntity: Entity?
      private set

   @JvmField
   @Nullable
   public final var cameraEntity: Entity?
      private set

   @JvmField
   @Nullable
   public final var cameraMaxRangeEntity: Entity?
      private set

   @JvmField
   @Nullable
   public final var blockMaxRangeResult: BlockHitResult?
      private set

   @SubscribeEvent
   public fun onOverlayTraceClientTick(event: Post) {
      val player: LocalPlayer = localPlayer
      if (player == null) {
         clear()
      } else {
         handlePlayerTrace(player as Player)
         handleCameraTrace(player as Player)
      }
   }

   @JvmStatic
   public fun handlePlayerTrace(player: Player) {
      val reachDistance: Double = MinecraftUtil.getEntityReach(player)
      val reachEntity: Entity = TraceTool.findLookingEntity(player as Entity, reachDistance)
      playerReachEntity = reachEntity
      if (reachEntity != null) {
         maxRangeEntity = reachEntity
      } else {
         maxRangeEntity = TraceTool.findLookingEntity(player as Entity, reachDistance)
      }
   }

   @JvmStatic
   public fun handleCameraTrace(player: Player) {
      val camera: Camera = mc.gameRenderer.getMainCamera()
      var viewPos: Vec3 = camera.getPosition()
      var viewVec: Vec3 = Vec3(camera.getLookVector())

      var vehicle: Double
      try {
         vehicle = (VehicleConfig.VEHICLE_INFO_DISPLAY_DISTANCE.get() as java.lang.Number).intValue()
      } catch (var10: Exception) {
         vehicle = 196.0
      }

      val var11: Entity = player.getVehicle()
      if (var11 is VehicleEntity
         && (var11 as VehicleEntity).hasWeapon((var11 as VehicleEntity).getSeatIndex(player as Entity))
         && !ClientEventHandler.isNacelleCam(player)) {
         viewVec = (var11 as VehicleEntity).getShootDirectionForHud(player as Entity, 1.0F)
         viewPos = (var11 as VehicleEntity).getShootPosForHud(player as Entity, 1.0F)
      }

      blockMaxRangeResult = player.level().clip(ClipContext(viewPos, viewPos.add(viewVec.scale(512.0)), Block.OUTLINE, Fluid.ANY, player as Entity))
      val cameraRes: Entity = TraceTool.cameraFindLookingEntity(player, viewPos, viewVec, vehicle)
      if (cameraRes is VehicleEntity) {
         if (TraceTool.findLookDecoy(player, viewPos, viewVec, vehicle) != null) {
            cameraEntity = null
            maxRangeEntity = null
            return
         }
      }

      cameraEntity = cameraRes
      if (cameraEntity != null) {
         maxRangeEntity = cameraRes
      } else {
         maxRangeEntity = TraceTool.cameraFindLookingEntity(player, viewPos, viewVec, 512.0)
      }
   }

   @JvmStatic
   public fun clear() {
      playerReachEntity = null
      maxRangeEntity = null
      cameraEntity = null
      maxRangeEntity = null
      blockMaxRangeResult = null
   }
}
