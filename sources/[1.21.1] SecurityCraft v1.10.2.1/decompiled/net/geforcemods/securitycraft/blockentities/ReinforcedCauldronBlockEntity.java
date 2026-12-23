package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedCauldronBlockEntity extends CustomizableBlockEntity {
   private final Option.BooleanOption isPublic = new Option.BooleanOption("isPublic", false);

   public ReinforcedCauldronBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.REINFORCED_CAULDRON_BLOCK_ENTITY.get(), pos, state);
   }

   public boolean isAllowedToInteract(Player player) {
      return (Boolean)this.isPublic.get() || this.isOwnedBy(player) || this.isAllowed(player);
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.isPublic};
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST};
   }
}
