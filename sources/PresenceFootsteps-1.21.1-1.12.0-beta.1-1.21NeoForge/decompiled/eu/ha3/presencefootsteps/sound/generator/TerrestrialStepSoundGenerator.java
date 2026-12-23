package eu.ha3.presencefootsteps.sound.generator;

import eu.ha3.presencefootsteps.config.Variator;
import eu.ha3.presencefootsteps.mixins.ILivingEntity;
import eu.ha3.presencefootsteps.sound.Options;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import eu.ha3.presencefootsteps.sound.State;
import eu.ha3.presencefootsteps.util.PlayerUtil;
import eu.ha3.presencefootsteps.world.Association;
import eu.ha3.presencefootsteps.world.AssociationPool;
import eu.ha3.presencefootsteps.world.SoundsKey;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.List;
import java.util.Map;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

class TerrestrialStepSoundGenerator implements StepSoundGenerator {
   protected float dmwBase;
   protected float dwmYChange;
   protected double yPosition;
   protected boolean isAirborne;
   protected float lastFallDistance;
   protected float lastReference;
   protected boolean isImmobile;
   protected long timeImmobile;
   protected long immobilePlayback;
   protected int immobileInterval;
   protected boolean isRightFoot;
   protected double xMovec;
   protected double zMovec;
   protected boolean scalStat;
   private boolean stepThisFrame;
   private boolean isMessyFoliage;
   private long brushesTime;
   protected final LivingEntity entity;
   protected final SoundEngine engine;
   private final Modifier<TerrestrialStepSoundGenerator> modifier;
   protected final MotionTracker motionTracker = new MotionTracker(this);
   protected final AssociationPool associations;
   private static final MethodHandle DIMENSIONS_ATTACHMENTS_GETTER;
   private static final MethodHandle ATTACHMENTS_MAP_GETTER;

   public TerrestrialStepSoundGenerator(LivingEntity entity, SoundEngine engine, Modifier<TerrestrialStepSoundGenerator> modifier) {
      this.entity = entity;
      this.engine = engine;
      this.modifier = modifier;
      this.associations = new AssociationPool(entity, engine);
   }

   @Override
   public MotionTracker getMotionTracker() {
      return this.motionTracker;
   }

   @Override
   public void generateFootsteps() {
      this.motionTracker.simulateMotionData(this.entity);
      this.simulateFootsteps();
      this.simulateAirborne();
      this.simulateBrushes();
      this.simulateStationary();
      this.lastFallDistance = this.entity.fallDistance;
   }

   protected void simulateStationary() {
      if (this.isImmobile && (this.entity.onGround() || !this.entity.isUnderWater()) && this.playbackImmobile()) {
         Association assos = this.associations.findAssociation(0.0, this.isRightFoot);
         if (!assos.isSilent() || !this.isImmobile) {
            this.playStep(assos, State.STAND);
         }
      }
   }

   protected boolean playbackImmobile() {
      long now = System.currentTimeMillis();
      Variator variator = this.engine.getIsolator().variator();
      if (now - this.immobilePlayback > this.immobileInterval) {
         this.immobilePlayback = now;
         this.immobileInterval = (int)Math.floor(
            Math.random() * (variator.IMOBILE_INTERVAL_MAX - variator.IMOBILE_INTERVAL_MIN) + variator.IMOBILE_INTERVAL_MIN
         );
         return true;
      } else {
         return false;
      }
   }

   protected boolean updateImmobileState(float reference) {
      float diff = this.lastReference - reference;
      this.lastReference = reference;
      if (!this.isImmobile && diff == 0.0F) {
         this.timeImmobile = System.currentTimeMillis();
         this.isImmobile = true;
      } else if (this.isImmobile && diff != 0.0F) {
         this.isImmobile = false;
         return System.currentTimeMillis() - this.timeImmobile > this.engine.getIsolator().variator().IMMOBILE_DURATION;
      }

      return false;
   }

