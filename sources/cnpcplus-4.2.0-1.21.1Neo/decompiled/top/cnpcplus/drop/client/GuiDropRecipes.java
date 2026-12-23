package top.cnpcplus.drop.client;

import bin.cnpcplus.smelting.client.GuiIconToggleButton;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.client.gui.SubGuiNpcAvailability;
import noppes.npcs.client.gui.select.GuiSoundSelection;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface2;
import noppes.npcs.controllers.data.Availability;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.craftingview.RecipeAvailability;
import top.cnpcplus.drop.ContainerDropRecipes;
import top.cnpcplus.drop.DropLayout;
import top.cnpcplus.drop.DropRecipeData;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.client.SubGuiDropFx;
import top.cnpcplus.drop.network.PacketDropRemove;
import top.cnpcplus.drop.network.PacketDropRequestList;
import top.cnpcplus.drop.network.PacketDropSave;
import top.cnpcplus.drop.network.PacketDropSelect;

public class GuiDropRecipes extends GuiContainerNPCInterface2<ContainerDropRecipes> implements ICustomScrollListener {
   private static final ResourceLocation SLOT_TEX = ResourceLocation.fromNamespaceAndPath("customnpcs", "textures/gui/slot.png");
   private static final ResourceLocation ARROW_TEX = ResourceLocation.fromNamespaceAndPath("cnpcplus", "textures/gui/anvil_arrow.png");
   private GuiCustomScrollNop scroll;
   private final ContainerDropRecipes container;
   private final List<DropRecipeData> recipes = new ArrayList<>();
   private String selectedName = null;
   private int selectedId = -1;
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   private static final int BTN_NEW = 3;
   private static final int BTN_REMOVE = 4;
   private static final int BTN_SAVE = 2;
   private static final int BTN_NAMEONLY = 5;
   private static final int BTN_SOUND = 6;
   private boolean draft = false;
   private boolean pendingSave;
   private boolean nameOnly = false;
   private String soundId = "";
   private Availability availability = new Availability();
   private String bindDim = "";
   private boolean hasBindPos = false;
   private int bindX;
   private int bindY;
   private int bindZ;
   private final List<DropFxConfig> fxFinal = new ArrayList<>();
   private static final int BTN_FX = 7;
   private String notice = null;

   public void applyFxCopy(List<DropFxConfig> result) {
      this.fxFinal.clear();

      for (DropFxConfig c : result) {
         this.fxFinal.add(c.copy());
      }

      String detail = String.join(", ", this.fxFinal.stream().map(fx -> fx.summary()).toList());
      LOGGER.debug("[drop] 特效写回内存 fxs={} (未落盘——需点「保存」生效)", detail);
   }

   public GuiDropRecipes(ContainerDropRecipes container, Inventory inv, Component titleIn) {
      super(NoppesUtil.getLastNpc(), container, inv, titleIn);
      this.container = container;
      this.drawDefaultBackground = false;
      this.setBackground("inventorymenu.png");
      this.imageWidth = 420;
      this.imageHeight = 250;
      this.title = "";
      this.menuYOffset = 0;
      boolean cacheEmpty = DropClientData.get().isEmpty();
      if (cacheEmpty) {
         PacketDistributor.sendToServer(new PacketDropRequestList(), new CustomPacketPayload[0]);
      }
   }

