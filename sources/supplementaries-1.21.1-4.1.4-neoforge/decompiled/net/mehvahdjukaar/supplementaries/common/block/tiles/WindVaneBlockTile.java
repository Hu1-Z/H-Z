package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.supplementaries.common.block.blocks.WindVaneBlock;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.BreezyCompat;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.WilderWildCompat;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WindVaneBlockTile extends BlockEntity {
   private static final int WIND_CHARGED_DURATION = 40;
   private int windChargedTicks = 0;
   private float yaw = 0.0F;
   private float prevYaw = 0.0F;
   private double swayTime;

   public WindVaneBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.WIND_VANE_TILE.get(), pos, state);
      float tp = (float) (Math.PI * 2);
      this.swayTime = 400.0F * (Mth.sin(0.005F * pos.getX() % tp) + Mth.sin(0.005F * pos.getZ() % tp) + Mth.sin(0.005F * pos.getY() % tp));
   }

   public static void tick(Level pLevel, BlockPos pPos, BlockState pState, WindVaneBlockTile tile) {
      float currentYaw = tile.yaw;
      tile.prevYaw = currentYaw;
      if (!pLevel.isClientSide()) {
         if (pLevel.getGameTime() % 20L == 0L) {
            WindVaneBlock.updatePower(pState, pLevel, pPos, tile.windChargedTicks != 0);
         }
      } else {
         int power = (Integer)pState.getValue(WindVaneBlock.WIND_STRENGTH);
         float tp = (float) (Math.PI * 2);
         tile.swayTime = tile.swayTime + Math.max(1.0, power * ClientConfigs.Blocks.WIND_VANE_POWER_SCALING.get());
         double maxAngle1 = ClientConfigs.Blocks.WIND_VANE_ANGLE_1.get();
         double maxAngle2 = ClientConfigs.Blocks.WIND_VANE_ANGLE_2.get();
         double period1 = ClientConfigs.Blocks.WIND_VANE_PERIOD_1.get();
         double period2 = ClientConfigs.Blocks.WIND_VANE_PERIOD_2.get();
         float newYaw = (float)(
            maxAngle1 * Mth.sin((float)(tp * (tile.swayTime / period1 % 1.0))) + maxAngle2 * Mth.sin((float)(tp * (tile.swayTime / period2 % 1.0)))
         );
         float windCharged = tile.windChargedTicks / 40.0F;
         float rise = 0.3F;
         float trapezoidal = trapezoidal(1.0F - windCharged, rise);
         tile.yaw = (1.0F - trapezoidal) * newYaw;
         if (CompatHandler.WILDER_WILD) {
            tile.yaw = tile.yaw + WilderWildCompat.getWindAngle(pPos, pLevel);
         } else if (CompatHandler.BREEZY) {
            tile.yaw = tile.yaw + BreezyCompat.getWindAngle(pPos, pLevel);
         }

         float p = 1.0F - windCharged * windCharged;
         tile.yaw += p * 360.0F * 5.0F;
         tile.yaw = Mth.wrapDegrees(tile.yaw);
         if (tile.windChargedTicks == 0) {
            playCreak(pLevel, pPos, power);
         }
      }

      if (tile.windChargedTicks > 0) {
         tile.windChargedTicks--;
         if (tile.windChargedTicks == 0 && !pLevel.isClientSide) {
            WindVaneBlock.updatePower(pState, pLevel, pPos, false);
         }
      }
   }

   private static void playCreak(Level level, BlockPos pos, int power) {
      RandomSource random = level.random;

      int oneIn = switch (power) {
         case 0 -> 1200;
         case 1 -> 380;
         default -> 220;
      };
      if (random.nextInt(oneIn) == 0) {
         float pitch = 0.85F + power * 0.12F + random.nextFloat() * 0.1F;
         level.playLocalSound(pos, ModSounds.WIND_VANE_SPIN.get(), SoundSource.BLOCKS, 0.5F + power * 0.1F, pitch, false);
      }
   }

   private static float trapezoidal(float x, float rise) {
      float fallStart = 1.0F - rise;
      if (x < 0.0F) {
         return 0.0F;
      } else if (x < rise) {
         float a = (x - rise) / rise;
         return 1.0F - a * a;
      } else if (x < fallStart) {
         return 1.0F;
      } else if (x <= 1.0) {
         float normalizedX = (x - fallStart) / rise;
         return (1.0F - normalizedX) * (1.0F - normalizedX) * (3.0F - 2.0F * (1.0F - normalizedX));
      } else {
         return 0.0F;
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.windChargedTicks = tag.getInt("wind_charged_ticks");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("wind_charged_ticks", this.windChargedTicks);
   }

   public float getYaw(float partialTicks) {
      return Mth.rotLerp(partialTicks, this.prevYaw, this.yaw);
   }

   public void setWindCharged() {
      this.windChargedTicks = 40;
   }
}
