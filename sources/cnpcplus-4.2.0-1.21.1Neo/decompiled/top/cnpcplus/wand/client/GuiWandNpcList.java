package top.cnpcplus.wand.client;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Vector;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import noppes.npcs.CustomItems;
import noppes.npcs.client.gui.GuiNpcMobSpawnerAdd;
import noppes.npcs.client.gui.GuiNpcRemoteEditor;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketRemoteFreeze;
import noppes.npcs.packets.server.SPacketRemoteMenuOpen;
import noppes.npcs.packets.server.SPacketRemoteNpcDelete;
import noppes.npcs.packets.server.SPacketRemoteNpcReset;
import noppes.npcs.packets.server.SPacketRemoteNpcTp;
import noppes.npcs.packets.server.SPacketRemoteNpcsGet;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import top.cnpcplus.client.gui.SafeEntityPreview;
import top.cnpcplus.text.client.PlayerTextPreview;
import top.cnpcplus.wand.WandTools;
import top.cnpcplus.wand.network.WandNpcPacket;

public final class GuiWandNpcList extends GuiNpcRemoteEditor implements ICustomScrollListener {
   private final boolean copying;
   private final Map<String, Integer> data = new HashMap<>();
   private WandNpcScroll list;
   private String search = "";
   private EntityNPCInterface preview;
   private int previewId = -1;
   private long previewRequest;
   private long copyRequest;
   private boolean globalFrozen;
   private boolean canFreeze;
   private IntSet frozenIds = new IntOpenHashSet();
   private final long opened = System.nanoTime();

   public GuiWandNpcList() {
      this.copying = this.player != null && this.player.getMainHandItem().getItem() == CustomItems.cloner;
      this.imageWidth = 420;
      this.imageHeight = 222;
   }

