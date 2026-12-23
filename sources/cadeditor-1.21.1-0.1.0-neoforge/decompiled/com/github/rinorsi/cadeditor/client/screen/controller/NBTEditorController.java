package com.github.rinorsi.cadeditor.client.screen.controller;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.screen.model.NBTEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.NBTTagModel;
import com.github.rinorsi.cadeditor.client.screen.view.NBTEditorView;
import com.github.rinorsi.cadeditor.common.EditorType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

public class NBTEditorController extends AbstractController<NBTEditorModel, NBTEditorView> implements EditorController<NBTEditorModel, NBTEditorView> {
   public NBTEditorController(NBTEditorModel model, NBTEditorView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      EditorController.super.bind();
      this.view.addOpenEditorButton(() -> this.model.changeEditor(EditorType.STANDARD));
      this.view.addOpenSNBTEditorButton(() -> this.model.changeEditor(EditorType.SNBT));
      this.view.getTagTree().rootItemProperty().bind(this.model.rootTagProperty());
      this.view.getTagTree().focusedElementProperty().addListener(this::updateEnabledButtons);
      this.view.setOnButtonClick(this::onButtonClick);
      this.view.getDoneButton().onAction(this.model::update);
      this.view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
   }

   private void onButtonClick(NBTEditorView.ButtonType target) {
      NBTTagModel tag = this.view.getTagTree().getFocusedElement();
      NBTTagModel parent = tag.getParent();
      switch (target) {
         case BYTE:
         case SHORT:
         case INT:
         case LONG:
         case FLOAT:
         case DOUBLE:
         case BYTE_ARRAY:
         case STRING:
         case LIST:
         case COMPOUND:
         case INT_ARRAY:
         case LONG_ARRAY:
            this.addChildTag(tag, this.createEmptyTag(target.getType()));
            break;
         case MOVE_UP:
            int index0 = parent.getChildren().indexOf(tag);
            Collections.swap(parent.getChildren(), index0, index0 - 1);
            this.updateEnabledButtons(tag);
            break;
         case MOVE_DOWN:
            int index1 = parent.getChildren().indexOf(tag);
            Collections.swap(parent.getChildren(), index1, index1 + 1);
            this.updateEnabledButtons(tag);
            break;
         case ADD:
            switch (tag.getTagType()) {
               case 7:
                  this.addChildTag(tag, (byte)1, "0");
                  return;
               case 8:
               case 10:
               default:
                  return;
               case 9:
                  if (!tag.getChildren().isEmpty()) {
                     this.addChildTag(tag, this.createEmptyTag(tag.getChildren().get(0).getTagType()));
                  }

                  return;
               case 11:
                  this.addChildTag(tag, (byte)3, "0");
                  return;
               case 12:
                  this.addChildTag(tag, (byte)4, "0");
                  return;
            }
         case CUT:
            this.model.setClipboardTag(tag);
            this.removeTag(parent, tag);
            break;
         case DELETE:
            this.removeTag(parent, tag);
            break;
         case COPY:
            this.model.setClipboardTag(tag.createClipboardTag());
            this.updateEnabledButtons(tag);
            break;
         case PASTE:
            NBTTagModel clipboardTag = this.model.getClipboardTag();
            if (clipboardTag.canBuild()) {
               this.addChildTag(tag, clipboardTag.build(), clipboardTag.getName());
            } else {
               this.addChildTag(tag, clipboardTag.getTagType(), clipboardTag.getValue());
            }
      }
   }

