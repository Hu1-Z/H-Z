package top.cnpcplus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.player.GuiTransportSelection;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketPlayerTransport;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.IGuiData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.transport.TransportFare;
import top.cnpcplus.transport.TransportOrder;
import top.cnpcplus.transport.TransportPanelStyle;
import top.cnpcplus.transport.client.GuiTransportRowButton;
import top.cnpcplus.transport.client.ITransportPanelUI;
import top.cnpcplus.transport.client.Pinyin;
import top.cnpcplus.transport.client.TransportAssets;
import top.cnpcplus.transport.client.TransportClientCache;
import top.cnpcplus.transport.client.TransportFareConfirmation;
import top.cnpcplus.transport.client.TransportImage;
import top.cnpcplus.transport.client.TransportText;
import top.cnpcplus.transport.network.PacketTransportTravel;

@Mixin(value = GuiTransportSelection.class, remap = false)
public abstract class MixinGuiTransportSelection extends GuiNPCInterface implements IGuiData, ITransportPanelUI {
   @Shadow(remap = false)
   private GuiCustomScrollNop scroll;
   @Shadow(remap = false)
   protected int imageWidth;
   @Shadow(remap = false)
   protected int guiLeft;
   @Shadow(remap = false)
   protected int guiTop;
   @Unique
   private final List<String> cnpcplus$all = new ArrayList<>();
   @Unique
   private final Map<String, Integer> cnpcplus$ids = new HashMap<>();
   @Unique
   private final List<String> cnpcplus$filtered = new ArrayList<>();
   @Unique
   private String cnpcplus$selected = "";
   @Unique
   private int cnpcplus$offset;
   @Unique
   private String cnpcplus$search = "";
   @Unique
   private String cnpcplus$lastClick = "";
   @Unique
   private long cnpcplus$lastClickMs;
   @Unique
   private float cnpcplus$scale = 1.0F;
   @Unique
   private int cnpcplus$originX;
   @Unique
   private int cnpcplus$originY;
   @Unique
   private boolean cnpcplus$dragging;
   @Unique
   private int cnpcplus$dragStartMouseY;
   @Unique
   private int cnpcplus$dragStartOffset;
   @Unique
   private CompoundTag cnpcplus$fare = new CompoundTag();
   @Unique
   private List<ItemStack> cnpcplus$costs = List.of();
   @Unique
   private boolean cnpcplus$fareReady;
   @Unique
   private boolean cnpcplus$paid;
   @Unique
   private boolean cnpcplus$canTravel;

   @Unique
   private void cnpcplus$layout() {
      float sx = this.width / 952.0F;
      float sy = this.height / 535.0F;
      float fit = Math.min(sx, sy);
      this.cnpcplus$scale = Math.max(0.4F, Math.min(fit * 0.85F, 1.0F));
      this.cnpcplus$originX = (int)((this.width - 952.0F * this.cnpcplus$scale) / 2.0F);
      this.cnpcplus$originY = (int)((this.height - 535.0F * this.cnpcplus$scale) / 2.0F);
   }

   @Unique
   private int cnpcplus$sx(int designX) {
      return this.cnpcplus$originX + Math.round(designX * this.cnpcplus$scale);
   }

   @Unique
   private int cnpcplus$sy(int designY) {
      return this.cnpcplus$originY + Math.round(designY * this.cnpcplus$scale);
   }

   @Unique
   private int cnpcplus$sw(int designW) {
      return Math.max(1, Math.round(designW * this.cnpcplus$scale));
   }

   @Unique
   private int cnpcplus$sh(int designH) {
      return Math.max(1, Math.round(designH * this.cnpcplus$scale));
   }

