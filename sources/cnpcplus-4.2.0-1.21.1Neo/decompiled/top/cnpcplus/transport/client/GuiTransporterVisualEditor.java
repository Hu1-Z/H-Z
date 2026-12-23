package top.cnpcplus.transport.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.roles.GuiNpcTransporter;
import noppes.npcs.controllers.data.TransportLocation;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiTextArea;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.IGui;
import top.cnpcplus.transport.TransportKeys;
import top.cnpcplus.transport.TransportLog;
import top.cnpcplus.transport.TransportOrder;
import top.cnpcplus.transport.TransportPanelStyle;
import top.cnpcplus.transport.TransportSpans;
import top.cnpcplus.transport.TransportVisualMeta;
import top.cnpcplus.transport.network.PacketTransportImageChunk;
import top.cnpcplus.transport.network.PacketTransportMetaRequest;
import top.cnpcplus.transport.network.PacketTransportMetaSave;

public class GuiTransporterVisualEditor extends GuiBasic implements ITransportPanelUI, TransportDropHandler.DropTarget {
   private static final int EL_ROW_TEXT = 0;
   private static final int EL_CUR_TEXT = 1;
   private static final int EL_INTRO = 2;
   private static final int EL_TAB_TEXT = 3;
   private static final int EL_ROW_ICON = 4;
   private static final int EL_CUR_ICON = 5;
   private static final int EL_TAB_ICON = 6;
   private static final int EL_IMAGE = 7;
   private static final String[] ELEM_LABEL = new String[]{
      "cnpcplus.transporter.elem.row_text",
      "cnpcplus.transporter.elem.cur_text",
      "cnpcplus.transporter.elem.intro",
      "cnpcplus.transporter.elem.tab_text",
      "cnpcplus.transporter.elem.row_icon",
      "cnpcplus.transporter.elem.cur_icon",
      "cnpcplus.transporter.elem.tab_icon",
      "cnpcplus.transporter.elem.image"
   };
   private static final int FIELD_SIZE_ID = 61;
   private static final int FIELD_ICON_PCT_ID = 62;
   private static final int FIELD_X_ID = 63;
   private static final int FIELD_Y_ID = 64;
   private static final int BTN_SAVE_ID = 60;
   private static final int BTN_FARE_ID = 61;
   private static final int AREA_CONTENT_ID = 67;
   private static final int CELL = 30;
   private static final int SWATCH = 14;
   private static final int SWATCH_COLS = 8;
   private static final long HINT_MS = 5000L;
   private static final int ROW_H = 16;
   private static final int[] PALETTE = new int[]{
      16777215, 14737632, 13421772, 10066329, 6710886, 3355443, 0, 16766720, 16733525, 16744272, 16755200, 16777045, 11206485, 5635925, 5636095, 16733695
   };
   private static final String[] FMT_LABEL = new String[]{
      "cnpcplus.transporter.editor.fmtBold",
      "cnpcplus.transporter.editor.fmtUnderline",
      "cnpcplus.transporter.editor.fmtItalic",
      "cnpcplus.transporter.editor.clearColor",
      "cnpcplus.transporter.editor.fmtReset"
   };
   private static final int[] FMT_FLAG = new int[]{1, 2, 4, -1, 0};
   private static final int[] IMG_MODE_VALUE = new int[]{3, 1, 4, 2};
   private static final String[] IMG_MODE_LABEL = new String[]{
      "cnpcplus.transporter.editor.imageModeOriginal",
      "cnpcplus.transporter.editor.imageModeStretch",
      "cnpcplus.transporter.editor.imageModeFit",
      "cnpcplus.transporter.editor.imageModeTile"
   };
   private final TransportLocation location;
   private final int npcId;
   private float scale = 1.0F;
   private int originX;
   private int originY;
   private final List<String> filtered = new ArrayList<>();
   private final CompoundTag panelLocal = new CompoundTag();
   private final Map<String, CompoundTag> entryLocal = new HashMap<>();
   private String ownKey = "";
   private String selectedName = "";
   private String search = "";
   private int offset;
   private String lastClick = "";
   private long lastClickMs;
   private int activeElement = -1;
   private boolean dirty;
   private boolean edited;
   private boolean syncing;
   private String areaKey = "";
   private int areaAnchor = -1;
   private boolean areaDragging;
   private int iconSelMode;
   private String hint = "";
   private long hintUntil;
   private int sbScroll;
   private String rowDragKey = "";
   private double rowDragX;
   private double rowDragY;
   private boolean rowOrderChanged;
   private long rowScrollMs;
   private static final int SB_SIZE = 0;
   private static final int SB_ICON_PCT = 1;
   private static final int SB_XY = 2;
   private static final int SB_NAME = 3;
   private static final int SB_DELETE = 4;
   private static final int SB_ZOOM = 5;
   private static final int SB_CONTENT = 6;
   private static final int SB_FMT = 7;
   private static final int SB_PALETTE = 8;
   private static final int SB_GRID = 9;
   private static final int SB_MODE = 10;
   private static final int SB_TOTAL = 11;

   public GuiTransporterVisualEditor(TransportLocation location, int npcId) {
      this.location = location;
      this.npcId = npcId;
      this.imageWidth = 952;
      this.imageHeight = 535;
      this.title = "";
      this.drawDefaultBackground = true;
      this.closeOnEsc = true;
      this.selectedName = location != null && location.id >= 0 ? String.valueOf(location.id) : "";
      this.ownKey = this.selectedName;
      TransportClientCache.beginEditor();
      if (!this.ownKey.isEmpty()) {
         TransportClientCache.allEditMeta().put(this.ownKey, PacketTransportMetaRequest.metaOf(location));
         CompoundTag pending = new CompoundTag();
         pending.putString("Name", location.name);
         this.entryLocal.put(this.ownKey, pending);
         this.edited = true;
      }
   }

   private int sbW() {
      return Math.max(190, Math.min(270, (int)(this.width * 0.28F)));
   }

   private int sbH() {
      return this.height;
   }

   private int sbHeadH() {
      return 24;
   }

   private void layout() {
      int sbw = this.sbW();
      int areaW = Math.max(120, this.width - sbw - 6);
      float sx = areaW / 952.0F;
      float sy = (this.height - 8) / 535.0F;
      float fit = Math.min(sx, sy);
      this.scale = Math.max(0.3F, Math.min(fit * 0.98F, 1.0F));
      this.originX = sbw + 3 + (int)((areaW - 952.0F * this.scale) / 2.0F);
      this.originY = (int)((this.height - 535.0F * this.scale) / 2.0F);
   }

   private int sx(int designX) {
      return this.originX + Math.round(designX * this.scale);
   }

   private int sy(int designY) {
      return this.originY + Math.round(designY * this.scale);
   }

   private int sw(int designW) {
      return Math.max(1, Math.round(designW * this.scale));
   }

   private int sh(int designH) {
      return Math.max(1, Math.round(designH * this.scale));
   }

   private int sbContentY() {
      return this.sbHeadH() - this.sbScroll;
   }

   private int sbFieldW() {
      return Math.max(40, (this.sbW() - 16) / 2 - 30);
   }

   private int imageModeBtnW() {
      return Math.max(38, (this.sbW() - 8 - (IMG_MODE_VALUE.length - 1) * 4) / IMG_MODE_VALUE.length);
   }

   private int sbFullW() {
      return Math.max(60, this.sbW() - 16 - 30);
   }

   public void init() {
      try {
         this.cnpcplus$init();
      } catch (Throwable t) {
         TransportLog.error("[cnpcplus] transport editor init FAILED: " + t);
         t.printStackTrace();
      }
   }

   private void cnpcplus$init() {
      super.init();
      this.layout();
      TransportClientCache.requestMeta(this.npcId, true);
      TransportClientCache.setMetaListener(() -> {
         this.applyLocal();
         this.syncLocationVisual();
         this.applyFilter();
         if (TransportClientCache.consumeSavedAck()) {
            this.setHint(tr("cnpcplus.transporter.editor.hint.saved"));
         }

         if (TransportClientCache.consumeImageAck()) {
            this.setHint(tr("cnpcplus.transporter.editor.hint.imageSaved"));
         }
      });
      TransportDropHandler.setActive(this);
      GuiTextFieldNop searchField = new GuiTextFieldNop(50, this, this.sx(118), this.sy(44), this.sw(350), this.sh(28), this.search);
      searchField.setBordered(false);
      searchField.setMaxLength(64);
      searchField.setResponder(s -> {
         this.search = s == null ? "" : s.trim();
         this.applyFilter();
      });
      this.addTextField(searchField);
      this.addWidget(searchField);
      this.addTextField(this.makeField(61));
      this.addTextField(this.makeField(62));
      this.addTextField(this.makeField(63));
      this.addTextField(this.makeField(64));
      GuiTextArea area = new GuiTextArea(67, 4, this.sbHeadH(), this.sbW() - 16, 90, "");
      area.setListener(s -> {
         if (!this.syncing) {
            this.applyContent(s);
            this.commit(this.activeElement == 0 || this.activeElement == 1 || this.activeElement == 2);
         }
      });
      this.add(area);

      for (int i = 0; i < 5; i++) {
         int designY = 98 + i * 70;
         this.addButton(new GuiTransportRowButton(this, 100 + i, this.sx(86), this.sy(designY), this.sw(372), this.sh(64)));
      }

      this.addButton(new GuiButtonNop(this, 60, this.width - 78, 4, 74, 18, tr("cnpcplus.transporter.editor.save")));
      this.addButton(new GuiButtonNop(this, 61, this.width - 182, 4, 100, 18, tr("cnpcplus.transporter.fare.title")));
      this.applyFilter();
      this.syncFields();
   }

