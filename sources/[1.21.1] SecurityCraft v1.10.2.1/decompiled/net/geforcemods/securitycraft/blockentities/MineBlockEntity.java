package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.TargetingMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class MineBlockEntity extends CustomizableBlockEntity {
   private Option.TargetingModeOption targetingMode = new Option.TargetingModeOption(TargetingMode.PLAYERS_AND_MOBS);
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);

   public MineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public MineBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.OWNABLE_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.targetingMode, this.ignoreOwner};
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[0];
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   public TargetingMode getTargetingMode() {
      return (TargetingMode)this.targetingMode.get();
   }
}