   @Inject(method = "init", at = @At("TAIL"), require = 1, remap = false)
   private void cnpcplus$rebuild(CallbackInfo ci) {
      GuiTransportSelection self = (GuiTransportSelection)this;
      GuiButtonNop nativeTravel = self.getButton(0);
      if (nativeTravel != null) {
         nativeTravel.visible = false;
         nativeTravel.active = false;
      }

      if (this.scroll != null) {
         this.scroll.visible = false;
      }

      self.wrapper.labels.remove(0);
      this.cnpcplus$layout();
      GuiTextFieldNop search = new GuiTextFieldNop(50, self, this.cnpcplus$sx(118), this.cnpcplus$sy(44), this.cnpcplus$sw(350), this.cnpcplus$sh(28), "");
      search.setBordered(false);
      search.setMaxLength(64);
      MixinGuiTransportSelection owner = this;
      search.setResponder(s -> {
         owner.cnpcplus$search = s == null ? "" : s.trim();
         owner.cnpcplus$applyFilter();
      });
      self.addTextField(search);

      for (int i = 0; i < 5; i++) {
         int designY = 98 + i * 70;
         self.addButton(new GuiTransportRowButton(self, 100 + i, this.cnpcplus$sx(86), this.cnpcplus$sy(designY), this.cnpcplus$sw(372), this.cnpcplus$sh(64)));
      }

      this.cnpcplus$applyFilter();
      TransportClientCache.setMetaListener(() -> {
         CompoundTag data = TransportClientCache.playerRoot();
         if (self.npc != null && data != null && data.contains("NpcId") && data.getInt("NpcId") == self.npc.getId()) {
            this.cnpcplus$fareReady = true;
            this.cnpcplus$fare = data.getCompound("CurrentMeta").getCompound("CnpcPlusTransportFare");
            this.cnpcplus$paid = this.cnpcplus$fare.getBoolean("Enabled");
            this.cnpcplus$costs = this.cnpcplus$paid ? TransportFare.items(this.cnpcplus$fare, Minecraft.getInstance().level.registryAccess()) : List.of();
         }

         this.cnpcplus$applyFilter();
      });
      if (self.npc != null) {
         TransportClientCache.requestMeta(self.npc.getId());
      }
   }

   @Unique
   private void cnpcplus$applyFilter() {
      this.cnpcplus$filtered.clear();
      this.cnpcplus$all.sort(TransportOrder.comparator(TransportClientCache.panel(), TransportClientCache::meta, namex -> namex));
      String q = Pinyin.normalizeQuery(this.cnpcplus$search);

      for (String name : this.cnpcplus$all) {
         if (q.isEmpty() || Pinyin.fuzzy(q, name.toLowerCase(Locale.ROOT)) || Pinyin.fuzzy(q, Pinyin.normalizeQuery(Pinyin.of(name)))) {
            this.cnpcplus$filtered.add(name);
         }
      }

      int maxOff = Math.max(0, this.cnpcplus$filtered.size() - 5);
      if (this.cnpcplus$offset > maxOff) {
         this.cnpcplus$offset = maxOff;
      }

      if (this.cnpcplus$offset < 0) {
         this.cnpcplus$offset = 0;
      }

      this.cnpcplus$refreshRows();
   }

   @Unique
   private void cnpcplus$refreshRows() {
      GuiTransportSelection self = (GuiTransportSelection)this;

      for (int i = 0; i < 5; i++) {
         if (self.getButton(100 + i) instanceof GuiTransportRowButton row) {
            int idx = this.cnpcplus$offset + i;
            if (idx < this.cnpcplus$filtered.size()) {
               row.visible = true;
               row.entryName = this.cnpcplus$filtered.get(idx);
            } else {
               row.visible = false;
               row.entryName = "";
            }
         }
      }
   }

   @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
   private void cnpcplus$render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
      ci.cancel();
      GuiTransportSelection self = (GuiTransportSelection)this;
      if (this.drawDefaultBackground) {
         this.renderBackground(graphics, mouseX, mouseY, partialTick);
      }

