package com.atsuishio.superbwarfare.init

import net.minecraft.ChatFormatting
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.HumanoidModel.ArmPose
import net.minecraft.network.chat.Style
import net.minecraft.util.Mth
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Rarity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.fml.common.asm.enumextension.EnumProxy
import org.jetbrains.annotations.NotNull

public object ModEnumExtensions {
   @JvmField
   @NotNull
   public final val SUPERBWARFARE_LEGENDARY: EnumProxy<Rarity> = EnumProxy(Rarity::class.java, arrayOf(-1, "superbwarfare:legendary", ChatFormatting.GOLD))

   @JvmField
   @NotNull
   public final val SUPERBWARFARE_SUPERB: EnumProxy<Rarity> = EnumProxy(Rarity::class.java, arrayOf(-1, "superbwarfare:superb", ChatFormatting.RED))

   @JvmField
   @NotNull
   public final val SUPERBWARFARE_VIRTUAL: EnumProxy<Rarity> = EnumProxy(Rarity::class.java, arrayOf(-1, "superbwarfare:virtual", { style: Style ->
      style.withColor(16751279)
   }))

   public final val legendary: Rarity
      public final get() {
         val var10000: java.lang.Enum = SUPERBWARFARE_LEGENDARY.getValue()
         return var10000 as Rarity
      }


   public final val superb: Rarity
      public final get() {
         val var10000: java.lang.Enum = SUPERBWARFARE_SUPERB.getValue()
         return var10000 as Rarity
      }


   public final val virtual: Rarity
      public final get() {
         val var10000: java.lang.Enum = SUPERBWARFARE_VIRTUAL.getValue()
         return var10000 as Rarity
      }


   @OnlyIn(Dist.CLIENT)
   public object Client {
      @JvmField
      @NotNull
      public final val SUPERBWARFARE_LUNGE_MINE_POSE: EnumProxy<ArmPose> =
         EnumProxy(ArmPose::class.java, arrayOf(false, { model: HumanoidModel, var1: LivingEntity, arm: HumanoidArm ->
            if (arm != HumanoidArm.LEFT) {
               model.rightArm.xRot = (float) (Math.PI / 9) + model.head.xRot
               model.rightArm.yRot = (float) (-Math.PI / 15)
               model.leftArm.xRot = (float) (-Math.PI / 4) + model.head.xRot
               model.leftArm.yRot = (float) (Math.PI * 2.0 / 9.0)
            }
         }))

      @JvmField
      @NotNull
      public final val SUPERBWARFARE_MINIGUN_POSE: EnumProxy<ArmPose> =
         EnumProxy(ArmPose::class.java, arrayOf(false, { model: HumanoidModel, var1: LivingEntity, arm: HumanoidArm ->
            if (arm != HumanoidArm.LEFT) {
               model.rightArm.xRot = (float) (Math.PI / 8) + model.head.xRot
               model.rightArm.yRot = model.head.yRot
               model.leftArm.xRot = Mth.clamp((float) (-Math.PI / 4) + model.head.xRot, (float) (-Math.PI * 3.0 / 8.0), 0.0F)
               model.leftArm.yRot = Mth.clamp((float) (Math.PI / 4) + model.head.yRot, (float) (Math.PI / 4), (float) (Math.PI * 4.0 / 9.0))
            }
         }))

      @JvmField
      @NotNull
      public final val SUPERBWARFARE_M2_POSE: EnumProxy<ArmPose> =
         EnumProxy(ArmPose::class.java, arrayOf(false, { model: HumanoidModel, var1: LivingEntity, arm: HumanoidArm ->
            if (arm != HumanoidArm.LEFT) {
               model.rightArm.xRot = (float) (Math.PI / 4) + model.head.xRot
               model.rightArm.yRot = model.head.yRot
               model.leftArm.xRot = Mth.clamp((float) (-Math.PI / 4) + model.head.xRot, (float) (-Math.PI * 3.0 / 8.0), 0.0F)
               model.leftArm.yRot = Mth.clamp((float) (Math.PI / 4) + model.head.yRot, (float) (Math.PI / 4), (float) (Math.PI * 4.0 / 9.0))
            }
         }))

      @JvmField
      @NotNull
      public final val SUPERBWARFARE_SUPER_STAR_SHOOTER_POSE: EnumProxy<ArmPose> =
         EnumProxy(ArmPose::class.java, arrayOf(false, { model: HumanoidModel, var1: LivingEntity, arm: HumanoidArm ->
            if (arm != HumanoidArm.LEFT) {
               model.rightArm.xRot = -1.2217305F + model.head.xRot
               model.rightArm.yRot = 0.0F
               model.rightArm.zRot = 0.0F
               model.leftArm.xRot = -1.2217305F + model.head.xRot
               model.leftArm.yRot = 0.0F
               model.leftArm.zRot = 0.0F
            }
         }))

      public final val lungeMinePose: ArmPose
         public final get() {
            val var10000: java.lang.Enum = SUPERBWARFARE_LUNGE_MINE_POSE.getValue()
            return var10000 as ArmPose
         }


      @JvmStatic
      public final val minigunPose: ArmPose
         public final get() {
            val var10000: java.lang.Enum = SUPERBWARFARE_MINIGUN_POSE.getValue()
            return var10000 as ArmPose
         }


      @JvmStatic
      public final val m2Pose: ArmPose
         public final get() {
            val var10000: java.lang.Enum = SUPERBWARFARE_M2_POSE.getValue()
            return var10000 as ArmPose
         }


      public final val superStarShooterPose: ArmPose
         public final get() {
            val var10000: java.lang.Enum = SUPERBWARFARE_SUPER_STAR_SHOOTER_POSE.getValue()
            return var10000 as ArmPose
         }

   }
}
