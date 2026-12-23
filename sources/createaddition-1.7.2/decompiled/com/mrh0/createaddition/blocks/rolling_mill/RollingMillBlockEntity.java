package com.mrh0.createaddition.blocks.rolling_mill;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.index.CARecipes;
import com.mrh0.createaddition.recipe.rolling.RollingRecipe;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.sound.SoundScapes;
import com.simibubi.create.foundation.sound.SoundScapes.AmbienceGroup;
import java.util.List;
import java.util.Optional;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

public class RollingMillBlockEntity extends KineticBlockEntity {
   public ItemStackHandler inputInv = new ItemStackHandler(1);
   public ItemStackHandler outputInv = new ItemStackHandler(9);
   public IItemHandler capability = new RollingMillBlockEntity.MillstoneInventoryHandler();
   public int timer;
   private RollingRecipe lastRecipe;

   public RollingMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(ItemHandler.BLOCK, (BlockEntityType)CABlockEntities.ROLLING_MILL.get(), (be, context) -> be.capability);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      behaviours.add(new DirectBeltInputBehaviour(this));
      super.addBehaviours(behaviours);
   }

   @OnlyIn(Dist.CLIENT)
   public void tickAudio() {
      super.tickAudio();
      if (this.getSpeed() != 0.0F) {
         if (!this.inputInv.getStackInSlot(0).isEmpty()) {
            float pitch = Mth.clamp(Math.abs(this.getSpeed()) / 256.0F + 0.45F, 0.85F, 1.0F);
            SoundScapes.play(AmbienceGroup.MILLING, this.worldPosition, pitch);
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.getSpeed() != 0.0F) {
         for (int i = 0; i < this.outputInv.getSlots(); i++) {
            if (this.outputInv.getStackInSlot(i).getCount() == this.outputInv.getSlotLimit(i)) {
               return;
            }
         }

         if (this.timer > 0) {
            this.timer = this.timer - this.getProcessingSpeed();
            if (this.level.isClientSide) {
               this.spawnParticles();
            } else {
               if (this.timer <= 0) {
                  this.process();
               }
            }
         } else if (!this.inputInv.getStackInSlot(0).isEmpty()) {
            RecipeWrapper inventoryIn = new RecipeWrapper(this.inputInv);
            if (this.lastRecipe != null && this.lastRecipe.matches(inventoryIn, this.level)) {
               this.timer = (Integer)CommonConfig.ROLLING_MILL_PROCESSING_DURATION.get();
               this.sendData();
            } else {
               Optional<RecipeHolder<RollingRecipe>> recipe = this.find(inventoryIn, this.level);
               if (recipe.isEmpty()) {
                  this.timer = 100;
                  this.sendData();
               } else {
                  this.lastRecipe = (RollingRecipe)recipe.get().value();
                  this.timer = (Integer)CommonConfig.ROLLING_MILL_PROCESSING_DURATION.get();
                  this.sendData();
               }
            }
         }
      }
   }

   public void invalidate() {
      super.invalidate();
      this.invalidateCapabilities();
   }

   public void destroy() {
      super.destroy();
      ItemHelper.dropContents(this.level, this.worldPosition, this.inputInv);
      ItemHelper.dropContents(this.level, this.worldPosition, this.outputInv);
   }

   private void process() {
      RecipeWrapper inventoryIn = new RecipeWrapper(this.inputInv);
      if (this.lastRecipe == null || !this.lastRecipe.matches(inventoryIn, this.level)) {
         Optional<RecipeHolder<RollingRecipe>> recipe = this.find(inventoryIn, this.level);
         if (recipe.isEmpty()) {
            return;
         }

         this.lastRecipe = (RollingRecipe)recipe.get().value();
      }

      ItemStack stackInSlot = this.inputInv.getStackInSlot(0);
      stackInSlot.shrink(1);
      this.inputInv.setStackInSlot(0, stackInSlot);
      ItemHandlerHelper.insertItemStacked(this.outputInv, this.lastRecipe.getResultStack().copy(), false);
      this.sendData();
      this.setChanged();
   }

   public void spawnParticles() {
      ItemStack stackInSlot = this.inputInv.getStackInSlot(0);
      if (!stackInSlot.isEmpty()) {
         ItemParticleOption data = new ItemParticleOption(ParticleTypes.ITEM, stackInSlot);
         float angle = this.level.random.nextFloat() * 360.0F;
         Vec3 offset = new Vec3(0.0, 0.0, 0.5);
         offset = VecHelper.rotate(offset, angle, Axis.Y);
         Vec3 target = VecHelper.rotate(offset, this.getSpeed() > 0.0F ? 25.0 : -25.0, Axis.Y);
         Vec3 center = offset.add(VecHelper.getCenterOf(this.worldPosition));
         target = VecHelper.offsetRandomly(target.subtract(offset), this.level.random, 0.0078125F);
         this.level.addParticle(data, center.x, center.y, center.z, target.x, target.y, target.z);
      }
   }

   public void write(CompoundTag compound, Provider registries, boolean clientPacket) {
      compound.putInt("Timer", this.timer);
      compound.put("InputInventory", this.inputInv.serializeNBT(registries));
      compound.put("OutputInventory", this.outputInv.serializeNBT(registries));
      super.write(compound, registries, clientPacket);
   }

   protected void read(CompoundTag compound, Provider registries, boolean clientPacket) {
      this.timer = compound.getInt("Timer");
      this.inputInv.deserializeNBT(registries, compound.getCompound("InputInventory"));
      this.outputInv.deserializeNBT(registries, compound.getCompound("OutputInventory"));
      super.read(compound, registries, clientPacket);
   }

   public int getProcessingSpeed() {
      return Mth.clamp((int)Math.abs(this.getSpeed() / 16.0F), 1, 512);
   }

   private boolean canProcess(ItemStack stack) {
      ItemStackHandler tester = new ItemStackHandler(1);
      tester.setStackInSlot(0, stack);
      RecipeWrapper inventoryIn = new RecipeWrapper(tester);
      return this.lastRecipe != null && this.lastRecipe.matches(inventoryIn, this.level) ? true : this.find(inventoryIn, this.level).isPresent();
   }

   public Optional<RecipeHolder<RollingRecipe>> find(RecipeWrapper inv, Level level) {
      Optional<RecipeHolder<RollingRecipe>> recipe = level.getRecipeManager().getRecipeFor(CARecipes.ROLLING_TYPE.get(), inv, level);
      return recipe.isPresent() ? recipe : level.getRecipeManager().getRecipeFor(CARecipes.ROLLING_TYPE.get(), inv, level);
   }

   private class MillstoneInventoryHandler extends CombinedInvWrapper {
      public MillstoneInventoryHandler() {
         super(new IItemHandlerModifiable[]{RollingMillBlockEntity.this.inputInv, RollingMillBlockEntity.this.outputInv});
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return RollingMillBlockEntity.this.outputInv == this.getHandlerFromIndex(this.getIndexForSlot(slot))
            ? false
            : RollingMillBlockEntity.this.canProcess(stack) && super.isItemValid(slot, stack);
      }

      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
         if (RollingMillBlockEntity.this.outputInv == this.getHandlerFromIndex(this.getIndexForSlot(slot))) {
            return stack;
         } else {
            return !this.isItemValid(slot, stack) ? stack : super.insertItem(slot, stack, simulate);
         }
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         return RollingMillBlockEntity.this.inputInv == this.getHandlerFromIndex(this.getIndexForSlot(slot))
            ? ItemStack.EMPTY
            : super.extractItem(slot, amount, simulate);
      }
   }
}
