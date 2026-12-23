package com.github.rinorsi.cadeditor.client.screen.view;

import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.node.TexturedToggleButton;
import com.github.franckyi.guapi.api.node.Toggle;
import com.github.franckyi.guapi.api.node.TreeView;
import com.github.franckyi.guapi.api.node.VBox;
import com.github.franckyi.guapi.api.node.builder.TexturedButtonBuilder;
import com.github.franckyi.guapi.api.node.builder.TexturedToggleButtonBuilder;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.model.NBTTagModel;
import com.github.rinorsi.cadeditor.client.screen.mvc.NBTTagMVC;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class NBTEditorView extends ScreenView {
   private VBox main;
   private TreeView<NBTTagModel> tagTree;
   private HBox addButtons;
   private TexturedButton addByteButton;
   private TexturedButton addShortButton;
   private TexturedButton addIntButton;
   private TexturedButton addLongButton;
   private TexturedButton addFloatButton;
   private TexturedButton addDoubleButton;
   private TexturedButton addByteArrayButton;
   private TexturedButton addStringButton;
   private TexturedButton addListButton;
   private TexturedButton addCompoundButton;
   private TexturedButton addIntArrayButton;
   private TexturedButton addLongArrayButton;
   private TexturedButton moveUpButton;
   private TexturedButton moveDownButton;
   private TexturedButton deleteButton;
   private TexturedButton cutButton;
   private TexturedButton copyButton;
   private TexturedButton pasteButton;
   private TexturedToggleButton addButton;
   private final ObservableList<NBTEditorView.ButtonType> visibleButtons = ObservableList.create();
   private Consumer<NBTEditorView.ButtonType> onButtonClick = b -> {};

   @Override
   public void build() {
      super.build();
      this.addButtons = GuapiHelper.hBox(addBox -> {
         addBox.add(this.addByteButton = this.createAddTagButton(NBTEditorView.ButtonType.BYTE, "blue", "Byte"));
         addBox.add(this.addShortButton = this.createAddTagButton(NBTEditorView.ButtonType.SHORT, "green", "Short"));
         addBox.add(this.addIntButton = this.createAddTagButton(NBTEditorView.ButtonType.INT, "aqua", "Int"));
         addBox.add(this.addLongButton = this.createAddTagButton(NBTEditorView.ButtonType.LONG, "red", "Long"));
         addBox.add(this.addFloatButton = this.createAddTagButton(NBTEditorView.ButtonType.FLOAT, "light_purple", "Float"));
         addBox.add(this.addDoubleButton = this.createAddTagButton(NBTEditorView.ButtonType.DOUBLE, "yellow", "Double"));
         addBox.add(this.addByteArrayButton = this.createAddTagButton(NBTEditorView.ButtonType.BYTE_ARRAY, "blue", "Byte Array"));
         addBox.add(this.addStringButton = this.createAddTagButton(NBTEditorView.ButtonType.STRING, "gray", "String"));
         addBox.add(this.addListButton = this.createAddTagButton(NBTEditorView.ButtonType.LIST, "green", "List"));
         addBox.add(this.addCompoundButton = this.createAddTagButton(NBTEditorView.ButtonType.COMPOUND, "light_purple", "Compound"));
         addBox.add(this.addIntArrayButton = this.createAddTagButton(NBTEditorView.ButtonType.INT_ARRAY, "aqua", "Int Array"));
         addBox.add(this.addLongArrayButton = this.createAddTagButton(NBTEditorView.ButtonType.LONG_ARRAY, "red", "Long Array"));
         addBox.spacing(2);
      });
      this.getEnabledButtons().addListener(this::updateEnabledButtons);
      this.addButton.activeProperty().addListener(this::updateVisibleButtons);
   }

   private void updateVisibleButtons(boolean showButtons) {
      if (showButtons) {
         this.main.getChildren().add(1, this.addButtons);
      } else {
         this.main.getChildren().remove(this.addButtons);
      }
   }

   @Override
   protected MutableComponent getHeaderLabelText() {
      return ModTexts.editorTitle(ModTexts.gui("raw_data_tree"));
   }

   @Override
   protected Node createMain() {
      return this.main = (VBox)super.createMain();
   }

   @Override
   protected Node createButtonBar() {
      Node res = super.createButtonBar();
      this.buttonBarLeft.getChildren().addAll(GuapiHelper.hBox(base -> {
         base.add(this.moveUpButton = this.createButtonFromType(NBTEditorView.ButtonType.MOVE_UP).disable());
         base.add(this.moveDownButton = this.createButtonFromType(NBTEditorView.ButtonType.MOVE_DOWN).disable());
         base.add(this.addButton = this.createToggleButtonFromType(NBTEditorView.ButtonType.ADD).disable());
         base.add(this.deleteButton = this.createButtonFromType(NBTEditorView.ButtonType.DELETE).disable());
         base.spacing(2);
      }), GuapiHelper.hBox(copyBox -> {
         copyBox.add(this.cutButton = this.createButtonFromType(NBTEditorView.ButtonType.CUT).disable());
         copyBox.add(this.copyButton = this.createButtonFromType(NBTEditorView.ButtonType.COPY).disable());
         copyBox.add(this.pasteButton = this.createButtonFromType(NBTEditorView.ButtonType.PASTE).disable());
         copyBox.spacing(2);
      }), GuapiHelper.hBox(expand -> {
         expand.add(this.createButton(ModTextures.COLLAPSE, ModTexts.COLLAPSE).action(this::collapseAll));
         expand.add(this.createButton(ModTextures.EXPAND, ModTexts.EXPAND).action(this::expandAll));
         expand.spacing(2);
      }), this.createButton(ModTextures.SCROLL_FOCUSED, ModTexts.SCROLL_FOCUSED).action(() -> this.tagTree.setScrollTo(this.getTagTree().getFocusedElement())));
      return res;
   }

   @Override
   protected Node createEditor() {
      return this.tagTree = GuapiHelper.treeView(NBTTagModel.class)
         .showRoot()
         .itemHeight(20)
         .childrenFocusable()
         .padding(5)
         .renderer(item -> GuapiHelper.mvc(NBTTagMVC.INSTANCE, item));
   }

   private void expandAll() {
      this.getTagTree().getRoot().flattened().forEach(tagModel -> tagModel.setExpanded(true));
      this.getTagTree().getRoot().setChildrenChanged(true);
   }

   private void collapseAll() {
      this.getTagTree().getRoot().flattened().forEach(tagModel -> tagModel.setExpanded(false));
      this.getTagTree().getRoot().setChildrenChanged(true);
   }

   public TreeView<NBTTagModel> getTagTree() {
      return this.tagTree;
   }

   public ObservableList<NBTEditorView.ButtonType> getEnabledButtons() {
      return this.visibleButtons;
   }

   public void setOnButtonClick(Consumer<NBTEditorView.ButtonType> action) {
      this.onButtonClick = action;
   }

   public Toggle getAddTagButton() {
      return this.addButton;
   }

   private TexturedButtonBuilder createButtonFromType(NBTEditorView.ButtonType type) {
      return this.createButtonFromType(type, type.getText());
   }

   private TexturedButtonBuilder createButtonFromType(NBTEditorView.ButtonType type, MutableComponent tooltipText) {
      return this.createButton(type.getTextureId(), tooltipText).action(() -> this.onButtonClick.accept(type));
   }

   private TexturedToggleButtonBuilder createToggleButtonFromType(NBTEditorView.ButtonType type) {
      return GuapiHelper.texturedToggleButton(type.getTextureId(), 16, 16, false).tooltip(type.getText()).action(() -> this.onButtonClick.accept(type));
   }

   private TexturedButtonBuilder createAddTagButton(NBTEditorView.ButtonType type, String color, String with) {
      return this.createButtonFromType(type, ModTexts.addTag(color, with));
   }

   private void updateEnabledButtons() {
      for (NBTEditorView.ButtonType type : NBTEditorView.ButtonType.CAN_DISABLE) {
         this.getButton(type).setDisable(!this.getEnabledButtons().contains(type));
      }
   }

   private TexturedButton getButton(NBTEditorView.ButtonType buttonType) {
      return switch (buttonType) {
         case BYTE -> this.addByteButton;
         case SHORT -> this.addShortButton;
         case INT -> this.addIntButton;
         case LONG -> this.addLongButton;
         case FLOAT -> this.addFloatButton;
         case DOUBLE -> this.addDoubleButton;
         case BYTE_ARRAY -> this.addByteArrayButton;
         case STRING -> this.addStringButton;
         case LIST -> this.addListButton;
         case COMPOUND -> this.addCompoundButton;
         case INT_ARRAY -> this.addIntArrayButton;
         case LONG_ARRAY -> this.addLongArrayButton;
         case MOVE_UP -> this.moveUpButton;
         case MOVE_DOWN -> this.moveDownButton;
         case ADD -> this.addButton;
         case DELETE -> this.deleteButton;
         case CUT -> this.cutButton;
         case COPY -> this.copyButton;
         case PASTE -> this.pasteButton;
      };
   }

   public enum ButtonType {
      BYTE(ModTextures.BYTE_TAG_ADD, 1),
      SHORT(ModTextures.SHORT_TAG_ADD, 2),
      INT(ModTextures.INT_TAG_ADD, 3),
      LONG(ModTextures.LONG_TAG_ADD, 4),
      FLOAT(ModTextures.FLOAT_TAG_ADD, 5),
      DOUBLE(ModTextures.DOUBLE_TAG_ADD, 6),
      BYTE_ARRAY(ModTextures.BYTE_ARRAY_TAG_ADD, 7),
      STRING(ModTextures.STRING_TAG_ADD, 8),
      LIST(ModTextures.LIST_TAG_ADD, 9),
      COMPOUND(ModTextures.COMPOUND_TAG_ADD, 10),
      INT_ARRAY(ModTextures.INT_ARRAY_TAG_ADD, 11),
      LONG_ARRAY(ModTextures.LONG_ARRAY_TAG_ADD, 12),
      MOVE_UP(ModTextures.MOVE_UP, ModTexts.MOVE_UP),
      MOVE_DOWN(ModTextures.MOVE_DOWN, ModTexts.MOVE_DOWN),
      ADD(ModTextures.ADD, ModTexts.ADD),
      DELETE(ModTextures.REMOVE, ModTexts.REMOVE),
      CUT(ModTextures.CUT, ModTexts.CUT),
      COPY(ModTextures.COPY, ModTexts.COPY),
      PASTE(ModTextures.PASTE, ModTexts.PASTE);

      public static final NBTEditorView.ButtonType[] CAN_DISABLE = new NBTEditorView.ButtonType[]{MOVE_UP, MOVE_DOWN, ADD, DELETE, CUT, COPY, PASTE};
      private final ResourceLocation textureId;
      private final byte type;
      private final MutableComponent text;

      ButtonType(ResourceLocation textureId, int type, MutableComponent text) {
         this.textureId = textureId;
         this.type = (byte)type;
         this.text = text;
      }

      ButtonType(ResourceLocation textureId, int type) {
         this(textureId, type, null);
      }

      ButtonType(ResourceLocation textureId, MutableComponent text) {
         this(textureId, -1, text);
      }

      public byte getType() {
         return this.type;
      }

      public ResourceLocation getTextureId() {
         return this.textureId;
      }

      public MutableComponent getText() {
         return this.text;
      }
   }
}
