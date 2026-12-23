package com.github.rinorsi.cadeditor.client.screen.mvc;

import com.github.franckyi.guapi.api.mvc.MVC;
import com.github.rinorsi.cadeditor.client.screen.controller.selection.element.ImageListSelectionElementController;
import com.github.rinorsi.cadeditor.client.screen.controller.selection.element.ItemListSelectionElementController;
import com.github.rinorsi.cadeditor.client.screen.controller.selection.element.ListSelectionElementController;
import com.github.rinorsi.cadeditor.client.screen.controller.selection.element.SortedEnchantmentListSelectionElementController;
import com.github.rinorsi.cadeditor.client.screen.controller.selection.element.SpriteListSelectionElementController;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ImageListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ItemListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.SortedEnchantmentListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.SpriteListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.TagListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.selection.element.EnchantmentListSelectionElementView;
import com.github.rinorsi.cadeditor.client.screen.view.selection.element.ImageListSelectionElementView;
import com.github.rinorsi.cadeditor.client.screen.view.selection.element.ItemListSelectionElementView;
import com.github.rinorsi.cadeditor.client.screen.view.selection.element.ListSelectionElementView;
import com.github.rinorsi.cadeditor.client.screen.view.selection.element.SpriteListSelectionElementView;

public final class ListSelectionElementMVC
   implements MVC<ListSelectionElementModel, ListSelectionElementView, ListSelectionElementController<ListSelectionElementModel, ListSelectionElementView>> {
   public static final ListSelectionElementMVC INSTANCE = new ListSelectionElementMVC();

   private ListSelectionElementMVC() {
   }

   public ListSelectionElementView setup(ListSelectionElementModel model) {
      return switch (model.getType()) {
         case DEFAULT -> (ListSelectionElementView)MVC.createViewAndBind(model, ListSelectionElementView::new, ListSelectionElementController::new);
         case ITEM -> (ItemListSelectionElementView)MVC.createViewAndBind(
            (ItemListSelectionElementModel)model, ItemListSelectionElementView::new, ItemListSelectionElementController::new
         );
         case IMAGE -> (ImageListSelectionElementView)MVC.createViewAndBind(
            (ImageListSelectionElementModel)model, ImageListSelectionElementView::new, ImageListSelectionElementController::new
         );
         case SPRITE -> (SpriteListSelectionElementView)MVC.createViewAndBind(
            (SpriteListSelectionElementModel)model, SpriteListSelectionElementView::new, SpriteListSelectionElementController::new
         );
         case ENCHANTMENT -> (EnchantmentListSelectionElementView)MVC.createViewAndBind(
            (SortedEnchantmentListSelectionElementModel)model, EnchantmentListSelectionElementView::new, SortedEnchantmentListSelectionElementController::new
         );
         case TAG -> (ListSelectionElementView)MVC.createViewAndBind(
            (TagListSelectionElementModel)model, ListSelectionElementView::new, ListSelectionElementController::new
         );
      };
   }
}
