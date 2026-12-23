package com.concorddeco.block.entity;

import com.concorddeco.block.WeaponBoxBlock;
import com.concorddeco.init.DecoBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;

public class WeaponBoxBlockEntity extends AnimatedBlockEntity {
   public static final int SLOTS = 3;
   private static final RawAnimation OPEN = RawAnimation.begin().thenPlayAndHold("open");
   private static final RawAnimation CLOSE = RawAnimation.begin().thenPlayAndHold("close");
   private static final double FAST_FORWARD = 1000.0;
   private final NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
   @Nullable
   private Boolean shownOpen;
   @Nullable
   private RawAnimation playing;
   private boolean fastForward;
   private long movedAt = -4611686018427387904L;

   public WeaponBoxBlockEntity(DecoBlock definition, BlockPos pos, BlockState state) {
      super(definition, pos, state);
   }

   public ItemStack item(int slot) {
      return (ItemStack)this.items.get(slot);
   }

   public NonNullList<ItemStack> items() {
      return this.items;
   }

   public boolean isEmpty() {
      return this.items.stream().allMatch(ItemStack::isEmpty);
   }

   public void setItem(int slot, ItemStack stack) {
      this.items.set(slot, stack.copyWithCount(Math.min(1, stack.getCount())));
      this.changed();
   }

   public ItemStack takeItem(int slot) {
      ItemStack taken = (ItemStack)this.items.get(slot);
      this.items.set(slot, ItemStack.EMPTY);
      this.changed();
      return taken;
   }

   private void changed() {
      this.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
      }
   }

   public boolean canMove(long gameTime) {
      return gameTime - this.movedAt >= 10L;
   }

   public void moved(long gameTime) {
      this.movedAt = gameTime;
   }

   private boolean isOpen() {
      BlockState state = this.getBlockState();
      return state.hasProperty(WeaponBoxBlock.OPEN) && (Boolean)state.getValue(WeaponBoxBlock.OPEN);
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController(this, "lid", 0, this::animate).setAnimationSpeedHandler(box -> box.fastForward ? 1000.0 : 1.0));
   }

   private PlayState animate(AnimationState<WeaponBoxBlockEntity> state) {
      boolean open = this.isOpen();
      if (this.shownOpen == null || this.shownOpen != open) {
         this.fastForward = this.shownOpen == null;
         this.playing = open ? OPEN : (this.shownOpen == null ? null : CLOSE);
         this.shownOpen = open;
         state.getController().forceAnimationReset();
      }

      return this.playing == null ? PlayState.STOP : state.setAndContinue(this.playing);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);

      for (int slot = 0; slot < 3; slot++) {
         this.items.set(slot, ItemStack.EMPTY);
      }

      ContainerHelper.loadAllItems(tag, this.items, registries);
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      ContainerHelper.saveAllItems(tag, this.items, true, registries);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
