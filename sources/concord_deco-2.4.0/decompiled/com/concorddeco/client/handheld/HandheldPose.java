package com.concorddeco.client.handheld;

import com.concorddeco.block.HandheldDecoItem;
import com.concorddeco.client.anim.Clip;
import com.concorddeco.client.anim.Ease;
import com.concorddeco.client.anim.EntityTracker;
import com.concorddeco.client.anim.Playback;
import com.concorddeco.client.anim.Spring;
import com.concorddeco.client.anim.Toggle;
import com.concorddeco.client.anim.Wave;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class HandheldPose {
   private static final float RAISE_TICKS = 5.0F;
   public static final EnumProxy<ArmPose> SIGN_PROXY = new EnumProxy(
      ArmPose.class, new Object[]{true, (IArmPoseTransformer)(model, entity, arm) -> pose(HandheldDecoItem.Kind.SIGN, model, entity, arm)}
   );
   public static final EnumProxy<ArmPose> FLAG_PROXY = new EnumProxy(
      ArmPose.class, new Object[]{true, (IArmPoseTransformer)(model, entity, arm) -> pose(HandheldDecoItem.Kind.FLAG, model, entity, arm)}
   );
   private static final ArmPose SIGN_POSE = (ArmPose)SIGN_PROXY.getValue();
   private static final ArmPose FLAG_POSE = (ArmPose)FLAG_PROXY.getValue();
   private static final float FLAG_REACH = -1.4F;
   private static final float FLAG_SPREAD = 0.23F;
   public static final float FLAG_SPAN = handSpan(new Vector3f(-1.4F, 0.23F, 0.0F));
   public static final float FIRST_PERSON_FLAG_WIDTH = 0.8F;
   private static final float SIGN_CARRY = -0.9F;
   private static final float SIGN_CARRY_YAW = -0.35F;
   private static final float SIGN_LEAN_BACK = 40.0F;
   private static final float SIGN_LEAN_OUT = 12.0F;
   private static final float SIGN_OVERHEAD = -2.75F;
   private static final float SIGN_SUPPORT = -2.5F;
   private static final float SIGN_PUMP = 0.24F;
   private static final float PUMP_PERIOD = 18.0F;
   private static final int BLOW_GAP = 8;
   private static final float BLOW_BLEND = 1.5F;
   private static final EntityTracker<HandheldPose.State> STATES = new EntityTracker<>(HandheldPose.State::new, HandheldPose::tick);

   private HandheldPose() {
   }

   private static void tick(HandheldPose.State state, Entity entity) {
      if (entity instanceof LivingEntity living) {
         state.right.tick(isShowing(living, HumanoidArm.RIGHT));
         state.left.tick(isShowing(living, HumanoidArm.LEFT));
         boolean newSwing = living.swinging && (!state.swinging || living.swingTime < state.swingTime);
         state.swinging = living.swinging;
         state.swingTime = living.swingTime;
         if (newSwing) {
            swung(state, living);
         }

         Vec3 moved = new Vec3(living.getX() - living.xo, 0.0, living.getZ() - living.zo);
         float yaw = living.yBodyRot * (float) (Math.PI / 180.0);
         float forward = (float)(-moved.x * Mth.sin(yaw) + moved.z * Mth.cos(yaw));
         float right = (float)(-moved.x * Mth.cos(yaw) - moved.z * Mth.sin(yaw));
         state.ahead.tick(Mth.clamp(forward, -0.4F, 0.4F));
         state.aside.tick(Mth.clamp(right, -0.4F, 0.4F));
         state.snap.tick(0.0F);
      }
   }

   private static void swung(HandheldPose.State state, LivingEntity entity) {
      InteractionHand hand = entity.swingingArm == null ? InteractionHand.MAIN_HAND : entity.swingingArm;
      ItemStack stack = entity.getItemInHand(hand);
      if (stack.getItem() instanceof HandheldDecoItem item && entity.tickCount - state.blowTick >= 8) {
         Clip<HandheldMoves.Part> clip;
         if (item.kind() == HandheldDecoItem.Kind.FLAG) {
            clip = HandheldMoves.WAVE;
            state.snap.kick(0.6F);
         } else if (entity.fallDistance > 0.0F && !entity.onGround() && !entity.isInWater() && !entity.onClimbable()) {
            clip = HandheldMoves.SLAM;
         } else {
            clip = state.blows++ % 2 == 0 ? HandheldMoves.CHOP : HandheldMoves.SWEEP;
         }

         int start = entity.tickCount - Math.max(0, entity.swingTime);
         state.blowTick = start;
         state.blowArm = hand == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
         state.blow.play(clip, start, 1.5F);
      }
   }

   public static void init() {
   }

   public static ArmPose armPose(HandheldDecoItem.Kind kind) {
      return kind == HandheldDecoItem.Kind.SIGN ? SIGN_POSE : FLAG_POSE;
   }

   private static void pose(HandheldDecoItem.Kind kind, HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
      float partialTick = partialTick();
      ModelPart part = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
      Vector3f base = base(kind, entity, arm, partialTick);
      float raise = shown(entity, arm, partialTick);
      part.xRot = base.x + part.xRot * 0.25F * (1.0F - raise);
      part.yRot = base.y;
      part.zRot = base.z;
      if (kind == HandheldDecoItem.Kind.SIGN) {
         part.xRot = part.xRot - pump(entity, partialTick) * 0.24F * raise;
      }
   }

   public static boolean afterArms(HumanoidModel<?> model, LivingEntity entity) {
      HandheldDecoItem.Kind right = kindOf(model.rightArmPose);
      HandheldDecoItem.Kind left = kindOf(model.leftArmPose);
      if (right == null && left == null) {
         return false;
      }

      float partialTick = partialTick();

      for (HumanoidArm arm : HumanoidArm.values()) {
         HandheldDecoItem.Kind kind = arm == HumanoidArm.RIGHT ? right : left;
         if (kind != null) {
            helpWithOtherHand(kind, model, entity, arm, partialTick);
         }
      }

      HandheldPose.State state = STATES.get(entity);
      HumanoidArm swingArm = entity.swingingArm == InteractionHand.OFF_HAND ? entity.getMainArm().getOpposite() : entity.getMainArm();
      HandheldDecoItem.Kind swinging = swingArm == HumanoidArm.RIGHT ? right : left;
      float now = entity.tickCount + partialTick;
      if (swinging != null && state.blowArm == swingArm && state.blow.isPlaying(now)) {
         strike(model, state, swingArm, now);
      }

      return swinging != null;
   }

   private static void helpWithOtherHand(HandheldDecoItem.Kind kind, HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm, float partialTick) {
      float raise = shown(entity, arm, partialTick);
      if (!(raise <= 0.0F)) {
         float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
         ModelPart other = arm == HumanoidArm.RIGHT ? model.leftArm : model.rightArm;
         if (kind == HandheldDecoItem.Kind.SIGN) {
            float pump = pump(entity, partialTick) * 0.24F * raise;
            other.xRot = Mth.lerp(raise, other.xRot, -2.5F) - pump;
            other.yRot = Mth.lerp(raise, other.yRot, side * 0.4F);
            other.zRot = Mth.lerp(raise, other.zRot, 0.0F);
         } else {
            other.xRot = Mth.lerp(raise, other.xRot, -1.4F);
            other.yRot = Mth.lerp(raise, other.yRot, -side * 0.23F);
            other.zRot = Mth.lerp(raise, other.zRot, 0.0F);
         }
      }
   }

   private static void strike(HumanoidModel<?> model, HandheldPose.State state, HumanoidArm arm, float now) {
      float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
      ModelPart part = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
      ModelPart other = arm == HumanoidArm.RIGHT ? model.leftArm : model.rightArm;
      float body = sample(state, HandheldMoves.Part.BODY_YAW, now, side);
      model.body.yRot = body;
      model.rightArm.z = Mth.sin(body) * 5.0F;
      model.rightArm.x = -Mth.cos(body) * 5.0F;
      model.leftArm.z = -Mth.sin(body) * 5.0F;
      model.leftArm.x = Mth.cos(body) * 5.0F;
      model.rightArm.yRot += body;
      model.leftArm.yRot += body;
      part.xRot = part.xRot + sample(state, HandheldMoves.Part.ARM_PITCH, now, side);
      part.yRot = part.yRot + sample(state, HandheldMoves.Part.ARM_YAW, now, side);
      part.zRot = part.zRot + sample(state, HandheldMoves.Part.ARM_ROLL, now, side);
      float help = sample(state, HandheldMoves.Part.OTHER_ARM_PITCH, now, side);
      if (help != 0.0F) {
         other.xRot += help;
         other.yRot = Mth.lerp(Math.min(1.0F, -help / 2.0F), other.yRot, side * 0.45F);
      }
   }

   public static Vector3f base(HandheldDecoItem.Kind kind, LivingEntity entity, HumanoidArm arm, float partialTick) {
      float linear = STATES.get(entity).raise(arm).get(partialTick);
      float raise = Ease.SMOOTH.apply(linear);
      float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
      if (kind == HandheldDecoItem.Kind.FLAG) {
         return new Vector3f(Mth.lerp(raise, -0.45F, -1.4F), side * 0.23F * raise, 0.0F);
      }

      float heave = Ease.OUT_BACK.apply(linear);
      return new Vector3f(Mth.lerp(heave, -0.9F, -2.75F), side * Mth.lerp(raise, -0.35F, -0.12F), 0.0F);
   }

   private static float pump(LivingEntity entity, float partialTick) {
      return Wave.pulse(entity.tickCount + partialTick, 18.0F);
   }

   public static Vector3f signTilt(LivingEntity entity, HumanoidArm arm, float partialTick, boolean firstPerson) {
      float shown = shown(entity, arm, partialTick);
      float carried = 1.0F - shown;
      float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
      float time = entity.tickCount + partialTick;
      float sway = Wave.sine(time, 36.0F) * 6.0F * shown;
      if (firstPerson) {
         return new Vector3f(12.0F * carried, -side * 14.0F * carried + sway * 0.6F, 0.0F);
      }

      HandheldPose.State state = STATES.get(entity);
      float walk = entity.walkAnimation.speed(partialTick);
      float step = entity.walkAnimation.position(partialTick) * 0.6662F;
      float blowPitch = 0.0F;
      float blowRoll = 0.0F;
      if (state.blowArm == arm) {
         blowPitch = sample(state, HandheldMoves.Part.ITEM_PITCH, time, side);
         blowRoll = sample(state, HandheldMoves.Part.ITEM_ROLL, time, side);
      }

      float pitch = 40.0F * carried + Mth.cos(step * 2.0F) * 3.0F * walk * carried + blowPitch;
      float roll = -side * 12.0F * carried + Mth.sin(step) * 5.0F * walk + sway + blowRoll;
      return new Vector3f(pitch, roll, 0.0F);
   }

   public static Vector3f clothMotion(LivingEntity entity, float partialTick) {
      HandheldPose.State state = STATES.get(entity);
      return new Vector3f(state.ahead.get(partialTick), state.aside.get(partialTick), Math.abs(state.snap.get(partialTick)));
   }

   private static float handSpan(Vector3f base) {
      Vector3f hand = new Vector3f(0.0625F, 0.125F, -0.625F);
      new Quaternionf().rotationZYX(base.z, base.y, base.x).mul(new Quaternionf().rotationX((float) (-Math.PI / 2)).rotateY((float) Math.PI)).transform(hand);
      return 0.625F - 2.0F * hand.x;
   }

   public static float shown(LivingEntity entity, HumanoidArm arm, float partialTick) {
      return Ease.SMOOTH.apply(STATES.get(entity).raise(arm).get(partialTick));
   }

   public static void firstPerson(HandheldDecoItem.Kind kind, PoseStack pose, LivingEntity player, HumanoidArm arm, float partialTick, float equip, float swing) {
      HandheldPose.State state = STATES.get(player);
      float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
      float linear = state.raise(arm).get(partialTick);
      float raise = Ease.SMOOTH.apply(linear);
      float now = player.tickCount + partialTick;
      if (player instanceof Player holder && state.blowArm == arm && state.blow.elapsed(now) < holder.getCurrentItemAttackStrengthDelay()) {
         equip *= 0.15F;
      }

      if (kind == HandheldDecoItem.Kind.FLAG) {
         float inwards = 0.17999998F;
         pose.translate(side * (0.58F - inwards * raise), -0.36F - equip * 0.6F + 0.42F * raise, -0.95F - 0.05F * raise);
      } else {
         float heave = Ease.OUT_BACK.apply(linear);
         float pump = pump(player, partialTick) * 0.06F * raise;
         pose.translate(side * (0.44F - 0.3F * raise), -0.44F - equip * 0.6F + 0.3F * heave + pump, -0.82F - 0.06F * raise);
      }

      if (state.blowArm == arm) {
         pose.translate(
            sample(state, HandheldMoves.Part.HAND_X, now, side),
            sample(state, HandheldMoves.Part.HAND_Y, now, side),
            sample(state, HandheldMoves.Part.HAND_Z, now, side)
         );
         pose.mulPose(Axis.YP.rotationDegrees(sample(state, HandheldMoves.Part.HAND_YAW, now, side)));
         pose.mulPose(Axis.XP.rotationDegrees(sample(state, HandheldMoves.Part.HAND_PITCH, now, side)));
         pose.mulPose(Axis.ZP.rotationDegrees(sample(state, HandheldMoves.Part.HAND_ROLL, now, side)));
      }
   }

   private static float sample(HandheldPose.State state, HandheldMoves.Part part, float now, float side) {
      float value = state.blow.sample(part, now);
      return part.mirrored() ? value * side : value;
   }

   private static boolean isShowing(LivingEntity entity, HumanoidArm arm) {
      if (entity.isUsingItem() && entity.getUseItem().getItem() instanceof HandheldDecoItem) {
         InteractionHand hand = entity.getUsedItemHand();
         HumanoidArm used = hand == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
         return used == arm;
      } else {
         return false;
      }
   }

   private static HandheldDecoItem.Kind kindOf(ArmPose pose) {
      return pose == SIGN_POSE ? HandheldDecoItem.Kind.SIGN : (pose == FLAG_POSE ? HandheldDecoItem.Kind.FLAG : null);
   }

   public static float partialTick() {
      return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
   }

   private static final class State {
      private final Toggle right = new Toggle(5.0F);
      private final Toggle left = new Toggle(5.0F);
      private final Playback<HandheldMoves.Part> blow = new Playback<>();
      private HumanoidArm blowArm = HumanoidArm.RIGHT;
      private int blowTick = -1073741824;
      private int blows;
      private boolean swinging;
      private int swingTime;
      private final Spring ahead = new Spring(0.16F, 0.2F);
      private final Spring aside = new Spring(0.16F, 0.2F);
      private final Spring snap = new Spring(0.35F, 0.15F);

      private Toggle raise(HumanoidArm arm) {
         return arm == HumanoidArm.RIGHT ? this.right : this.left;
      }
   }
}
