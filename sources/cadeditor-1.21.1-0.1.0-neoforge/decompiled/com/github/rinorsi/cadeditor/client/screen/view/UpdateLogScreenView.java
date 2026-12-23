package com.github.rinorsi.cadeditor.client.screen.view;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Button;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.builder.HBoxBuilder;
import com.github.franckyi.guapi.api.node.builder.LabelBuilder;
import com.github.rinorsi.cadeditor.client.UpdateLogRegistry;
import com.github.rinorsi.cadeditor.client.screen.model.UpdateLogScreenModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;

public class UpdateLogScreenView extends ScreenView {
   private Label introLabel;
   private ListView<UpdateLogRegistry.UpdateLogEntry> versionList;
   private ListView<UpdateLogScreenModel.SectionLine> detailList;
   private Label versionTitle;
   private Label versionMeta;
   private Button markReadButton;
   private Button markAllReadButton;
   private Button copyButton;
   private HBox unreadBadge;
   private final Map<String, Label> versionUnreadIndicators = new HashMap<>();
   private boolean hasUnreadLatest;
   private String latestUnreadVersion = "";

   @Override
   public void build() {
      super.build();
      this.buttonBarCenter.getChildren().add(GuapiHelper.hBox(center -> {
         center.add(this.markAllReadButton = GuapiHelper.button(ModTexts.UPDATE_LOG_MARK_ALL_READ));
         center.add(this.markReadButton = GuapiHelper.button(ModTexts.UPDATE_LOG_MARK_READ));
         center.add(this.copyButton = GuapiHelper.button(ModTexts.UPDATE_LOG_COPY));
         center.spacing(6);
      }));
      this.setUnreadBadgeVisible(false);
   }

   @Override
   protected MutableComponent getHeaderLabelText() {
      return ModTexts.UPDATE_LOG_TITLE;
   }

   @Override
   protected Node createEditor() {
      return GuapiHelper.hBox(
         root -> {
            root.add(
               GuapiHelper.vBox(
                  left -> {
                     left.add(GuapiHelper.label(ModTexts.UPDATE_LOG_RECENT).textAlign(GuapiHelper.CENTER_LEFT));
                     left.add(
                        this.versionList = GuapiHelper.listView(
                           UpdateLogRegistry.UpdateLogEntry.class,
                           list -> list.itemHeight(18)
                              .childrenFocusable(false)
                              .renderer(
                                 entry -> {
                                    LabelBuilder indicator = GuapiHelper.label(GuapiHelper.text("●").withStyle(ChatFormatting.GOLD))
                                       .textAlign(GuapiHelper.CENTER)
                                       .prefWidth(12)
                                       .visible(false);
                                    this.versionUnreadIndicators.put(entry.version(), indicator);
                                    LabelBuilder rowLabel = GuapiHelper.label(entry.displayName()).textAlign(GuapiHelper.CENTER_LEFT).padding(4);
                                    rowLabel.onMouseClick(() -> this.versionList.setFocusedElement(entry));
                                    HBoxBuilder row = GuapiHelper.hBox(item -> {
                                       item.add(indicator);
                                       item.add(rowLabel, 1);
                                       item.spacing(4).align(GuapiHelper.CENTER_LEFT);
                                    });
                                    row.onMouseClick(() -> this.versionList.setFocusedElement(entry));
                                    indicator.setVisible(this.hasUnreadLatest && entry.version().equals(this.latestUnreadVersion));
                                    return row;
                                 }
                              )
                        ),
                        1
                     );
                     left.spacing(5).fillWidth();
                  }
               ),
               2
            );
            root.add(
               GuapiHelper.vBox(
                  right -> {
                     right.add(GuapiHelper.hBox(titleRow -> {
                        titleRow.add(this.versionTitle = GuapiHelper.label().textAlign(GuapiHelper.CENTER_LEFT), 1);
                        titleRow.add(this.unreadBadge = GuapiHelper.hBox(badge -> {
                           badge.add(GuapiHelper.label(ModTexts.UPDATE_LOG_NEW));
                           badge.padding(2, 6).backgroundColor(-1426107051).align(GuapiHelper.CENTER);
                        }));
                        titleRow.align(GuapiHelper.CENTER_LEFT).spacing(5);
                     }));
                     right.add(this.versionMeta = GuapiHelper.label().textAlign(GuapiHelper.CENTER_LEFT));
                     right.add(this.introLabel = GuapiHelper.label().textAlign(GuapiHelper.CENTER_LEFT));
                     right.add(
                        this.detailList = GuapiHelper.listView(
                           UpdateLogScreenModel.SectionLine.class,
                           list -> list.itemHeight(18)
                              .childrenFocusable(false)
                              .renderer(line -> GuapiHelper.label(line.text()).textAlign(GuapiHelper.CENTER_LEFT).padding(4))
                              .padding(4)
                        ),
                        1
                     );
                     right.spacing(5).fillWidth();
                  }
               ),
               5
            );
            root.fillHeight().spacing(10);
         }
      );
   }

   public Label getIntroLabel() {
      return this.introLabel;
   }

   public ListView<UpdateLogRegistry.UpdateLogEntry> getVersionList() {
      return this.versionList;
   }

   public ListView<UpdateLogScreenModel.SectionLine> getDetailList() {
      return this.detailList;
   }

   public Button getMarkReadButton() {
      return this.markReadButton;
   }

   public Button getMarkAllReadButton() {
      return this.markAllReadButton;
   }

   public Button getCopyButton() {
      return this.copyButton;
   }

   public void renderEntry(UpdateLogRegistry.UpdateLogEntry entry) {
      if (entry == null) {
         this.versionTitle.setLabel(GuapiHelper.EMPTY_TEXT);
         this.versionMeta.setLabel(GuapiHelper.EMPTY_TEXT);
         this.introLabel.setLabel(GuapiHelper.EMPTY_TEXT);
      } else {
         this.versionTitle.setLabel(entry.displayName());
         this.versionMeta.setLabel(entry.dateLabel());
      }
   }

   public void setUnreadBadgeVisible(boolean visible) {
      this.unreadBadge.setVisible(visible);
   }

   public void resetVersionIndicators() {
      this.versionUnreadIndicators.clear();
   }

   public void updateUnreadState(boolean hasUnread, String latestVersion) {
      this.hasUnreadLatest = hasUnread;
      this.latestUnreadVersion = latestVersion == null ? "" : latestVersion;
      this.updateVersionIndicators();
   }

   private void updateVersionIndicators() {
      this.versionUnreadIndicators.forEach((version, indicator) -> indicator.setVisible(this.hasUnreadLatest && version.equals(this.latestUnreadVersion)));
   }
}
