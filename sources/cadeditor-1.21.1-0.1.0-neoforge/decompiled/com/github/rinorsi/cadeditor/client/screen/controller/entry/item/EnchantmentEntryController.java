package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.util.Predicates;
import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.SelectionEntryController;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemEnchantmentsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.EnchantmentEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.EnchantmentEntryView;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

public class EnchantmentEntryController extends SelectionEntryController<EnchantmentEntryModel, EnchantmentEntryView> {
   public EnchantmentEntryController(EnchantmentEntryModel model, EnchantmentEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getPlusButton().onAction(() -> this.model.levelProperty().incr());
      this.view.getMinusButton().onAction(() -> this.model.levelProperty().decr());
      this.view.getLevelField().setValidator(Predicates.range(0, 256));
      this.view.getLevelField().textProperty().addListener(value -> {
         if (this.view.getLevelField().isValid()) {
            int level = Integer.parseInt(value);
            this.model.setLevel(level);
            this.view.getPlusButton().setDisable(level == 255);
            this.view.getMinusButton().setDisable(level == 0);
         } else {
            this.view.getPlusButton().setDisable(true);
            this.view.getMinusButton().setDisable(true);
         }
      });
      this.view.getLevelField().setText(Integer.toString(this.model.getLevel()));
      this.model.levelProperty().addListener(value -> this.view.getLevelField().setText(Integer.toString(value)));
      this.model.validProperty().bind(this.view.getLevelField().validProperty());
      this.model.valueProperty().addListener(this::updatePreview);
      this.updatePreview(this.model.getValue());
   }

   @Override
   protected void openSelectionScreen() {
      ItemEnchantmentsCategoryModel category = (ItemEnchantmentsCategoryModel)this.model.getCategory();
      Set<ResourceLocation> selected = new HashSet<>(category.getExistingEnchantmentIds());
      ResourceLocation currentId = this.parseResourceLocation(this.model.getValue());
      if (currentId != null) {
         selected.add(currentId);
      }

      List<? extends ListSelectionElementModel> items = this.model.getSelectionItems();
      ModScreenHandler.openListSelectionScreen(
         this.model.getSelectionScreenTitle(),
         this.model.getValue().contains(":") ? this.model.getValue() : "minecraft:" + this.model.getValue(),
         items,
         this.model::setValue,
         true,
         ids -> {
            if (!ids.isEmpty()) {
               this.model.setValue(ids.get(0).toString());

               for (int i = 1; i < ids.size(); i++) {
                  category.addEnchantmentEntryIfAbsent(ids.get(i).toString(), this.model.getLevel());
               }
            }
         },
         selected
      );
   }

   private void updatePreview(String value) {
      ResourceLocation id = this.parseResourceLocation(value);
      if (id == null) {
         this.view.setPreviewVisible(false);
      } else {
         ClientCache.findEnchantmentSelectionItem(id).ifPresentOrElse(item -> {
            this.view.getPreviewItemView().setItem(item.getItem());
            this.view.getPreviewLabel().setLabel(GuapiHelper.translated(item.getName()).withStyle(ChatFormatting.GRAY));
            this.view.setPreviewVisible(true);
         }, () -> this.view.setPreviewVisible(false));
      }
   }
}