   public void init() {
      super.init();
      GuiTextFieldNop.unfocus();
      this.setFocused(null);
      this.setDragging(false);

      for (GuiEventListener child : new ArrayList(this.children())) {
         this.removeWidget(child);
      }

      this.wrapper.npcbuttons.clear();
      this.wrapper.labels.clear();
      this.wrapper.scrolls.clear();
      this.addLabel(new GuiLabel(0, "remote.title", this.guiLeft + 8, this.guiTop + 8));
      this.addLabel(new GuiLabel(1, "cnpcplus.wand.selectionHelp", this.guiLeft + 8, this.guiTop + 205));
      this.addTextField(new GuiTextFieldNop(0, this, this.guiLeft + 124, this.guiTop + 6, 200, 20, this.search));
      this.addWidget(this.getTextField(0));
      this.getTextField(0).setResponder(value -> {
         this.search = value;
         this.filter();
      });
      if (this.list == null) {
         this.list = new WandNpcScroll(this);
      }

      this.list.setSize(200, 170);
      this.list.guiLeft = this.guiLeft + 124;
      this.list.guiTop = this.guiTop + 30;
      this.addScroll(this.list);
      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + 330, this.guiTop + 6, 82, 20, this.copying ? "cnpcplus.wand.copy" : "selectServer.edit"));
      this.addButton(new GuiButtonNop(this, 1, this.guiLeft + 330, this.guiTop + 30, 82, 20, "selectServer.delete"));
      this.addButton(new GuiButtonNop(this, 4, this.guiLeft + 330, this.guiTop + 54, 82, 20, "remote.tp"));
      this.addButton(new GuiButtonNop(this, 6, this.guiLeft + 330, this.guiTop + 78, 82, 20, "cnpcplus.wand.refresh"));
      if (!this.copying) {
         this.addButton(new GuiButtonNop(this, 2, this.guiLeft + 330, this.guiTop + 110, 82, 20, "gui.reset"));
         this.addButton(new GuiButtonNop(this, 5, this.guiLeft + 330, this.guiTop + 134, 82, 20, "remote.resetall"));
         this.addButton(new GuiButtonNop(this, 3, this.guiLeft + 330, this.guiTop + 158, 82, 20, "cnpcplus.wand.freezeAll"));
         this.addButton(new GuiButtonNop(this, 7, this.guiLeft + 330, this.guiTop + 182, 82, 20, "cnpcplus.wand.freezeOne"));
      }

      this.filter();
   }

   private void filter() {
      this.filter(this.selectedIds());
   }

   private void filter(List<Integer> selected) {
      if (this.list != null) {
         this.list.setList(new ArrayList<>(this.data.keySet().stream().filter(s -> WandTools.matches(this.search, s)).toList()));
         this.list.setSelectedList(WandTools.visibleSelection(this.data, selected, this.search));
         this.list.cancelDrag();
         this.selectionChanged();
      }
   }

   private List<Integer> selectedIds() {
      return this.list == null ? List.of() : this.list.getSelectedList().stream().map(this.data::get).filter(Objects::nonNull).distinct().toList();
   }

   void selectionChanged() {
      List<Integer> ids = this.selectedIds();

      for (int id : new int[]{0, 1, 2, 4}) {
         if (this.getButton(id) != null) {
            this.getButton(id).setEnabled(id == 0 && this.copyRequest != 0L ? false : (id != 1 && id != 2 ? ids.size() == 1 : !ids.isEmpty()));
         }
      }

      int id = ids.size() == 1 ? ids.get(0) : -1;
      if (id == this.previewId) {
         this.updateFreezeButton();
      } else {
         this.previewId = id;
         this.preview = null;
         this.previewRequest = System.nanoTime();
         if (id >= 0) {
            WandNpcPacket.send(id, this.previewRequest, false);
         }

         this.updateFreezeButton();
      }
   }

   public void acceptFreezeState(boolean global, boolean allowed, int[] ids) {
      this.globalFrozen = global;
      this.canFreeze = allowed;
      this.frozenIds = new IntOpenHashSet(ids);
      this.updateFreezeButton();
   }

   boolean isIndividuallyFrozen(String label) {
      return this.frozenIds.contains(this.data.getOrDefault(label, -1));
   }

   private void updateFreezeButton() {
      if (this.getButton(7) != null) {
         this.getButton(3).setEnabled(this.canFreeze);
         this.getButton(3).setMessage(Component.translatable(this.globalFrozen ? "cnpcplus.wand.unfreezeAll" : "cnpcplus.wand.freezeAll"));
         this.getButton(7).setEnabled(this.canFreeze && !this.globalFrozen && this.previewId >= 0);
         this.getButton(7)
            .setMessage(Component.translatable(this.frozenIds.contains(this.previewId) ? "cnpcplus.wand.unfreezeOne" : "cnpcplus.wand.freezeOne"));
      }
   }

   public void acceptPreview(int id, long request, CompoundTag snapshot) {
      if (id == this.previewId && request == this.previewRequest) {
         this.preview = snapshot == null ? null : PlayerTextPreview.npc(snapshot);
      }
   }

   public void acceptCopy(long request, CompoundTag snapshot) {
      if (this.copying && this.copyRequest != 0L && request == this.copyRequest) {
         this.copyRequest = 0L;
         this.selectionChanged();
         if (snapshot != null) {
            this.setScreen(new GuiNpcMobSpawnerAdd(snapshot));
         }
      }
   }

   public void setData(Vector<String> labels, Map<String, Integer> values) {
      List<Integer> selected = this.selectedIds();
      this.data.clear();
      this.data.putAll(values);
      this.filter(selected);
   }

   public void setSelected(String selected) {
   }

   public void buttonEvent(GuiButtonNop button) {
      List<Integer> ids = this.selectedIds();
      switch (button.id) {
         case 0:
            if (ids.size() != 1) {
               return;
            }

            if (this.copying) {
               if (this.copyRequest != 0L) {
                  return;
               }

               this.copyRequest = System.nanoTime();
               this.selectionChanged();
               WandNpcPacket.send(ids.get(0), this.copyRequest, true);
            } else {
               Packets.sendServer(new SPacketRemoteMenuOpen(ids.get(0)));
            }
            break;
         case 1:
            if (ids.isEmpty()) {
               return;
            }

            this.setScreen(new ConfirmScreen(yes -> {
               if (yes) {
                  ids.forEach(id -> Packets.sendServer(new SPacketRemoteNpcDelete(id)));
                  this.data.entrySet().removeIf(entry -> ids.contains(entry.getValue()));
                  this.filter();
               }

               this.setScreen(this);
               Packets.sendServer(new SPacketRemoteNpcsGet());
            }, Component.empty(), Component.translatable("gui.deleteMessage")));
            break;
         case 2:
            if (!this.copying) {
               ids.forEach(id -> Packets.sendServer(new SPacketRemoteNpcReset(id)));
            }
            break;
         case 3:
            if (!this.copying) {
               Packets.sendServer(new SPacketRemoteFreeze());
            }
            break;
         case 4:
            if (ids.size() == 1) {
               Packets.sendServer(new SPacketRemoteNpcTp(ids.get(0)));
               this.close();
            }
            break;
         case 5:
            if (!this.copying) {
               this.data.values().stream().distinct().forEach(id -> Packets.sendServer(new SPacketRemoteNpcReset(id)));
            }
            break;
         case 6:
            this.copyRequest = 0L;
            this.previewId = -1;
            this.preview = null;
            if (this.list != null) {
               this.list.cancelDrag();
            }

            this.selectionChanged();
            Packets.sendServer(new SPacketRemoteNpcsGet());
            break;
         case 7:
            if (!this.copying && ids.size() == 1 && this.canFreeze && !this.globalFrozen) {
               WandNpcPacket.toggleFreeze(ids.get(0), this.previewRequest);
            }
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (this.hasSubGui()) {
         return this.wrapper.mouseClicked(x, y, button);
      }

      if (this.list != null && this.list.pointerDown(x, y, button)) {
         GuiTextFieldNop.unfocus();
         if (this.getTextField(0) != null) {
            this.getTextField(0).setFocused(false);
         }

         this.setFocused(null);
         return true;
      } else if (this.wrapper.mouseClicked(x, y, button)) {
         if (this.getTextField(0) != null && this.getTextField(0).isFocused()) {
            this.setFocused(this.getTextField(0));
            this.setDragging(button == 0);
         }

         return true;
      } else {
         for (GuiEventListener child : this.children()) {
            if (child.mouseClicked(x, y, button)) {
               this.setFocused(child);
               return true;
            }
         }

         this.setFocused(null);
         this.setDragging(false);
         return false;
      }
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      return this.hasSubGui()
         ? this.wrapper.mouseDragged(x, y, button, dx, dy)
         : this.list != null && this.list.pointerDrag(x, y, button) || super.mouseDragged(x, y, button, dx, dy);
   }

   public boolean mouseReleased(double x, double y, int button) {
      return this.hasSubGui()
         ? this.wrapper.mouseReleased(x, y, button)
         : this.list != null && this.list.pointerUp(button) || super.mouseReleased(x, y, button);
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      this.selectionChanged();
   }

   public void scrollDoubleClicked(String selected, GuiCustomScrollNop scroll) {
   }

   public void removed() {
      GuiTextFieldNop.unfocus();
      this.setFocused(null);
      this.setDragging(false);
      this.preview = null;
      this.previewId = -1;
      this.previewRequest = this.copyRequest = 0L;
      if (this.list != null) {
         this.list.cancelDrag();
      }

      super.removed();
   }

   public void render(GuiGraphics g, int x, int y, float partial) {
      super.render(g, x, y, partial);
      if (this.preview != null && !this.hasSubGui()) {
         g.enableScissor(this.guiLeft + 4, this.guiTop + 26, this.guiLeft + 120, this.guiTop + 200);

         try {
            int rotation = (int)((System.nanoTime() - this.opened) / 1.0E9 * 12.0) % 360;
            if (!SafeEntityPreview.nativeDisplay(g, this.preview, 62, 182, 1.7F, rotation, x, y, this.guiLeft, this.guiTop, false, false)) {
               this.preview = null;
            }
         } finally {
            g.disableScissor();
         }
      }
   }
}
