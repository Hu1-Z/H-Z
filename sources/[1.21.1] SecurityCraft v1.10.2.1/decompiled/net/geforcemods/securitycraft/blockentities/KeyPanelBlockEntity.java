package net.geforcemods.securitycraft.blockentities;

import java.util.UUID;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.AbstractPanelBlock;
import net.geforcemods.securitycraft.blocks.KeyPanelBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.SaltData;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class KeyPanelBlockEntity extends CustomizableBlockEntity implements IPasscodeProtected, ILockable {
   private byte[] passcode;
   private UUID saltKey;
   private Option.BooleanOption sendAllowlistMessage = new Option.SendAllowlistMessageOption(false);
   private Option.BooleanOption sendDenylistMessage = new Option.SendDenylistMessageOption(true);
   private Option.IntOption signalLength = new Option.SignalLengthOption(60);
   private Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.SmartModuleCooldownOption smartModuleCooldown = new Option.SmartModuleCooldownOption();
   private long cooldownEnd = 0L;
   private boolean saveSalt = false;

   public KeyPanelBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.KEY_PANEL_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      long cooldownLeft = this.getCooldownEnd() - System.currentTimeMillis();
      this.savePasscodeAndSalt(tag);
      tag.putLong("cooldownLeft", cooldownLeft <= 0L ? -1L : cooldownLeft);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.loadSaltKey(tag);
      this.loadPasscode(tag);
      this.cooldownEnd = System.currentTimeMillis() + tag.getLong("cooldownLeft");
      if (tag.contains("sendMessage") && !tag.getBoolean("sendMessage")) {
         this.sendAllowlistMessage.setValue(false);
         this.sendDenylistMessage.setValue(false);
      }
   }

   @Override
   public void startCooldown() {
      if (!this.isOnCooldown()) {
         this.cooldownEnd = System.currentTimeMillis() + (Integer)this.smartModuleCooldown.get() * 50;
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
         this.setChanged();
      }
   }

   @Override
   public long getCooldownEnd() {
      return this.cooldownEnd;
   }

   @Override
   public boolean isOnCooldown() {
      return System.currentTimeMillis() < this.getCooldownEnd();
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST, ModuleType.DENYLIST, ModuleType.SMART, ModuleType.HARMING};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.sendAllowlistMessage, this.sendDenylistMessage, this.signalLength, this.disabled, this.smartModuleCooldown};
   }

   @Override
   public void activate(Player player) {
      if (!this.level.isClientSide && this.getBlockState().getBlock() instanceof KeyPanelBlock block) {
         block.activate(this.getBlockState(), this.level, this.worldPosition, (Integer)this.signalLength.get());
      }
   }

   @Override
   public boolean shouldAttemptCodebreak(Player player) {
      if (this.isDisabled()) {
         player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
         return false;
      } else {
         return !(Boolean)this.getBlockState().getValue(AbstractPanelBlock.POWERED) && IPasscodeProtected.super.shouldAttemptCodebreak(player);
      }
   }

   @Override
   public <T> void onOptionChanged(Option<T> option) {
      if (option == this.disabled && ((Option.BooleanOption)option).get() || option == this.signalLength) {
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(AbstractPanelBlock.POWERED, false));
         BlockUtils.updateIndirectNeighbors(this.level, this.worldPosition, this.getBlockState().getBlock());
      }

      super.onOptionChanged(option);
   }

   @Override
   public void onOwnerChanged(BlockState state, Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
      level.setBlockAndUpdate(pos, (BlockState)state.setValue(AbstractPanelBlock.POWERED, false));
      level.updateNeighborsAt(pos, state.getBlock());
      level.updateNeighborsAt(pos.relative(AbstractPanelBlock.getConnectedDirection(state).getOpposite()), state.getBlock());
      SaltData.removeSalt(this.getSaltKey());
      this.passcode = null;
      this.saltKey = null;
      super.onOwnerChanged(state, level, pos, player, oldOwner, newOwner);
   }

   @Override
   public byte[] getPasscode() {
      return this.passcode != null && this.passcode.length != 0 ? this.passcode : null;
   }

   @Override
   public void setPasscode(byte[] passcode) {
      this.passcode = passcode;
      this.setChanged();
   }

   @Override
   public UUID getSaltKey() {
      return this.saltKey;
   }

   @Override
   public void setSaltKey(UUID saltKey) {
      this.saltKey = saltKey;
   }

   @Override
   public void setSaveSalt(boolean saveSalt) {
      this.saveSalt = saveSalt;
   }

   @Override
   public boolean shouldSaveSalt() {
      return this.saveSalt;
   }

   public boolean sendsAllowlistMessage() {
      return (Boolean)this.sendAllowlistMessage.get();
   }

   public boolean sendsDenylistMessage() {
      return (Boolean)this.sendDenylistMessage.get();
   }

   public int getSignalLength() {
      return (Integer)this.signalLength.get();
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }
}
