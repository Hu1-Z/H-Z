package com.concorddeco.block.entity;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.init.DecoBlock;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AnimatedBlockEntity extends BlockEntity implements GeoBlockEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final DecoBlock definition;

   public AnimatedBlockEntity(DecoBlock definition, BlockPos pos, BlockState state) {
      super(definition.animatedType(), pos, state);
      this.definition = definition;
   }

   public DecoBlock definition() {
      return this.definition;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      String idle = this.definition.animation().idleAnimation();
      RawAnimation loop = idle == null ? null : RawAnimation.begin().thenLoop(idle);
      controllers.add(new AnimationController(this, 0, state -> this.idle(state, loop)));
   }

   public void poseBones(Function<String, GeoBone> bones, float partialTick) {
   }

   private PlayState idle(AnimationState<AnimatedBlockEntity> state, RawAnimation loop) {
      return loop == null ? PlayState.CONTINUE : state.setAndContinue(loop);
   }

   public AABB renderBounds() {
      return this.definition.shape().bounds((Direction)this.getBlockState().getValue(DecoStructureBlock.FACING)).move(this.getBlockPos()).inflate(0.5);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