   private void updateEnabledButtons(NBTTagModel newVal) {
      this.view.getAddTagButton().setActive(false);
      List<NBTEditorView.ButtonType> buttons = new ArrayList<>();
      NBTTagModel clipboardTag = this.model.getClipboardTag();
      if (newVal != null) {
         switch (newVal.getTagType()) {
            case 7:
               if (clipboardTag != null && !clipboardTag.canBuild() && clipboardTag.getTagType() == 1) {
                  buttons.add(NBTEditorView.ButtonType.PASTE);
               }

               buttons.add(NBTEditorView.ButtonType.ADD);
            case 8:
            default:
               break;
            case 9:
               if (newVal.getChildren().isEmpty()) {
                  buttons.add(NBTEditorView.ButtonType.ADD);
                  if (clipboardTag != null && clipboardTag.canBuild()) {
                     buttons.add(NBTEditorView.ButtonType.PASTE);
                  }
               } else {
                  buttons.add(NBTEditorView.ButtonType.ADD);
                  if (clipboardTag != null && clipboardTag.canBuild() && clipboardTag.getTagType() == newVal.getChildren().get(0).getTagType()) {
                     buttons.add(NBTEditorView.ButtonType.PASTE);
                  }
               }
               break;
            case 10:
               buttons.add(NBTEditorView.ButtonType.ADD);
               if (clipboardTag != null && clipboardTag.canBuild()) {
                  buttons.add(NBTEditorView.ButtonType.PASTE);
               }
               break;
            case 11:
               if (clipboardTag != null && !clipboardTag.canBuild() && clipboardTag.getTagType() == 3) {
                  buttons.add(NBTEditorView.ButtonType.PASTE);
               }

               buttons.add(NBTEditorView.ButtonType.ADD);
               break;
            case 12:
               if (clipboardTag != null && !clipboardTag.canBuild() && clipboardTag.getTagType() == 4) {
                  buttons.add(NBTEditorView.ButtonType.PASTE);
               }

               buttons.add(NBTEditorView.ButtonType.ADD);
         }

         if (newVal.getParent() != null) {
            NBTTagModel parent = newVal.getParent();
            if (parent.getChildren().indexOf(newVal) != 0) {
               buttons.add(NBTEditorView.ButtonType.MOVE_UP);
            }

            if (parent.getChildren().indexOf(newVal) != parent.getChildren().size() - 1) {
               buttons.add(NBTEditorView.ButtonType.MOVE_DOWN);
            }

            buttons.add(NBTEditorView.ButtonType.DELETE);
            buttons.add(NBTEditorView.ButtonType.CUT);
         }

         buttons.add(NBTEditorView.ButtonType.COPY);
      }

      this.view.getEnabledButtons().setAll(buttons);
   }

   private void removeTag(NBTTagModel parent, NBTTagModel tag) {
      parent.getChildren().remove(tag);
      this.view.getTagTree().setFocusedElement(null);
   }

   private void addChildTag(NBTTagModel parent, Tag newTag) {
      this.addChildTag(parent, newTag, "");
   }

   private void addChildTag(NBTTagModel parent, Tag newTag, String name) {
      this.addChildTag(parent, new NBTTagModel(parent.getContext(), newTag, parent, parent.getTagType() != 9 ? name : null, null));
   }

   private void addChildTag(NBTTagModel parent, byte target, String value) {
      this.addChildTag(parent, new NBTTagModel(parent.getContext(), target, parent, value));
   }

   private void addChildTag(NBTTagModel parent, NBTTagModel tag) {
      parent.getChildren().add(tag);
      parent.setExpanded(true);
      this.view.getTagTree().setScrollTo(tag);
      this.view.getTagTree().setFocusedElement(tag);
   }

   private Tag createEmptyTag(byte type) {
      return (Tag)(switch (type) {
         case 1 -> ByteTag.ZERO;
         case 2 -> ShortTag.valueOf((short)0);
         case 3 -> IntTag.valueOf(0);
         case 4 -> LongTag.valueOf(0L);
         case 5 -> FloatTag.ZERO;
         case 6 -> DoubleTag.ZERO;
         case 7 -> new ByteArrayTag(new byte[0]);
         case 8 -> StringTag.valueOf("");
         case 9 -> new ListTag();
         case 10 -> new CompoundTag();
         case 11 -> new IntArrayTag(new int[0]);
         case 12 -> new LongArrayTag(new long[0]);
         default -> null;
      });
   }
}