   private GuiTextFieldNop makeField(int id) {
      GuiTextFieldNop f = new GuiTextFieldNop(id, this, 0, 0, 40, 14, "");
      f.setMaxLength(64);
      f.enabled = false;
      f.visible = false;
      f.setResponder(s -> {
         if (!this.syncing) {
            this.onField(id, s);
         }
      });
      this.addWidget(f);
      return f;
   }

   private void onField(int id, String raw) {
      switch (id) {
         case 61:
            Integer v = parseInt(raw);
            if (v == null) {
               return;
            }

            this.applySize(v);
            this.commit(this.activeElement == 0);
            break;
         case 62:
            Integer v = parseInt(raw);
            if (v == null) {
               return;
            }

            this.applyIconPct(v);
            this.commit(this.activeElement == 4);
            break;
         case 63:
            Integer v = parseInt(raw);
            if (v == null) {
               return;
            }

            this.applyOffset(true, v);
            this.commit(this.activeElement == 0 || this.activeElement == 4 || this.activeElement == 7);
            break;
         case 64:
            Integer v = parseInt(raw);
            if (v == null) {
               return;
            }

            this.applyOffset(false, v);
            this.commit(this.activeElement == 0 || this.activeElement == 4 || this.activeElement == 7);
      }
   }

   private void applyFilter() {
      this.filtered.clear();
      String q = Pinyin.normalizeQuery(this.search);
      List<String> all = new ArrayList<>(TransportClientCache.allEditMeta().keySet());
      all.sort(TransportOrder.comparator(TransportClientCache.panel(), TransportClientCache::editMeta, this::plainName));

      for (String name : all) {
         String shown = this.displayName(name);
         if (q.isEmpty() || Pinyin.fuzzy(q, shown.toLowerCase(Locale.ROOT)) || Pinyin.fuzzy(q, Pinyin.normalizeQuery(Pinyin.of(shown)))) {
            this.filtered.add(name);
         }
      }

      int maxOff = Math.max(0, this.filtered.size() - 5);
      if (this.offset > maxOff) {
         this.offset = maxOff;
      }

      if (this.offset < 0) {
         this.offset = 0;
      }

      this.refreshRows();
   }

   private void refreshRows() {
      for (int i = 0; i < 5; i++) {
         if (this.getButton(100 + i) instanceof GuiTransportRowButton row) {
            int idx = this.offset + i;
            if (idx < this.filtered.size()) {
               row.visible = true;
               row.entryName = this.filtered.get(idx);
            } else {
               row.visible = false;
               row.entryName = "";
            }
         }
      }
   }

   private String displayName(String key) {
      String shown = this.plainName(key);
      return !this.ownKey.isEmpty() && key.equals(this.ownKey) ? shown + tr("cnpcplus.transporter.editor.own") : shown;
   }

   private String plainName(String key) {
      CompoundTag meta = TransportClientCache.editMeta(key);
      return meta == null ? "" : meta.getString("Name");
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 60) {
         this.saveNow();
      } else if (button.id == 61) {
         String entry = this.selectedName;
         CompoundTag meta = TransportClientCache.editMeta(entry);
         if (meta != null) {
            Minecraft.getInstance().setScreen(new TransportFareScreen(this, meta.getCompound("CnpcPlusTransportFare"), fare -> {
               this.entryLocal.computeIfAbsent(entry, key -> new CompoundTag()).put("CnpcPlusTransportFare", fare);
               this.applyLocal();
               PacketDistributor.sendToServer(PacketTransportMetaSave.fare(this.npcId, entry, fare), new CustomPacketPayload[0]);
               this.setHint(tr("cnpcplus.transporter.editor.hint.saving"));
            }));
         }
      } else if (button.id >= 100 && button.id < 105) {
         if (button instanceof GuiTransportRowButton row) {
            String name = row.entryName;
            if (name != null && !name.isEmpty()) {
               long now = System.currentTimeMillis();
               if (!name.equals(this.selectedName) || now - this.lastClickMs > 400L || !name.equals(this.lastClick)) {
                  this.selectedName = name;
                  this.lastClick = name;
                  this.lastClickMs = now;
                  this.syncFields();
               }
            }
         }
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.drawDefaultBackground) {
         this.renderBackground(graphics, mouseX, mouseY, partialTick);
      }

      boolean bg = this.drawDefaultBackground;
      this.drawDefaultBackground = false;
      PoseStack pose = graphics.pose();
      pose.pushPose();
      pose.translate(this.originX, this.originY, 0.0F);
      pose.scale(this.scale, this.scale, 1.0F);
      graphics.blit(TransportAssets.PANEL, 0, 0, 0.0F, 0.0F, 952, 535, 952, 535);
      graphics.blit(TransportAssets.TAB, 74, -20, 0.0F, 0.0F, 184, 42, 184, 42);
      CompoundTag style = TransportClientCache.panel();
      String tabIcon = TransportPanelStyle.tabIcon(style);
      int tabIconPct = TransportPanelStyle.tabIconSize(style);
      int tabIconSize = Math.round(32 * tabIconPct / 100.0F);
      if (tabIcon.isEmpty()) {
         graphics.blit(TransportAssets.TAB_STAR, 90 + (32 - tabIconSize) / 2, -11 + (32 - tabIconSize) / 2, 0.0F, 0.0F, tabIconSize, tabIconSize, 32, 32);
      } else {
         this.drawIcon(graphics, 90 + (32 - tabIconSize) / 2, -11 + (32 - tabIconSize) / 2, tabIconSize, tabIcon);
      }

      int tabSize = TransportPanelStyle.tabSize(style);
      TransportText.drawStyled(
         graphics,
         Minecraft.getInstance().font,
         TransportPanelStyle.tabText(style),
         style.getString("TabSpans"),
         128 + TransportPanelStyle.tabX(style),
         -5 - tabSize / 2 + TransportPanelStyle.tabY(style),
         tabSize,
         TransportPanelStyle.tabColor(style) | 0xFF000000,
         0
      );
      graphics.blit(TransportAssets.SEARCH_BOX, 74, 36, 0.0F, 0.0F, 404, 44, 404, 44);
      graphics.blit(TransportAssets.SEARCH_ICON, 86, 46, 0.0F, 0.0F, 24, 24, 24, 24);
      graphics.blit(TransportAssets.LIST_GUTTER, 74, 88, 0.0F, 0.0F, 404, 354, 404, 354);
      this.drawScrollbar(graphics);
      this.drawCurrentPanel(graphics);
      this.drawImagePanel(graphics);
      this.drawIntro(graphics);
      pose.popPose();
      this.drawSidebar(graphics, mouseX, mouseY);
      this.drawHint(graphics);
      super.render(graphics, mouseX, mouseY, partialTick);
      if (!this.rowDragKey.isEmpty()) {
         int idx = this.filtered.indexOf(this.rowDragKey) - this.offset;
         if (idx >= 0 && idx < 5) {
            GuiButtonNop row = this.getButton(100 + idx);
            if (row != null) {
               drawFrame(graphics, row.getX(), row.getY(), row.getWidth(), row.getHeight(), -10496);
            }
         }
      }

