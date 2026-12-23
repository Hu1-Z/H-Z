package com.github.rinorsi.cadeditor.client.screen.model.entry.vault;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableObjectValue;
import com.github.rinorsi.cadeditor.client.Vault;
import com.github.rinorsi.cadeditor.client.screen.model.category.vault.VaultEntityCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class VaultEntityEntryModel extends EntryModel {
   private final ObjectProperty<CompoundTag> tagProperty;
   private final ObservableObjectValue<Entity> entityProperty;

   public VaultEntityEntryModel(VaultEntityCategoryModel parent, CompoundTag tag) {
      super(parent);
      this.tagProperty = ObjectProperty.create(tag);
      this.entityProperty = this.tagProperty.map(tag1 -> (Entity)EntityType.create(tag1, Minecraft.getInstance().level).orElse(null));
   }

   public CompoundTag getData() {
      return this.tagProperty().getValue();
   }

   public ObjectProperty<CompoundTag> tagProperty() {
      return this.tagProperty;
   }

   public void setData(CompoundTag value) {
      this.tagProperty().setValue(value);
   }

   public Entity getEntity() {
      return this.entityProperty().getValue();
   }

   public ObservableObjectValue<Entity> entityProperty() {
      return this.entityProperty;
   }

   @Override
   public void apply() {
      Vault.getInstance().saveEntity(this.getData());
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.VAULT_ENTITY;
   }
}
