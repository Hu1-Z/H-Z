package com.railwayteam.railways.content.conductor.toolbox;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.registry.CRContainerTypes;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxMenu;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.animatedContainer.AnimatedContainerBehaviour;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

public class MountedToolboxContainer extends ToolboxMenu {
   private ConductorEntity conductor;

   public MountedToolboxContainer(MenuType<?> type, int id, Inventory inv, RegistryFriendlyByteBuf extraData) {
      super(type, id, inv, extraData);
   }

   public MountedToolboxContainer(MenuType<?> type, int id, Inventory inv, MountedToolbox toolbox) {
      super(type, id, inv, toolbox);
      ((AnimatedContainerBehaviour)BlockEntityBehaviour.get(toolbox, AnimatedContainerBehaviour.TYPE)).startOpen(this.player);
   }

   public static MountedToolboxContainer create(int id, Inventory inv, MountedToolbox toolbox) {
      return new MountedToolboxContainer((MenuType<?>)CRContainerTypes.MOUNTED_TOOLBOX.get(), id, inv, toolbox);
   }

   protected void init(Inventory inv, ToolboxBlockEntity contentHolderIn) {
      super.init(inv, contentHolderIn);
      this.conductor = ((MountedToolbox)contentHolderIn).parent;
   }

   protected ToolboxBlockEntity createOnClient(RegistryFriendlyByteBuf extraData) {
      int conductorId = extraData.readVarInt();
      ClientLevel world = Minecraft.getInstance().level;
      if (world.getEntity(conductorId) instanceof ConductorEntity conductor) {
         MountedToolbox toolbox = conductor.getOrCreateToolboxHolder();
         toolbox.read(extraData.readNbt(), world.registryAccess(), true);
         return toolbox;
      } else {
         Railways.LOGGER.error("Conductor with ID not found: " + conductorId);
         return null;
      }
   }

   public boolean stillValid(Player player) {
      return player.distanceToSqr(this.conductor) < 64.0;
   }
}
