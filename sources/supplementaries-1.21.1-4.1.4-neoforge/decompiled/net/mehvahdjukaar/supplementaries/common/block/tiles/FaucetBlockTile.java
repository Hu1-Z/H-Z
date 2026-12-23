package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import net.mehvahdjukaar.moonlight.api.client.model.IExtraModelDataProvider;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData.Builder;
import net.mehvahdjukaar.moonlight.api.fluids.FluidOffer;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FaucetBlock;
import net.mehvahdjukaar.supplementaries.common.block.faucet.FaucetBehaviorsManager;
import net.mehvahdjukaar.supplementaries.common.block.faucet.FaucetItemSource;
import net.mehvahdjukaar.supplementaries.common.block.faucet.FaucetSource;
import net.mehvahdjukaar.supplementaries.common.block.faucet.FaucetTarget;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.PolytoneCompat;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FaucetBlockTile extends BlockEntity implements IExtraModelDataProvider {
   public static final ModelDataKey<ResourceKey<SoftFluid>> FLUID = ModBlockProperties.FLUID;
   public static final ModelDataKey<Integer> FLUID_COLOR = ModBlockProperties.FLUID_COLOR;
   public static final int COOLDOWN_PER_BOTTLE = 20;
   public static final Predicate<Entity> NON_PLAYER = e -> e.isAlive() && !(e instanceof Player);
   public final SoftFluidTank tempFluidHolder;
   private int transferCooldown = 0;

   public FaucetBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.FAUCET_TILE.get(), pos, state);
      this.tempFluidHolder = SoftFluidTank.create(5, Utils.hackyGetRegistryAccess());
   }

   public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, FaucetBlockTile tile) {
      if (tile.transferCooldown > 0) {
         tile.transferCooldown--;
      } else if (tile.isOpen()) {
         int cooldown = tile.tryExtract((ServerLevel)pLevel, false);
         tile.transferCooldown += cooldown;
      }
   }

   @Deprecated(forRemoval = true)
   public static void registerInteraction(Object interaction) {
      FaucetBehaviorsManager.addRegisterFaucetInteractions(iFaucetEvent -> iFaucetEvent.registerInteraction(interaction));
   }

   public void addExtraModelData(Builder builder) {
      if (this.level != null && !this.tempFluidHolder.isEmpty()) {
         int color = this.tempFluidHolder.getCachedFlowingColor(this.level, this.worldPosition);
         builder.with(FLUID, (ResourceKey)this.tempFluidHolder.getFluid().getHolder().unwrapKey().orElseThrow());
         builder.with(FLUID_COLOR, color);
      }
   }

   public void updateLight() {
      if (this.level != null) {
         int light = this.tempFluidHolder.getFluidValue().getLuminosity();
         if (light != 0) {
            light = (int)Mth.clamp(light / 2.0F, 1.0F, 7.0F);
         }

         if (light != (Integer)this.getBlockState().getValue(FaucetBlock.LIGHT_LEVEL)) {
            this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(FaucetBlock.LIGHT_LEVEL, light), 2);
         }
      }
   }

   public boolean updateContainedFluidVisuals(ServerLevel serverLevel) {
      SoftFluidStack previous = this.tempFluidHolder.getFluid().copy();
      boolean r = this.tryExtract(serverLevel, true) != 0;
      this.updateLight();
      if (!previous.isSameFluidSameComponents(this.tempFluidHolder.getFluid())) {
         this.setChanged();
         serverLevel.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }

      return r;
   }

   private int tryExtract(ServerLevel level, boolean simulate) {
      BlockState state = this.getBlockState();
      Direction dir = (Direction)state.getValue(FaucetBlock.FACING);
      BlockPos behind = this.worldPosition.relative(dir.getOpposite());
      BlockState backState = level.getBlockState(behind);
      if (!backState.isAir() && !backState.is(ModTags.FAUCET_CANT_INTERACT)) {
         FaucetBehaviorsManager behaviors = FaucetBehaviorsManager.getInstance(level);
         Integer filledAmount = this.runInteractions(behaviors.getBlockInteractions(), level, dir, behind, backState, simulate);
         if (filledAmount != null) {
            return filledAmount;
         }

         BlockEntity tileBack = level.getBlockEntity(behind);
         if (tileBack != null) {
            filledAmount = this.runInteractions(behaviors.getTileInteractions(), level, dir, behind, tileBack, simulate);
            if (filledAmount != null) {
               return filledAmount;
            }
         }

         if (!this.isConnectedBelow() && !simulate) {
            List<Entity> entitiesBelow = CommonConfigs.Redstone.FAUCET_FILL_ENTITIES.get() ? this.getEntitiesBelow() : List.of();
            if (CommonConfigs.Redstone.FAUCET_DROP_ITEMS.get() || !entitiesBelow.isEmpty()) {
               for (FaucetItemSource bi : behaviors.getItemInteractions()) {
                  ItemStack removed = bi.tryExtractItem(level, behind, backState, dir, tileBack);
                  if (!removed.isEmpty()) {
                     ItemStack left = this.fillEntities(entitiesBelow, removed);
                     if (!left.isEmpty()) {
                        this.drop(left);
                     }

                     return 20;
                  }
               }
            }
         }

         FluidState fluidState = level.getFluidState(behind);
         filledAmount = this.runInteractions(behaviors.getSourceFluidInteractions(), level, dir, behind, fluidState, simulate);
         return filledAmount != null ? filledAmount : 0;
      } else {
         return 0;
      }
   }

   @Nullable
   private <T, S extends FaucetSource<T>> Integer runInteractions(
      Iterable<S> interactions, Level level, Direction dir, BlockPos pos, T source, boolean justVisual
   ) {
      for (S inter : interactions) {
         FluidOffer fluid = inter.getProvidedFluid(level, pos, dir, source);
         if (fluid != null) {
            if (justVisual) {
               this.tempFluidHolder.setFluid(fluid.fluid());
               return 20;
            }

            Integer amountFilled = this.tryFillingBlockBelow(fluid);
            if (amountFilled != null) {
               if (amountFilled == 0) {
                  return 0;
               }

               inter.drain(level, pos, dir, source, amountFilled);
               return amountFilled * 20;
            }
         }
      }

      return null;
   }

   private Integer tryFillingBlockBelow(FluidOffer offer) {
      BlockPos below = this.worldPosition.below();
      BlockState belowState = this.level.getBlockState(below);
      FaucetBehaviorsManager behaviors = FaucetBehaviorsManager.getInstance(this.level);

      for (FaucetTarget.BlState bi : behaviors.getTargetBlockInteractions()) {
         Integer res = bi.fill(this.level, below, belowState, offer);
         if (res != null) {
            return res;
         }
      }

      BlockEntity tileBelow = this.level.getBlockEntity(below);
      if (tileBelow != null) {
         for (FaucetTarget.Tile bi : behaviors.getTargetTileInteractions()) {
            Integer res = bi.fill(this.level, below, tileBelow, offer);
            if (res != null) {
               return res;
            }
         }
      }

      FluidState fluidState = belowState.getFluidState();

      for (FaucetTarget.Fluid bi : behaviors.getTargetFluidInteractions()) {
         Integer res = bi.fill(this.level, below, fluidState, offer);
         if (res != null) {
            return res;
         }
      }

      return null;
   }

   public boolean isOpen() {
      return (Boolean)this.getBlockState().getValue(BlockStateProperties.POWERED) ^ (Boolean)this.getBlockState().getValue(BlockStateProperties.ENABLED);
   }

   public boolean hasWater() {
      return (Boolean)this.getBlockState().getValue(FaucetBlock.HAS_WATER);
   }

   public boolean isConnectedBelow() {
      return (Boolean)this.getBlockState().getValue(FaucetBlock.CONNECTED);
   }

   private void drop(ItemStack extracted) {
      BlockPos pos = this.worldPosition;
      ItemEntity drop = new ItemEntity(this.level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, extracted);
      drop.setDeltaMovement(new Vec3(0.0, 0.0, 0.0));
      this.level.addFreshEntity(drop);
      float f = (this.level.random.nextFloat() - 0.5F) / 4.0F;
      this.level.playSound(null, pos, SoundEvents.CHICKEN_EGG, SoundSource.BLOCKS, 0.3F, 0.5F + f);
   }

   private List<Entity> getEntitiesBelow() {
      List<Entity> list = this.level.getEntities((Entity)null, new AABB(this.worldPosition).move(0.0, -0.75, 0.0), NON_PLAYER);
      Collections.shuffle(list);
      return list;
   }

   private ItemStack fillEntities(List<Entity> entities, ItemStack stack) {
      for (Entity entity : entities) {
         stack = ItemsUtil.tryAddingItem(stack, this.level, entity);
         if (stack.isEmpty()) {
            break;
         }
      }

      return stack;
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.transferCooldown = tag.getInt("TransferCooldown");
      this.tempFluidHolder.load(tag, registries);
      if (this.level != null && this.level.isClientSide && CompatHandler.POLYTONE) {
         PolytoneCompat.markDirty(this.worldPosition);
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("TransferCooldown", this.transferCooldown);
      this.tempFluidHolder.save(tag, registries);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }
}
