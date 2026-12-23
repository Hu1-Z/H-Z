package net.geforcemods.securitycraft.blockentities;

import java.util.UUID;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.DisplayCaseBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.SCSounds;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class DisplayCaseBlockEntity extends CustomizableBlockEntity implements ITickingBlockEntity, IPasscodeProtected, ILockable {
   private Option.BooleanOption sendAllowlistMessage = new Option.SendAllowlistMessageOption(false);
   private Option.BooleanOption sendDenylistMessage = new Option.SendDenylistMessageOption(true);
   private Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.SmartModuleCooldownOption smartModuleCooldown = new Option.SmartModuleCooldownOption();
   private long cooldownEnd = 0L;
   private ItemStack displayedStack = ItemStack.EMPTY;
   private boolean hasReceivedData = false;
   private boolean shouldBeOpen;
   private float openness;
   private float oOpenness;
   private byte[] passcode;
   private UUID saltKey;
   private boolean saveSalt = false;

   public DisplayCaseBlockEntity(BlockPos pos, BlockState state) {
      this((BlockEntityType<?>)SCContent.DISPLAY_CASE_BLOCK_ENTITY.get(), pos, state);
   }

   public DisplayCaseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      this.oOpenness = this.openness;
      if (!this.shouldBeOpen && this.openness > 0.0F) {
         this.openness = Math.max(this.openness - 0.1F, 0.0F);
      } else if (this.shouldBeOpen && this.openness < 1.0F) {
         this.openness = Math.min(this.openness + 0.1F, 1.0F);
      }
   }

   @Override
   public void activate(Player player) {
      if (!this.level.isClientSide && this.getBlockState().getBlock() instanceof DisplayCaseBlock block) {
         block.activate(this);
      }
   }

   @Override
   public boolean shouldAttemptCodebreak(Player player) {
      if (this.isDisabled()) {
         player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
         return false;
      } else {
         return !this.isOpen() && !this.getDisplayedStack().isEmpty() && IPasscodeProtected.super.shouldAttemptCodebreak(player);
      }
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

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      if (!this.displayedStack.isEmpty()) {
         tag.put("DisplayedStack", this.displayedStack.saveOptional(lookupProvider));
      }

      tag.putBoolean("ShouldBeOpen", this.shouldBeOpen);
      long cooldownLeft = this.getCooldownEnd() - System.currentTimeMillis();
      tag.putLong("cooldownLeft", cooldownLeft <= 0L ? -1L : cooldownLeft);
      this.savePasscodeAndSalt(tag);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.setDisplayedStack(Utils.parseOptional(lookupProvider, tag.getCompound("DisplayedStack")));
      this.shouldBeOpen = tag.getBoolean("ShouldBeOpen");
      this.cooldownEnd = System.currentTimeMillis() + tag.getLong("cooldownLeft");
      this.loadSaltKey(tag);
      this.loadPasscode(tag);
      if (this.level != null && this.level.isClientSide && !this.hasReceivedData) {
         this.forceOpen(this.shouldBeOpen);
         this.hasReceivedData = true;
      }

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
      return new Option[]{this.sendAllowlistMessage, this.sendDenylistMessage, this.disabled, this.smartModuleCooldown};
   }

   public boolean sendsAllowlistMessage() {
      return (Boolean)this.sendAllowlistMessage.get();
   }

   public boolean sendsDenylistMessage() {
      return (Boolean)this.sendDenylistMessage.get();
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   public void setDisplayedStack(ItemStack displayedStack) {
      this.displayedStack = displayedStack;
      this.sync();
   }

   public ItemStack getDisplayedStack() {
      return this.displayedStack;
   }

   public void setOpen(boolean shouldBeOpen) {
      this.level
         .playSound(
            null, this.worldPosition, shouldBeOpen ? SCSounds.DISPLAY_CASE_OPEN.event : SCSounds.DISPLAY_CASE_CLOSE.event, SoundSource.BLOCKS, 1.0F, 1.0F
         );
      this.shouldBeOpen = shouldBeOpen;
      this.sync();
   }

   public void forceOpen(boolean open) {
      this.shouldBeOpen = open;
      this.oOpenness = this.openness = open ? 1.0F : 0.0F;
      this.sync();
   }

   public float getOpenness(float partialTicks) {
      return Mth.lerp(partialTicks, this.oOpenness, this.openness);
   }

   public boolean isOpen() {
      return this.shouldBeOpen;
   }

   private void sync() {
      if (this.level != null && !this.level.isClientSide) {
         this.setChanged();
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
      }
   }
}
