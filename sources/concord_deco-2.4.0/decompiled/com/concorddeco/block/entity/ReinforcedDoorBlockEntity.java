package com.concorddeco.block.entity;

import com.concorddeco.block.DoorCollision;
import com.concorddeco.block.ReinforcedDoorBlock;
import com.concorddeco.init.DecoBlock;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.cache.object.GeoBone;

public class ReinforcedDoorBlockEntity extends AnimatedBlockEntity {
   private static final RawAnimation OPEN = RawAnimation.begin().thenPlayAndHold("open");
   private static final RawAnimation CLOSE = RawAnimation.begin().thenPlayAndHold("close");
   private static final double FAST_FORWARD = 1000.0;
   @Nullable
   private Boolean shownOpen;
   @Nullable
   private RawAnimation playing;
   private boolean fastForward;
   private long movedAt = -4611686018427387904L;

   public ReinforcedDoorBlockEntity(DecoBlock definition, BlockPos pos, BlockState state) {
      super(definition, pos, state);
   }

   public boolean canMove(long gameTime) {
      return gameTime - this.movedAt >= 60L;
   }

   public void moved(long gameTime) {
      this.movedAt = gameTime;
   }

   private boolean isOpen() {
      BlockState state = this.getBlockState();
      return state.hasProperty(ReinforcedDoorBlock.OPEN) && (Boolean)state.getValue(ReinforcedDoorBlock.OPEN);
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController(this, "door", 0, this::animate).setAnimationSpeedHandler(door -> door.fastForward ? 1000.0 : 1.0));
   }

   private PlayState animate(AnimationState<ReinforcedDoorBlockEntity> state) {
      boolean open = this.isOpen();
      if (this.shownOpen == null || this.shownOpen != open) {
         this.fastForward = this.shownOpen == null;
         this.playing = open ? OPEN : (this.shownOpen == null ? null : CLOSE);
         this.shownOpen = open;
         state.getController().forceAnimationReset();
      }

      return this.playing == null ? PlayState.STOP : state.setAndContinue(this.playing);
   }

   @Override
   public void poseBones(Function<String, GeoBone> bones, float partialTick) {
      BlockState state = this.getBlockState();

      for (ReinforcedDoorBlock.Side side : ReinforcedDoorBlock.Side.values()) {
         GeoBone valve = bones.apply(side.bone());
         if (valve != null) {
            boolean shown = state.hasProperty(side.valve()) && (Boolean)state.getValue(side.valve());
            valve.setHidden(!shown);
            valve.setChildrenHidden(!shown);
         }
      }
   }

   public void onLoad() {
      super.onLoad();
      DoorCollision.add(this);
   }

   public void clearRemoved() {
      super.clearRemoved();
      if (this.level != null) {
         DoorCollision.add(this);
      }
   }

   public void setRemoved() {
      DoorCollision.remove(this);
      super.setRemoved();
   }

   public void onChunkUnloaded() {
      DoorCollision.remove(this);
      super.onChunkUnloaded();
   }

   @Override
   public AABB renderBounds() {
      return super.renderBounds().inflate(2.5);
   }
}
