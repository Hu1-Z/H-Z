package top.cnpcplus.smithing.client;

import bin.cnpcplus.smelting.client.GuiIconToggleButton;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.client.gui.SubGuiNpcAvailability;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface2;
import noppes.npcs.controllers.data.Availability;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.craftingview.RecipeAvailability;
import top.cnpcplus.smithing.ContainerSmithingRecipes;
import top.cnpcplus.smithing.SmithingLayout;
import top.cnpcplus.smithing.SmithingRecipeData;
import top.cnpcplus.smithing.network.PacketSmithingRemove;
import top.cnpcplus.smithing.network.PacketSmithingRequestList;
import top.cnpcplus.smithing.network.PacketSmithingSave;
import top.cnpcplus.smithing.network.PacketSmithingSelect;

public class GuiNpcSmithingRecipes extends GuiContainerNPCInterface2<ContainerSmithingRecipes> implements ICustomScrollListener {
   private static final ResourceLocation SLOT_TEX = ResourceLocation.fromNamespaceAndPath("customnpcs", "textures/gui/slot.png");
   private static final ResourceLocation SMITHING_TEX = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/smithing.png");
   private GuiCustomScrollNop scroll;
   private final ContainerSmithingRecipes container;
   private final List<SmithingRecipeData> recipes = new ArrayList<>();
   private String selectedName = null;
   private int selectedId = -1;
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   private static final int BTN_NEW = 3;
   private static final int BTN_REMOVE = 4;
   private static final int BTN_SAVE = 2;
   private static final int BTN_NAMEONLY = 5;
   private boolean draft = false;
   private boolean pendingSave;
   private boolean nameOnly = false;
   private boolean shapeless;
   private Availability availability = new Availability();
   private String notice = null;

   public GuiNpcSmithingRecipes(ContainerSmithingRecipes container, Inventory inv, Component titleIn) {
      super(NoppesUtil.getLastNpc(), container, inv, titleIn);
      this.container = container;
      this.drawDefaultBackground = false;
      this.setBackground("inventorymenu.png");
      this.imageWidth = 420;
      this.imageHeight = 250;
      this.title = "";
      this.menuYOffset = 0;
      boolean cacheEmpty = SmithingClientData.get().isEmpty();
      if (cacheEmpty) {
         PacketDistributor.sendToServer(new PacketSmithingRequestList(), new CustomPacketPayload[0]);
      }
   }

