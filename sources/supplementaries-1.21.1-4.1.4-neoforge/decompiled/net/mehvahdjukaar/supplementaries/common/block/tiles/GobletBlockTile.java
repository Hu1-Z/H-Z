package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.ISoftFluidTankProvider;
import net.mehvahdjukaar.moonlight.api.client.model.IExtraModelDataProvider;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData.Builder;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.PolytoneCompat;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GobletBlockTile extends BlockEntity implements ISoftFluidTankProvider, IExtraModelDataProvider {
   public static final ModelDataKey<ResourceKey<SoftFluid>> FLUID_ID = ModBlockProperties.FLUID;
   public SoftFluidTank fluidHolder;

   public GobletBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.GOBLET_TILE.get(), pos, state);
   }

   public void addExtraModelData(Builder builder) {
      SoftFluidTank softFluidTank = this.getSoftFluidTank();
      if (!softFluidTank.isEmpty()) {
         builder.with(FLUID_ID, (ResourceKey)softFluidTank.getFluid().getHolder().unwrapKey().orElseThrow());
      }
   }

   public void setChanged() {
      if (this.level != null) {
         this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
         int light = this.fluidHolder.getFluidValue().getLuminosity();
         if (light != (Integer)this.getBlockState().getValue(ModBlockProperties.LIGHT_LEVEL_0_15)) {
            this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(ModBlockProperties.LIGHT_LEVEL_0_15, light), 2);
         }

         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
         super.setChanged();
      }
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public void setLevel(Level level) {
      super.setLevel(level);
      this.getOrCreateFluidTank(level.registryAccess());
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.getOrCreateFluidTank(registries).load(tag, registries);
      if (this.level != null && this.level.isClientSide) {
         this.requestModelReload();
         if (CompatHandler.POLYTONE) {
            PolytoneCompat.markDirty(this.worldPosition);
         }
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      this.getOrCreateFluidTank(registries).save(tag, registries);
   }

   public SoftFluidTank getOrCreateFluidTank(Provider registries) {
      if (this.fluidHolder == null) {
         this.fluidHolder = SoftFluidTank.create(1, registries);
      }

      return this.fluidHolder;
   }

   public SoftFluidTank getSoftFluidTank() {
      return this.fluidHolder;
   }
}
