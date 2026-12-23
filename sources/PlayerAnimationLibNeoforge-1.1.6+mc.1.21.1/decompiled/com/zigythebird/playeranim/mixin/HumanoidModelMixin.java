package com.zigythebird.playeranim.mixin;

import com.zigythebird.playeranim.accessors.IMutableModel;
import com.zigythebird.playeranim.animation.PlayerAnimManager;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> extends AgeableListModel<T> implements IMutableModel {
   @Unique
   private PlayerAnimManager playerAnimLib$animation = null;

   @Override
   public void playerAnimLib$setAnimation(@Nullable PlayerAnimManager emoteSupplier) {
      this.playerAnimLib$animation = emoteSupplier;
   }

   @Nullable
   @Override
   public PlayerAnimManager playerAnimLib$getAnimation() {
      return this.playerAnimLib$animation;
   }

   @Inject(method = "copyPropertiesTo(Lnet/minecraft/client/model/HumanoidModel;)V", at = @At("RETURN"))
   private void copyMutatedAttributes(HumanoidModel<T> bipedEntityModel, CallbackInfo ci) {
      ((IMutableModel)bipedEntityModel).playerAnimLib$setAnimation(this.playerAnimLib$animation);
   }
}
