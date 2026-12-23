package net.geforcemods.securitycraft.api;

import java.util.EnumMap;
import java.util.Map;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CustomizableBlockEntity extends NamedBlockEntity implements IModuleInventory, ICustomizable {
   private NonNullList<ItemStack> modules = NonNullList.withSize(this.getMaxNumberOfModules(), ItemStack.EMPTY);
   private Map<ModuleType, Boolean> moduleStates = new EnumMap<>(ModuleType.class);

   protected CustomizableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   protected CustomizableBlockEntity(BlockPos pos, BlockState state) {
      super(pos, state);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.modules = this.readModuleInventory(tag, lookupProvider);
      this.moduleStates = this.readModuleStates(tag);
      this.readOptions(tag);
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      this.writeModuleInventory(tag, lookupProvider);
      this.writeModuleStates(tag);
      this.writeOptions(tag);
   }

   @Override
   public NonNullList<ItemStack> getInventory() {
      return this.modules;
   }

   @Override
   public boolean isModuleEnabled(ModuleType module) {
      return this.hasModule(module) && this.moduleStates.get(module) == Boolean.TRUE;
   }

   @Override
   public void toggleModuleState(ModuleType module, boolean shouldBeEnabled) {
      this.moduleStates.put(module, shouldBeEnabled);
   }

   @Override
   public Level myLevel() {
      return this.level;
   }

   @Override
   public BlockPos myPos() {
      return this.worldPosition;
   }
}
