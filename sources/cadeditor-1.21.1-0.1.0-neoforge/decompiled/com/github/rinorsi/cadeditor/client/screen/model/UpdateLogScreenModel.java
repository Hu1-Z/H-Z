package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.mvc.Model;
import com.github.rinorsi.cadeditor.client.ClientConfiguration;
import com.github.rinorsi.cadeditor.client.UpdateLogRegistry;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

public final class UpdateLogScreenModel implements Model {
   private static final String BULLET_PREFIX = "• ";
   private static final String CONTINUATION_PREFIX = "  ";
   private static final int MIN_CONTENT_WIDTH = 40;
   private int wrapWidth = 240;
   private final ObservableList<UpdateLogRegistry.UpdateLogEntry> versions = ObservableList.create();
   private final ObjectProperty<UpdateLogRegistry.UpdateLogEntry> selectedVersion = ObjectProperty.create();
   private final ObservableList<UpdateLogScreenModel.SectionLine> displayedLines = ObservableList.create();

   public UpdateLogScreenModel() {
      UpdateLogRegistry.load();
      this.versions.setAll(UpdateLogRegistry.getEntries());
      if (!this.versions.isEmpty()) {
         this.selectedVersion.setValue(this.versions.get(0));
      }

      this.selectedVersion.addListener((oldValue, newValue) -> this.rebuildLines(newValue));
      this.rebuildLines(this.selectedVersion.getValue());
   }

   public ObservableList<UpdateLogRegistry.UpdateLogEntry> getVersions() {
      return this.versions;
   }

   public ObjectProperty<UpdateLogRegistry.UpdateLogEntry> selectedVersionProperty() {
      return this.selectedVersion;
   }

   public ObservableList<UpdateLogScreenModel.SectionLine> getDisplayedLines() {
      return this.displayedLines;
   }

   public UpdateLogRegistry.UpdateLogEntry getSelectedVersion() {
      return this.selectedVersion.getValue();
   }

   public void select(UpdateLogRegistry.UpdateLogEntry entry) {
      this.selectedVersion.setValue(entry);
   }

   public boolean hasUnread() {
      return !ClientConfiguration.INSTANCE.getLastSeenUpdateLogVersion().equals(UpdateLogRegistry.getLatestVersion());
   }

   public boolean canMarkSelectedAsRead() {
      UpdateLogRegistry.UpdateLogEntry entry = this.getSelectedVersion();
      return entry != null && !entry.version().equals(ClientConfiguration.INSTANCE.getLastSeenUpdateLogVersion());
   }

   public boolean canMarkAllAsRead() {
      return this.hasUnread();
   }

   public void markSelectedAsRead() {
      UpdateLogRegistry.UpdateLogEntry entry = this.getSelectedVersion();
      if (entry != null) {
         ClientConfiguration.INSTANCE.setLastSeenUpdateLogVersion(entry.version());
         ClientConfiguration.save();
      }
   }

   public void markAllAsRead() {
      String latest = this.getLatestVersion();
      if (!latest.isEmpty()) {
         ClientConfiguration.INSTANCE.setLastSeenUpdateLogVersion(latest);
         ClientConfiguration.save();
      }
   }

   public void setWrapWidth(int width) {
      if (width > 0) {
         int clamped = Math.max(40, width);
         if (clamped != this.wrapWidth) {
            this.wrapWidth = clamped;
            this.rebuildLines(this.selectedVersion.getValue());
         }
      }
   }

   public String getLatestVersion() {
      return UpdateLogRegistry.getLatestVersion();
   }

   public String buildClipboardText() {
      UpdateLogRegistry.UpdateLogEntry entry = this.getSelectedVersion();
      if (entry == null) {
         return "";
      }

      String ls = System.lineSeparator();
      StringBuilder builder = new StringBuilder();
      builder.append(entry.displayName().getString()).append(ls);
      builder.append(entry.dateLabel().getString()).append(ls);

      for (UpdateLogScreenModel.SectionLine line : this.displayedLines) {
         String lineText = line.text().getString();
         if (!lineText.isEmpty()) {
            builder.append(lineText).append(ls);
         }
      }

      return builder.toString().trim();
   }

