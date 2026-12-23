package eu.ha3.presencefootsteps.world;

import eu.ha3.presencefootsteps.api.DerivedBlock;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class AssociationPool {
   private final LivingEntity entity;
   private final SoundEngine engine;
   private final Solver solver;
   private boolean wasGolem;
   private SoundsKey association;

   public AssociationPool(LivingEntity entity, SoundEngine engine) {
      this.entity = entity;
      this.engine = engine;
      this.solver = engine.getSolver();
   }

   public void reset() {
      this.wasGolem = false;
   }

   public boolean wasLastMatchGolem() {
      return this.wasGolem;
   }

   public Association findAssociation(double verticalOffsetAsMinus, boolean isRightFoot) {
      return this.solver.findAssociation(this, this.entity, verticalOffsetAsMinus, isRightFoot);
   }

   public Association findAssociation(BlockPos pos, String strategy) {
      return this.solver.findAssociation(this, this.entity, pos, strategy);
   }

   public SoundsKey get(BlockPos pos, BlockState state, String substrate) {
      for (Entity golem : this.entity
         .level()
         .getEntities(this.entity, new AABB(pos).inflate(0.5, 0.0, 0.5), e -> !e.canBeCollidedWith() || e.getBoundingBox().maxY < this.entity.getY() + 0.2F)) {
         if ((this.association = this.engine.getIsolator().golems().getAssociation(golem.getType(), substrate)).isEmitter()) {
            return this.association;
         }
      }

      BlockState baseState = DerivedBlock.getBaseOf(state);
      return state.isAir()
            || !this.getForState(state, substrate)
               && (
                  baseState.isAir()
                     || !this.getForState(baseState, substrate)
                        && (Substrates.isDefault(substrate) || !this.getForState(baseState, ""))
                        && !this.getForPrimitive(baseState, substrate)
               )
               && !this.getForPrimitive(state, substrate)
         ? SoundsKey.UNASSIGNED
         : this.association;
   }

   private boolean getForState(BlockState state, String substrate) {
      return (this.association = this.engine.getIsolator().blocks().getAssociation(state, substrate)).isResult();
   }

   private boolean getForPrimitive(BlockState state, String substrate) {
      if (Substrates.isSupplimentary(substrate)) {
         return false;
      }

      SoundType sounds = state.getSoundType();
      return (this.association = this.engine.getIsolator().primitives().getAssociation(sounds.getStepSound(), PrimitiveLookup.getSubstrate(sounds))).isResult();
   }
}