   public void init() {
      if (this.selectedName != null && this.getTextField(30) != null) {
         this.selectedName = this.getTextField(30).getValue();
      }

      super.init();
      this.guiLeft = (this.width - this.imageWidth) / 2 + SmithingLayout.guiOffsetX();
      this.guiTop = (this.height - this.imageHeight) / 2 + SmithingLayout.guiOffsetY();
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
      this.addTextField(new GuiTextFieldNop(30, this, this.guiLeft + SmithingLayout.nameX(), this.guiTop + SmithingLayout.nameY(), 160, 20, this.nameText()));
      int bx = this.guiLeft + SmithingLayout.btnX();
      int by = this.guiTop + SmithingLayout.btnY();
      int bs = SmithingLayout.btnSpacing();
      this.addButton(new GuiButtonNop(this, 3, bx, by, 84, 20, "gui.add"));
      this.addButton(new GuiButtonNop(this, 4, bx, by + bs, 84, 20, "gui.remove"));
      this.addButton(new GuiButtonNop(this, 2, bx, by + bs * 2, 84, 20, "gui.save"));
      this.addButton(new GuiButtonNop(this, 90, bx, by + bs * 3, 84, 20, "availability.options"));
      this.addButton(
         new GuiButtonNop(this, 91, bx, by + bs * 4, 84, 20, new String[]{"cnpcplus.shapeless.off", "cnpcplus.shapeless.on"}, this.shapeless ? 1 : 0)
      );
      if (this.draft || this.selectedId >= 0) {
         this.addButton(
            new GuiIconToggleButton(
               this,
               5,
               this.guiLeft + SmithingLayout.nameOnlyX(),
               this.guiTop + SmithingLayout.nameOnlyY(),
               SmithingLayout.nameOnlyWidth(),
               SmithingLayout.nameOnlyHeight(),
               new ItemStack(Items.NAME_TAG),
               this.nameOnly,
               Component.translatable("cnpcplus.nameonly")
            )
         );
      }

      this.refreshScroll();
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      super.render(graphics, mouseX, mouseY, partialTicks);
      if (!this.hasSubGui()) {
         if (this.notice != null) {
            graphics.drawString(
               this.font,
               this.notice,
               this.guiLeft + SmithingLayout.btnX(),
               this.guiTop + SmithingLayout.btnY() + SmithingLayout.btnSpacing() * 4 + 6,
               -43691,
               false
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
         LoggerFactory.getLogger("cnpcplus").error("锻造界面顶部菜单重定位失败（界面整体偏移将不影响菜单条）", e);
      }
   }

   private String nameText() {
      if (this.selectedName != null) {
         return this.selectedName;
      }

      SmithingRecipeData d = SmithingClientData.byId(this.selectedId);
      return d == null ? "" : (d.name == null ? "" : d.name);
   }

   private void refreshScroll() {
      this.recipes.clear();
      this.recipes.addAll(SmithingClientData.get());
      List<String> names = new ArrayList<>();

      for (SmithingRecipeData d : this.recipes) {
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
            PacketDistributor.sendToServer(new PacketSmithingSelect(this.selectedId), new CustomPacketPayload[0]);
         }
      }
   }

   private void loadRecipe(int index) {
      this.shapeless = index >= 0 && index < this.recipes.size() && this.recipes.get(index).shapeless;
      if (index >= 0 && index < this.recipes.size()) {
         SmithingRecipeData d = this.recipes.get(index);
         this.selectedId = d.id;
         this.selectedName = d.name;
         this.pendingSave = false;
         this.nameOnly = d.nameOnly;
         this.availability = RecipeAvailability.copy(d.availability);
         this.draft = false;
         if (this.getTextField(30) != null) {
            this.getTextField(30).setValue(d.name == null ? "" : d.name);
         }
      } else {
         this.selectedId = -1;
         this.draft = false;
         this.nameOnly = false;
         if (this.getTextField(30) != null) {
            this.getTextField(30).setValue("");
         }

         this.availability = new Availability();
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 91) {
         this.shapeless = button.getValue() == 1;
      } else {
         if (button.id == 3 || button.id == 4) {
            this.shapeless = false;
         }

         if (this.getTextField(30) != null) {
            this.selectedName = this.getTextField(30).getValue();
         }

         if (button.id == 90) {
            GuiTextFieldNop.unfocus();
            this.setSubGui(new SubGuiNpcAvailability(this.availability));
         } else {
            if (button.id == 3) {
               this.pendingSave = false;
               this.availability = new Availability();
               PacketDistributor.sendToServer(new PacketSmithingSelect(-1), new CustomPacketPayload[0]);
               this.selectedId = -1;
               this.draft = true;
               this.nameOnly = false;
               this.selectedName = "new" + System.currentTimeMillis() % 100000L;
               if (this.getTextField(30) != null) {
                  this.getTextField(30).setValue(this.selectedName);
               }

               this.init();
            } else if (button.id == 4) {
               this.pendingSave = false;
               if (this.selectedId >= 0) {
                  PacketDistributor.sendToServer(new PacketSmithingRemove(this.selectedId), new CustomPacketPayload[0]);
                  this.selectedId = -1;
                  this.draft = false;
                  this.nameOnly = false;
                  this.selectedName = null;
                  this.availability = new Availability();
               }
            } else if (button.id == 2) {
               this.saveRecipe();
            } else if (button.id == 5) {
               this.nameOnly = button.getValue() == 1;
            }
         }
      }
   }

   private void saveRecipe() {
      boolean anyInput = !this.container.getTemplate().isEmpty() || !this.container.getBase().isEmpty() || !this.container.getAddition().isEmpty();
      if (anyInput && !this.container.getOutput().isEmpty()) {
         this.notice = null;
         SmithingRecipeData d = new SmithingRecipeData();
         d.id = this.selectedId;
         d.nameOnly = this.nameOnly;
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
         PacketDistributor.sendToServer(
            new PacketSmithingSave(d.id, d.name, d.nameOnly, this.shapeless, this.availability.save(this.minecraft.level.registryAccess(), new CompoundTag())),
            new CustomPacketPayload[0]
         );
      } else {
         this.notice = Component.translatable("cnpcplus.smithing.need4").getString();
         LOGGER.debug(
            "[smithing] 保存被客户端预检拦截: t={} b={} a={} r={} (规则=输入至少一且结果必放)",
            new Object[]{
               !this.container.getTemplate().isEmpty(),
               !this.container.getBase().isEmpty(),
               !this.container.getAddition().isEmpty(),
               !this.container.getOutput().isEmpty()
            }
         );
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
            PacketDistributor.sendToServer(new PacketSmithingSelect(this.selectedId), new CustomPacketPayload[0]);
         }

         this.init();
      }
   }

   public void refreshFromServer() {
      this.recipes.clear();
      this.recipes.addAll(SmithingClientData.get());
      if (this.pendingSave && this.selectedName != null) {
         for (int i = 0; i < this.recipes.size(); i++) {
            SmithingRecipeData d = this.recipes.get(i);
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
      graphics.blit(SMITHING_TEX, this.guiLeft + SmithingLayout.hammerX(), this.guiTop + SmithingLayout.hammerY(), 7, 8, 30, 30);
      graphics.blit(SMITHING_TEX, this.guiLeft + SmithingLayout.arrowX(), this.guiTop + SmithingLayout.arrowY(), 68, 49, 22, 15);
   }

   private void drawSlotBgAt(GuiGraphics graphics, int slotIndex) {
      int sx = this.container.slotRenderX(slotIndex);
      int sy = this.container.slotRenderY(slotIndex);
      graphics.blit(SLOT_TEX, this.leftPos + sx - 1, this.topPos + sy - 1, 0, 0, 18, 18);
   }
}