   protected void simulateFootsteps() {
      if (!(this.entity instanceof Player)) {
         this.entity.moveDist = this.entity.moveDist + (float)Math.sqrt(this.motionTracker.getHorizontalSpeed()) * 0.6F;
      }

      float distanceReference = this.entity.moveDist;
      this.stepThisFrame = false;
      if (this.dmwBase > distanceReference) {
         this.dmwBase = 0.0F;
         this.dwmYChange = 0.0F;
      }

      double movX = this.motionTracker.getMotionX();
      double movZ = this.motionTracker.getMotionZ();
      double scal = movX * this.xMovec + movZ * this.zMovec;
      if (this.scalStat != scal < 0.001F) {
         this.scalStat = !this.scalStat;
         if (this.scalStat && this.engine.getIsolator().variator().PLAY_WANDER && !this.hasStoppingConditions()) {
            this.playStep(this.associations.findAssociation(0.0, this.isRightFoot), State.WANDER);
         }
      }

      this.xMovec = movX;
      this.zMovec = movZ;
      float dwm = distanceReference - this.dmwBase;
      boolean immobile = this.updateImmobileState(distanceReference);
      if (immobile && !this.entity.onClimbable()) {
         dwm = 0.0F;
         this.dmwBase = distanceReference;
      }

      if (this.entity.onGround() || this.entity.isUnderWater() || this.entity.onClimbable()) {
         State event = null;
         float distance = 0.0F;
         double verticalOffsetAsMinus = 0.0;
         Variator variator = this.engine.getIsolator().variator();
         if (this.entity.onClimbable() && !this.entity.onGround()) {
            distance = variator.DISTANCE_LADDER;
         } else if (!this.entity.isUnderWater() && Math.abs(this.yPosition - this.entity.getY()) > 0.4) {
            if (this.yPosition < this.entity.getY()) {
               distance = variator.DISTANCE_STAIR;
               event = this.motionTracker.pickState(this.entity, State.UP, State.UP_RUN);
            } else if (!this.entity.isShiftKeyDown()) {
               distance = -1.0F;
               verticalOffsetAsMinus = 0.0;
               event = this.motionTracker.pickState(this.entity, State.DOWN, State.DOWN_RUN);
            }

            this.dwmYChange = distanceReference;
         } else {
            distance = variator.DISTANCE_HUMAN;
         }

         if (event == null) {
            event = this.motionTracker.pickState(this.entity, State.WALK, State.RUN);
         }

         if (this.motionTracker.getHorizontalSpeed() > 0.1) {
            distance *= 3.0F;
         }

         distance = this.modifier.reevaluateDistance(event, distance);
         distance *= (PlayerUtil.getScale(this.entity) - 1.0F) * 0.6F + 1.0F;
         if (dwm > distance) {
            this.produceStep(event, verticalOffsetAsMinus);
            this.modifier.stepped(this, this.entity, event);
            this.dmwBase = distanceReference;
         }
      }

      if (this.entity.onGround()) {
         this.yPosition = this.entity.getY();
      }
   }

   public final void produceStep(@Nullable State event) {
      this.produceStep(event, 0.0);
   }

   public final void produceStep(@Nullable State event, double verticalOffsetAsMinus) {
      if (event == null) {
         event = this.motionTracker.pickState(this.entity, State.WALK, State.RUN);
      }

      if (this.hasStoppingConditions()) {
         float volume = Math.min(1.0F, (float)this.entity.getDeltaMovement().length() * 0.35F);
         Options options = Options.singular("gliding_volume", volume);
         State state = this.entity.isUnderWater() ? State.SWIM : event;
         this.engine.getIsolator().acoustics().playAcoustic(this.entity, SoundsKey.SWIM, state, options);
         this.playStep(this.associations.findAssociation(this.entity.blockPosition().below(), "find_messy_foliage"), event);
      } else {
         if (!this.entity.isDiscrete() || event.isExtraLoud()) {
            this.playStep(this.associations.findAssociation(verticalOffsetAsMinus, this.isRightFoot), event);
         }

         this.isRightFoot = !this.isRightFoot;
      }

      this.stepThisFrame = true;
   }

   protected boolean hasStoppingConditions() {
      return this.entity.isInWater();
   }

   protected void simulateAirborne() {
      if ((this.entity.onGround() || this.entity.onClimbable()) == this.isAirborne) {
         this.isAirborne = !this.isAirborne;
         this.simulateJumpingLanding();
      }
   }

   protected boolean isJumping() {
      return ((ILivingEntity)this.entity).isJumping();
   }

   protected double getOffsetMinus() {
      return this.entity instanceof RemotePlayer ? 1.0 : 0.0;
   }

   protected void simulateJumpingLanding() {
      if (!this.hasStoppingConditions()) {
         if (this.isAirborne && this.isJumping()) {
            this.simulateJumping();
         } else if (!this.isAirborne) {
            this.simulateLanding();
         }
      }
   }

   protected void simulateJumping() {
      Variator variator = this.engine.getIsolator().variator();
      if (variator.EVENT_ON_JUMP) {
         if (this.motionTracker.getHorizontalSpeed() < variator.SPEED_TO_JUMP_AS_MULTIFOOT) {
            this.playMultifoot(this.getOffsetMinus() + 0.4, State.WANDER);
         } else {
            this.playSinglefoot(this.getOffsetMinus() + 0.4, State.JUMP);
         }
      }
   }

