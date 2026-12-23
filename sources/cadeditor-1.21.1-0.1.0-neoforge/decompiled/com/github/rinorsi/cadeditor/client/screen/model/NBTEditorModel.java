package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.rinorsi.cadeditor.client.context.EditorContext;
import net.minecraft.nbt.CompoundTag;

public class NBTEditorModel implements EditorModel {
   private final EditorContext<?> context;
   private final ObjectProperty<NBTTagModel> rootTagProperty;
   private final ObjectProperty<NBTTagModel> clipboardTagProperty = ObjectProperty.create();
   private final ObservableBooleanValue validProperty;

   public NBTEditorModel(EditorContext<?> context) {
      this.context = context;
      this.rootTagProperty = ObjectProperty.create(new NBTTagModel(this.getContext(), this.getContext().getTag()));
      this.validProperty = this.rootTagProperty().mapToObservableBoolean(NBTTagModel::validProperty);
   }

   public NBTTagModel getRootTag() {
      return this.rootTagProperty().getValue();
   }

   public ObjectProperty<NBTTagModel> rootTagProperty() {
      return this.rootTagProperty;
   }

   public void setRootTag(NBTTagModel value) {
      this.rootTagProperty().setValue(value);
   }

   public NBTTagModel getClipboardTag() {
      return this.clipboardTagProperty().getValue();
   }

   public ObjectProperty<NBTTagModel> clipboardTagProperty() {
      return this.clipboardTagProperty;
   }

   public void setClipboardTag(NBTTagModel value) {
      this.clipboardTagProperty().setValue(value);
   }

   @Override
   public void apply() {
      this.getContext().setTag((CompoundTag)this.getRootTag().build());
   }

   @Override
   public EditorContext<?> getContext() {
      return this.context;
   }

   @Override
   public ObservableBooleanValue validProperty() {
      return this.validProperty;
   }
}
