package com.github.rinorsi.cadeditor.client.screen.controller.entry.vault;

import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.context.EntityEditorContext;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.vault.VaultEntityEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.vault.VaultEntityEntryView;
import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class VaultEntityEntryController extends EntryController<VaultEntityEntryModel, VaultEntityEntryView> {
   public VaultEntityEntryController(VaultEntityEntryModel model, VaultEntityEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getImageView().setTextureId(this.getEntityIconTexture());
      this.view.getLabel().labelProperty().bind(this.model.entityProperty().map(Entity::getName));
      this.view.getButtonBox().getChildren().remove(this.view.getResetButton());
      this.view.getOpenEditorButton().onAction(() -> this.openEditor(EditorType.STANDARD));
      this.view.getOpenNBTEditorButton().onAction(() -> this.openEditor(EditorType.NBT));
      this.view.getOpenSNBTEditorButton().onAction(() -> this.openEditor(EditorType.SNBT));
   }

   private void openEditor(EditorType editorType) {
      ModScreenHandler.openEditor(editorType, new EntityEditorContext(this.model.getData(), null, false, context -> this.model.setData(context.getTag())));
   }

   private ResourceLocation getEntityIconTexture() {
      ResourceLocation entityTexture = Minecraft.getInstance()
         .getEntityRenderDispatcher()
         .getRenderer(this.model.getEntity())
         .getTextureLocation(this.model.getEntity());
      return ResourceLocation.fromNamespaceAndPath(entityTexture.getNamespace(), entityTexture.getPath().replace("/entity/", "/entity_icon/"));
   }
}