      PoseStack pose = graphics.pose();
      pose.pushPose();
      pose.translate(this.cnpcplus$originX, this.cnpcplus$originY, 0.0F);
      pose.scale(this.cnpcplus$scale, this.cnpcplus$scale, 1.0F);
      graphics.blit(TransportAssets.PANEL, 0, 0, 0.0F, 0.0F, 952, 535, 952, 535);
      graphics.blit(TransportAssets.TAB, 74, -20, 0.0F, 0.0F, 184, 42, 184, 42);
      CompoundTag panelStyle = TransportClientCache.panel();
      String tabIcon = TransportPanelStyle.tabIcon(panelStyle);
      int tabIconPct = TransportPanelStyle.tabIconSize(panelStyle);
      int tabIconSize = Math.round(32 * tabIconPct / 100.0F);
      int tabIconX = 90 + (32 - tabIconSize) / 2;
      int tabIconY = -11 + (32 - tabIconSize) / 2;
      if (tabIcon.isEmpty()) {
         graphics.blit(TransportAssets.TAB_STAR, tabIconX, tabIconY, 0.0F, 0.0F, tabIconSize, tabIconSize, 32, 32);
      } else {
         this.cnpcplus$drawIcon(graphics, tabIconX, tabIconY, tabIconSize, tabIcon);
      }

      int tabSize = TransportPanelStyle.tabSize(panelStyle);
      TransportText.drawStyled(
         graphics,
         Minecraft.getInstance().font,
         TransportPanelStyle.tabText(panelStyle),
         panelStyle.getString("TabSpans"),
         128 + TransportPanelStyle.tabX(panelStyle),
         -5 - tabSize / 2 + TransportPanelStyle.tabY(panelStyle),
         tabSize,
         TransportPanelStyle.tabColor(panelStyle) | 0xFF000000,
         0
      );
      graphics.blit(TransportAssets.SEARCH_BOX, 74, 36, 0.0F, 0.0F, 404, 44, 404, 44);
      graphics.blit(TransportAssets.SEARCH_ICON, 86, 46, 0.0F, 0.0F, 24, 24, 24, 24);
      graphics.blit(TransportAssets.LIST_GUTTER, 74, 88, 0.0F, 0.0F, 404, 354, 404, 354);
      this.cnpcplus$drawScrollbar(graphics);
      this.cnpcplus$drawCurrentPanel(graphics);
      this.cnpcplus$drawImagePanel(graphics);
      this.cnpcplus$drawIntro(graphics);
      pose.popPose();
      this.cnpcplus$canTravel = self.npc == null
         || this.cnpcplus$fareReady && (!this.cnpcplus$paid || TransportFare.pay(Minecraft.getInstance().player.getInventory(), this.cnpcplus$costs, false));
      boolean hoverBlockedRow = false;

      for (int i = 0; i < 5; i++) {
         if (self.getButton(100 + i) instanceof GuiTransportRowButton row && row.visible && row.shown) {
            row.active = this.cnpcplus$canTravel;
            row.render(graphics, mouseX, mouseY, partialTick);
            hoverBlockedRow |= this.cnpcplus$paid && !row.active && row.contains(mouseX, mouseY);
         }
      }

      GuiTextFieldNop tf = self.getTextField(50);
      if (tf != null) {
         tf.render(graphics, mouseX, mouseY, partialTick);
      }

