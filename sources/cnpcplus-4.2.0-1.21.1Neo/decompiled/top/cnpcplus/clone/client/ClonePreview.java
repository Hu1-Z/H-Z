package top.cnpcplus.clone.client;

import java.io.File;
import java.util.Objects;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import noppes.npcs.CustomNpcs;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import top.cnpcplus.client.gui.SafeEntityPreview;
import top.cnpcplus.clone.ClonePreviewData;
import top.cnpcplus.clone.ClonePreviewPacket;
import top.cnpcplus.text.client.PlayerTextPreview;

public final class ClonePreview {
   private static final AtomicLong REQUESTS = new AtomicLong();
   private final int slot;
   private int mode = -1;
   private int tab;
   private String name;
   private long request;
   private long changed;
   private boolean started;
   private boolean failed;
   private ClientLevel level;
   private LocalPlayer player;
   private Future<byte[]> local;
   private EntityNPCInterface npc;

   public ClonePreview() {
      this(0);
   }

   public ClonePreview(int slot) {
      this.slot = slot;
   }

   public void clear() {
      if (this.local != null) {
         this.local.cancel(false);
      }

      this.local = null;
      this.npc = null;
      this.name = null;
      this.mode = -1;
      this.request = 0L;
      this.level = null;
      this.player = null;
      this.started = this.failed = false;
   }

   public void select(int source, int selectedTab, String selectedName) {
      Minecraft mc = Minecraft.getInstance();
      if (!ClonePreviewData.validSelection(selectedTab, selectedName)) {
         this.clear();
      } else if (this.mode != source
         || this.tab != selectedTab
         || !Objects.equals(this.name, selectedName)
         || this.level != mc.level
         || this.player != mc.player) {
         this.clear();
         this.mode = source;
         this.tab = selectedTab;
         this.name = selectedName;
         this.level = mc.level;
         this.player = mc.player;
         this.request = REQUESTS.incrementAndGet();
         this.changed = System.nanoTime();
      }
   }

   public void render(GuiBasic owner, GuiGraphics g, int x, int y, int width, int height) {
      Minecraft mc = Minecraft.getInstance();
      if (owner.hasSubGui()) {
         this.clear();
      } else {
         if (mc.level != this.level || mc.player != this.player) {
            this.clear();
         }

         g.fill(x, y, x + width, y + height, -16777216);
         if (this.name != null) {
            if (!this.started && System.nanoTime() - this.changed >= TimeUnit.MILLISECONDS.toNanos(200L)) {
               this.started = true;

               try {
                  if (this.mode == 0) {
                     this.local = ClonePreviewPacket.readAsync(
                        new File(CustomNpcs.Dir, "clones"), mc.getSingleplayerServer() == null ? null : CustomNpcs.getLevelSaveDirectory(), this.tab, this.name
                     );
                  } else if (this.mode == 2) {
                     ClonePreviewPacket.send(this.slot, this.tab, this.name, this.request);
                  } else {
                     this.failed = true;
                  }
               } catch (RuntimeException | LinkageError e) {
                  this.failed = true;
               }
            }

            if (this.local != null && this.local.isDone()) {
               try {
                  this.receive(this.tab, this.name, this.request, this.local.get());
               } catch (Exception e) {
                  this.failed = true;
               } finally {
                  this.local = null;
               }
            }

            if (this.started && this.npc == null && System.nanoTime() - this.changed > TimeUnit.SECONDS.toNanos(6L)) {
               this.request = 0L;
               if (this.local != null) {
                  this.local.cancel(false);
               }

               this.local = null;
               this.failed = true;
            }

            if (this.npc == null) {
               g.drawWordWrap(
                  mc.font,
                  Component.translatable(this.failed ? "cnpcplus.clone.previewUnavailable" : "cnpcplus.clone.previewLoading"),
                  x + 4,
                  y + 4,
                  width - 8,
                  -2039584
               );
            } else {
               g.enableScissor(x + 1, y + 1, x + width - 1, y + height - 1);

               try {
                  float zoom = Math.min(height / 72.0F, width / 55.0F);
                  if (!SafeEntityPreview.nativeDisplay(g, this.npc, width / 2, height - 8, zoom, 180, 0, 0, x, y, false, false)) {
                     this.npc = null;
                     this.failed = true;
                  }
               } finally {
                  g.disableScissor();
               }
            }
         }
      }
   }

   public boolean receive(int selectedTab, String selectedName, long nonce, byte[] bytes) {
      Minecraft mc = Minecraft.getInstance();
      if (this.request != 0L
         && this.request == nonce
         && this.tab == selectedTab
         && Objects.equals(this.name, selectedName)
         && this.level == mc.level
         && this.player == mc.player) {
         this.request = 0L;

         try {
            CompoundTag data = ClonePreviewData.decode(bytes);
            this.npc = data == null ? null : PlayerTextPreview.npc(data);
            this.failed = this.npc == null;
         } catch (Exception | LinkageError e) {
            this.npc = null;
            this.failed = true;
         }

         return true;
      } else {
         return false;
      }
   }

   public static void accept(int tab, String name, long request, byte[] bytes) {
      Screen screen = Minecraft.getInstance().screen;

      while (screen instanceof GuiBasic) {
         GuiBasic basic = (GuiBasic)screen;
         if (!basic.hasSubGui()) {
            break;
         }

         screen = basic.getSubGui();
      }

      if (screen instanceof ClonePreviewHost host) {
         host.cnpcplus$receivePreview(tab, name, request, bytes);
      }
   }
}
