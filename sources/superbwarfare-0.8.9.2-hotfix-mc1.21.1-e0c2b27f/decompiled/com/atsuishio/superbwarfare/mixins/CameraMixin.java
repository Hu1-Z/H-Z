package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Math;
import org.joml.Matrix4d;
import org.joml.Vector4d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
   @Shadow
   @Deprecated
   protected abstract void setRotation(float var1, float var2);

   @Shadow
   protected abstract void setPosition(double var1, double var3, double var5);

   @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FFF)V", ordinal = 0), method = "setup", cancellable = true)
   private void onSetup(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTicks, CallbackInfo info) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         CompoundTag tag = NBTTool.getTag(stack);
         if (stack.is((Item)ModItems.MONITOR.get()) && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
            DroneEntity drone = EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone"));
            if (drone != null) {
               boolean firstPerson = Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
                  || Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK;
               if (firstPerson) {
                  Matrix4d transform = superbWarfare$getDroneTransform(drone, partialTicks);
                  double x0 = 0.0;
                  double y0 = 0.075;
                  double z0 = 0.18;
                  Vector4d worldPosition = superbWarfare$transformPosition(transform, x0, y0, z0);
                  this.setRotation(drone.getYaw(partialTicks), drone.getPitch(partialTicks));
                  this.setPosition(worldPosition.x, worldPosition.y, worldPosition.z);
                  info.cancel();
               } else {
                  Vec2 rotation = drone.getCameraRotation(partialTicks, player, false, false);
                  if (rotation != null) {
                     this.setRotation(rotation.x, rotation.y);
                  }

                  Vec3 position = drone.getCameraPosition(partialTicks, player, false, false);
                  if (position != null) {
                     this.setPosition(position.x, position.y, position.z);
                  }

                  if (rotation != null || position != null) {
                     info.cancel();
                  }
               }
            }
         } else {
            if (player.getVehicle() instanceof VehicleEntity vehicle) {
               Vec2 rotation = vehicle.getCameraRotation(
                  partialTicks, player, ClientEventHandler.zoomVehicle, Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
               );
               if (rotation != null) {
                  this.setRotation(rotation.x, rotation.y);
               }

               Vec3 position = vehicle.getCameraPosition(
                  partialTicks, player, ClientEventHandler.zoomVehicle, Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
               );
               if (position != null) {
                  this.setPosition(position.x, position.y, position.z);
               }

               if (rotation != null || position != null) {
                  info.cancel();
               }
            }
         }
      }
   }

   @Unique
   private static Matrix4d superbWarfare$getDroneTransform(DroneEntity vehicle, float ticks) {
      Matrix4d transform = new Matrix4d();
      transform.translate(Mth.lerp(ticks, vehicle.xo, vehicle.getX()), Mth.lerp(ticks, vehicle.yo, vehicle.getY()), Mth.lerp(ticks, vehicle.zo, vehicle.getZ()));
      transform.rotate(Axis.YP.rotationDegrees(-vehicle.getYaw(ticks)));
      transform.rotate(Axis.XP.rotationDegrees(vehicle.getBodyPitch(ticks)));
      transform.rotate(Axis.ZP.rotationDegrees(vehicle.getRoll(ticks)));
      return transform;
   }

   @Unique
   private static Vector4d superbWarfare$transformPosition(Matrix4d transform, double x, double y, double z) {
      return transform.transform(new Vector4d(x, y, z, 1.0));
   }

   @Inject(method = "setup", at = @At("TAIL"))
   public void superbWarfare$setup(BlockGetter area, Entity entity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
      if (Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK
         && entity instanceof Player player
         && player.getMainHandItem().getItem() instanceof GunItem
         && Math.max(ClientEventHandler.bowPullPos, ClientEventHandler.zoomPos) > 0.0) {
         this.move(
            -this.getMaxZoom((float)(-2.9 * Math.max(ClientEventHandler.bowPullPos, ClientEventHandler.zoomPos))),
            0.0F,
            (float)(-ClientEventHandler.cameraLocation * Math.max(ClientEventHandler.bowPullPos, ClientEventHandler.zoomPos))
         );
      } else if (thirdPerson && entity.getVehicle() instanceof VehicleEntity vehicle) {
         Vec3 var10 = vehicle.getThirdPersonCameraPosition();
         this.move(-this.getMaxZoom((float)var10.x()), (float)var10.y(), (float)var10.z());
      }
   }

   @Shadow
   protected abstract void move(float var1, float var2, float var3);

   @Shadow
   protected abstract float getMaxZoom(float var1);
}
