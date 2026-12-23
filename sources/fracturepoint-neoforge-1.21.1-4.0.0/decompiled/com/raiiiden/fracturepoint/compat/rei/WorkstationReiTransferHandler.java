package com.raiiiden.fracturepoint.compat.rei;

import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationMenu;
import java.util.ArrayList;
import java.util.List;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandler.ApplicabilityResult;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandler.Context;
import me.shedaniel.rei.api.client.registry.transfer.simple.SimpleTransferHandler;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.transfer.info.stack.SlotAccessor;
import net.minecraft.client.player.LocalPlayer;

public class WorkstationReiTransferHandler implements SimpleTransferHandler {
   private final WorkstationBlock.WorkstationKind kind;
   private final CategoryIdentifier<WorkstationReiDisplay> category;

   public WorkstationReiTransferHandler(WorkstationBlock.WorkstationKind kind, CategoryIdentifier<WorkstationReiDisplay> category) {
      this.kind = kind;
      this.category = category;
   }

   public ApplicabilityResult checkApplicable(Context context) {
      return context.getContainerScreen() != null
            && context.getMenu() instanceof WorkstationMenu menu
            && menu.getKind() == this.kind
            && context.getDisplay() != null
            && this.category.equals(context.getDisplay().getCategoryIdentifier())
         ? ApplicabilityResult.createApplicable()
         : ApplicabilityResult.createNotApplicable();
   }

   public Iterable<SlotAccessor> getInputSlots(Context context) {
      List<SlotAccessor> slots = new ArrayList<>(this.kind.inputSlots());

      for (int i = 0; i < this.kind.inputSlots(); i++) {
         slots.add(SlotAccessor.fromSlot(context.getMenu().getSlot(i)));
      }

      return slots;
   }

   public Iterable<SlotAccessor> getInventorySlots(Context context) {
      LocalPlayer player = context.getMinecraft().player;
      if (player == null) {
         return List.of();
      }

      List<SlotAccessor> slots = new ArrayList<>(player.getInventory().items.size());

      for (int i = 0; i < player.getInventory().items.size(); i++) {
         slots.add(SlotAccessor.fromPlayerInventory(player, i));
      }

      return slots;
   }
}
