package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.common.items.components.LunchBaskedContent;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
   protected LivingEntityMixin(EntityType<?> entityTypeIn, Level worldIn) {
      super(entityTypeIn, worldIn);
   }

   @Shadow
   public abstract boolean onClimbable();

   @Shadow
   public abstract boolean isSuppressingSlidingDownLadder();

   @Shadow
   @Nullable
   public abstract MobEffectInstance getEffect(Holder<MobEffect> var1);

   @ModifyReturnValue(method = "getJumpBoostPower", at = @At("RETURN"))
   private float suppl$checkOverencumbered(float original) {
      MobEffectInstance effect = this.getEffect(ModRegistry.OVERENCUMBERED);
      if (effect != null && effect.getAmplifier() > 0) {
         original -= 0.1F;
      }

      LivingEntity self = (LivingEntity)this;
      SlimedData data = (SlimedData)ModData.SLIMED_DATA.getOrCreate(self);
      if (data.isSlimed()) {
         CommonConfigs.SlimedJumpMode mode = CommonConfigs.Tweaks.HINDERS_JUMP.get();
         if (mode.isOn(this.level())) {
            original -= 0.1F;
         }
      }

      return original;
   }

   @Inject(method = "handleOnClimbable", at = @At("HEAD"), cancellable = true)
   private void suppl$checkOnRope(Vec3 motion, CallbackInfoReturnable<Vec3> info) {
      if (this.onClimbable() && CommonConfigs.Functional.ROPE_SLIDE.get()) {
         BlockState b = this.getBlockStateOn();
         if (b.is(ModTags.FAST_FALL_ROPES)) {
            this.fallDistance = 0.0F;
            double x = Mth.clamp(motion.x, -0.15F, 0.15F);
            double z = Mth.clamp(motion.z, -0.15F, 0.15F);
            double y = motion.y();
            if (this.isSuppressingSlidingDownLadder() && y < 0.0 && this instanceof Player) {
               y = 0.0;
            }

            info.setReturnValue(new Vec3(x, y, z));
         }
      }
   }

   @Inject(method = "triggerItemUseEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isUsingItem()Z"))
   private void suppl$eatFromLunchBasket(ItemStack stack, int amount, CallbackInfo ci, @Local(argsOnly = true) LocalRef<ItemStack> food) {
      LunchBaskedContent data = (LunchBaskedContent)stack.get(ModComponents.LUNCH_BASKET_CONTENT.get());
      if (data != null && data.canEatFrom()) {
         food.set(data.getSelected());
      }
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void suppl$slimeTick(CallbackInfo ci) {
      if (CommonConfigs.Tweaks.SLIMED_EFFECT.get()) {
         LivingEntity le = (LivingEntity)this;
         SlimedData data = (SlimedData)ModData.SLIMED_DATA.getOrNull(le);
         if (data != null) {
            data.tick(le);
         }
      }
   }
}