      this.drawDefaultBackground = bg;
   }

   private void drawScrollbar(GuiGraphics graphics) {
      int total = this.filtered.size();
      if (total > 5) {
         int trackH = 340;
         int thumbH = Math.max(30, trackH * 5 / total);
         int maxOff = Math.max(0, total - 5);
         graphics.blit(TransportAssets.SCROLL_TRACK, 458, 96, 0.0F, 0.0F, 20, trackH, 20, trackH);
         int travel = trackH - thumbH;
         int thumbY = 96 + (maxOff == 0 ? 0 : travel * this.offset / maxOff);
         int thumbX = 460;
         graphics.blit(TransportAssets.SCROLL_THUMB, thumbX, thumbY, 0.0F, 0.0F, 16, thumbH, 16, 280);
      }
   }

   private void drawCurrentPanel(GuiGraphics graphics) {
      graphics.blit(TransportAssets.CURRENT_PANEL, 74, 452, 0.0F, 0.0F, 404, 64, 404, 64);
      Font font = Minecraft.getInstance().font;
      CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
      CompoundTag style = TransportClientCache.panel();
      String icon = TransportPanelStyle.curIcon(style);
      if (icon.isEmpty()) {
         icon = meta == null ? "" : meta.getString("Icon");
      }

      int curIconPct = TransportPanelStyle.curIconSize(style);
      int curIconSize = Math.round(40 * curIconPct / 100.0F);
      this.drawIcon(graphics, 86 + (40 - curIconSize) / 2, 464 + (40 - curIconSize) / 2, curIconSize, icon);
      graphics.drawString(
         font, tr("cnpcplus.transporter.current") + "：", 136 + TransportPanelStyle.curX(style), 462 + TransportPanelStyle.curY(style), -12303292, false
      );
      int curSize = TransportPanelStyle.curSize(style);
      TransportText.drawStyled(
         graphics,
         font,
         this.displayName(this.selectedName),
         meta == null ? "" : meta.getString("NameSpans"),
         136 + TransportPanelStyle.curX(style),
         480 + TransportPanelStyle.curY(style),
         curSize,
         TransportPanelStyle.curColor(style) | 0xFF000000,
         0
      );
   }

   private void drawImagePanel(GuiGraphics graphics) {
      int[] rect = this.imageFrameRect();
      CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
      if (meta != null) {
         String imgKey = meta.getString("Image");
         if (imgKey != null && !imgKey.isEmpty()) {
            TransportClientCache.requestImage(imgKey);
            ResourceLocation tex = TransportClientCache.imageId(imgKey);
            if (TransportClientCache.hasImage(imgKey) && tex != null) {
               int[] cached = TransportClientCache.imageSizeOf(tex);
               int sw = cached == null ? 0 : cached[0];
               int sh = cached == null ? 0 : cached[1];
               int mode = meta.getInt("ImageMode");
               int offX = meta.getInt("ImgX");
               int offY = meta.getInt("ImgY");
               int cx1 = this.sx(rect[0]);
               int cy1 = this.sy(rect[1]);
               int cx2 = cx1 + this.sw(rect[2]);
               int cy2 = cy1 + this.sh(rect[3]);
               graphics.enableScissor(cx1, cy1, cx2, cy2);
               TransportImage.draw(graphics, tex, sw, sh, rect[0], rect[1], rect[2], rect[3], mode, offX, offY);
               graphics.disableScissor();
            }
         }
      }

      graphics.blit(TransportAssets.IMAGE_FRAME, 500, 44, 0.0F, 0.0F, 440, 282, 440, 282);
   }

   private int[] imageFrameRect() {
      return new int[]{500, 44, 440, 282};
   }

   private void drawIntro(GuiGraphics graphics) {
      graphics.blit(TransportAssets.INTRO_PANEL, 500, 342, 0.0F, 0.0F, 440, 178, 440, 178);
      CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
      String desc = meta == null ? "" : meta.getString("Desc");
      Font font = Minecraft.getInstance().font;
      CompoundTag style = TransportClientCache.panel();
      int introSize = TransportPanelStyle.introSize(style);
      int offX = TransportPanelStyle.introX(style);
      int offY = TransportPanelStyle.introY(style);
      if (desc != null && !desc.isEmpty()) {
         int sc0x = this.sx(516 + offX);
         int sc0y = this.sy(358 + offY);
         int sc1x = sc0x + this.sw(408);
         int sc1y = sc0y + this.sh(162);
         graphics.enableScissor(sc0x, sc0y, sc1x, sc1y);
         TransportText.drawStyled(
            graphics,
            font,
            desc,
            meta == null ? "" : meta.getString("DescSpans"),
            516 + offX,
            358 + offY,
            introSize,
            TransportPanelStyle.introColor(style) | 0xFF000000,
            408
         );
         graphics.disableScissor();
      } else {
         TransportText.draw(graphics, font, tr("cnpcplus.transporter.editor.noText"), 516 + offX, 358 + offY, introSize, -8947849);
      }
   }

   private boolean isTextElement() {
      return this.activeElement >= 0 && this.activeElement <= 3;
   }

   private boolean isIconElement() {
      return this.activeElement == 4 || this.activeElement == 5 || this.activeElement == 6;
   }

   private boolean isRowElement() {
      return this.activeElement == 0 || this.activeElement == 4;
   }

   private boolean isImageElement() {
      return this.activeElement == 7;
   }

   private boolean hasContent() {
      return this.activeElement == 2 || this.activeElement == 3 || this.activeElement == 1 || this.activeElement == 0;
   }

   private int[] sbLayout() {
      int[] p = new int[12];
      int y = this.sbContentY();
      p[0] = y;
      if (this.isTextElement()) {
         y += 20;
      }

      p[1] = y;
      if (this.isIconElement()) {
         y += 20;
      }

      p[2] = y;
      y += 20;
      p[3] = y;
      if (this.isRowElement()) {
         y += 20;
         p[4] = y;
         y += 20;
      } else {
         p[4] = -1;
      }

      p[5] = y;
      p[6] = y;
      if (this.hasContent()) {
         y += 90;
         p[7] = y;
         y += 20;
      } else {
         p[7] = -1;
      }

      p[8] = y;
      if (this.isTextElement()) {
         y += 50;
      }

      p[9] = y;
      if (this.isIconElement()) {
         y += this.iconGridHeight();
      }

      p[10] = y;
      if (this.isImageElement()) {
         y += 90;
      }

      p[11] = y - this.sbContentY();
      return p;
   }

   private int sbContentH() {
      return this.activeElement < 0 ? 0 : this.sbLayout()[11];
   }

   private int iconGridHeight() {
      List<String> names = TransportAssets.iconNames();
      int total = names.size() + 1;
      int cols = Math.max(1, (this.sbW() - 24) / 30);
      int rows = (total + cols - 1) / cols;
      return rows * 30 + (this.activeElement == 4 ? 20 : 0) + 8;
   }

   private void drawSidebar(GuiGraphics graphics, int mouseX, int mouseY) {
      if (this.activeElement >= 0) {
         int w = this.sbW();
         int h = this.sbH();
         Font font = Minecraft.getInstance().font;
         graphics.fill(0, 0, w, h, -535818216);
         drawFrame(graphics, 0, 0, w, h, -11513752);
         String header = tr("cnpcplus.transporter.editor.title") + " " + tr(ELEM_LABEL[this.activeElement]);
         float hs = TransportText.fit(font, header, w - 60);
         TransportText.draw(graphics, font, header, 4, 5, hs, -10496, false);
         int closeX = w - 48;
         boolean hoverClose = inRect(mouseX, mouseY, closeX, 3, 44, 16);
         graphics.fill(closeX, 3, closeX + 44, 19, hoverClose ? -935698550 : 1610612736);
         drawFrame(graphics, closeX, 3, 44, 16, -11513752);
         TransportText.draw(graphics, font, tr("cnpcplus.transporter.editor.close"), closeX + 10, 5, 1.0F, -1, false);
         int contentH = this.sbContentH();
         int maxScroll = Math.max(0, contentH - (h - this.sbHeadH() - 4));
         if (this.sbScroll > maxScroll) {
            this.sbScroll = maxScroll;
         }

         if (this.sbScroll < 0) {
            this.sbScroll = 0;
         }

         graphics.enableScissor(0, this.sbHeadH(), w, h);
         int[] p = this.sbLayout();
         int half = (w - 16) / 2;
         if (this.isTextElement()) {
            int y = p[0];
            graphics.drawString(font, tr("cnpcplus.transporter.editor.size"), 4, y + 3, -3355444, false);
            this.place(61, 30, y + 1, this.sbFieldW());
         }

         if (this.isIconElement()) {
            int y = p[1];
            graphics.drawString(font, tr("cnpcplus.transporter.editor.iconPct"), half, y + 3, -3355444, false);
            this.place(62, half + 30, y + 1, this.sbFieldW());
         }

         int yxy = p[2];
         graphics.drawString(font, "X", 4, yxy + 3, -3355444, false);
         this.place(63, 20, yxy + 1, this.sbFieldW());
         graphics.drawString(font, "Y", half, yxy + 3, -3355444, false);
         this.place(64, half + 20, yxy + 1, this.sbFieldW());
         if (this.isRowElement()) {
            int y = p[3];
            graphics.drawString(font, tr("cnpcplus.transporter.editor.name"), 4, y + 3, -3355444, false);
            int dy = p[4];
            boolean own = this.selectedName.equals(this.ownKey);
            int dx = 4;
            int dw = this.sbW() - 16;
            boolean hover = !own && inRect(mouseX, mouseY, dx, dy, dw, 16);
            graphics.fill(dx, dy, dx + dw, dy + 16, own ? 1073741824 : (hover ? -934666208 : 1610612736));
            drawFrame(graphics, dx, dy, dw, 16, own ? -12566440 : -8372160);
            TransportText.draw(
               graphics,
               font,
               own ? tr("cnpcplus.transporter.editor.deleteOwn") : tr("cnpcplus.transporter.editor.delete"),
               dx + 6,
               dy + 4,
               1.0F,
               own ? -8355712 : -40864,
               false
            );
         }

         if (this.hasContent()) {
            GuiTextArea area = this.textArea();
            if (area != null) {
               area.x = 4;
               area.y = p[6];
               area.visible = true;
            }

            int btnY = p[7];

            for (int i = 0; i < FMT_LABEL.length; i++) {
               int bw = (this.sbW() - 16) / FMT_LABEL.length;
               int bx = 4 + i * bw;
               boolean hover = inRect(mouseX, mouseY, bx, btnY, bw - 2, 16);
               graphics.fill(bx, btnY, bx + bw - 2, btnY + 16, hover ? -935698550 : 1610612736);
               drawFrame(graphics, bx, btnY, bw - 2, 16, -11513752);
               String label = tr(FMT_LABEL[i]);
               float fit = TransportText.fit(font, label, bw - 6);
               TransportText.draw(graphics, font, label, bx + 3, btnY + 4, fit, -10496, false);
            }
         }

         if (this.isTextElement()) {
            int y = p[8];
            graphics.drawString(font, tr("cnpcplus.transporter.editor.color"), 4, y + 2, -7811841, false);
            int cur = this.currentColor();
            int py = y + 14;

            for (int i = 0; i < PALETTE.length; i++) {
               int cx = 4 + i % 8 * 16;
               int cy = py + i / 8 * 16;
               graphics.fill(cx, cy, cx + 14, cy + 14, 0xFF000000 | PALETTE[i]);
               drawFrame(graphics, cx, cy, 14, 14, PALETTE[i] == cur ? -10496 : -12566440);
            }
         }

         if (this.isIconElement()) {
            int y = p[9];
            this.drawIconGrid(graphics, mouseX, mouseY, y);
         }

         if (this.isImageElement()) {
            int y = p[10];
            graphics.drawString(font, tr("cnpcplus.transporter.editor.imageMode"), 4, y + 2, -7811841, false);
            int by = y + 14;
            int bw = this.imageModeBtnW();
            int cur = this.currentImageMode();

            for (int i = 0; i < IMG_MODE_VALUE.length; i++) {
               int bx = 4 + i * (bw + 4);
               boolean sel = IMG_MODE_VALUE[i] == cur;
               boolean hover = inRect(mouseX, mouseY, bx, by, bw, 16);
               graphics.fill(bx, by, bx + bw, by + 16, sel ? -926383074 : (hover ? -935698550 : 1610612736));
               drawFrame(graphics, bx, by, bw, 16, sel ? -10496 : -11513752);
               TransportText.draw(graphics, font, tr(IMG_MODE_LABEL[i]), bx + 4, by + 4, 1.0F, sel ? -10496 : -1, false);
            }

            TransportText.draw(graphics, font, tr("cnpcplus.transporter.editor.dragPng"), 4, by + 16 + 8, 1.0F, -5592406, false);
         }

         graphics.disableScissor();
         if (maxScroll > 0) {
            int trackX = w - 6;
            int trackH = h - this.sbHeadH() - 4;
            graphics.fill(trackX, this.sbHeadH(), trackX + 4, this.sbHeadH() + trackH, 1610612736);
            int thumbH = Math.max(20, trackH * (h - this.sbHeadH() - 4) / contentH);
            int thumbY = this.sbHeadH() + (maxScroll == 0 ? 0 : (trackH - thumbH) * this.sbScroll / maxScroll);
            graphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbH, -7303000);
         }
      }
   }

   private void drawIconGrid(GuiGraphics graphics, int mouseX, int mouseY, int y) {
      Font font = Minecraft.getInstance().font;
      List<String> names = TransportAssets.iconNames();
      int total = names.size() + 1;
      int gx = 4;
      int gw = this.sbW() - 24;
      int cols = Math.max(1, gw / 30);
      int colW = gw / cols;
      boolean dual = this.activeElement == 4;
      if (dual) {
         int bw = (this.sbW() - 16) / 2 - 2;

         for (int i = 0; i < 2; i++) {
            int bx = 4 + i * (bw + 4);
            boolean hover = inRect(mouseX, mouseY, bx, y, bw, 16);
            graphics.fill(bx, y, bx + bw, y + 16, this.iconSelMode == i ? -926383074 : (hover ? -935698550 : 1610612736));
            drawFrame(graphics, bx, y, bw, 16, this.iconSelMode == i ? -10496 : -11513752);
            TransportText.draw(
               graphics,
               font,
               tr(i == 0 ? "cnpcplus.transporter.editor.iconNormal" : "cnpcplus.transporter.editor.iconSelected"),
               bx + 4,
               y + 4,
               1.0F,
               this.iconSelMode == i ? -10496 : -1,
               false
            );
         }

         y += 20;
      }

      this.drawGrid(graphics, mouseX, mouseY, gx, y, gw, cols, colW, names, total, dual && this.iconSelMode == 1);
   }

   private void drawGrid(
      GuiGraphics graphics, int mouseX, int mouseY, int gx, int gy, int gw, int cols, int colW, List<String> names, int total, boolean selectedSet
   ) {
      Font font = Minecraft.getInstance().font;
      String current = this.currentIcon(selectedSet);

      for (int idx = 0; idx < total; idx++) {
         int row = idx / cols;
         int col = idx % cols;
         int cy = gy + row * 30;
         int cx = gx + col * colW;
         String name = idx == 0 ? "" : names.get(idx - 1);
         boolean selected = name.equals(current);
         boolean hover = inRect(mouseX, mouseY, cx, cy, colW - 2, 28);
         graphics.fill(cx, cy, cx + colW - 2, cy + 30 - 2, selected ? -926383074 : (hover ? -2143658102 : 1610612736));
         drawFrame(graphics, cx, cy, colW - 2, 28, selected ? -10496 : -12566440);
         if (idx == 0) {
            String def = tr("cnpcplus.transporter.editor.default");
            float s = TransportText.fit(font, def, colW - 8);
            TransportText.draw(
               graphics, font, def, cx + (colW - 2 - TransportText.width(font, def, s)) / 2, cy + (28 - Math.round(9.0F * s)) / 2, s, -3355444, false
            );
         } else {
            int iconSize = Math.min(22, Math.max(8, colW - 8));
            this.drawIcon(graphics, cx + (colW - 2 - iconSize) / 2, cy + (28 - iconSize) / 2, iconSize, name);
         }
      }
   }

   private void place(int id, int x, int y, int w) {
      GuiTextFieldNop f = this.getTextField(id);
      if (f != null) {
         f.setX(x);
         f.setY(y);
         f.setWidth(w);
         f.visible = y >= this.sbHeadH() && y < this.sbH() - 14;
      }
   }

   private void drawHint(GuiGraphics graphics) {
      Font font = Minecraft.getInstance().font;
      String guide = tr("cnpcplus.transporter.editor.guide");
      float gs = TransportText.fit(font, guide, this.width - 20);
      TransportText.draw(graphics, font, guide, (this.width - TransportText.width(font, guide, gs)) / 2, this.height - 12, gs, -6643532, false);
      if (!this.hint.isEmpty() && System.currentTimeMillis() < this.hintUntil) {
         float s = TransportText.fit(font, this.hint, this.width - 20);
         TransportText.draw(graphics, font, this.hint, (this.width - TransportText.width(font, this.hint, s)) / 2, this.height - 24, s, -40864, false);
      }
   }

   private int hitElement(double mx, double my) {
      if (this.activeElement >= 0 && inRect(mx, my, 0, 0, this.sbW(), this.sbH())) {
         return -1;
      } else {
         CompoundTag style = TransportClientCache.panel();
         int tabIconPct = TransportPanelStyle.tabIconSize(style);
         int tabIconSize = Math.round(32 * tabIconPct / 100.0F);
         if (inRect(mx, my, this.sx(90 + (32 - tabIconSize) / 2), this.sy(-11 + (32 - tabIconSize) / 2), this.sw(tabIconSize), this.sh(tabIconSize))) {
            return 6;
         } else if (this.inText(
            mx,
            my,
            128 + TransportPanelStyle.tabX(style),
            -5 - TransportPanelStyle.tabSize(style) / 2 + TransportPanelStyle.tabY(style),
            TransportPanelStyle.tabText(style),
            TransportPanelStyle.tabSize(style)
         )) {
            return 3;
         } else {
            int curIconPct = TransportPanelStyle.curIconSize(style);
            int curIconSize = Math.round(40 * curIconPct / 100.0F);
            if (inRect(
               mx,
               my,
               this.sx(86 + (40 - curIconSize) / 2 + TransportPanelStyle.curX(style)),
               this.sy(464 + (40 - curIconSize) / 2 + TransportPanelStyle.curY(style)),
               this.sw(curIconSize),
               this.sh(curIconSize)
            )) {
               return 5;
            } else if (this.inText(
               mx,
               my,
               136 + TransportPanelStyle.curX(style),
               480 + TransportPanelStyle.curY(style),
               this.displayName(this.selectedName),
               TransportPanelStyle.curSize(style)
            )) {
               return 1;
            } else if (inRect(
               mx, my, this.sx(500 + TransportPanelStyle.introX(style)), this.sy(342 + TransportPanelStyle.introY(style)), this.sw(440), this.sh(178)
            )) {
               return 2;
            } else {
               return inRect(mx, my, this.sx(500), this.sy(44), this.sw(440), this.sh(282)) ? 7 : this.hitRow(mx, my);
            }
         }
      }
   }

   private int hitRow(double mx, double my) {
      Font font = Minecraft.getInstance().font;
      int rowSize = TransportPanelStyle.rowSize(TransportClientCache.panel());

      for (int i = 0; i < 5; i++) {
         if (this.getButton(100 + i) instanceof GuiTransportRowButton row && row.visible && row.entryName != null && !row.entryName.isEmpty()) {
            int h = row.getHeight();
            int iconSize = Math.min(40, h - 8);
            int iconX = row.getX() + 10;
            int iconY = row.getY() + (h - iconSize) / 2;
            if (inRect(mx, my, iconX, iconY, iconSize, iconSize)) {
               this.selectRow(row.entryName);
               return 4;
            }

            float textScale = row.getWidth() / 372.0F * rowSize / 9.0F;
            int textX = iconX + iconSize + 10;
            int textY = row.getY() + Math.round((h - 9.0F * textScale) / 2.0F);
            int textW = Math.max(4, Math.round(font.width(this.displayName(row.entryName)) * textScale));
            int textH = Math.max(8, Math.round(9.0F * textScale));
            if (inRect(mx, my, textX, textY - 2, textW, textH + 2)) {
               this.selectRow(row.entryName);
               return 0;
            }
         }
      }

      return -1;
   }

   private boolean inText(double mx, double my, int dx, int dy, String text, int size) {
      if (text != null && !text.isEmpty()) {
         Font font = Minecraft.getInstance().font;
         int w = Math.max(4, Math.round(font.width(text) * (size / 9.0F))) + 2;
         int h = Math.max(8, size);
         return inRect(mx, my, this.sx(dx), this.sy(dy), this.sw(w), this.sh(h));
      } else {
         return false;
      }
   }

   private void selectRow(String name) {
      if (!name.equals(this.selectedName)) {
         this.selectedName = name;
         this.lastClick = name;
         this.lastClickMs = System.currentTimeMillis();
         this.syncFields();
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      if (delta == 0.0) {
         return false;
      }

      if (this.activeElement >= 0 && inRect(mouseX, mouseY, 0, 0, this.sbW(), this.sbH())) {
         int maxScroll = Math.max(0, this.sbContentH() - (this.sbH() - this.sbHeadH() - 4));
         if (maxScroll <= 0) {
            return true;
         }

         this.sbScroll = Math.max(0, Math.min(maxScroll, this.sbScroll + (delta > 0.0 ? -18 : 18)));
         this.syncFields();
         return true;
      } else {
         int total = this.filtered.size();
         int maxOff = Math.max(0, total - 5);
         if (maxOff <= 0) {
            return false;
         } else {
            int lx = this.sx(74);
            int ly = this.sy(88);
            int lw = this.sw(404);
            int lh = this.sh(354);
            if (!(mouseX < lx) && !(mouseX > lx + lw) && !(mouseY < ly) && !(mouseY > ly + lh)) {
               this.offset = Math.max(0, Math.min(maxOff, this.offset + (delta > 0.0 ? -1 : 1)));
               this.refreshRows();
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      return super.keyPressed(key, scanCode, modifiers);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         GuiTextFieldNop hit = this.fieldAt(mouseX, mouseY);
         if (hit != null) {
            GuiTextArea area = this.textArea();
            if (area != null) {
               area.active = false;
               area.clicked = false;
            }

            this.setFocused(hit);
            return super.mouseClicked(mouseX, mouseY, button);
         }

         GuiTextArea area = this.textArea();
         if (area != null && area.visible && area.enabled && inRect(mouseX, mouseY, area.x, area.y, area.width, area.height)) {
            this.setFocused(null);
            GuiTextFieldNop.unfocus();
            area.mouseClicked(mouseX, mouseY, button);
            this.areaAnchor = area instanceof TextAreaSelectionAccess acc ? acc.cnpcplus$selectionStart() : -1;
            this.areaDragging = this.areaAnchor >= 0;
            return true;
         }

         if (this.handleSidebarClick(mouseX, mouseY)) {
            return true;
         }

         this.rowDragKey = "";

         for (int i = 0; i < 5; i++) {
            if (this.getButton(100 + i) instanceof GuiTransportRowButton r
               && r.visible
               && inRect(mouseX, mouseY, r.getX(), r.getY(), r.getWidth(), r.getHeight())) {
               if (this.search.isEmpty()) {
                  this.rowDragKey = r.entryName;
                  this.rowDragX = mouseX;
                  this.rowDragY = mouseY;
                  this.rowOrderChanged = false;
               } else {
                  this.setHint(tr("cnpcplus.transporter.editor.sortSearch"));
               }
               break;
            }
         }

         int hitEl = this.hitElement(mouseX, mouseY);
         if (hitEl >= 0) {
            this.setActiveElement(this.activeElement == hitEl ? -1 : hitEl);
            return true;
         }

         for (int i = 0; i < 5; i++) {
            if (this.getButton(100 + i) instanceof GuiTransportRowButton r
               && r.visible
               && inRect(mouseX, mouseY, r.getX(), r.getY(), r.getWidth(), r.getHeight())) {
               this.selectRow(r.entryName);
               return true;
            }
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   private GuiTextFieldNop fieldAt(double mx, double my) {
      for (GuiTextFieldNop f : this.wrapper.textfields.values()) {
         if (f != null && f.visible && f.enabled && inRect(mx, my, f.getX(), f.getY(), f.getWidth(), f.getHeight())) {
            return f;
         }
      }

      return null;
   }

   public boolean mouseDragged(double x, double y, int button, double dragX, double dragY) {
      if (button == 0 && !this.rowDragKey.isEmpty()) {
         if (Math.abs(x - this.rowDragX) + Math.abs(y - this.rowDragY) < 4.0) {
            return true;
         }

         int top = this.sy(98);
         int bottom = this.sy(448);
         long now = System.currentTimeMillis();
         if ((y < top || y >= bottom) && now - this.rowScrollMs >= 120L) {
            int max = Math.max(0, this.filtered.size() - 5);
            this.offset = Math.max(0, Math.min(max, this.offset + (y < top ? -1 : 1)));
            this.rowScrollMs = now;
         }

         int target = this.offset + Math.max(0, Math.min(4, (int)((y - top) / this.sh(70))));
         int from = this.filtered.indexOf(this.rowDragKey);
         target = Math.min(this.filtered.size() - 1, target);
         if (from >= 0 && target >= 0 && from != target) {
            this.filtered.add(target, this.filtered.remove(from));
            int[] ids = this.filtered.stream().map(TransportClientCache::editMeta).filter(Objects::nonNull).mapToInt(m -> m.getInt("Id")).toArray();
            TransportClientCache.panel().putIntArray("EntryOrder", ids);
            this.markPanelDirty();
            this.rowOrderChanged = true;
            this.dirty = this.edited = true;
         }

         this.refreshRows();
         return true;
      } else {
         GuiEventListener focused = this.getFocused();
         if (focused != null && focused.mouseDragged(x, y, button, dragX, dragY)) {
            return true;
         } else {
            GuiTextArea area = this.textArea();
            if (button == 0 && this.areaDragging && area != null && area.active && area.visible && area.enabled && area instanceof TextAreaSelectionAccess acc) {
               int anchor = this.areaAnchor >= 0 ? this.areaAnchor : acc.cnpcplus$selectionStart();
               int pos = acc.cnpcplus$selectionPos(x, y);
               acc.cnpcplus$select(Math.min(anchor, pos), Math.max(anchor, pos), pos);
               return true;
            } else {
               return super.mouseDragged(x, y, button, dragX, dragY);
            }
         }
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      this.areaDragging = false;
      if (button == 0 && !this.rowDragKey.isEmpty()) {
         this.rowDragKey = "";
         if (this.rowOrderChanged) {
            this.commit(false);
         }

         this.rowOrderChanged = false;
         return true;
      } else {
         return super.mouseReleased(x, y, button);
      }
   }

   private boolean handleSidebarClick(double mouseX, double mouseY) {
      if (this.activeElement < 0) {
         return false;
      }

      if (!inRect(mouseX, mouseY, 0, 0, this.sbW(), this.sbH())) {
         return false;
      }

      int closeX = this.sbW() - 48;
      if (inRect(mouseX, mouseY, closeX, 3, 44, 16)) {
         this.activeElement = -1;
         this.syncFields();
         return true;
      }

      int[] p = this.sbLayout();
      if (this.hasContent() && p[7] >= 0) {
         int btnY = p[7];

         for (int i = 0; i < FMT_LABEL.length; i++) {
            int bw = (this.sbW() - 16) / FMT_LABEL.length;
            int bx = 4 + i * bw;
            if (inRect(mouseX, mouseY, bx, btnY, bw - 2, 16)) {
               this.applyFormatToContent(FMT_FLAG[i]);
               return true;
            }
         }
      }

      if (this.isRowElement() && p[4] >= 0) {
         int dy = p[4];
         int dw = this.sbW() - 16;
         if (inRect(mouseX, mouseY, 4, dy, dw, 16)) {
            this.deleteEntry(this.selectedName);
            return true;
         }
      }

      if (this.isTextElement()) {
         int py = p[8] + 14;

         for (int i = 0; i < PALETTE.length; i++) {
            int cx = 4 + i % 8 * 16;
            int cy = py + i / 8 * 16;
            if (inRect(mouseX, mouseY, cx, cy, 14, 14)) {
               this.applyColorToContent(PALETTE[i]);
               return true;
            }
         }
      }

      if (this.isIconElement()) {
         List<String> names = TransportAssets.iconNames();
         int total = names.size() + 1;
         int gx = 4;
         int gw = this.sbW() - 24;
         int cols = Math.max(1, gw / 30);
         int colW = gw / cols;
         boolean dual = this.activeElement == 4;
         int gy = p[9];
         if (dual) {
            int bw = (this.sbW() - 16) / 2 - 2;

            for (int i = 0; i < 2; i++) {
               int bx = 4 + i * (bw + 4);
               if (inRect(mouseX, mouseY, bx, gy, bw, 16)) {
                  this.iconSelMode = i;
                  playClick();
                  return true;
               }
            }

            gy += 20;
         }

         int col = (int)Math.floor((mouseX - gx) / colW);
         int row = (int)Math.floor((mouseY - gy) / 30.0);
         if (col >= 0 && col < cols && row >= 0) {
            int idx = row * cols + col;
            if (idx < 0 || idx > names.size()) {
               return false;
            } else if (this.activeElement == 4 && TransportClientCache.editMeta(this.selectedName) == null) {
               this.setHint(tr("cnpcplus.transporter.editor.hint.select"));
               return true;
            } else {
               this.applyIcon(idx == 0 ? "" : names.get(idx - 1), dual && this.iconSelMode == 1);
               this.commit(true);
               return true;
            }
         } else {
            return false;
         }
      } else {
         if (this.isImageElement()) {
            int by = p[10] + 14;
            int bw = this.imageModeBtnW();

            for (int i = 0; i < IMG_MODE_VALUE.length; i++) {
               int bx = 4 + i * (bw + 4);
               if (inRect(mouseX, mouseY, bx, by, bw, 16)) {
                  CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
                  if (meta == null) {
                     return true;
                  }

                  meta.putInt("ImageMode", IMG_MODE_VALUE[i]);
                  this.commit(true);
                  return true;
               }
            }
         }

         return false;
      }
   }

   private void setActiveElement(int i) {
      this.activeElement = i;
      this.sbScroll = 0;
      this.setFocused(null);
      GuiTextFieldNop.unfocus();
      this.syncFields();
   }

   private void syncFields() {
      GuiTextFieldNop size = this.getTextField(61);
      GuiTextFieldNop fx = this.getTextField(63);
      GuiTextFieldNop fy = this.getTextField(64);
      if (size != null && fx != null && fy != null) {
         boolean textElement = this.isTextElement();
         boolean iconElement = this.isIconElement();
         boolean rowElement = this.isRowElement();
         boolean imageElement = this.isImageElement();
         this.syncing = true;
         size.enabled = textElement;
         GuiTextFieldNop iconPct = this.getTextField(62);
         if (iconPct != null) {
            iconPct.enabled = iconElement;
         }

         fx.enabled = this.activeElement >= 0;
         fy.enabled = this.activeElement >= 0;
         if (textElement) {
            size.setValue(String.valueOf(this.currentSize()));
         }

         if (iconElement && iconPct != null) {
            iconPct.setValue(String.valueOf(this.currentIconPct()));
         }

         if (this.activeElement >= 0) {
            fx.setValue(String.valueOf(this.currentOffset(true)));
            fy.setValue(String.valueOf(this.currentOffset(false)));
         }

         GuiTextArea area = this.textArea();
         if (area != null) {
            area.visible = this.hasContent();
            area.enabled = area.visible;
            String key = this.selectedName + "#" + this.activeElement;
            boolean switched = !key.equals(this.areaKey);
            this.areaKey = key;
            if (area.visible) {
               String next = this.currentContent();
               if (switched || !next.equals(area.getText())) {
                  area.setText(next);
                  if (area instanceof TextAreaSelectionAccess acc) {
                     acc.cnpcplus$clearSelection();
                  }

                  this.areaAnchor = -1;
               }
            }
         }

         this.syncing = false;
      }
   }

   private GuiTextArea textArea() {
      for (IGui comp : this.wrapper.components) {
         if (comp instanceof GuiTextArea area && area.id == 67) {
            return area;
         }
      }

      return null;
   }

   private int currentSize() {
      CompoundTag panel = TransportClientCache.panel();
      if (this.activeElement == 0) {
         CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
         int pct = meta == null ? -1 : meta.getInt("TextSize");
         int base = TransportPanelStyle.rowSize(panel);
         return pct > 0 ? Math.max(6, Math.min(48, Math.round(base * pct / 100.0F))) : base;
      }

      return switch (this.activeElement) {
         case 1 -> TransportPanelStyle.curSize(panel);
         case 2 -> TransportPanelStyle.introSize(panel);
         case 3 -> TransportPanelStyle.tabSize(panel);
         default -> 12;
      };
   }

   private int currentColor() {
      CompoundTag panel = TransportClientCache.panel();
      CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
      int base;
      String spans;
      if (this.activeElement == 0) {
         int c = meta == null ? -1 : meta.getInt("TextColor");
         base = c >= 0 ? c & 16777215 : TransportPanelStyle.rowColor(panel);
         spans = meta == null ? "" : meta.getString("NameSpans");
      } else {
         switch (this.activeElement) {
            case 1:
               base = TransportPanelStyle.curColor(panel);
               spans = meta == null ? "" : meta.getString("NameSpans");
               break;
            case 2:
               base = TransportPanelStyle.introColor(panel);
               spans = meta == null ? "" : meta.getString("DescSpans");
               break;
            case 3:
               base = TransportPanelStyle.tabColor(panel);
               spans = panel.getString("TabSpans");
               break;
            default:
               base = 16777215;
               spans = "";
         }
      }

      if (!this.isTextElement()) {
         return base & 16777215;
      }

      int len = this.contentLength();
      if (len <= 0) {
         return base & 16777215;
      }

      int[] sel = this.selectionRange();
      int index;
      if (sel != null) {
         index = sel[0];
      } else {
         GuiTextArea area = this.textArea();
         int before = area == null ? 0 : area.getSelectionBeforeText().length();
         if (this.activeElement == 1) {
            before -= this.currentPrefixLen();
         }

         index = Math.max(0, Math.min(before, len - 1));
      }

      return TransportSpans.colorAt(TransportSpans.parse(spans), index, base) & 16777215;
   }

   private int currentOffset(boolean xAxis) {
      CompoundTag panel = TransportClientCache.panel();

      return switch (this.activeElement) {
         case 0, 4 -> xAxis ? TransportPanelStyle.rowX(panel) : TransportPanelStyle.rowY(panel);
         case 1, 5 -> xAxis ? TransportPanelStyle.curX(panel) : TransportPanelStyle.curY(panel);
         case 2 -> xAxis ? TransportPanelStyle.introX(panel) : TransportPanelStyle.introY(panel);
         case 3, 6 -> xAxis ? TransportPanelStyle.tabX(panel) : TransportPanelStyle.tabY(panel);
         case 7 -> {
            CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
            yield meta == null ? 0 : meta.getInt(xAxis ? "ImgX" : "ImgY");
         }
         default -> 0;
      };
   }

   private int currentImageMode() {
      CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
      int mode = meta == null ? 4 : meta.getInt("ImageMode");
      return mode == 0 ? 4 : mode;
   }

   private int currentIconPct() {
      if (this.activeElement == 4) {
         CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
         int v = meta == null ? 100 : meta.getInt("IconSize");
         return v <= 0 ? 100 : v;
      } else {
         CompoundTag panel = TransportClientCache.panel();
         return this.activeElement == 5 ? TransportPanelStyle.curIconSize(panel) : TransportPanelStyle.tabIconSize(panel);
      }
   }

   private String currentContent() {
      if (this.activeElement == 2) {
         CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
         return meta == null ? "" : meta.getString("Desc");
      } else if (this.activeElement == 3) {
         return TransportPanelStyle.tabText(TransportClientCache.panel());
      } else if (this.activeElement == 1) {
         return tr("cnpcplus.transporter.current") + "：" + this.plainName(this.selectedName);
      } else {
         return this.activeElement == 0 ? this.plainName(this.selectedName) : "";
      }
   }

   private int currentPrefixLen() {
      return (tr("cnpcplus.transporter.current") + "：").length();
   }

   private int contentLength() {
      return this.activeElement != 1 && this.activeElement != 0 ? this.currentContent().length() : this.plainName(this.selectedName).length();
   }

   private void applyColorToContent(int rgb) {
      if (this.hasContent()) {
         int[] sel = this.selectionRange();
         if (sel == null) {
            this.setHint(tr("cnpcplus.transporter.editor.selectText"));
         } else {
            this.applySpans(sel[0], sel[1], rgb, 0, false);
         }
      }
   }

   private void applyFormatToContent(int flag) {
      if (this.hasContent()) {
         int[] sel = this.selectionRange();
         if (sel == null) {
            this.setHint(tr("cnpcplus.transporter.editor.selectText"));
         } else {
            if (flag == -1) {
               this.applySpans(sel[0], sel[1], -2, 0, false);
            } else {
               this.applySpans(sel[0], sel[1], -1, flag, true);
            }
         }
      }
   }

   private int[] selectionRange() {
      GuiTextArea area = this.textArea();
      if (area == null) {
         return null;
      }

      String text = area.getText() == null ? "" : area.getText();
      String before = area.getSelectionBeforeText();
      String after = area.getSelectionAfterText();
      if (text.length() <= before.length() + after.length()) {
         return null;
      }

      int start = before.length();
      int end = text.length() - after.length();
      if (this.activeElement == 1) {
         int prefix = this.currentPrefixLen();
         start -= prefix;
         end -= prefix;
      }

      if (this.activeElement == 0 || this.activeElement == 1) {
         int len = this.plainName(this.selectedName).length();
         start = Math.max(0, Math.min(start, len));
         end = Math.max(0, Math.min(end, len));
      }

      return end <= start ? null : new int[]{start, end};
   }

   private void applySpans(int start, int end, int rgb, int flags, boolean toggle) {
      if (end > start) {
         if (this.activeElement == 0 || this.activeElement == 1) {
            CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
            if (meta == null) {
               return;
            }

            String cur = meta.getString("NameSpans");
            meta.putString("NameSpans", TransportSpans.apply(cur, start, end, rgb, flags, toggle));
            this.commit(true);
         } else if (this.activeElement == 3) {
            CompoundTag panel = TransportClientCache.panel();
            String cur = panel.getString("TabSpans");
            panel.putString("TabSpans", TransportSpans.apply(cur, start, end, rgb, flags, toggle));
            this.commit(false);
         } else {
            CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
            if (meta == null) {
               return;
            }

            String cur = meta.getString("DescSpans");
            meta.putString("DescSpans", TransportSpans.apply(cur, start, end, rgb, flags, toggle));
            this.commit(true);
         }

         playClick();
      }
   }

   private String currentIcon(boolean selectedSet) {
      if (this.activeElement == 4) {
         CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
         if (meta == null) {
            return "";
         } else {
            return selectedSet ? meta.getString("IconSel") : meta.getString("Icon");
         }
      } else if (this.activeElement == 5) {
         return TransportPanelStyle.curIcon(TransportClientCache.panel());
      } else {
         return this.activeElement == 6 ? TransportPanelStyle.tabIcon(TransportClientCache.panel()) : "";
      }
   }

   private void applySize(int raw) {
      if (this.activeElement == 0) {
         CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
         if (meta != null) {
            int base = TransportPanelStyle.rowSize(TransportClientCache.panel());
            int pct = Math.max(25, Math.min(400, Math.round(raw * 100.0F / Math.max(1, base))));
            meta.putInt("TextSize", pct);
         }
      } else {
         CompoundTag panel = TransportClientCache.panel();
         switch (this.activeElement) {
            case 1:
               TransportPanelStyle.putSize(panel, "CurSize", raw);
               break;
            case 2:
               TransportPanelStyle.putSize(panel, "IntroSize", raw);
               break;
            case 3:
               TransportPanelStyle.putSize(panel, "TabSize", raw);
         }
      }
   }

   private void applyOffset(boolean xAxis, int v) {
      CompoundTag panel = TransportClientCache.panel();
      switch (this.activeElement) {
         case 0:
         case 4:
            if (xAxis) {
               TransportPanelStyle.putOffset(panel, "RowX", v);
            } else {
               TransportPanelStyle.putOffset(panel, "RowY", v);
            }
            break;
         case 1:
         case 5:
            if (xAxis) {
               TransportPanelStyle.putOffset(panel, "CurX", v);
            } else {
               TransportPanelStyle.putOffset(panel, "CurY", v);
            }
            break;
         case 2:
            if (xAxis) {
               TransportPanelStyle.putOffset(panel, "IntroX", v);
            } else {
               TransportPanelStyle.putOffset(panel, "IntroY", v);
            }
            break;
         case 3:
         case 6:
            if (xAxis) {
               TransportPanelStyle.putOffset(panel, "TabX", v);
            } else {
               TransportPanelStyle.putOffset(panel, "TabY", v);
            }
            break;
         case 7:
            CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
            if (meta != null) {
               meta.putInt(xAxis ? "ImgX" : "ImgY", v);
            }
      }
   }

   private void applyIconPct(int raw) {
      if (this.activeElement == 4) {
         CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
         if (meta != null) {
            meta.putInt("IconSize", Math.max(25, Math.min(400, raw)));
         }
      } else {
         CompoundTag panel = TransportClientCache.panel();
         if (this.activeElement == 5) {
            TransportPanelStyle.putIconPct(panel, "CurIconSize", raw);
         } else if (this.activeElement == 6) {
            TransportPanelStyle.putIconPct(panel, "TabIconSize", raw);
         }
      }
   }

   private void applyIcon(String name, boolean selectedSet) {
      if (this.activeElement == 4) {
         CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
         if (meta == null) {
            return;
         }

         if (selectedSet) {
            meta.putString("IconSel", name);
         } else {
            meta.putString("Icon", name);
            String sel = meta.getString("IconSel");
            if (sel == null || sel.isEmpty()) {
               meta.putString("IconSel", name);
            }
         }
      } else if (this.activeElement == 5) {
         TransportClientCache.panel().putString("CurIcon", TransportKeys.sanitize(name));
      } else if (this.activeElement == 6) {
         TransportClientCache.panel().putString("TabIcon", TransportKeys.sanitize(name));
      }
   }

   private void applyContent(String raw) {
      String v = raw == null ? "" : raw;
      if (this.activeElement == 2) {
         CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
         if (meta != null) {
            meta.putString("Desc", v);
         }
      } else if (this.activeElement == 3) {
         TransportClientCache.panel().putString("TabText", v);
      } else if (this.activeElement == 1) {
         String prefix = tr("cnpcplus.transporter.current") + "：";
         String name = v.startsWith(prefix) ? v.substring(prefix.length()) : v;
         this.applyName(name.trim());
      } else if (this.activeElement == 0) {
         this.applyName(v.trim());
      }
   }

   private void applyName(String raw) {
      String key = this.selectedName;
      if (key != null && !key.isEmpty()) {
         String newName = raw.length() > 64 ? raw.substring(0, 64) : raw;
         CompoundTag meta = TransportClientCache.editMeta(key);
         if (meta != null && !newName.isEmpty() && !newName.equals(this.plainName(key))) {
            meta.putString("Name", newName);
            if (key.equals(this.ownKey)) {
               this.syncParentName(newName);
            }

            this.refreshRows();
         }
      }
   }

   private TransportLocation currentLocation() {
      if (!(this.wrapper.parent instanceof GuiNpcTransporter parent)) {
         return this.location;
      } else {
         TransportLocation current = parent.location;
         return current != null && String.valueOf(current.id).equals(this.ownKey) ? current : null;
      }
   }

   private void syncParentName(String newName) {
      TransportLocation current = this.currentLocation();
      if (current != null && !newName.isEmpty()) {
         current.name = newName;
         if (this.wrapper.parent instanceof GuiNpcTransporter parent) {
            GuiTextFieldNop tf = parent.getTextField(0);
            if (tf != null && !newName.equals(tf.getValue())) {
               tf.setValue(newName);
            }
         }
      }
   }

   private void setHint(String msg) {
      this.hint = msg;
      this.hintUntil = System.currentTimeMillis() + 5000L;
   }

   private static void playClick() {
      try {
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      } catch (Throwable var1) {
      }
   }

   private void markPanelDirty() {
      CompoundTag p = TransportClientCache.panel();

      for (String key : p.getAllKeys()) {
         if (p.contains(key)) {
            this.panelLocal.put(key, p.get(key));
         }
      }
   }

   private void markEntryDirty(String name) {
      CompoundTag meta = TransportClientCache.editMeta(name);
      if (meta != null) {
         CompoundTag t = new CompoundTag();
         copyEntry(meta, t);
         this.entryLocal.put(name, t);
      }
   }

   private static void copyEntry(CompoundTag src, CompoundTag dst) {
      if (src != null && dst != null) {
         dst.putString("Name", src.getString("Name"));
         dst.putString("Icon", src.getString("Icon"));
         dst.putString("IconSel", src.getString("IconSel"));
         dst.putString("Image", src.getString("Image"));
         dst.putInt("ImageMode", src.getInt("ImageMode"));
         dst.putInt("IconSize", src.getInt("IconSize"));
         dst.putInt("ImageZoom", src.getInt("ImageZoom"));
         dst.putInt("TextColor", src.getInt("TextColor"));
         dst.putInt("TextSize", src.getInt("TextSize"));
         dst.putString("Desc", src.getString("Desc"));
         dst.putString("DescSpans", src.getString("DescSpans"));
         dst.putString("NameSpans", src.getString("NameSpans"));
         dst.putInt("SrcW", src.getInt("SrcW"));
         dst.putInt("SrcH", src.getInt("SrcH"));
         dst.putInt("ImgX", src.getInt("ImgX"));
         dst.putInt("ImgY", src.getInt("ImgY"));
         dst.putInt("ImgScale", src.getInt("ImgScale"));
      }
   }

   private void applyLocal() {
      CompoundTag p = TransportClientCache.panel();

      for (String key : this.panelLocal.getAllKeys()) {
         p.put(key, this.panelLocal.get(key));
      }

      for (Entry<String, CompoundTag> e : this.entryLocal.entrySet()) {
         CompoundTag dst = TransportClientCache.editMeta(e.getKey());
         if (dst != null) {
            for (String key : e.getValue().getAllKeys()) {
               dst.put(key, e.getValue().get(key));
            }
         }
      }
   }

   private String entryKey(String entryName) {
      CompoundTag src = TransportClientCache.editMeta(entryName);
      if (src == null) {
         return entryName;
      }

      int id = src.getInt("Id");
      return id >= 0 ? String.valueOf(id) : entryName;
   }

   private void liveSend(String entryName) {
      CompoundTag panel = TransportClientCache.panel().copy();
      CompoundTag entries = new CompoundTag();
      if (entryName != null && !entryName.isEmpty()) {
         CompoundTag src = TransportClientCache.editMeta(entryName);
         if (src != null) {
            CompoundTag t = new CompoundTag();
            copyEntry(src, t);
            entries.put(this.entryKey(entryName), t);
         }
      }

      PacketDistributor.sendToServer(new PacketTransportMetaSave(this.npcId, panel, entries, false), new CustomPacketPayload[0]);
   }

   private void commit(boolean entryScope) {
      this.markPanelDirty();
      if (entryScope) {
         this.markEntryDirty(this.selectedName);
         this.liveSend(this.selectedName);
      } else {
         this.liveSend(null);
      }

      this.dirty = true;
      this.edited = true;
      if (entryScope && this.ownKey.equals(this.selectedName)) {
         this.syncLocationVisual();
      }

      playClick();
   }

   private void syncLocationVisual() {
      TransportLocation current = this.currentLocation();
      if (current != null && !this.ownKey.isEmpty()) {
         CompoundTag meta = TransportClientCache.editMeta(this.ownKey);
         if (meta != null) {
            this.syncParentName(meta.getString("Name"));

            try {
               TransportVisualMeta m = (TransportVisualMeta)current;
               m.cnpcplus$setIcon(meta.getString("Icon"));
               m.cnpcplus$setIconSel(meta.getString("IconSel"));
               m.cnpcplus$setImage(meta.getString("Image"));
               m.cnpcplus$setImageMode(meta.getInt("ImageMode"));
               m.cnpcplus$setDesc(meta.getString("Desc"));
               m.cnpcplus$setIconSize(meta.getInt("IconSize"));
               m.cnpcplus$setImageZoom(meta.getInt("ImageZoom"));
               m.cnpcplus$setTextColor(meta.getInt("TextColor"));
               m.cnpcplus$setTextSize(meta.getInt("TextSize"));
               m.cnpcplus$setImgX(meta.getInt("ImgX"));
               m.cnpcplus$setImgY(meta.getInt("ImgY"));
               m.cnpcplus$setImgScale(meta.getInt("ImgScale"));
               m.cnpcplus$setSrcW(meta.getInt("SrcW"));
               m.cnpcplus$setSrcH(meta.getInt("SrcH"));
               m.cnpcplus$setDescSpans(meta.getString("DescSpans"));
               m.cnpcplus$setNameSpans(meta.getString("NameSpans"));
            } catch (Throwable t) {
               TransportLog.error("[cnpcplus] transport editor sync location FAILED: " + t);
            }
         }
      }
   }

   public void syncParentLocation() {
      this.applyLocal();
      this.syncLocationVisual();
   }

   private void deleteEntry(String name) {
      if (name != null && !name.isEmpty()) {
         if (name.equals(this.ownKey)) {
            this.setHint(tr("cnpcplus.transporter.editor.hint.ownNoDelete"));
            playClick();
         } else {
            CompoundTag entries = new CompoundTag();
            CompoundTag t = new CompoundTag();
            t.putBoolean("Delete", true);
            entries.put(this.entryKey(name), t);
            PacketDistributor.sendToServer(new PacketTransportMetaSave(this.npcId, new CompoundTag(), entries, true), new CustomPacketPayload[0]);
            String shown = this.plainName(name);
            Map<String, CompoundTag> all = TransportClientCache.allEditMeta();
            all.remove(name);
            this.entryLocal.remove(name);
            if (name.equals(this.selectedName)) {
               this.selectedName = this.ownKey;
            }

            this.applyFilter();
            this.syncFields();
            this.setHint(tr("cnpcplus.transporter.editor.hint.deleted") + " " + shown);
            playClick();
         }
      }
   }

   @Override
   public void cnpcplus$onDrop(List<Path> paths) {
      if (paths != null && !paths.isEmpty()) {
         if (!this.selectedName.isEmpty() && TransportClientCache.editMeta(this.selectedName) != null) {
            Path p = paths.get(0);
            String fn = p.getFileName().toString();
            if (!fn.toLowerCase(Locale.ROOT).endsWith(".png")) {
               this.setHint(tr("cnpcplus.transporter.editor.hint.pngOnly"));
            } else {
               byte[] bytes;
               try {
                  bytes = Files.readAllBytes(p);
               } catch (Exception e) {
                  this.setHint(tr("cnpcplus.transporter.editor.hint.readFail"));
                  return;
               }

               if (bytes.length == 0) {
                  this.setHint(tr("cnpcplus.transporter.editor.hint.empty"));
               } else if (bytes.length > 4194304) {
                  this.setHint(tr("cnpcplus.transporter.editor.hint.tooBig"));
               } else {
                  NativeImage img = null;

                  try {
                     img = NativeImage.read(new ByteArrayInputStream(bytes));
                     if (img.getWidth() > 2048 || img.getHeight() > 2048) {
                        this.setHint(tr("cnpcplus.transporter.editor.hint.tooLarge") + " 2048");
                        return;
                     }
                  } catch (Throwable t) {
                     this.setHint(tr("cnpcplus.transporter.editor.hint.decodeFail"));
                     return;
                  } finally {
                     if (img != null) {
                        try {
                           img.close();
                        } catch (Throwable var20) {
                        }
                     }
                  }

                  String base = TransportKeys.sanitize(fn.substring(0, fn.length() - 4));
                  if (base.isEmpty()) {
                     base = "img";
                  }

                  if (base.length() > 54) {
                     base = base.substring(0, 54);
                  }

                  String key = base + "_" + Integer.toHexString(bytes.hashCode());
                  int chunk = PacketTransportImageChunk.chunkSize();
                  int seq = 0;

                  for (int off = 0; off < bytes.length; seq++) {
                     int len = Math.min(chunk, bytes.length - off);
                     byte[] part = new byte[len];
                     System.arraycopy(bytes, off, part, 0, len);
                     PacketDistributor.sendToServer(new PacketTransportImageChunk(key, seq, part), new CustomPacketPayload[0]);
                     off += chunk;
                  }

                  PacketDistributor.sendToServer(new PacketTransportImageChunk(key, seq, new byte[0]), new CustomPacketPayload[0]);
                  TransportClientCache.acceptImage(key, bytes);
                  CompoundTag meta = TransportClientCache.editMeta(this.selectedName);
                  meta.putString("Image", key);
                  int[] src = TransportClientCache.imageSize(key);
                  if (src != null) {
                     meta.putInt("SrcW", src[0]);
                     meta.putInt("SrcH", src[1]);
                  }

                  this.commit(true);
                  this.setHint(tr("cnpcplus.transporter.editor.hint.imported") + " " + key);
               }
            }
         } else {
            this.setHint(tr("cnpcplus.transporter.editor.hint.selectDrag"));
         }
      }
   }

   public void save() {
      TransportDropHandler.clear(this);
      TransportClientCache.setMetaListener(null);
      this.syncLocationVisual();
      if (this.dirty || this.edited) {
         this.dirty = false;
         this.edited = false;
         this.sendMeta(true);
      }
   }

   private void saveNow() {
      this.syncLocationVisual();
      this.dirty = false;
      this.edited = false;
      this.sendMeta(true);
      playClick();
      this.setHint(tr("cnpcplus.transporter.editor.hint.saving"));
   }

   private void sendMeta(boolean disk) {
      CompoundTag panel = TransportClientCache.panel().copy();
      CompoundTag entries = new CompoundTag();

      for (Entry<String, CompoundTag> e : TransportClientCache.allEditMeta().entrySet()) {
         CompoundTag src = e.getValue();
         if (src != null) {
            CompoundTag t = new CompoundTag();
            copyEntry(src, t);
            entries.put(this.entryKey(e.getKey()), t);
         }
      }

      PacketDistributor.sendToServer(new PacketTransportMetaSave(this.npcId, panel, entries, disk), new CustomPacketPayload[0]);
   }

   private void drawIcon(GuiGraphics graphics, int designX, int designY, int designSize, String iconName) {
      boolean empty = iconName == null || iconName.isEmpty();
      ResourceLocation rl = TransportAssets.icon(iconName);
      int tex = empty ? 32 : 256;
      PoseStack pose = graphics.pose();
      pose.pushPose();
      pose.translate(designX, designY, 0.0F);
      float s = (float)designSize / tex;
      pose.scale(s, s, 1.0F);
      graphics.blit(rl, 0, 0, 0.0F, 0.0F, tex, tex, tex, tex);
      pose.popPose();
   }

   private static String tr(String key, Object... args) {
      String s = I18n.get(key, new Object[0]);
      if (s == null || s.isEmpty()) {
         return key;
      }

      if (args.length == 0) {
         return s;
      }

      Object[] a = new Object[args.length];

      for (int i = 0; i < args.length; i++) {
         a[i] = args[i];
      }

      try {
         return String.format(s, a);
      } catch (Exception e) {
         return s;
      }
   }

   private static boolean inRect(double mx, double my, int x, int y, int w, int h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }

   private static void drawFrame(GuiGraphics g, int x, int y, int w, int h, int color) {
      g.fill(x, y, x + w, y + 1, color);
      g.fill(x, y + h - 1, x + w, y + h, color);
      g.fill(x, y, x + 1, y + h, color);
      g.fill(x + w - 1, y, x + w, y + h, color);
   }

   private static Integer parseInt(String s) {
      if (s == null) {
         return null;
      }

      try {
         return Integer.parseInt(s.trim());
      } catch (NumberFormatException e) {
         return null;
      }
   }

   @Override
   public String cnpcplus$getSelected() {
      return this.selectedName;
   }

   @Override
   public void cnpcplus$setSelected(String name) {
      this.selectedName = name == null ? "" : name;
   }

   @Override
   public List<String> cnpcplus$getVisibleNames() {
      return this.filtered;
   }

   @Override
   public int cnpcplus$getOffset() {
      return this.offset;
   }

   @Override
   public void cnpcplus$setOffset(int offset) {
      this.offset = offset;
   }

   @Override
   public CompoundTag cnpcplus$getMeta(String name) {
      return TransportClientCache.editMeta(name);
   }

   @Override
   public String cnpcplus$getDisplay(String name) {
      return this.displayName(name);
   }
}
