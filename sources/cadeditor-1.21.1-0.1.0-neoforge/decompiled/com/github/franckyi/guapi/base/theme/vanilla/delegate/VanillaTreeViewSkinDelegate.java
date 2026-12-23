package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.node.TreeView;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class VanillaTreeViewSkinDelegate<E extends TreeView.TreeItem<E>>
   extends AbstractVanillaListNodeSkinDelegate<TreeView<E>, E, VanillaTreeViewSkinDelegate.NodeEntry<E>> {
   public VanillaTreeViewSkinDelegate(TreeView<E> node) {
      super(node);
      node.rootItemProperty().addListener(this::shouldRefreshList);
      node.showRootProperty().addListener(this::shouldRefreshList);
      node.rootItemProperty().mapToObservableBoolean(TreeView.TreeItem::childrenChangedProperty, false).addListener(newVal -> {
         if (newVal) {
            this.shouldRefreshList();
            node.getRoot().setChildrenChanged(false);
         }
      });
   }

   @Override
   protected void createList() {
      if (this.node.rootItemProperty().hasValue()) {
         if (this.node.isShowRoot()) {
            this.addChild(this.node.getRoot(), 0);
         } else {
            for (E child : this.node.getRoot().getChildren()) {
               this.addChild(child, 0);
            }
         }
      }
   }

   private void addChild(E item, int increment) {
      VanillaTreeViewSkinDelegate.NodeEntry<E> entry = new VanillaTreeViewSkinDelegate.NodeEntry<>(this, item, this.node.getRenderer().getView(item), increment);
      this.children().add(entry);
      if (item == this.node.getFocusedElement()) {
         this.setFocused(entry);
      }

      increment++;
      if (item.isExpanded()) {
         for (E child : item.getChildren()) {
            this.addChild(child, increment);
         }
      }
   }

   protected static class NodeEntry<E extends TreeView.TreeItem<E>>
      extends AbstractVanillaListNodeSkinDelegate.NodeEntry<TreeView<E>, E, VanillaTreeViewSkinDelegate.NodeEntry<E>> {
      private static final ResourceLocation TREE_VIEW_WIDGETS = ResourceLocation.fromNamespaceAndPath("cadeditor", "textures/gui/tree_view_widgets.png");
      private TexturedButton button;
      private final int increment;

      public NodeEntry(VanillaTreeViewSkinDelegate<E> list, E item, Node node, int increment) {
         super(list, item);
         this.setNode(GuapiHelper.hBox(root -> {
            if (item.getChildren().isEmpty()) {
               root.add(GuapiHelper.hBox().prefSize(16, 16));
            } else {
               root.add(this.button = GuapiHelper.texturedButton(TREE_VIEW_WIDGETS, 32, 32, false).prefSize(16, 16).action(() -> {
                  if (!item.isExpanded()) {
                     this.chainExpand(item);
                  } else {
                     item.setExpanded(false);
                  }

                  list.shouldRefreshList();
               }));
               this.button.imageXProperty().bind(item.expandedProperty().mapToInt(value -> value ? 16 : 0));
            }

            root.add(node).align(GuapiHelper.CENTER_LEFT).spacing(5).setParent(list.node);
         }));
         this.increment = increment;
      }

      private void chainExpand(E item) {
         item.setExpanded(true);
         if (item.getChildren().size() == 1) {
            this.chainExpand(item.getChildren().get(0));
         }
      }

      public void render(
         GuiGraphics guiGraphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta
      ) {
         int incr = this.increment * this.getList().node.getChildrenIncrement();
         entryWidth = this.getList().getMaxScroll() == 0 ? entryWidth + 6 : entryWidth;
         this.getNode().setX(x + incr);
         this.getNode().setY(y);
         this.getNode().setParentPrefWidth(entryWidth - incr);
         this.getNode().setParentPrefHeight(entryHeight);
         if (this.button != null) {
            this.button.setImageY(this.button.inBounds(mouseX, mouseY) ? 16 : 0);
         }

         this.renderBackground(guiGraphics, x, y, entryWidth, entryHeight);

         while (this.getNode().preRender(guiGraphics, mouseX, mouseY, tickDelta)) {
         }

         this.getNode().render(guiGraphics, mouseX, mouseY, tickDelta);
      }
   }
}