      if (this.cnpcplus$paid && !this.cnpcplus$canTravel) {
         List<TransportFare.Requirement> requirements = TransportFare.requirements(Minecraft.getInstance().player.getInventory(), this.cnpcplus$costs);
         boolean hoverItem = TransportFareConfirmation.drawCosts(
            graphics, this.font, requirements, false, this.width, this.cnpcplus$sx(720), Math.min(this.height - 88, this.cnpcplus$sy(342)), mouseX, mouseY
         );
         if (hoverBlockedRow && !hoverItem) {
            graphics.renderTooltip(this.font, Component.translatable("cnpcplus.transporter.fare.missing"), mouseX, mouseY);
         }
      }
   }

   @Unique
   private void cnpcplus$drawScrollbar(GuiGraphics graphics) {
      int total = this.cnpcplus$filtered.size();
      if (total > 5) {
         int trackH = 340;
         int thumbH = Math.max(30, trackH * 5 / total);
         int maxOff = Math.max(0, total - 5);
         graphics.blit(TransportAssets.SCROLL_TRACK, 458, 96, 0.0F, 0.0F, 20, trackH, 20, trackH);
         int travel = trackH - thumbH;
         int thumbY = 96 + (maxOff == 0 ? 0 : travel * this.cnpcplus$offset / maxOff);
         int thumbX = 460;
         graphics.blit(TransportAssets.SCROLL_THUMB, thumbX, thumbY, 0.0F, 0.0F, 16, thumbH, 16, 280);
      }
   }

   @Unique
   private void cnpcplus$drawCurrentPanel(GuiGraphics graphics) {
      graphics.blit(TransportAssets.CURRENT_PANEL, 74, 452, 0.0F, 0.0F, 404, 64, 404, 64);
      Font font = Minecraft.getInstance().font;
      String current = TransportClientCache.currentName();
      CompoundTag meta = TransportClientCache.meta(current);
      CompoundTag style = TransportClientCache.panel();
      String icon = TransportPanelStyle.curIcon(style);
      if (icon.isEmpty()) {
         icon = meta == null ? "" : meta.getString("Icon");
      }

      int curIconPct = TransportPanelStyle.curIconSize(style);
      int curIconSize = Math.round(40 * curIconPct / 100.0F);
      this.cnpcplus$drawIcon(graphics, 86 + (40 - curIconSize) / 2, 464 + (40 - curIconSize) / 2, curIconSize, icon);
      graphics.drawString(font, "当前位置：", 136 + TransportPanelStyle.curX(style), 462 + TransportPanelStyle.curY(style), -12303292, false);
      int curSize = TransportPanelStyle.curSize(style);
      TransportText.drawStyled(
         graphics,
         font,
         current == null ? "" : current,
         meta == null ? "" : meta.getString("NameSpans"),
         136 + TransportPanelStyle.curX(style),
         480 + TransportPanelStyle.curY(style),
         curSize,
         TransportPanelStyle.curColor(style) | 0xFF000000,
         0
      );
   }

   @Unique
   private void cnpcplus$drawImagePanel(GuiGraphics graphics) {
      String showName = this.cnpcplus$selected;
      if (showName == null || showName.isEmpty()) {
         showName = TransportClientCache.currentName();
      }

      CompoundTag meta = TransportClientCache.meta(showName);
      if (meta == null) {
         CompoundTag root = TransportClientCache.root();
         if (root != null) {
            meta = root.getCompound("CurrentMeta");
         }
      }

      int rx = 500;
      int ry = 44;
      int rw = 440;
      int rh = 282;
      String imgKey = meta == null ? "" : meta.getString("Image");
      if (!imgKey.isEmpty()) {
         TransportClientCache.requestImage(imgKey);
         ResourceLocation tex = TransportClientCache.imageId(imgKey);
         if (TransportClientCache.hasImage(imgKey) && tex != null) {
            int[] size = TransportClientCache.imageSizeOf(tex);
            int sw = size == null ? 0 : size[0];
            int sh = size == null ? 0 : size[1];
            int mode = meta.getInt("ImageMode");
            int offX = meta.getInt("ImgX");
            int offY = meta.getInt("ImgY");
            double s = this.cnpcplus$scale;
            int cx1 = (int)Math.floor(this.cnpcplus$originX + rx * s);
            int cy1 = (int)Math.floor(this.cnpcplus$originY + ry * s);
            int cx2 = (int)Math.ceil(this.cnpcplus$originX + (rx + rw) * s);
            int cy2 = (int)Math.ceil(this.cnpcplus$originY + (ry + rh) * s);
            graphics.enableScissor(cx1, cy1, cx2, cy2);
            TransportImage.draw(graphics, tex, sw, sh, rx, ry, rw, rh, mode, offX, offY);
            graphics.disableScissor();
         }
      }

      graphics.blit(TransportAssets.IMAGE_FRAME, 500, 44, 0.0F, 0.0F, 440, 282, 440, 282);
   }

   @Unique
   private void cnpcplus$drawIcon(GuiGraphics graphics, int designX, int designY, int designSize, String iconName) {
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

   @Unique
   private void cnpcplus$drawIntro(GuiGraphics graphics) {
      graphics.blit(TransportAssets.INTRO_PANEL, 500, 342, 0.0F, 0.0F, 440, 178, 440, 178);
      String showName = this.cnpcplus$selected;
      if (showName == null || showName.isEmpty()) {
         showName = TransportClientCache.currentName();
      }

      CompoundTag meta = TransportClientCache.meta(showName);
      String desc = meta == null ? "" : meta.getString("Desc");
      if (desc.isEmpty() && meta == null) {
         CompoundTag root = TransportClientCache.root();
         if (root != null) {
            desc = root.getCompound("CurrentMeta").getString("Desc");
         }
      }

      Font font = Minecraft.getInstance().font;
      CompoundTag style = TransportClientCache.panel();
      int introSize = TransportPanelStyle.introSize(style);
      int offX = TransportPanelStyle.introX(style);
      int offY = TransportPanelStyle.introY(style);
      if (desc.isEmpty()) {
         TransportText.draw(graphics, font, "无文本填充", 516 + offX, 358 + offY, introSize, -8947849);
      } else {
         int sc0x = this.cnpcplus$sx(516 + offX);
         int sc0y = this.cnpcplus$sy(358 + offY);
         int sc1x = sc0x + this.cnpcplus$sw(408);
         int sc1y = sc0y + this.cnpcplus$sh(162);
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
      }
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
   private void cnpcplus$mouseClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
      if (button == 0) {
         int total = this.cnpcplus$filtered.size();
         if (total > 5) {
            int trackX = this.cnpcplus$sx(458);
            int trackY = this.cnpcplus$sy(96);
            int trackW = this.cnpcplus$sw(20);
            int trackH = this.cnpcplus$sh(340);
            if (!(mouseX < trackX) && !(mouseX > trackX + trackW) && !(mouseY < trackY) && !(mouseY > trackY + trackH)) {
               int maxOff = Math.max(0, total - 5);
               int frac = (int)((mouseY - trackY) / trackH * (maxOff + 1));
               this.cnpcplus$offset = Math.max(0, Math.min(maxOff, frac));
               this.cnpcplus$refreshRows();
               this.cnpcplus$dragging = true;
               this.cnpcplus$dragStartMouseY = (int)mouseY;
               this.cnpcplus$dragStartOffset = this.cnpcplus$offset;
               cir.setReturnValue(true);
            }
         }
      }
   }

   public boolean mouseDragged(double x, double y, int button, double dragX, double dragY) {
      if (this.cnpcplus$dragging && button == 0) {
         int total = this.cnpcplus$filtered.size();
         int maxOff = Math.max(0, total - 5);
         if (maxOff <= 0) {
            return true;
         }

         int trackH = this.cnpcplus$sh(340);
         double dy = y - this.cnpcplus$dragStartMouseY;
         int delta = (int)Math.round(dy / Math.max(1, trackH) * maxOff);
         this.cnpcplus$offset = Math.max(0, Math.min(maxOff, this.cnpcplus$dragStartOffset + delta));
         this.cnpcplus$refreshRows();
         return true;
      } else {
         return super.mouseDragged(x, y, button, dragX, dragY);
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      if (this.cnpcplus$dragging) {
         this.cnpcplus$dragging = false;
         return true;
      } else {
         return super.mouseReleased(x, y, button);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      if (delta == 0.0) {
         return false;
      }

      int lx = this.cnpcplus$sx(74);
      int ly = this.cnpcplus$sy(88);
      int lw = this.cnpcplus$sw(404);
      int lh = this.cnpcplus$sh(354);
      if (!(mouseX < lx) && !(mouseX > lx + lw) && !(mouseY < ly) && !(mouseY > ly + lh)) {
         int maxOff = Math.max(0, this.cnpcplus$filtered.size() - 5);
         if (maxOff <= 0) {
            return false;
         }

         this.cnpcplus$offset = Math.max(0, Math.min(maxOff, this.cnpcplus$offset + (delta > 0.0 ? -1 : 1)));
         this.cnpcplus$refreshRows();
         return true;
      } else {
         return false;
      }
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$buttonEvent(GuiButtonNop button, CallbackInfo ci) {
      if (button.id >= 100 && button.id < 105) {
         ci.cancel();
         if (button instanceof GuiTransportRowButton row && this.cnpcplus$canTravel) {
            String name = row.entryName;
            if (name != null && !name.isEmpty()) {
               long now = System.currentTimeMillis();
               if (name.equals(this.cnpcplus$selected) && now - this.cnpcplus$lastClickMs <= 400L && name.equals(this.cnpcplus$lastClick)) {
                  GuiTransportSelection self = (GuiTransportSelection)this;
                  if (!this.cnpcplus$paid) {
                     Packets.sendServer(new SPacketPlayerTransport(name));
                     self.close();
                  } else {
                     CompoundTag target = TransportClientCache.meta(name);
                     if (target != null) {
                        PacketTransportTravel packet = new PacketTransportTravel(self.npc.getId(), target.getInt("Id"), this.cnpcplus$fare.copy());
                        Minecraft.getInstance().setScreen(new TransportFareConfirmation(self, name, this.cnpcplus$costs, () -> {
                           PacketDistributor.sendToServer(packet, new CustomPacketPayload[0]);
                           self.close();
                        }));
                     }
                  }
               } else {
                  this.cnpcplus$selected = name;
                  this.cnpcplus$lastClick = name;
                  this.cnpcplus$lastClickMs = now;
                  CompoundTag meta = TransportClientCache.meta(name);
                  if (meta != null) {
                     String img = meta.getString("Image");
                     if (!img.isEmpty()) {
                        TransportClientCache.requestImage(img);
                     }
                  }
               }
            }
         }
      }
   }

   @Inject(method = "setData", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$setData(Vector<String> list, Map<String, Integer> data, CallbackInfo ci) {
      this.cnpcplus$all.clear();
      this.cnpcplus$ids.clear();
      if (data != null) {
         this.cnpcplus$ids.putAll(data);
      }

      if (list != null) {
         this.cnpcplus$all.addAll(list);
      }

      this.cnpcplus$applyFilter();
      ci.cancel();
   }

   @Inject(method = "setSelected", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$selectData(String selected, CallbackInfo ci) {
      ci.cancel();
      if (selected != null && this.cnpcplus$all.contains(selected)) {
         this.cnpcplus$selected = selected;
         int idx = this.cnpcplus$filtered.indexOf(selected);
         if (idx >= 0) {
            if (idx < this.cnpcplus$offset) {
               this.cnpcplus$offset = idx;
            }

            if (idx >= this.cnpcplus$offset + 5) {
               this.cnpcplus$offset = idx - 5 + 1;
            }

            this.cnpcplus$refreshRows();
         }
      }
   }

   public void setGuiData(CompoundTag compound) {
      TransportClientCache.acceptMeta(compound);
      this.cnpcplus$applyFilter();
   }

   @Inject(method = "save", at = @At("HEAD"), remap = false)
   private void cnpcplus$clearListener(CallbackInfo ci) {
      TransportClientCache.setMetaListener(null);
   }

   @Override
   public String cnpcplus$getSelected() {
      return this.cnpcplus$selected;
   }

   @Override
   public void cnpcplus$removeLocations(Set<Integer> ids) {
      this.cnpcplus$all.removeIf(name -> ids.contains(this.cnpcplus$ids.get(name)));
      this.cnpcplus$ids.entrySet().removeIf(entry -> ids.contains(entry.getValue()));
      if (!this.cnpcplus$all.contains(this.cnpcplus$selected)) {
         this.cnpcplus$selected = "";
         this.cnpcplus$lastClick = "";
      }

      this.cnpcplus$applyFilter();
   }

   @Override
   public void cnpcplus$setSelected(String name) {
      this.cnpcplus$selected = name == null ? "" : name;
   }

   @Override
   public List<String> cnpcplus$getVisibleNames() {
      return this.cnpcplus$filtered;
   }

   @Override
   public int cnpcplus$getOffset() {
      return this.cnpcplus$offset;
   }

   @Override
   public void cnpcplus$setOffset(int offset) {
      this.cnpcplus$offset = offset;
   }

   @Override
   public CompoundTag cnpcplus$getMeta(String name) {
      return TransportClientCache.meta(name);
   }
}
