package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.mines.ClaymoreBlock;
import net.geforcemods.securitycraft.inventory.InsertOnlyInvWrapper;
import net.geforcemods.securitycraft.inventory.LensContainer;
import net.geforcemods.securitycraft.inventory.SingleLensMenu;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.TargetingMode;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public class ClaymoreBlockEntity
   extends CustomizableBlockEntity
   implements ITickingBlockEntity,
   MenuProvider,
   ContainerListener,
   SingleLensMenu.SingleLensContainer {
   private Option.IntOption range = new Option.IntOption("range", 5, 1, 10, 1);
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private Option.TargetingModeOption targetingMode = new Option.TargetingModeOption(TargetingMode.PLAYERS_AND_MOBS);
   private Option.RespectInvisibilityOption respectInvisibility = new Option.RespectInvisibilityOption();
   private LensContainer lens = new LensContainer(1);
   private int cooldown = -1;

   public ClaymoreBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.CLAYMORE_BLOCK_ENTITY.get(), pos, state);
      this.lens.addListener(this);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (!(Boolean)state.getValue(ClaymoreBlock.DEACTIVATED)) {
         if (this.cooldown > 0) {
            this.cooldown--;
         } else if (this.cooldown == 0) {
            ((ClaymoreBlock)state.getBlock()).explode(level, pos);
         } else {
            TargetingMode mode = this.getTargetingMode();
            Direction dir = (Direction)state.getValue(ClaymoreBlock.FACING);

            AABB area = switch (dir) {
               case NORTH -> new AABB(pos).contract(0.0, 0.0, ((Integer)this.range.get()).intValue());
               case SOUTH -> new AABB(pos).contract(0.0, 0.0, -(Integer)this.range.get());
               case EAST -> new AABB(pos).contract(-(Integer)this.range.get(), 0.0, 0.0);
               case WEST -> new AABB(pos).contract(((Integer)this.range.get()).intValue(), 0.0, 0.0);
               default -> new AABB(pos);
            };
            level.getEntitiesOfClass(LivingEntity.class, area, e -> mode.canAttackEntity(e, this, this.respectInvisibility::isConsideredInvisible))
               .stream()
               .findFirst()
               .ifPresent(
                  e -> {
                     this.cooldown = 20;
                     level.playSound(
                        null,
                        BlockPos.containing(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5),
                        SoundEvents.LEVER_CLICK,
                        SoundSource.BLOCKS,
                        0.3F,
                        0.6F
                     );
                  }
               );
         }
      }
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      tag.putInt("cooldown", this.cooldown);
      tag.put("lens", this.lens.createTag(lookupProvider));
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.cooldown = tag.getInt("cooldown");
      this.lens.fromTag(tag.getList("lens", 10), lookupProvider);
   }

   public static IItemHandler getCapability(ClaymoreBlockEntity be, Direction side) {
      return BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? new InvWrapper(be.lens) : new InsertOnlyInvWrapper(be.lens);
   }

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
      super.writeClientSideData(menu, buffer);
      buffer.writeBlockPos(this.worldPosition);
   }

   public void containerChanged(Container container) {
      if (this.level != null) {
         this.setChanged();
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
      }
   }

   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return new SingleLensMenu(id, this.level, this.worldPosition, inventory);
   }

   public Component getDisplayName() {
      return super.getDisplayName();
   }

   @Override
   public Container getLensContainer() {
      return this.lens;
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.range, this.ignoreOwner, this.targetingMode, this.respectInvisibility};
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
