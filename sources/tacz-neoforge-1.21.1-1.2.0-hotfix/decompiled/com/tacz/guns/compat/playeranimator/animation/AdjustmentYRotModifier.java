package com.tacz.guns.compat.playeranimator.animation;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.GunDisplayInstance;
import dev.kosmx.playerAnim.api.layered.modifier.AdjustmentModifier;
import dev.kosmx.playerAnim.api.layered.modifier.AdjustmentModifier.PartModifier;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

public class AdjustmentYRotModifier implements Function<String, Optional<PartModifier>> {
   private final Player player;
   private float partialTick;

   private AdjustmentYRotModifier(Player player) {
      this.player = player;
   }

   public Optional<PartModifier> apply(String partName) {
      if (this.player.getVehicle() != null && "body".equals(partName)) {
         return Optional.empty();
      }

      float yBodyRot = Mth.rotLerp(this.partialTick, this.player.yBodyRotO, this.player.yBodyRot);
      float yHeadRot = Mth.rotLerp(this.partialTick, this.player.yHeadRotO, this.player.yHeadRot);
      float xRot = Mth.lerp(this.partialTick, this.player.xRotO, this.player.getXRot());
      float yaw = yHeadRot - yBodyRot;
      yaw = Mth.wrapDegrees(yaw);
      yaw = Mth.clamp(yaw, -85.0F, 85.0F);
      float pitch = Mth.wrapDegrees(xRot);

      return switch (partName) {
         case "body" -> !this.player.isSwimming() && this.player.getPose() == Pose.SWIMMING
            ? Optional.of(new PartModifier(new Vec3f(0.0F, 0.0F, -yaw * (float) (Math.PI / 180.0)), Vec3f.ZERO))
            : Optional.of(new PartModifier(new Vec3f(0.0F, -yaw * (float) (Math.PI / 180.0), 0.0F), Vec3f.ZERO));
         case "head" -> Optional.of(new PartModifier(new Vec3f(pitch * (float) (Math.PI / 180.0), 0.0F, 0.0F), Vec3f.ZERO));
         case "leftArm", "rightArm" -> TimelessAPI.getGunDisplay(this.player.getMainHandItem()).map(GunDisplayInstance::is3rdFixedHand).orElse(false)
            ? Optional.empty()
            : Optional.of(new PartModifier(new Vec3f(pitch * (float) (Math.PI / 180.0), 0.0F, 0.0F), Vec3f.ZERO));
         default -> Optional.empty();
      };
   }

   public static AdjustmentModifier getModifier(Player player) {
      final AdjustmentYRotModifier adjustmentSource = new AdjustmentYRotModifier(player);
      return new AdjustmentModifier(adjustmentSource) {
         public void setupAnim(float tickDelta) {
            adjustmentSource.partialTick = tickDelta;
            super.setupAnim(tickDelta);
         }

         protected float getFadeIn(float delta) {
            return 1.0F;
         }

         protected float getFadeOut(float delta) {
            return 1.0F;
         }
      };
   }
}
