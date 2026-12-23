package net.mehvahdjukaar.supplementaries.common.misc.explosion;

import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import com.google.common.collect.UnmodifiableIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.common.events.ClientEvents;
import net.mehvahdjukaar.supplementaries.common.items.components.CannonballWhitelist;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CannonBallExplosion extends Explosion {
   private final BlockPos centerPos;
   private final float maxExplodedAmount;
   @Nullable
   private final CannonballWhitelist whitelist;
   private float explosionAmountLeft;

   public CannonBallExplosion(
      Level level,
      @Nullable Entity source,
      double toBlowX,
      double toBlowY,
      double toBlowZ,
      BlockPos centerPos,
      float maxExplodedAmount,
      float maxRadius,
      @Nullable CannonballWhitelist whitelist
   ) {
      super(level, source, toBlowX, toBlowY, toBlowZ, maxRadius, false, BlockInteraction.DESTROY);
      this.centerPos = centerPos;
      this.maxExplodedAmount = maxExplodedAmount;
      this.whitelist = maxRadius == 0.0F ? CannonballWhitelist.EMPTY : whitelist;
   }

   public CannonBallExplosion(Level level, @Nullable Entity source, double toBlowX, double toBlowY, double toBlowZ, float radius, List<BlockPos> toBlow) {
      super(level, source, toBlowX, toBlowY, toBlowZ, radius, false, BlockInteraction.DESTROY, toBlow);
      this.centerPos = BlockPos.containing(new Vec3(toBlowX, toBlowY, toBlowZ));
      this.maxExplodedAmount = 0.0F;
      this.whitelist = null;
   }

   public void explode() {
      Vec3 center = new Vec3(this.x, this.y, this.z);
      Set<BlockPos> visited = new HashSet<>();
      Queue<BlockPos> toVisit = new ArrayDeque<>();
      AtomicReference<Float> explosionBudget = new AtomicReference<>(this.maxExplodedAmount);
      toVisit.add(this.centerPos);

      while (!toVisit.isEmpty() && explosionBudget.get().floatValue() > 0.25) {
         BlockPos currentPos = toVisit.poll();
         this.visit(currentPos, center, explosionBudget, this.getToBlow(), visited, toVisit);
      }

      this.explosionAmountLeft = explosionBudget.get();
      ForgeHelper.fireOnExplosionDetonate(this.level, this, new ArrayList(), this.radius * 2.0F);
   }

   public float getExploded() {
      return this.maxExplodedAmount - this.explosionAmountLeft;
   }

   private void visit(
      BlockPos pos, Vec3 center, AtomicReference<Float> explosionBudget, List<BlockPos> toExplode, Set<BlockPos> visited, Queue<BlockPos> toVisit
   ) {
      float r = this.radius + this.level.random.nextFloat();
      if (pos.equals(this.centerPos) || !(center.distanceToSqr(pos.getCenter()) > r * r)) {
         if (this.level.isInWorldBounds(pos) && !visited.contains(pos)) {
            visited.add(pos);
            BlockState blockState = this.level.getBlockState(pos);
            FluidState fluidState = this.level.getFluidState(pos);
            boolean canPropagateExplosion = false;
            if (!blockState.isAir()) {
               if (this.whitelist != null && !this.whitelist.contains(blockState.getBlock())) {
                  return;
               }

               Optional<Float> expRes = this.damageCalculator.getBlockExplosionResistance(this, this.level, pos, blockState, fluidState);
               if (expRes.isPresent()) {
                  float resistance = (expRes.get() + 0.3F) * 0.3F;
                  float newB = explosionBudget.get() - resistance;
                  if (newB > 0.0F && this.damageCalculator.shouldBlockExplode(this, this.level, pos, blockState, 1.0F)) {
                     toExplode.add(pos);
                     explosionBudget.set(newB);
                     canPropagateExplosion = true;
                  }
               }
            }

            if (canPropagateExplosion) {
               List<BlockPos> neighborPos = new ArrayList<>();

               for (Direction d : Direction.values()) {
                  neighborPos.add(pos.relative(d));
               }

               neighborPos.sort(Comparator.comparingDouble(p -> center.distanceToSqr(p.getCenter())));
               toVisit.addAll(neighborPos);
            }
         }
      }
   }

   public void finalizeExplosion(boolean spawnParticles) {
      if (this.level.isClientSide) {
         ClientEvents.onExplosion(this);
      }

      if (spawnParticles) {
         this.level.addParticle(ParticleTypes.EXPLOSION, this.x, this.y, this.z, 1.0, 0.0, 0.0);
      }

      LivingEntity indirectSource = this.getIndirectSourceEntity();
      boolean hasDrop = !(indirectSource instanceof Player player && player.isCreative());
      Util.shuffle((ObjectArrayList)this.getToBlow(), this.level.random);
      Multiset<SoundEvent> sounds = LinkedHashMultiset.create();

      for (BlockPos blockPos : this.getToBlow()) {
         BlockState blockState = this.level.getBlockState(blockPos);
         if (!blockState.isAir()) {
            this.destroyBlockNoEffects(blockPos, this.level, indirectSource, 512, sounds);
         }
      }

      if (this.level.isClientSide && !sounds.isEmpty()) {
         UnmodifiableIterator<SoundEvent> iter = Multisets.copyHighestCountFirst(sounds).iterator();

         for (int i = 0; i < 3 && iter.hasNext(); i++) {
            SoundEvent sound = (SoundEvent)iter.next();
            this.level.playLocalSound(this.x, this.y, this.z, sound, SoundSource.BLOCKS, 2.5F, 0.6F + this.level.random.nextFloat() * 0.2F, false);
         }
      }
   }

   public boolean destroyBlockNoEffects(BlockPos pos, Level level, @Nullable Entity entity, int recursionLeft, Multiset<SoundEvent> sounds) {
      BlockState blockState = level.getBlockState(pos);
      if (blockState.isAir()) {
         return false;
      }

      FluidState fluidState = level.getFluidState(pos);
      if (level.isClientSide && !(blockState.getBlock() instanceof BaseFireBlock)) {
         sounds.add(SuppPlatformStuff.getSoundType(blockState, pos, level, entity).getBreakSound());
         level.addDestroyBlockEffect(pos, blockState);
      }

      BlockEntity blockEntity = blockState.hasBlockEntity() ? level.getBlockEntity(pos) : null;
      Block.dropResources(blockState, level, pos, blockEntity, entity, ItemStack.EMPTY);
      boolean bl = level.setBlock(pos, fluidState.createLegacyBlock(), 3, recursionLeft);
      if (bl) {
         level.gameEvent(GameEvent.BLOCK_DESTROY, pos, Context.of(entity, blockState));
      }

      return bl;
   }
}
