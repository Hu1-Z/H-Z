package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.event.ObservableValueChangeListener;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.FoodComponentState;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ItemSelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;

public class FoodUsingConvertsToEntryModel extends ItemSelectionEntryModel {
   private final ObjectProperty<ItemStack> previewStackProperty;
   private final FoodComponentState state;

   public static FoodUsingConvertsToEntryModel create(CategoryModel category, FoodComponentState state) {
      FoodUsingConvertsToEntryModel model = new FoodUsingConvertsToEntryModel(category, state);
      model.initialize();
      return model;
   }

   private FoodUsingConvertsToEntryModel(CategoryModel category, FoodComponentState state) {
      super(category, ModTexts.gui("using_converts_to"), state.getUsingConvertsToId(), state::setUsingConvertsToId);
      this.state = state;
      this.previewStackProperty = ObjectProperty.create(ItemStack.EMPTY);
   }

   private void initialize() {
      this.valueProperty().addListener(new FoodUsingConvertsToEntryModel.UsingConvertsToListener(this.state, this.previewStackProperty));
      this.refreshPreviewFromState();
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.FOOD_USING_CONVERTS_TO;
   }

   public ObjectProperty<ItemStack> previewStackProperty() {
      return this.previewStackProperty;
   }

   public ItemStack getPreviewStack() {
      return this.previewStackProperty().getValue();
   }

   public void refreshPreviewFromState() {
      updatePreviewFromState(this.state, this.previewStackProperty);
   }

   public Optional<ItemStack> getEditableStack() {
      return this.state.getUsingConvertsToEditorStack();
   }

   public void useStack(ItemStack stack) {
      this.state.useCustomUsingConvertsTo(stack);
      if (!Optional.ofNullable(this.getValue()).orElse("").equals(this.state.getUsingConvertsToId())) {
         this.setValue(this.state.getUsingConvertsToId());
      } else {
         this.refreshPreviewFromState();
      }
   }

   public void clearStack() {
      this.state.useCustomUsingConvertsTo(ItemStack.EMPTY);
      this.setValue(this.state.getUsingConvertsToId());
   }

   private static void updatePreviewFromState(FoodComponentState state, ObjectProperty<ItemStack> previewProperty) {
      ItemStack stack = state.getUsingConvertsToPreview().<ItemStack>map(ItemStack::copy).orElse(ItemStack.EMPTY);
      previewProperty.setValue(stack);
   }

   private static final class UsingConvertsToListener implements ObservableValueChangeListener<String> {
      private final FoodComponentState state;
      private final ObjectProperty<ItemStack> previewProperty;

      private UsingConvertsToListener(FoodComponentState state, ObjectProperty<ItemStack> previewProperty) {
         this.state = state;
         this.previewProperty = previewProperty;
      }

      public void onValueChange(String oldValue, String newValue) {
         this.state.setUsingConvertsToId(newValue);
         FoodUsingConvertsToEntryModel.updatePreviewFromState(this.state, this.previewProperty);
      }
   }
}
