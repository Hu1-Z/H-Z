package com.github.rinorsi.cadeditor.client.screen.controller.selection.element;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.SortedEnchantmentListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.selection.element.EnchantmentListSelectionElementView;
import net.minecraft.ChatFormatting;

public class SortedEnchantmentListSelectionElementController
   extends ItemListSelectionElementController<SortedEnchantmentListSelectionElementModel, EnchantmentListSelectionElementView> {
   public SortedEnchantmentListSelectionElementController(SortedEnchantmentListSelectionElementModel model, EnchantmentListSelectionElementView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getRoot().getTooltip().clear();
      this.view
         .getRoot()
         .getTooltip()
         .add(GuapiHelper.text(this.model.getId().toString()).withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC}));
      if (!this.model.getCategoryLabel().getString().isEmpty()) {
         this.view.getRoot().getTooltip().add(this.model.getCategoryLabel().copy().withStyle(ChatFormatting.GRAY));
      }
   }
}
