package com.github.rinorsi.cadeditor.client.screen.controller.selection.element;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.SelectableListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.selection.element.ListSelectionElementView;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

public class ListSelectionElementController<M extends ListSelectionElementModel, V extends ListSelectionElementView> extends AbstractController<M, V> {
   private Component fullDisplayName;

   public ListSelectionElementController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      this.fullDisplayName = this.model.getDisplayName();
      this.view.getNameLabel().getTooltip().setAll(this.fullDisplayName.copy());
      this.view.getRoot().widthProperty().addListener(newValue -> this.updateDisplayName());
      this.updateDisplayName();
      this.view.getIdLabel().setLabel(GuapiHelper.text(this.model.getId().toString()).withStyle(ChatFormatting.ITALIC));
      if (this.model instanceof SelectableListSelectionElementModel selectable) {
         this.view.enableSelection();
         this.view.getSelectionCheckBox().checkedProperty().bindBidirectional(selectable.selectedProperty());
         this.updateDisplayName();
      }
   }

   private void updateDisplayName() {
      this.view.getNameLabel().setLabel(this.truncateDisplayName(this.fullDisplayName));
   }

   private Component truncateDisplayName(Component component) {
      if (component == null) {
         return Component.empty();
      }

      int maxWidth = this.computeAvailableWidth();
      if (maxWidth <= 0) {
         return Component.empty();
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.font != null) {
         Font font = minecraft.font;
         if (font.width(component) <= maxWidth) {
            return component.copy();
         }

         String ellipsis = "...";
         int ellipsisWidth = font.width(ellipsis);
         int availableWidth = Math.max(0, maxWidth - ellipsisWidth);
         String trimmed = font.plainSubstrByWidth(component.getString(), availableWidth);

         while (!trimmed.isEmpty() && font.width(trimmed) > availableWidth) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
         }

         return trimmed.isEmpty()
            ? Component.literal(ellipsis).withStyle(component.getStyle())
            : Component.literal(trimmed).withStyle(component.getStyle()).append(Component.literal(ellipsis).withStyle(component.getStyle()));
      } else {
         return component.copy();
      }
   }

   private int computeAvailableWidth() {
      int width = this.view.getRoot().getWidth() - this.view.getRoot().getPadding().getHorizontal();
      if (this.view.getSelectionCheckBox() != null) {
         width -= this.view.getSelectionCheckBox().getWidth() + this.view.getRoot().getSpacing();
      }

      return Math.max(width, 0);
   }
}
