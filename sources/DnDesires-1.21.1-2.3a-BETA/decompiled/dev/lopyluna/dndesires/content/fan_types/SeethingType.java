package dev.lopyluna.dndesires.content.fan_types;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType.AirFlowParticleAccess;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.trains.CubeParticleData;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import dev.lopyluna.dndesires.register.DesiresRecipeTypes;
import dev.lopyluna.dndesires.register.DesiresTags;
import java.util.List;
import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class SeethingType implements FanProcessingType {
   public boolean isValidAt(Level level, BlockPos pos) {
      FluidState fluidState = level.getFluidState(pos);
      if (DesiresTags.FluidTags.FAN_PROCESSING_CATALYSTS_SEETHING.is(fluidState)) {
         return true;
      }

      BlockState blockState = level.getBlockState(pos);
      return !DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_SEETHING.is(blockState)
         ? false
         : !blockState.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) || ((HeatLevel)blockState.getValue(BlazeBurnerBlock.HEAT_LEVEL)).isAtLeast(HeatLevel.SEETHING);
   }

   public int getPriority() {
      return 1200;
   }

   public boolean canProcess(ItemStack stack, Level level) {
      return DesiresRecipeTypes.SEETHING.find(new SingleRecipeInput(stack), level).isPresent();
   }

   @Nullable
   public List<ItemStack> process(ItemStack stack, Level level) {
      return DesiresRecipeTypes.SEETHING
         .find(new SingleRecipeInput(stack), level)
         .<Recipe>map(RecipeHolder::value)
         .map(recipeRecipeHolder -> RecipeApplier.applyRecipeOn(level, stack, recipeRecipeHolder, true))
         .orElse(null);
   }

   public void spawnProcessingParticles(Level level, Vec3 pos) {
      if (level.random.nextInt(8) == 0) {
         Vector3f color = new Color(1969981).asVectorF();
         level.addParticle(
            new DustParticleOptions(color, 1.0F),
            pos.x + (level.random.nextFloat() - 0.5F) * 0.5F,
            pos.y + 0.5,
            pos.z + (level.random.nextFloat() - 0.5F) * 0.5F,
            0.0,
            0.125,
            0.0
         );
         level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 0.45F, pos.z, 0.0, 0.0, 0.0);
         level.addParticle(
            ParticleTypes.SOUL_FIRE_FLAME,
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
      particleAccess.setColor(Color.mixColors(6605309, 4158696, random.nextFloat()));
      particleAccess.setAlpha(1.0F);
      if (random.nextFloat() < 0.03125F) {
         particleAccess.spawnExtraParticle(ParticleTypes.SOUL_FIRE_FLAME, 0.125F);
      }

      Vector3f colorBright = new Color(6605309).asVectorF();
      Vector3f colorDark = new Color(4158696).asVectorF();
      if (random.nextFloat() < 0.03125F) {
         particleAccess.spawnExtraParticle(new DustParticleOptions(colorBright, 1.0F), 0.125F);
      }

      if (random.nextFloat() < 0.03125F) {
         particleAccess.spawnExtraParticle(new DustParticleOptions(colorDark, 1.0F), 0.125F);
      }

      if (random.nextFloat() < 0.020833334F) {
         particleAccess.spawnExtraParticle(ParticleTypes.SMOKE, 0.125F);
      }

      if (random.nextFloat() < 0.03125F) {
         particleAccess.spawnExtraParticle(new CubeParticleData(192.0F, 122.0F, 85.0F, 0.075F, 10, true), 0.125F);
      }

      if (random.nextFloat() < 0.03125F) {
         particleAccess.spawnExtraParticle(new CubeParticleData(191.0F, 82.0F, 91.0F, 0.1F, 10, true), 0.125F);
      }
   }

   public void affectEntity(Entity entity, Level level) {
      if (entity instanceof Blaze blaze) {
         blaze.heal(2.0F);
      }

      if (!entity.fireImmune()) {
         entity.lavaHurt();
      }
   }
}