   public void init() {
      if (this.selectedName != null && this.getTextField(30) != null) {
         this.selectedName = this.getTextField(30).getValue();
      }

      super.init();
      this.guiLeft = (this.width - this.imageWidth) / 2 + DropLayout.guiOffsetX();
      this.guiTop = (this.height - this.imageHeight) / 2 + DropLayout.guiOffsetY();
      this.leftPos = this.guiLeft;
      this.topPos = this.guiTop;
      this.repositionMenu();
      if (this.scroll == null) {
         this.scroll = new GuiCustomScrollNop(this, 0);
      }

      this.scroll.setSize(130, 180);
      this.scroll.guiLeft = this.guiLeft + 172;
      this.scroll.guiTop = this.guiTop + 8;
      this.addScroll(this.scroll);
      this.addTextField(
         new GuiTextFieldNop(30, this, this.guiLeft + DropLayout.nameX(), this.guiTop + DropLayout.nameY(), DropLayout.nameWidth(), 20, this.nameText())
      );
      this.addButton(
         new GuiIconToggleButton(
            this,
            5,
            this.guiLeft + DropLayout.switchX(),
            this.guiTop + DropLayout.switchY(),
            DropLayout.switchW(),
            DropLayout.switchH(),
            new ItemStack(Items.NAME_TAG),
            this.nameOnly,
            Component.translatable("cnpcplus.nameonly")
         )
      );
      boolean soundOn = this.soundId != null && !this.soundId.isEmpty();
      this.addButton(
         new GuiIconToggleButton(
            this,
            6,
            this.guiLeft + DropLayout.soundX(),
            this.guiTop + DropLayout.soundY(),
            DropLayout.switchW(),
            DropLayout.switchH(),
            new ItemStack(Items.NOTE_BLOCK),
            soundOn,
            soundOn ? Component.translatable("cnpcplus.drop.sound.set", new Object[]{this.soundId}) : Component.translatable("cnpcplus.drop.sound.none"),
            -11184641
         )
      );
      this.addButton(
         new GuiIconToggleButton(
            this,
            7,
            this.guiLeft + DropLayout.fxX(),
            this.guiTop + DropLayout.fxY(),
            DropLayout.switchW(),
            DropLayout.switchH(),
            new ItemStack(Items.GLOWSTONE_DUST),
            !this.fxFinal.isEmpty(),
            Component.translatable("cnpcplus.dropfx.tip")
         )
      );
      int bx = this.guiLeft + DropLayout.btnX();
      int by = this.guiTop + DropLayout.btnY();
      int bs = DropLayout.btnSpacing();
      this.addButton(new GuiButtonNop(this, 3, bx, by, 84, 20, "gui.add"));
      this.addButton(new GuiButtonNop(this, 4, bx, by + bs, 84, 20, "gui.remove"));
      this.addButton(new GuiButtonNop(this, 2, bx, by + bs * 2, 84, 20, "gui.save"));
      this.addButton(new GuiButtonNop(this, 108, bx, by + bs * 3, 84, 20, "availability.options"));
      this.refreshScroll();
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      super.render(graphics, mouseX, mouseY, partialTicks);
      if (!this.hasSubGui()) {
         if (this.notice != null) {
            graphics.drawString(
               this.font, this.notice, this.guiLeft + DropLayout.btnX(), this.guiTop + DropLayout.btnY() + DropLayout.btnSpacing() * 4 + 6, -43691, false
            );
         }
      }
   }

   private void repositionMenu() {
      try {
         Field f = GuiContainerNPCInterface2.class.getDeclaredField("menu");
         f.setAccessible(true);
         Object menu = f.get(this);
         if (menu == null) {
            return;
         }

         Method m = menu.getClass().getMethod("initGui", int.class, int.class, int.class);
         m.invoke(menu, this.guiLeft, this.guiTop + this.menuYOffset, this.imageWidth);
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("掉落物界面顶部菜单重定位失败（界面整体偏移将不影响菜单条）", e);
      }
   }

   private String nameText() {
      if (this.selectedName != null) {
         return this.selectedName;
      }

      DropRecipeData d = DropClientData.byId(this.selectedId);
      return d == null ? "" : (d.name == null ? "" : d.name);
   }

   private void refreshScroll() {
      this.recipes.clear();
      this.recipes.addAll(DropClientData.get());
      List<String> names = new ArrayList<>();

      for (DropRecipeData d : this.recipes) {
         names.add(d.name);
      }

      this.scroll.setList(names);
      if (this.selectedName != null) {
         this.scroll.setSelected(this.selectedName);
      } else if (!names.isEmpty()) {
         this.scroll.setSelected(names.get(0));
         this.selectedName = names.get(0);
         this.loadRecipe(0);
         if (this.selectedId >= 0) {
            PacketDistributor.sendToServer(new PacketDropSelect(this.selectedId), new CustomPacketPayload[0]);
         }
      }
   }