   private void rebuildLines(UpdateLogRegistry.UpdateLogEntry entry) {
      if (entry == null) {
         this.displayedLines.clear();
      } else {
         List<UpdateLogScreenModel.SectionLine> lines = new ArrayList<>();
         if ("CADE".equalsIgnoreCase(entry.version())) {
            String intro = ModTexts.gui("cade_footer_long").getString();
            if (!intro.isEmpty()) {
               for (String part : intro.split("\\r?\\n")) {
                  for (String wrapped : this.splitPlainText(part, this.wrapWidth)) {
                     if (!wrapped.isEmpty()) {
                        lines.add(UpdateLogScreenModel.SectionLine.item(GuapiHelper.text(wrapped)));
                     }
                  }
               }
            }
         } else {
            for (UpdateLogRegistry.SectionContent content : entry.sections()) {
               lines.add(UpdateLogScreenModel.SectionLine.header(ModTexts.updateLogSectionTitle(content.section().translationKey())));

               for (MutableComponent bullet : content.lines()) {
                  lines.addAll(this.wrapBulletLine(bullet));
               }

               lines.add(UpdateLogScreenModel.SectionLine.spacer());
            }
         }

         if (!lines.isEmpty() && lines.get(lines.size() - 1).type() == UpdateLogScreenModel.SectionLine.Type.SPACER) {
            lines.remove(lines.size() - 1);
         }

         this.displayedLines.setAll(lines);
      }
   }

   private List<UpdateLogScreenModel.SectionLine> wrapBulletLine(MutableComponent bullet) {
      List<UpdateLogScreenModel.SectionLine> out = new ArrayList<>();
      if (bullet == null) {
         return out;
      }

      String raw = bullet.getString();
      if (raw == null) {
         return out;
      }

      String trimmed = raw.trim();
      if (trimmed.isEmpty()) {
         out.add(UpdateLogScreenModel.SectionLine.item(bullet));
         return out;
      }

      boolean hasBullet = trimmed.startsWith("•");
      String content = hasBullet ? trimmed.substring(1).trim() : trimmed;
      Font font = Minecraft.getInstance().font;
      int prefixWidth = Math.max(font.width("• "), font.width("  "));
      int available = Math.max(40, this.wrapWidth - prefixWidth);
      List<String> wrapped = this.splitPlainText(content, available);
      if (wrapped.isEmpty()) {
         out.add(UpdateLogScreenModel.SectionLine.item(bullet));
         return out;
      }

      if (hasBullet) {
         out.add(UpdateLogScreenModel.SectionLine.item(ModTexts.updateBullet(wrapped.get(0))));
      } else {
         out.add(UpdateLogScreenModel.SectionLine.item(GuapiHelper.text(wrapped.get(0)).withStyle(ChatFormatting.GRAY)));
      }

      for (int i = 1; i < wrapped.size(); i++) {
         out.add(UpdateLogScreenModel.SectionLine.item(GuapiHelper.text("  " + wrapped.get(i)).withStyle(ChatFormatting.GRAY)));
      }

      return out;
   }

   private List<String> splitPlainText(String text, int width) {
      List<String> out = new ArrayList<>();
      if (text == null) {
         return out;
      }

      Font font = Minecraft.getInstance().font;
      int effectiveWidth = Math.max(40, width);
      Component literal = Component.literal(text);

      for (FormattedCharSequence sequence : font.split(literal, effectiveWidth)) {
         String sanitized = sequenceToString(sequence).strip();
         if (!sanitized.isEmpty()) {
            out.add(sanitized);
         }
      }

      return out;
   }

   private static String sequenceToString(FormattedCharSequence sequence) {
      StringBuilder builder = new StringBuilder();
      sequence.accept((index, style, codePoint) -> {
         builder.appendCodePoint(codePoint);
         return true;
      });
      return builder.toString();
   }

   public record SectionLine(UpdateLogScreenModel.SectionLine.Type type, MutableComponent text) {
      public static UpdateLogScreenModel.SectionLine header(MutableComponent text) {
         return new UpdateLogScreenModel.SectionLine(UpdateLogScreenModel.SectionLine.Type.HEADER, text);
      }

      public static UpdateLogScreenModel.SectionLine item(MutableComponent text) {
         return new UpdateLogScreenModel.SectionLine(UpdateLogScreenModel.SectionLine.Type.ITEM, text);
      }

      public static UpdateLogScreenModel.SectionLine spacer() {
         return new UpdateLogScreenModel.SectionLine(UpdateLogScreenModel.SectionLine.Type.SPACER, GuapiHelper.EMPTY_TEXT);
      }

      public enum Type {
         HEADER,
         ITEM,
         SPACER;
      }
   }
}
