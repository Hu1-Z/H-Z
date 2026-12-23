package net.geforcemods.securitycraft.blockentities;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.geforcemods.securitycraft.api.ILinkedAction;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.LinkableBlockEntity;
import net.geforcemods.securitycraft.api.LinkedBlock;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.data.ModelData;

public abstract class SpecialDoorBlockEntity extends LinkableBlockEntity implements ILockable {
   protected LinkedBlock linkedBlock;
   protected Option.IntOption signalLength = new Option.IntOption("signalLength", this.defaultSignalLength(), 0, 400, 5);
   protected Option.DisabledOption disabled = new Option.DisabledOption(false);

   protected SpecialDoorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   public void onOwnerChanged(BlockState state, Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
      pos = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos.above();
      if (level.getBlockEntity(pos) instanceof SpecialDoorBlockEntity be && be.isOwnedBy(oldOwner)) {
         be.setOwner(this.getOwner().getUUID(), this.getOwner().getName());
         if (!level.isClientSide) {
            level.getServer().getPlayerList().broadcastAll(be.getUpdatePacket());
         }
      }

      super.onOwnerChanged(state, level, pos, player, oldOwner, newOwner);
   }

   @Override
   protected ImmutableList<LinkedBlock> getLinkedBlocks() {
      if (this.linkedBlock == null) {
         BlockState state = this.getBlockState();
         BlockPos thisPos = this.getBlockPos();
         BlockPos otherPos = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? thisPos.below() : thisPos.above();
         if (this.level.getBlockEntity(otherPos) instanceof SpecialDoorBlockEntity be && be.isOwnedBy(this.getOwner())) {
            this.addLinkedBlock(new LinkedBlock(be));
         }
      }

      return this.linkedBlock != null ? ImmutableList.of(this.linkedBlock) : ImmutableList.of();
   }

   @Override
   protected void onLinkedBlockAction(ILinkedAction action, List<LinkableBlockEntity> excludedBEs) {
      switch (action) {
         case ILinkedAction.OptionChanged(Option<?> option):
            for (Option<?> customOption : this.customOptions()) {
               if (customOption.getName().equals(option.getName())) {
                  customOption.copy(option);
                  break;
               }
            }

            this.setChanged();
            break;
         case ILinkedAction.ModuleInserted var7:
            ILinkedAction.ModuleInserted var31 = var7;

            try {
               var32 = var31.stack();
            } catch (Throwable var19) {
               throw new MatchException(var19.toString(), var19);
            }

            ItemStack var25 = var32;
            ItemStack stack = var25;
            var31 = var7;

            try {
               var31.module();
            } catch (Throwable var18) {
               throw new MatchException(var18.toString(), var18);
            }

            var31 = var7;

            try {
               var35 = var31.wasModuleToggled();
            } catch (Throwable var17) {
               throw new MatchException(var17.toString(), var17);
            }

            boolean var26 = var35;
            boolean wasModuleToggled = var26;
            this.insertModule(stack, wasModuleToggled);
            break;
         case ILinkedAction.ModuleRemoved(ModuleType moduleType, boolean wasModuleToggled):
            this.removeModule(moduleType, wasModuleToggled);
            break;
         default:
      }
   }

   @Override
   protected void addLinkedBlock(LinkedBlock block) {
      this.linkedBlock = block;
   }

   @Override
   protected void removeLinkedBlock(LinkedBlock block) {
      if (this.linkedBlock.equals(block)) {
         this.linkedBlock = null;
      }
   }

   @Override
   protected void saveLinkedBlocks(CompoundTag tag) {
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleInserted(stack, module, toggled);
      if (module == ModuleType.DISGUISE) {
         DisguisableBlockEntity.onDisguiseModuleInserted(this, stack, toggled);
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      if (module == ModuleType.DISGUISE) {
         DisguisableBlockEntity.onDisguiseModuleRemoved(this, stack, toggled);
      }
   }

   public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet, Provider lookupProvider) {
      super.onDataPacket(net, packet, lookupProvider);
      DisguisableBlockEntity.onHandleUpdateTag(this);
   }

   public void onLoad() {
      super.onLoad();
      DisguisableBlockEntity.onHandleUpdateTag(this);
   }

   public void setRemoved() {
      super.setRemoved();
      DisguisableBlockEntity.onSetRemoved(this);
   }

   public ModelData getModelData() {
      return DisguisableBlockEntity.getModelData(this);
   }

   public int getSignalLength() {
      return (Integer)this.signalLength.get();
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   public abstract int defaultSignalLength();
}
