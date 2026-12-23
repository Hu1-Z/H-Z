package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import net.minecraft.network.chat.MutableComponent;

public abstract class LabeledEntryModel extends EntryModel {
   private final ObjectProperty<MutableComponent> labelProperty;
   private final IntegerProperty labeledContentWeightProperty;

   protected LabeledEntryModel(CategoryModel category, MutableComponent label) {
      super(category);
      this.labelProperty = ObjectProperty.create(label);
      this.labeledContentWeightProperty = IntegerProperty.create(1);
   }

   public MutableComponent getLabel() {
      return this.labelProperty().getValue();
   }

   public ObjectProperty<MutableComponent> labelProperty() {
      return this.labelProperty;
   }

   public void setLabel(MutableComponent value) {
      this.labelProperty().setValue(value);
   }

   public int getLabelWeight() {
      return this.labeledContentWeightProperty().getValue();
   }

   public IntegerProperty labeledContentWeightProperty() {
      return this.labeledContentWeightProperty;
   }

   public <T extends LabeledEntryModel> T withWeight(int value) {
      this.labeledContentWeightProperty().setValue(value);
      return (T)this;
   }
}
