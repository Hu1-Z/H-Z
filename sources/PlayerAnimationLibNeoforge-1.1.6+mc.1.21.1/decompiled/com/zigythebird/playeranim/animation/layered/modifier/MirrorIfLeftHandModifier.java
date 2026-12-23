package com.zigythebird.playeranim.animation.layered.modifier;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.animation.layered.modifier.MirrorModifier;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.NotNull;

public class MirrorIfLeftHandModifier extends MirrorModifier {
   @Override
   public PlayerAnimBone get3DTransform(@NotNull PlayerAnimBone bone) {
      return this.getController() instanceof PlayerAnimationController controller
            && controller.getPlayer() == Minecraft.getInstance().player
            && ((HumanoidArm)Minecraft.getInstance().options.mainHand().get()).getId() == 0
         ? bone
         : super.get3DTransform(bone);
   }
}
