package com.goodbird.cnpcgeckoaddon.tile;

import com.goodbird.cnpcgeckoaddon.registry.TileEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.AnimationController.State;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TileEntityCustomModel extends BlockEntity implements GeoAnimatable, GeoBlockEntity {
   private AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
   public ResourceLocation modelResLoc = ResourceLocation.fromNamespaceAndPath("geckolib", "geo/block/botarium.geo.json");
   public ResourceLocation animResLoc = ResourceLocation.fromNamespaceAndPath("geckolib", "animations/block/botarium.animation.json");
   public ResourceLocation textureResLoc = ResourceLocation.fromNamespaceAndPath("geckolib", "textures/block/botarium.png");
   public String idleAnimName = "";
   public RawAnimation manualAnim = null;

   public TileEntityCustomModel(BlockPos pos, BlockState state) {
      super(TileEntityRegistry.tileEntityCustomModel, pos, state);
   }

   public TileEntityCustomModel(BlockEntity other) {
      super(TileEntityRegistry.tileEntityCustomModel, other.getBlockPos(), other.getBlockState());
      this.setLevel(other.getLevel());
   }

   private PlayState predicate(AnimationState<TileEntityCustomModel> event) {
      if (this.manualAnim != null) {
         if (event.getController().getAnimationState() != State.STOPPED) {
            if (event.getController().getCurrentRawAnimation() != this.manualAnim) {
               event.getController().forceAnimationReset();
            }

            event.getController().setAnimation(this.manualAnim);
            return PlayState.CONTINUE;
         }

         this.manualAnim = null;
      }

      if (!this.idleAnimName.isEmpty()) {
         event.getController().setAnimation(RawAnimation.begin().thenLoop(this.idleAnimName));
         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController(this, "controller", 0, this::predicate));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   public void saveAdditional(CompoundTag compound, Provider registries) {
      super.saveAdditional(compound, registries);
      compound.putString("modelResLoc", this.modelResLoc.toString());
      compound.putString("animResLoc", this.animResLoc.toString());
      compound.putString("textureResLoc", this.textureResLoc.toString());
      compound.putString("idleAnimName", this.idleAnimName);
   }

   public void loadAdditional(CompoundTag compound, Provider registries) {
      super.loadAdditional(compound, registries);
      this.modelResLoc = ResourceLocation.parse(compound.getString("modelResLoc"));
      this.animResLoc = ResourceLocation.parse(compound.getString("animResLoc"));
      this.textureResLoc = ResourceLocation.parse(compound.getString("textureResLoc"));
      this.idleAnimName = compound.getString("idleAnimName");
   }
}