   private void loadRecipe(int index) {
      if (index >= 0 && index < this.recipes.size()) {
         DropRecipeData d = this.recipes.get(index);
         this.selectedId = d.id;
         this.selectedName = d.name;
         this.pendingSave = false;
         this.nameOnly = d.nameOnly;
         this.availability = RecipeAvailability.copy(d.availability);
         this.soundId = d.soundId == null ? "" : d.soundId;
         this.bindDim = d.dim == null ? "" : d.dim;
         this.hasBindPos = d.hasBindPos;
         this.bindX = d.bindX;
         this.bindY = d.bindY;
         this.bindZ = d.bindZ;
         this.fxFinal.clear();

         for (DropFxConfig c : d.fxs) {
            this.fxFinal.add(c.copy());
         }

         this.draft = false;
         if (this.getTextField(30) != null) {
            this.getTextField(30).setValue(d.name == null ? "" : d.name);
         }
      } else {
         this.selectedId = -1;
         this.draft = false;
         this.nameOnly = false;
         this.soundId = "";
         this.bindDim = "";
         this.hasBindPos = false;
         this.fxFinal.clear();
         if (this.getTextField(30) != null) {
            this.getTextField(30).setValue("");
         }

         this.availability = new Availability();
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      if (this.getTextField(30) != null) {
         this.selectedName = this.getTextField(30).getValue();
      }

      if (button.id == 108) {
         GuiTextFieldNop.unfocus();
         this.setSubGui(new SubGuiNpcAvailability(this.availability));
      } else {
         if (button.id == 3) {
            this.pendingSave = false;
            this.availability = new Availability();
            PacketDistributor.sendToServer(new PacketDropSelect(-1), new CustomPacketPayload[0]);
            this.selectedId = -1;
            this.draft = true;
            this.nameOnly = false;
            this.soundId = "";
            this.bindDim = "";
            this.hasBindPos = false;
            this.fxFinal.clear();
            this.selectedName = "new" + System.currentTimeMillis() % 100000L;
            if (this.getTextField(30) != null) {
               this.getTextField(30).setValue(this.selectedName);
            }

            this.init();
         } else if (button.id == 4) {
            this.pendingSave = false;
            if (this.selectedId >= 0) {
               PacketDistributor.sendToServer(new PacketDropRemove(this.selectedId), new CustomPacketPayload[0]);
               this.selectedId = -1;
               this.draft = false;
               this.nameOnly = false;
               this.selectedName = null;
               this.availability = new Availability();
            }
         } else if (button.id == 2) {
            this.saveRecipe();
         } else if (button.id == 5) {
            this.nameOnly = !this.nameOnly;
            this.init();
         } else if (button.id == 6) {
            this.setSubGui(new GuiSoundSelection(this.soundId == null ? "" : this.soundId));
         } else if (button.id == 7) {
            this.setSubGui(new SubGuiDropFx(this::applyFxCopy, this.fxFinal));
         }
      }
   }

   private void saveRecipe() {
      int filled = 0;

      for (int i = 0; i < 4; i++) {
         if (!this.container.getInput(i).isEmpty()) {
            filled++;
         }
      }

      if (filled >= 2 && !this.container.getOutput().isEmpty()) {
         this.notice = null;
         DropRecipeData d = new DropRecipeData();
         d.id = this.selectedId;
         d.nameOnly = this.nameOnly;
         d.availability = this.availability;
         d.soundId = this.soundId == null ? "" : this.soundId;
         d.dim = this.bindDim == null ? "" : this.bindDim;
         d.hasBindPos = this.hasBindPos;
         d.bindX = this.bindX;
         d.bindY = this.bindY;
         d.bindZ = this.bindZ;
         d.fxs.clear();

         for (DropFxConfig c : this.fxFinal) {
            d.fxs.add(c.copy());
         }

         String name = this.getTextField(30) != null ? this.getTextField(30).getValue() : "";
         d.name = name != null && !name.trim().isEmpty() ? name.trim() : "new";
         if (d.name.equals("new") && d.id < 0) {
            d.name = "new" + System.currentTimeMillis() % 10000L;
         }

         if (d.name.length() > 64) {
            d.name = d.name.substring(0, 64);
         }

         this.selectedName = d.name;
         this.pendingSave = true;
         String fxsDetail = String.join(", ", d.fxs.stream().map(fx -> fx.summary()).toList());
         LOGGER.debug("[drop] 配方保存 id={} name={} soundId={} fxs={} (音效未选=空串则合成不播)", new Object[]{d.id, d.name, d.soundId, fxsDetail});
         PacketDistributor.sendToServer(new PacketDropSave(d.toMetadataNBT(this.minecraft.level.registryAccess())), new CustomPacketPayload[0]);
      } else {
         this.notice = Component.translatable("cnpcplus.drop.need").getString();
         LOGGER.debug("[drop] 保存被客户端预检拦截: filled={} r={} (规则=输入≥2槽+结果必放)", filled, !this.container.getOutput().isEmpty());
      }
   }

   public void scrollClicked(double i, double j, int k, GuiCustomScrollNop guiCustomScroll) {
      if (this.scroll.getSelected() != null) {
         this.selectedName = this.scroll.getSelected();

         for (int n = 0; n < this.recipes.size(); n++) {
            if (this.recipes.get(n).name.equals(this.selectedName)) {
               this.loadRecipe(n);
               break;
            }
         }

         if (this.selectedId >= 0) {
            PacketDistributor.sendToServer(new PacketDropSelect(this.selectedId), new CustomPacketPayload[0]);
         }

         this.init();
      }
   }

   public void subGuiClosed(Screen subgui) {
      super.subGuiClosed(subgui);
      if (subgui instanceof GuiSoundSelection gss) {
         if (gss.selectedResource != null) {
            this.soundId = gss.selectedResource.toString();
            LOGGER.debug("[drop] 音效选择回传 soundId={} (未落盘——需点「保存」生效)", this.soundId);
         }

         this.init();
      }

      if (subgui instanceof SubGuiDropFx) {
         this.init();
      }
   }

   public void refreshFromServer() {
      this.recipes.clear();
      this.recipes.addAll(DropClientData.get());
      if (this.pendingSave && this.selectedName != null) {
         for (int i = 0; i < DropClientData.get().size(); i++) {
            DropRecipeData d = DropClientData.get().get(i);
            if (this.selectedName.equals(d.name)) {
               this.loadRecipe(i);
               break;
            }
         }
      }

      this.init();
   }

   public void scrollDoubleClicked(String selection, GuiCustomScrollNop scroll) {
   }

   protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
      super.renderBg(graphics, partialTicks, mouseX, mouseY);
      this.drawSlotBgAt(graphics, 0);
      this.drawSlotBgAt(graphics, 1);
      this.drawSlotBgAt(graphics, 2);
      this.drawSlotBgAt(graphics, 3);
      this.drawSlotBgAt(graphics, 4);
      graphics.blit(ARROW_TEX, this.guiLeft + DropLayout.arrowX(), this.guiTop + DropLayout.arrowY(), 0.0F, 0.0F, 22, 15, 22, 15);
   }

   private void drawSlotBgAt(GuiGraphics graphics, int slotIndex) {
      int sx = this.container.slotRenderX(slotIndex);
      int sy = this.container.slotRenderY(slotIndex);
      graphics.blit(SLOT_TEX, this.leftPos + sx - 1, this.topPos + sy - 1, 0, 0, 18, 18);
   }
}
