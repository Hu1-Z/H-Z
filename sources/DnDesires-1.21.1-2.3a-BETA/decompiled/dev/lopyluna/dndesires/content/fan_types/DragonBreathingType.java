package dev.lopyluna.dndesires.content.fan_types;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType.AirFlowParticleAccess;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import dev.lopyluna.dndesires.register.DesiresRecipeTypes;
import dev.lopyluna.dndesires.register.DesiresTags;
import java.util.List;
import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity;
import org.jetbrains.annotations.Nullable;

public class DragonBreathingType implements FanProcessingType {
   public boolean isValidAt(Level level, BlockPos pos) {
      FluidState fluidState = level.getFluidState(pos);
      if (DesiresTags.FluidTags.FAN_PROCESSING_CATALYSTS_DRAGON_BREATHING.is(fluidState)) {
         return true;
      } else {
         BlockState blockState = level.getBlockState(pos);
         if (!DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_DRAGON_BREATHING.is(blockState)) {
            return false;
         } else if (blockState.getBlock() instanceof WallSkullBlock skullBlock && skullBlock == Blocks.DRAGON_WALL_HEAD) {
            Direction skullFacing = (Direction)level.getBlockState(pos).getValue(WallSkullBlock.FACING);
            BlockState fanState = level.getBlockState(pos.relative(skullFacing.getOpposite()));
            boolean powered = level.hasNeighborSignal(pos);
            boolean sameDirection = fanState.is(DesiresTags.BlockTags.FAN_CATALYSTS_DRAGON_SUPPORT.tag)
               && fanState.hasProperty(BlockStateProperties.FACING)
               && fanState.getValue(BlockStateProperties.FACING) == skullFacing;
            return powered && sameDirection;
         } else {
            return true;
         }
      }
   }

   public int getPriority() {
      return 1500;
   }

   public boolean canProcess(ItemStack stack, Level level) {
      return DesiresRecipeTypes.DRAGON_BREATHING.find(new SingleRecipeInput(stack), level).isPresent();
   }

   @Nullable
   public List<ItemStack> process(ItemStack stack, Level level) {
      return DesiresRecipeTypes.DRAGON_BREATHING
         .find(new SingleRecipeInput(stack), level)
         .<Recipe>map(RecipeHolder::value)
         .map(r -> RecipeApplier.applyRecipeOn(level, stack, r, true))
         .orElse(null);
   }

   public void spawnProcessingParticles(Level level, Vec3 pos) {
      if (level.random.nextInt(8) == 0) {
         level.addParticle(
            ParticleTypes.DRAGON_BREATH,
            pos.x + (level.random.nextFloat() - 0.5F) * 0.5F,
            pos.y + 0.5,
            pos.z + (level.random.nextFloat() - 0.5F) * 0.5F,
            0.0,
            0.125,
            0.0
         );
      }
   }

   public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
      particleAccess.setColor(Color.mixColors(13856729, 12721141, random.nextFloat()));
      particleAccess.setAlpha(1.0F);
      if (random.nextFloat() < 0.0078125F) {
         particleAccess.spawnExtraParticle(ParticleTypes.DRAGON_BREATH, 0.125F);
      }

      if (random.nextFloat() < 0.03125F) {
         particleAccess.spawnExtraParticle(ParticleTypes.WITCH, 0.125F);
      }
   }

   public void affectEntity(Entity entity, Level level) {
      if (!level.isClientSide) {
         if (entity instanceof LivingEntity livingEntity) {
            livingEntity.hurt(livingEntity.damageSources().dragonBreath(), 1.0F);
            RandomSource random = livingEntity.getRandom();
            double d0 = livingEntity.getX() + (random.nextDouble() - 0.5) * 32.0;
            double d1 = livingEntity.getY() + (random.nextInt(32) - 16);
            double d2 = livingEntity.getZ() + (random.nextDouble() - 0.5) * 32.0;
            MutableBlockPos pos = new MutableBlockPos(d0, d1, d2);

            while (pos.getY() > level.getMinBuildHeight() && !level.getBlockState(pos).blocksMotion()) {
               pos = pos.move(Direction.DOWN);
            }

            BlockState blockstate = level.getBlockState(pos);
            boolean flag = blockstate.blocksMotion();
            boolean flag1 = !blockstate.getFluidState().is(FluidTags.WATER) && !blockstate.is(Blocks.COBWEB);
            if (flag && flag1) {
               EnderEntity event = EventHooks.onEnderTeleport(livingEntity, d0, d1, d2);
               if (event.isCanceled()) {
                  return;
               }

               if (livingEntity.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true)) {
                  level.gameEvent(GameEvent.TELEPORT, livingEntity.position(), Context.of(livingEntity));
                  if (!livingEntity.isSilent()) {
                     level.playSound(
                        null, livingEntity.xo, livingEntity.yo, livingEntity.zo, SoundEvents.ENDERMAN_TELEPORT, livingEntity.getSoundSource(), 1.0F, 1.0F
                     );
                     livingEntity.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
                  }
               }
            }
         }
      }
   }
}
