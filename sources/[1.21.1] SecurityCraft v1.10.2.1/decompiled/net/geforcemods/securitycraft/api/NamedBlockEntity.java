package net.geforcemods.securitycraft.api;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;

public class NamedBlockEntity extends OwnableBlockEntity implements Nameable {
   private Component customName;

   public NamedBlockEntity(BlockPos pos, BlockState state) {
      this((BlockEntityType<?>)SCContent.ABSTRACT_BLOCK_ENTITY.get(), pos, state);
   }

   public NamedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      if (this.customName != null) {
         tag.putString("CustomName", Serializer.toJson(this.customName, lookupProvider));
      }
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      if (tag.contains("CustomName")) {
         this.customName = parseCustomNameSafe(tag.getString("CustomName"), lookupProvider);
      } else if (tag.contains("customName")) {
         this.customName = Component.literal(tag.getString("customName"));
      }
   }

   public Component getName() {
      return this.hasCustomName() ? this.getCustomName() : this.getDefaultName();
   }

   public boolean hasCustomName() {
      Component name = this.getCustomName();
      return name != null && !Component.empty().equals(name) && !this.getDefaultName().equals(name);
   }

   public Component getCustomName() {
      return this.customName;
   }

   public void setCustomName(Component customName) {
      this.customName = customName;
      this.setChanged();
      this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
   }

   public Component getDefaultName() {
      return Utils.localize(this.getBlockState().getBlock().getDescriptionId());
   }

   protected void applyImplicitComponents(DataComponentInput input) {
      super.applyImplicitComponents(input);
      this.customName = (Component)input.get(DataComponents.CUSTOM_NAME);
   }

   protected void collectImplicitComponents(Builder builder) {
      super.collectImplicitComponents(builder);
      builder.set(DataComponents.CUSTOM_NAME, this.customName);
   }

   public void removeComponentsFromTag(CompoundTag tag) {
      tag.remove("CustomName");
      tag.remove("customName");
   }
}