   protected void simulateLanding() {
      Variator variator = this.engine.getIsolator().variator();
      if (this.lastFallDistance > 0.0F) {
         if (this.lastFallDistance > variator.LAND_HARD_DISTANCE_MIN) {
            this.playMultifoot(this.getOffsetMinus(), State.LAND);
         } else if (!this.stepThisFrame && !this.entity.isShiftKeyDown()) {
            this.playSinglefoot(this.getOffsetMinus(), this.motionTracker.pickState(this.entity, State.CLIMB, State.CLIMB_RUN));
            if (!this.stepThisFrame) {
               this.isRightFoot = !this.isRightFoot;
            }
         }
      }
   }

   private void simulateBrushes() {
      if (this.brushesTime <= System.currentTimeMillis()) {
         this.brushesTime = System.currentTimeMillis() + 100L;
         if (!this.motionTracker.isStationary() && !this.entity.isShiftKeyDown() && this.entity.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            Map<EntityAttachment, List<Vec3>> attachmentsMap = null;

            try {
               EntityAttachments entityAttachments = (EntityAttachments)DIMENSIONS_ATTACHMENTS_GETTER.invokeExact(
                  (EntityDimensions)this.entity.getType().getDimensions()
               );
               if (entityAttachments != null) {
                  attachmentsMap = (Map)ATTACHMENTS_MAP_GETTER.invokeExact((EntityAttachments)entityAttachments);
               }
            } catch (Throwable e) {
               e.printStackTrace();
            }

            List<Vec3> vehicleAttachements = attachmentsMap != null ? attachmentsMap.get(EntityAttachment.VEHICLE) : null;
            Association assos = this.associations
               .findAssociation(
                  BlockPos.containing(
                     this.entity.getX(),
                     this.entity.getY()
                        - 0.1
                        - (
                           this.entity.isPassenger() && vehicleAttachements != null && !vehicleAttachements.isEmpty()
                              ? this.entity.getAgeScale() * -vehicleAttachements.getFirst().y
                              : 0.0
                        )
                        - (this.entity.onGround() ? 0.0 : 0.25),
                     this.entity.getZ()
                  ),
                  "find_messy_foliage"
               );
            if (!assos.isSilent()) {
               if (!this.isMessyFoliage) {
                  this.isMessyFoliage = true;
                  this.playStep(assos, State.WALK);
               }
            } else if (this.isMessyFoliage) {
               this.isMessyFoliage = false;
            }
         }
      }
   }

   protected void playStep(Association association, State eventType) {
      if (this.engine.getConfig().getEnabledFootwear() && this.entity.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof ArmorItem bootItem) {
         SoundsKey bootSound = this.engine.getIsolator().primitives().getAssociation((SoundEvent)bootItem.getEquipSound().value(), "");
         if (bootSound.isEmitter()) {
            this.engine.getIsolator().acoustics().playStep(association, eventType, Options.singular("volume_percentage", 0.5F));
            this.engine.getIsolator().acoustics().playAcoustic(this.entity, bootSound, eventType, Options.EMPTY);
            return;
         }
      }

      this.engine.getIsolator().acoustics().playStep(association, eventType, Options.EMPTY);
   }

   protected void playSinglefoot(double verticalOffsetAsMinus, State eventType) {
      Association assos = this.associations.findAssociation(verticalOffsetAsMinus, this.isRightFoot);
      if (!assos.isResult()) {
         assos = this.associations.findAssociation(verticalOffsetAsMinus + 1.0, this.isRightFoot);
      }

      this.playStep(assos, eventType);
   }

   protected void playMultifoot(double verticalOffsetAsMinus, State eventType) {
      Association leftFoot = this.associations.findAssociation(verticalOffsetAsMinus, false);
      Association rightFoot = this.associations.findAssociation(verticalOffsetAsMinus, true);
      if (leftFoot.isResult() && leftFoot.dataEquals(rightFoot)) {
         if (this.isRightFoot) {
            leftFoot = Association.NOT_EMITTER;
         } else {
            rightFoot = Association.NOT_EMITTER;
         }
      }

      this.playStep(leftFoot, eventType);
      this.playStep(rightFoot, eventType);
   }

   static {
      MethodHandle dimensionsHandle = null;
      MethodHandle attachmentsHandle = null;

      try {
         Lookup lookup = MethodHandles.privateLookupIn(EntityDimensions.class, MethodHandles.lookup());
         dimensionsHandle = lookup.findGetter(EntityDimensions.class, "attachments", EntityAttachments.class);
         Lookup attachmentsLookup = MethodHandles.privateLookupIn(EntityAttachments.class, MethodHandles.lookup());
         attachmentsHandle = attachmentsLookup.findGetter(EntityAttachments.class, "attachments", Map.class);
      } catch (Exception e) {
         e.printStackTrace();
      }

      DIMENSIONS_ATTACHMENTS_GETTER = dimensionsHandle;
      ATTACHMENTS_MAP_GETTER = attachmentsHandle;
   }
}
