package com.goodbird.cnpcgeckoaddon.entity;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.AnimationController.State;
import software.bernie.geckolib.util.GeckoLibUtil;

public class EntityCustomModel extends Animal implements GeoAnimatable, GeoEntity {
   private AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
   public ResourceLocation modelResLoc = ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "geo/geo_npc.geo.json");
   public ResourceLocation animResLoc = ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "animations/geo_npc.animation.json");
   public ResourceLocation textureResLoc = ResourceLocation.fromNamespaceAndPath("customnpcs", "textures/entity/humanmale/steve.png");
   public String idleAnim = "";
   public String walkAnim = "";
   public String hurtAnim = "";
   public String attackAnim = "";
   public RawAnimation dialogAnim = null;
   public RawAnimation manualAnim = null;
   public ItemStack leftHeldItem;
   public String headBoneName = "head";
   private EntityDimensions dims;
   public int size = 5;

   private PlayState predicateMovement(AnimationState<EntityCustomModel> event) {
      if (this.manualAnim != null) {
         if (event.getController().getCurrentRawAnimation() != this.manualAnim || event.getController().getAnimationState() != State.STOPPED) {
            if (event.getController().getCurrentRawAnimation() != this.manualAnim) {
               event.getController().forceAnimationReset();
            }

            event.getController().setAnimation(this.manualAnim);
            return PlayState.CONTINUE;
         }

         this.manualAnim = null;
      }

      if (this.dialogAnim != null) {
         if (event.getController().getCurrentRawAnimation() != this.dialogAnim || event.getController().getAnimationState() != State.STOPPED) {
            if (event.getController().getCurrentRawAnimation() != this.dialogAnim) {
               event.getController().forceAnimationReset();
            }

            event.getController().setAnimation(this.dialogAnim);
            return PlayState.CONTINUE;
         }

         this.dialogAnim = null;
      }

      if ((!(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.walkAnim.isEmpty()) {
         event.getController().setAnimation(RawAnimation.begin().thenLoop(this.walkAnim));
      } else {
         if (this.idleAnim.isEmpty()) {
            return PlayState.STOP;
         }

         event.getController().setAnimation(RawAnimation.begin().thenLoop(this.idleAnim));
      }

      return PlayState.CONTINUE;
   }

   public EntityCustomModel(EntityType<? extends Animal> type, Level worldIn) {
      super(type, worldIn);
      this.noCulling = true;
   }

   public boolean isFood(ItemStack itemStack) {
      return false;
   }

   public void setSize(float width, float height) {
      this.dims = EntityDimensions.scalable(width, height);
   }

   public EntityDimensions getDimensions(Pose p_213305_1_) {
      if (this.dims == null) {
         this.dims = EntityDimensions.scalable(0.7F, 2.0F);
      }

      return this.dims;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController(this, "movement", 10, this::predicateMovement));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   public double getTick(Object entity) {
      return this.tickCount;
   }

   public void tick() {
      super.tick();
   }

   public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
      return null;
   }

   public double getAttributeValue(Holder<Attribute> p_233637_1_) {
      try {
         return this.getAttributes().getValue(p_233637_1_);
      } catch (Exception e) {
         return 1.0;
      }
   }
}
