package net.luckystudio.cozyhome.block.custom.water_holding_blocks;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.AbstractSinkBlock;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class AbstractWaterHoldingBlockEntity extends BlockEntity {
   public int timer = 0;
   public int soupTime = 0;

   public AbstractWaterHoldingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public static void tick(Level world, BlockPos blockPos, BlockState state, AbstractWaterHoldingBlockEntity blockEntity) {
      if (blockEntity.soupTime > 0) {
         if (state.getValue(ModProperties.CONTAINS) != ContainsBlock.WATER) {
            blockEntity.soupTime = 0;
         }

         blockEntity.soupTime--;
      }

      if ((Boolean)state.getValue(BlockStateProperties.TRIGGERED) && state.getBlock() instanceof WaterHoldingBlock) {
         WaterHoldingBlock waterHoldingBlock = (WaterHoldingBlock)state.getBlock();
         BlockPos pullPos = waterHoldingBlock.pullingPos(state, world, blockPos);
         if (pullPos != null && !waterHoldingBlock.isFull(state)) {
            BlockState pullState = world.getBlockState(pullPos);
            ContainsBlock pullingLiquid = ModLiquidCompat.getLiquidFromSource(pullState);
            if (pullingLiquid != ContainsBlock.NONE && ModLiquidCompat.isValidLiquidSource(pullState, world)) {
               double faucetHeight = state.getBlock() instanceof AbstractSinkBlock ? 0.6625 : 0.55;
               Vec3 centerTop = Vec3.atCenterOf(blockPos).add(0.0, faucetHeight, 0.0);
               if (state.is(ModBlocks.QUARTZ_SINK_COUNTER)) {
                  Direction faucetSide = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                  centerTop = centerTop.add(faucetSide.getStepX() * 0.1875, 0.0, faucetSide.getStepZ() * 0.1875);
               }

               Vec3 center = new Vec3(blockPos.getX() + 0.5, blockPos.getY() + waterHoldingBlock.getLiquidLevelHeight(state), blockPos.getZ() + 0.5);
               if (pullingLiquid != ContainsBlock.HONEY && pullingLiquid != ContainsBlock.CHOCOLATE) {
                  ParticleOptions dripParticle;
                  ParticleOptions splashParticle;
                  if (pullingLiquid == ContainsBlock.LAVA) {
                     dripParticle = ParticleTypes.FALLING_LAVA;
                     splashParticle = ParticleTypes.LANDING_LAVA;
                  } else {
                     dripParticle = ParticleTypes.FALLING_DRIPSTONE_WATER;
                     splashParticle = ParticleTypes.SPLASH;
                  }

                  world.addParticle(dripParticle, centerTop.x, centerTop.y, centerTop.z, 0.0, 0.0, 0.0);
                  world.addParticle(splashParticle, center.x, center.y, center.z, 0.0, 0.0, 0.0);
               } else {
                  spawnCreateLiquidPourParticles(world, pullingLiquid, centerTop, center);
               }

               blockEntity.timer++;
               if (blockEntity.timer >= 20) {
                  waterHoldingBlock.addLiquid(state, world, blockPos, pullState, pullPos);
                  blockEntity.timer = 0;
               }
            }
         }
      }
   }

   private static void spawnCreateLiquidPourParticles(Level world, ContainsBlock liquid, Vec3 centerTop, Vec3 center) {
      ItemStack particleStack = ModLiquidCompat.getSmallVisibleLiquidParticleStack(liquid);
      if (!particleStack.isEmpty()) {
         ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, particleStack);
         RandomSource random = world.getRandom();
         double surfaceY = center.y + 0.035;
         double dripX = (random.nextDouble() - 0.5) * 0.01;
         double dripZ = (random.nextDouble() - 0.5) * 0.01;
         world.addParticle(particle, centerTop.x, centerTop.y, centerTop.z, dripX, -0.055, dripZ);

         for (int i = 0; i < 3; i++) {
            double splashX = (random.nextDouble() - 0.5) * 0.06;
            double splashY = 0.035 + random.nextDouble() * 0.045;
            double splashZ = (random.nextDouble() - 0.5) * 0.06;
            world.addParticle(particle, center.x, surfaceY, center.z, splashX, splashY, splashZ);
         }
      }
   }

   protected void saveAdditional(CompoundTag nbt, Provider registryLookup) {
      super.saveAdditional(nbt, registryLookup);
      nbt.putInt("timer", this.timer);
      nbt.putInt("soupTime", this.soupTime);
   }

   protected void loadAdditional(CompoundTag nbt, Provider registryLookup) {
      super.loadAdditional(nbt, registryLookup);
      this.timer = nbt.getInt("timer");
      this.soupTime = nbt.getInt("soupTime");
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registryLookup) {
      return this.saveWithoutMetadata(registryLookup);
   }
}
