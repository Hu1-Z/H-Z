package com.moulberry.axiom.clipboard;

import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.world_modification.undo.AdditionalUndoOperation;
import net.minecraft.class_2338;

public interface SelectionHistoryElement extends AdditionalUndoOperation {
   SelectionHistoryElement.Empty EMPTY = new SelectionHistoryElement.Empty();

   void applyToSelection();

   @Override
   default void perform() {
      this.applyToSelection();
   }

   record AABB(class_2338 min, class_2338 max) implements SelectionHistoryElement {
      @Override
      public void applyToSelection() {
         Selection.clearSelectionNoHistory();
         Selection.addAABBWithHistory(this.min, this.max, false);
      }
   }

   class Empty implements SelectionHistoryElement {
      @Override
      public void applyToSelection() {
         Selection.clearSelectionNoHistory();
      }
   }

   record Set(PositionSet blocks) implements SelectionHistoryElement {
      @Override
      public void applyToSelection() {
         Selection.clearSelectionNoHistory();
         Selection.modifyWithHistory(region -> {
            region.addAll(this.blocks);
            return region;
         }, false);
      }
   }
}
