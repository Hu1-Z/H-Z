package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.computer.Computer;
import com.mrcrayfish.furniture.refurbished.computer.Program;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.inventory.BuildableContainerData;
import com.mrcrayfish.furniture.refurbished.inventory.ComputerMenu;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageComputerState;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

public class ComputerBlockEntity extends ElectricityModuleBlockEntity implements IComputer {
   public static final int DATA_POWERED = 0;
   public static final int DATA_SYSTEM = 1;
   public static final int DATA_PROGRAM_1 = 2;
   public static final int DATA_PROGRAM_2 = 3;
   protected int systemData;
   protected int programData1;
   protected int programData2;
   protected Program currentProgram;
   @Nullable
   protected Player currentUser;
   protected final ContainerData data = new BuildableContainerData(builder -> {
      builder.add(0, () -> this.isNodePowered() ? 1 : 0, value -> {});
      builder.add(1, () -> this.systemData, value -> {});
      builder.add(2, () -> this.programData1, value -> this.programData1 = value);
      builder.add(3, () -> this.programData2, value -> this.programData2 = value);
   });

   public ComputerBlockEntity(BlockPos pos, BlockState state) {
      this((BlockEntityType<?>)ModBlockEntities.COMPUTER.get(), pos, state);
   }

   public ComputerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   public BlockPos getComputerPos() {
      return this.worldPosition;
   }

   @Override
   public void setUser(@Nullable Player player) {
      this.currentUser = player;
   }

   @Nullable
   @Override
   public Player getUser() {
      if (this.currentUser != null && (!this.currentUser.isAlive() || this.currentUser.isRemoved())) {
         this.currentUser = null;
      }

      return this.currentUser;
   }

   @Nullable
   @Override
   public Program getProgram() {
      return this.currentProgram;
   }

   @Nullable
   @Override
   public ComputerMenu getMenu() {
      Player player = this.getUser();
      return player != null && player.containerMenu instanceof ComputerMenu menu && menu.getComputer() == this ? menu : null;
   }

   @Override
   public boolean isServer() {
      return this.level != null && !this.level.isClientSide();
   }

   @Override
   public boolean isValid(Player player) {
      return this.isNodePowered() && Container.stillValidBlockEntity(this, player) && player.equals(this.getUser());
   }

   @Override
   public boolean isNodePowered() {
      BlockState state = this.getBlockState();
      return state.hasProperty(BlockStateProperties.POWERED) && (Boolean)state.getValue(BlockStateProperties.POWERED);
   }

   @Override
   public void setNodePowered(boolean powered) {
      BlockState state = this.getBlockState();
      if (state.hasProperty(BlockStateProperties.POWERED)) {
         this.level.setBlock(this.worldPosition, (BlockState)state.setValue(BlockStateProperties.POWERED, powered), 3);
      }
   }

   public MenuProvider createMenuProvider() {
      return new SimpleMenuProvider(
         (windowId, playerInventory, player1) -> new ComputerMenu(windowId, playerInventory, this.data, this), Utils.translation("container", "computer")
      );
   }

   public boolean isBeingUsed() {
      return this.currentUser != null
         && this.currentUser.isAlive()
         && this.currentUser.containerMenu instanceof ComputerMenu menu
         && this.currentUser.equals(menu.getComputer().getUser());
   }

   @Override
   public void launchProgram(@Nullable ResourceLocation id) {
      if (id == null) {
         if (this.currentProgram != null) {
            this.currentProgram.onClose(true);
         }

         this.currentProgram = null;
         this.syncStateToCurrentUser();
      } else if (this.currentProgram == null || !this.currentProgram.getId().equals(id)) {
         Computer.get().createProgramInstance(id, this).ifPresent(program -> {
            this.currentProgram = program;
            this.syncStateToCurrentUser();
         });
      }
   }

   public void syncStateToCurrentUser() {
      if (this.getUser() instanceof ServerPlayer player) {
         this.syncStateToPlayer(player);
      }
   }

   public void syncStateToPlayer(Player player) {
      ResourceLocation programId = this.currentProgram != null ? this.currentProgram.getId() : null;
      Network.getPlay().sendToPlayer(() -> (ServerPlayer)player, new MessageComputerState(this.worldPosition, programId));
   }

   private void tickProgram() {
      if (this.currentProgram != null) {
         this.currentProgram.tick();
      }
   }

   @Override
   public void moduleTick(Level level) {
      super.moduleTick(level);
      if (!level.isClientSide) {
         this.tickProgram();
      }
   }

   private void setPowerState(boolean powered) {
      this.systemData |= powered ? 1 : 0;
   }

   private void setStartupTime(int time) {
      this.systemData |= time << 16;
   }
}
