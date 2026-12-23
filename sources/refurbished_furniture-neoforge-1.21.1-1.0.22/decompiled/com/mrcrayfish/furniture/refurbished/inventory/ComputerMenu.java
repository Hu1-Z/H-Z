package com.mrcrayfish.furniture.refurbished.inventory;

import com.mrcrayfish.framework.api.menu.IMenuData;
import com.mrcrayfish.furniture.refurbished.blockentity.IComputer;
import com.mrcrayfish.furniture.refurbished.client.ClientComputer;
import com.mrcrayfish.furniture.refurbished.core.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class ComputerMenu extends SimpleContainerMenu implements IElectricityMenu {
   private final ContainerData data;
   private final IComputer computer;
   private ContainerListener changeListener;

   public ComputerMenu(int windowId, Inventory playerInventory, ComputerMenu.CustomData data) {
      this(windowId, playerInventory, new SimpleContainerData(4), new ClientComputer(data.pos(), playerInventory.player));
   }

   public ComputerMenu(int windowId, Inventory playerInventory, ContainerData data, IComputer computer) {
      super((MenuType<?>)ModMenuTypes.COMPUTER.get(), windowId, new SimpleContainer(0));
      checkContainerDataCount(data, 4);
      this.data = data;
      this.computer = computer;
      this.addDataSlots(data);
      computer.setUser(playerInventory.player);
   }

   public IComputer getComputer() {
      return this.computer;
   }

   public void setChangeListener(ContainerListener changeListener) {
      this.changeListener = changeListener;
   }

   @Override
   public void removed(Player player) {
      super.removed(player);
      this.computer.setUser(null);
   }

   @Override
   public boolean stillValid(Player player) {
      return this.computer.isValid(player);
   }

   public ItemStack quickMoveStack(Player player, int slotIndex) {
      return ItemStack.EMPTY;
   }

   public void setData(int dataIndex, int dataValue) {
      boolean changed = this.data.get(dataIndex) != dataValue;
      super.setData(dataIndex, dataValue);
      if (changed && this.changeListener != null) {
         this.changeListener.dataChanged(this, dataIndex, dataValue);
      }
   }

   public boolean getPowerState() {
      return (this.data.get(1) & 15) > 0;
   }

   public void setProgramData(long data) {
      this.data.set(2, (int)(data >> 32));
      this.data.set(3, (int)data);
   }

   public long getProgramData() {
      int programData1 = this.data.get(2);
      int programData2 = this.data.get(3);
      return (long)programData1 << 32 | programData2 & 4294967295L;
   }

   @Override
   public boolean isPowered() {
      return this.data.get(0) != 0;
   }

   public record CustomData(BlockPos pos) implements IMenuData<ComputerMenu.CustomData> {
      public static final StreamCodec<RegistryFriendlyByteBuf, ComputerMenu.CustomData> STREAM_CODEC = StreamCodec.composite(
         BlockPos.STREAM_CODEC, ComputerMenu.CustomData::pos, ComputerMenu.CustomData::new
      );

      public StreamCodec<RegistryFriendlyByteBuf, ComputerMenu.CustomData> codec() {
         return STREAM_CODEC;
      }
   }
}
