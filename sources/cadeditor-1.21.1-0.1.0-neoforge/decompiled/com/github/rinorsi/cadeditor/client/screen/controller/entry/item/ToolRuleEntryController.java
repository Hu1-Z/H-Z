package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.databindings.api.event.ObservableValueChangeListener;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.Parent;
import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ToolRuleEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.ToolRuleEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class ToolRuleEntryController extends EntryController<ToolRuleEntryModel, ToolRuleEntryView> {
   private Component summaryDisplay = Component.empty();
   private Component renderedSummary = Component.empty();
   private String summaryText = "";
   private boolean updatingSelectionWidth;
   private boolean handlingSelectionContainerChange;
   private HBox selectionContainer;
   private ObservableValueChangeListener<? super Integer> selectionContainerWidthListener;
   private ObservableValueChangeListener<? super Integer> selectionContainerComputedWidthListener;
   private ObservableValueChangeListener<? super Integer> selectionContainerParentPrefWidthListener;
   private Label summaryLabel;
   private String inlineText = "";

   public ToolRuleEntryController(ToolRuleEntryModel model, ToolRuleEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.setListButtonsVisible(true);
      this.updateRuleIndex();
      this.model.listIndexProperty().addListener(v -> this.updateRuleIndex());
      this.installSummaryLabelOverlay();
      if (this.summaryLabel != null) {
         this.summaryLabel.widthProperty().addListener(v -> this.refreshSummaryRenderer());
         this.summaryLabel.computedWidthProperty().addListener(v -> this.refreshSummaryRenderer());
         this.summaryLabel.parentPrefWidthProperty().addListener(v -> this.refreshSummaryRenderer());
      }

      this.view.getSelectionField().widthProperty().addListener(v -> this.refreshSummaryRenderer());
      this.view.getSelectionField().computedWidthProperty().addListener(v -> this.refreshSummaryRenderer());
      this.view.getSelectionField().parentPrefWidthProperty().addListener(v -> this.refreshSummaryRenderer());
      this.view.getSelectionField().parentProperty().addListener((oldP, newP) -> this.observeSelectionContainer(newP));
      this.observeSelectionContainer(this.view.getSelectionField().getParent());
      this.updateSummary();
      this.inlineText = this.toInlineTextFromModel();
      this.enterDisplayMode();
      this.view.getSelectionField().focusedProperty().addListener(focused -> {
         if (Boolean.TRUE.equals(focused)) {
            this.enterEditMode();
         } else {
            this.inlineText = this.view.getSelectionField().getText();
            ToolRuleEntryController.InlineSelection parsed = this.parseInlineSelection(this.inlineText);
            this.model.setBlockIds(new ArrayList<>(new LinkedHashSet<>(parsed.blockIds)));
            this.model.setTagIds(new ArrayList<>(new LinkedHashSet<>(parsed.tagIds)));
            this.updateSummary();
            this.validateRule();
            this.enterDisplayMode();
         }
      });
      this.view.getSelectionField().textProperty().addListener(value -> {
         if (Boolean.TRUE.equals(this.view.getSelectionField().focusedProperty().getValue())) {
            this.inlineText = value;
            ToolRuleEntryController.InlineSelection parsed = this.parseInlineSelection(value);
            this.model.setBlockIds(new ArrayList<>(new LinkedHashSet<>(parsed.blockIds)));
            this.model.setTagIds(new ArrayList<>(new LinkedHashSet<>(parsed.tagIds)));
            this.updateSummary();
            this.validateRule();
         }
      });
      this.view.getSelectBlocksButton().onAction(this::openBlockSelection);
      this.view.getSelectTagsButton().onAction(this::openTagSelection);
      this.view.getDeleteRuleButton().onAction(() -> {
         if (this.model.getListIndex() >= 0) {
            this.model.getCategory().deleteEntry(this.model.getListIndex());
         }
      });
      this.view.getDeleteRuleButton().disableProperty().bind(this.model.listIndexProperty().lt(0));
      this.view.getSpeedField().setText(this.model.getSpeedText());
      this.view.getSpeedField().textProperty().addListener(value -> {
         boolean valid = this.model.setSpeedText(value);
         if (!valid) {
            this.updateSummary();
            this.model.setValid(false);
         } else {
            this.updateSummary();
            this.validateRule();
         }
      });
      this.view.getBehaviorButton().getValues().setAll(List.of(ToolRuleEntryModel.DropBehavior.values()));
      this.view.getBehaviorButton().setTextFactory(ToolRuleEntryModel.DropBehavior::getText);
      this.view.getBehaviorButton().setValue(this.model.getBehavior());
      this.view.getBehaviorButton().valueProperty().addListener(value -> {
         this.model.setBehavior(value);
         this.updateSummary();
         this.updateBehaviorTooltip();
         this.validateRule();
      });
      this.updateBehaviorTooltip();
      this.validateRule();
   }

   private void installSummaryLabelOverlay() {
      this.summaryLabel = GuapiHelper.label().prefHeight(16).textAlign(GuapiHelper.CENTER_LEFT);
      this.summaryLabel.setDisable(false);
      this.summaryLabel.setPrefWidth(0);
      this.summaryLabel.setMaxWidth(Integer.MAX_VALUE);
      if (this.view.getSelectionField().getParent() instanceof HBox container) {
         int idx = container.getChildren().indexOf(this.view.getSelectionField());
         if (idx < 0) {
            idx = container.getChildren().size();
         }

         container.getChildren().add(idx, this.summaryLabel);
         this.summaryLabel.setPrefWidth(this.view.getSelectionField().getPrefWidth());
      }
   }

   private void enterEditMode() {
      if (this.summaryLabel != null) {
         this.summaryLabel.setVisible(false);
      }

      this.view.getSelectionField().setDisable(false);
      this.view.getSelectionField().setVisible(true);
      this.view.getSelectionField().setMinWidth(60);
      this.view.getSelectionField().setPrefWidth(0);
      this.view.getSelectionField().setMaxWidth(Integer.MAX_VALUE);
      this.view.getSelectionField().setText(this.inlineText);
      int end = this.view.getSelectionField().getText().length();
      this.view.getSelectionField().setCursorPosition(end);
      this.view.getSelectionField().setHighlightPosition(end);
   }

   private void enterDisplayMode() {
      this.view.getSelectionField().setVisible(false);
      this.view.getSelectionField().setDisable(true);
      this.view.getSelectionField().setMinWidth(0);
      this.view.getSelectionField().setPrefWidth(0);
      this.view.getSelectionField().setMaxWidth(0);
      if (this.summaryLabel != null) {
         this.summaryLabel.setVisible(true);
         this.summaryLabel.setPrefWidth(this.computeSelectionContainerWidth());
         this.summaryLabel.setMaxWidth(Integer.MAX_VALUE);
         this.refreshSummaryRenderer();
         this.summaryLabel.setLabel(this.renderedSummary.copy());
      }
   }

   private void openBlockSelection() {
      Set<ResourceLocation> initiallySelected = new LinkedHashSet<>(this.model.getBlockIds());
      ModScreenHandler.openListSelectionScreen(ModTexts.BLOCK, "tool_rule_blocks", ClientCache.getBlockSelectionItems(), null, true, selected -> {
         this.model.setBlockIds(new ArrayList<>(new LinkedHashSet<>(selected)));
         this.inlineText = this.toInlineTextFromModel();
         if (Boolean.TRUE.equals(this.view.getSelectionField().focusedProperty().getValue())) {
            this.view.getSelectionField().setText(this.inlineText);
         } else {
            this.updateSummary();
            if (this.summaryLabel != null) {
               this.summaryLabel.setLabel(this.renderedSummary.copy());
            }
         }

         this.validateRule();
      }, initiallySelected);
   }

   private void openTagSelection() {
      Set<ResourceLocation> initiallySelected = new LinkedHashSet<>(this.model.getTagIds());
      ModScreenHandler.openListSelectionScreen(
         ModTexts.gui("tool_rule_tags"), "tool_rule_tags", ClientCache.getBlockTagSelectionItems(), null, true, selected -> {
            this.model.setTagIds(new ArrayList<>(new LinkedHashSet<>(selected)));
            this.inlineText = this.toInlineTextFromModel();
            if (Boolean.TRUE.equals(this.view.getSelectionField().focusedProperty().getValue())) {
               this.view.getSelectionField().setText(this.inlineText);
            } else {
               this.updateSummary();
               if (this.summaryLabel != null) {
                  this.summaryLabel.setLabel(this.renderedSummary.copy());
               }
            }

            this.validateRule();
         }, initiallySelected
      );
   }

   private void updateSummary() {
      this.summaryDisplay = this.model.getSummaryComponent().copy();
      this.summaryText = this.model.hasSelection() ? this.summaryDisplay.getString() : "";
      this.refreshSummaryRenderer();
      ObservableList<Component> tfTooltip = this.view.getSelectionField().getTooltip();
      tfTooltip.clear();
      this.model.getSummaryTooltip().forEach(c -> tfTooltip.add(c.copy()));
      if (this.summaryLabel != null) {
         ObservableList<Component> lblTooltip = this.summaryLabel.getTooltip();
         lblTooltip.clear();
         this.model.getSummaryTooltip().forEach(c -> lblTooltip.add(c.copy()));
         this.summaryLabel.setLabel(this.renderedSummary.copy());
      }
   }

   private void refreshSummaryRenderer() {
      this.renderedSummary = (Component)(this.summaryText.isEmpty() ? Component.empty() : this.trimSummaryComponent(this.summaryDisplay.copy()));
      if (this.summaryLabel != null && this.summaryLabel.isVisible()) {
         this.summaryLabel.setLabel(this.renderedSummary.copy());
      }
   }

   private Component trimSummaryComponent(Component component) {
      int maxWidth = this.computeSummaryInnerWidth();
      if (maxWidth <= 0) {
         return this.renderedSummary.copy();
      }

      Minecraft mc = Minecraft.getInstance();
      if (mc != null && mc.font != null) {
         Font font = mc.font;
         if (font.width(component) <= maxWidth) {
            return component.copy();
         }

         String ellipsis = "...";
         int ellipsisWidth = font.width(ellipsis);
         int availableWidth = Math.max(0, maxWidth - ellipsisWidth);
         String trimmed = font.plainSubstrByWidth(component.getString(), availableWidth);

         while (!trimmed.isEmpty() && font.width(trimmed) > availableWidth) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
         }

         MutableComponent trimmedComponent = Component.literal(trimmed).withStyle(component.getStyle());
         return trimmed.isEmpty()
            ? Component.literal(ellipsis).withStyle(component.getStyle())
            : trimmedComponent.append(Component.literal(ellipsis).withStyle(component.getStyle()));
      } else {
         return component.copy();
      }
   }

   private int computeSummaryInnerWidth() {
      Node n = this.summaryLabel != null && this.summaryLabel.isVisible() ? this.summaryLabel : this.view.getSelectionField();
      int width = n.getWidth();
      if (width <= 0) {
         width = n.getComputedWidth();
      }

      if (width <= 0) {
         width = n.getParentPrefWidth();
      }

      if (width <= 0) {
         width = n.getPrefWidth();
      }

      if (width <= 0) {
         width = this.computeSelectionContainerWidth();
      }

      if (width <= 0) {
         return 0;
      }

      int padding = 0;
      if (n == this.view.getSelectionField()) {
         padding = this.view.getSelectionField().getPadding().getHorizontal();
      }

      int usable = width - padding;
      int maxWidth = (int)(Math.max(0, usable) * 0.9);
      return Math.max(0, maxWidth);
   }

   private int computeSelectionContainerWidth() {
      if (this.view.getSelectionField().getParent() instanceof HBox container) {
         int parentWidth = container.getWidth();
         if (parentWidth <= 0) {
            parentWidth = container.getComputedWidth();
         }

         if (parentWidth <= 0) {
            parentWidth = container.getParentPrefWidth();
         }

         if (parentWidth <= 0) {
            parentWidth = container.getPrefWidth();
         }

         if (parentWidth <= 0) {
            return 0;
         }

         int spacing = container.getSpacing();
         int totalSpacing = spacing * Math.max(0, container.getChildren().size() - 1);
         int padding = container.getPadding().getHorizontal();
         int buttonWidth = 0;
         if (container.getChildren().contains(this.view.getSelectBlocksButton())) {
            buttonWidth += this.getNodeWidth(this.view.getSelectBlocksButton());
         }

         if (container.getChildren().contains(this.view.getSelectTagsButton())) {
            buttonWidth += this.getNodeWidth(this.view.getSelectTagsButton());
         }

         return Math.max(0, parentWidth - totalSpacing - padding - buttonWidth);
      } else {
         return 0;
      }
   }

   private void observeSelectionContainer(Parent parent) {
      if (parent instanceof HBox container) {
         if (this.selectionContainer != container) {
            this.detachSelectionContainerListeners();
            this.selectionContainer = container;
            this.selectionContainerWidthListener = container.widthProperty().addListener(v -> this.handleSelectionContainerSizeChange());
            this.selectionContainerComputedWidthListener = container.computedWidthProperty().addListener(v -> this.handleSelectionContainerSizeChange());
            this.selectionContainerParentPrefWidthListener = container.parentPrefWidthProperty().addListener(v -> this.handleSelectionContainerSizeChange());
         }

         this.handleSelectionContainerSizeChange();
      } else {
         this.detachSelectionContainerListeners();
      }
   }

   private void detachSelectionContainerListeners() {
      if (this.selectionContainer != null) {
         if (this.selectionContainerWidthListener != null) {
            this.selectionContainer.widthProperty().removeListener(this.selectionContainerWidthListener);
            this.selectionContainerWidthListener = null;
         }

         if (this.selectionContainerComputedWidthListener != null) {
            this.selectionContainer.computedWidthProperty().removeListener(this.selectionContainerComputedWidthListener);
            this.selectionContainerComputedWidthListener = null;
         }

         if (this.selectionContainerParentPrefWidthListener != null) {
            this.selectionContainer.parentPrefWidthProperty().removeListener(this.selectionContainerParentPrefWidthListener);
            this.selectionContainerParentPrefWidthListener = null;
         }

         this.selectionContainer = null;
      }
   }

   private void handleSelectionContainerSizeChange() {
      if (!this.handlingSelectionContainerChange) {
         this.handlingSelectionContainerChange = true;

         try {
            this.updateSelectionFieldPreferredWidth();
            this.refreshSummaryRenderer();
            if (this.summaryLabel != null) {
               this.summaryLabel.setLabel(this.renderedSummary.copy());
            }
         } finally {
            this.handlingSelectionContainerChange = false;
         }
      }
   }

   private void updateSelectionFieldPreferredWidth() {
      if (!this.updatingSelectionWidth) {
         this.updatingSelectionWidth = true;

         try {
            int width = this.computeSelectionContainerWidth();
            if (width > 0) {
               int pref = Math.max(width, this.view.getSelectionField().getMinWidth());
               if (this.summaryLabel != null && this.summaryLabel.isVisible()) {
                  this.summaryLabel.setPrefWidth(pref);
               } else {
                  this.view.getSelectionField().setPrefWidth(pref);
               }
            }
         } finally {
            this.updatingSelectionWidth = false;
         }
      }
   }

   private int getNodeWidth(Node node) {
      int width = node.getWidth();
      if (width <= 0) {
         width = node.getComputedWidth();
      }

      if (width <= 0) {
         width = node.getParentPrefWidth();
      }

      if (width <= 0) {
         width = node.getPrefWidth();
      }

      return Math.max(width, 0);
   }

   private void validateRule() {
      if (!this.model.hasSelection() && this.model.getSpeedText().isBlank()) {
         this.model.setValid(true);
      } else {
         RegistryLookup<Block> lookup = (RegistryLookup<Block>)ClientUtil.registryAccess().lookup(Registries.BLOCK).orElse(null);
         if (lookup == null) {
            this.model.setValid(false);
         } else {
            this.model.setValid(this.model.toRule(lookup).isPresent());
         }
      }
   }

   private void updateBehaviorTooltip() {
      ObservableList<Component> tooltip = this.view.getBehaviorButton().getTooltip();
      tooltip.clear();
      tooltip.add(ModTexts.gui("tool_rule_behavior").copy().withStyle(ChatFormatting.GRAY));
      tooltip.add(this.model.getBehavior().getDescription());
   }

   private void updateRuleIndex() {
      int index = Math.max(0, this.model.getListIndex());
      this.view.getRuleLabel().setLabel(Component.literal(String.format(Locale.ROOT, "#%02d", index + 1)));
   }

   private ToolRuleEntryController.InlineSelection parseInlineSelection(String raw) {
      ToolRuleEntryController.InlineSelection out = new ToolRuleEntryController.InlineSelection();
      if (raw != null && !raw.isBlank()) {
         String[] tokens = raw.split("[,\\s]+");

         for (String t : tokens) {
            if (!t.isBlank()) {
               String s = t.trim();
               boolean isTag = s.startsWith("#");
               if (isTag) {
                  s = s.substring(1);
               }

               if (!s.contains(":")) {
                  s = "minecraft:" + s;
               }

               ResourceLocation id = ResourceLocation.tryParse(s);
               if (id != null) {
                  if (isTag) {
                     out.tagIds.add(id);
                  } else {
                     out.blockIds.add(id);
                  }
               }
            }
         }

         return out;
      } else {
         return out;
      }
   }

   private String toInlineTextFromModel() {
      LinkedHashSet<ResourceLocation> blocks = new LinkedHashSet<>(this.model.getBlockIds());
      LinkedHashSet<ResourceLocation> tags = new LinkedHashSet<>(this.model.getTagIds());
      StringBuilder sb = new StringBuilder();

      for (ResourceLocation id : blocks) {
         if (sb.length() > 0) {
            sb.append(", ");
         }

         sb.append(id.toString());
      }

      for (ResourceLocation id : tags) {
         if (sb.length() > 0) {
            sb.append(", ");
         }

         sb.append('#').append(id.toString());
      }

      return sb.toString();
   }

   public ToolRuleEntryModel getModel() {
      return this.model;
   }

   private static final class InlineSelection {
      final Set<ResourceLocation> blockIds = new LinkedHashSet<>();
      final Set<ResourceLocation> tagIds = new LinkedHashSet<>();
   }
}
