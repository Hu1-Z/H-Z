package com.github.rinorsi.cadeditor.client.screen.controller;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.model.NBTTagModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.StringSuggestionListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.NBTTagView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.network.chat.MutableComponent;

public class NBTTagController extends AbstractController<NBTTagModel, NBTTagView> {
   public NBTTagController(NBTTagModel model, NBTTagView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      this.view.getNameField().textProperty().bindBidirectional(this.model.nameProperty());
      this.view.getValueField().textProperty().bindBidirectional(this.model.valueProperty());
      if (this.model.getName() == null) {
         this.view.getRoot().getChildren().removeAll(this.view.getNameField(), this.view.getSeparator());
         if (this.model.getParent() == null) {
            this.view.getRoot().getChildren().add(GuapiHelper.label(GuapiHelper.text("(root)")));
         } else {
            this.view
               .getRoot()
               .getChildren()
               .add(1, GuapiHelper.label(GuapiHelper.text("(%d)".formatted(this.model.getParent().getChildren().indexOf(this.model)))));
         }
      }

      if (this.model.getValue() == null) {
         this.view.getRoot().getChildren().remove(this.view.getValueField());
         this.view.getRoot().getChildren().remove(this.view.getSuggestionButton());
         this.view.getValueField().getSuggestions().clear();
         this.view.getSuggestionButton().setDisable(true);
         this.view.getSuggestionButton().setVisible(false);
      } else {
         if (!this.view.getRoot().getChildren().contains(this.view.getValueField())) {
            int insertIndex = this.view.getRoot().getChildren().indexOf(this.view.getSuggestionButton());
            if (insertIndex < 0) {
               insertIndex = this.view.getRoot().getChildren().size();
            }

            this.view.getRoot().getChildren().add(insertIndex, this.view.getValueField());
         }

         this.model.validProperty().bind(this.view.getValueField().validProperty());
         this.view.getRoot().getChildren().remove(this.view.getSuggestionButton());
         if (this.model.getTagType() == 8) {
            List<String> suggestions = this.model.getStringSuggestions();
            if (!suggestions.isEmpty()) {
               List<String> distinctSuggestions = suggestions.stream().filter(Objects::nonNull).distinct().toList();
               if (distinctSuggestions.isEmpty()) {
                  this.view.getValueField().getSuggestions().clear();
                  this.view.getSuggestionButton().setDisable(true);
                  this.view.getSuggestionButton().setVisible(false);
               } else {
                  this.view.getValueField().getSuggestions().setAll(distinctSuggestions);
                  TexturedButton suggestionButton = this.view.getSuggestionButton();
                  if (!this.view.getRoot().getChildren().contains(suggestionButton)) {
                     this.view.getRoot().getChildren().add(suggestionButton);
                  }

                  suggestionButton.setDisable(false);
                  suggestionButton.setVisible(true);
                  suggestionButton.getTooltip().setAll(List.of(ModTexts.SEARCH));
                  List<StringSuggestionListSelectionElementModel> items = distinctSuggestions.stream()
                     .map(StringSuggestionListSelectionElementModel::new)
                     .collect(Collectors.toList());
                  Map<String, String> idToValue = new LinkedHashMap<>();
                  items.forEach(item -> idToValue.put(item.getId().toString(), item.getValue()));
                  suggestionButton.onAction(
                     () -> {
                        String currentId = idToValue.entrySet()
                           .stream()
                           .filter(entry -> Objects.equals(entry.getValue(), this.model.getValue()))
                           .map(Entry::getKey)
                           .findFirst()
                           .orElse("");
                        MutableComponent title = this.model.getName() != null ? GuapiHelper.text(this.model.getName()) : GuapiHelper.text("value");
                        ModScreenHandler.openListSelectionScreen(title, currentId, items, selectedId -> {
                           String selectedValue = idToValue.get(selectedId);
                           if (selectedValue != null) {
                              this.view.getValueField().setText(selectedValue);
                           }
                        });
                     }
                  );
               }
            } else {
               this.view.getValueField().getSuggestions().clear();
               this.view.getSuggestionButton().setDisable(true);
               this.view.getSuggestionButton().setVisible(false);
            }
         } else {
            this.view.getValueField().getSuggestions().clear();
            this.view.getSuggestionButton().setDisable(true);
            this.view.getSuggestionButton().setVisible(false);
         }
      }
   }
}
