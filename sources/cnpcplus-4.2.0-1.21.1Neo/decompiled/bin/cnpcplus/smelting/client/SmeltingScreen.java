package bin.cnpcplus.smelting.client;

import bin.cnpcplus.smelting.ContainerSmeltingRecipes;
import bin.cnpcplus.smelting.SmeltingClientData;
import bin.cnpcplus.smelting.SmeltingLayout;
import bin.cnpcplus.smelting.SmeltingRecipeData;
import bin.cnpcplus.smelting.network.PacketSmeltingAction;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.client.gui.SubGuiNpcAvailability;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface2;
import noppes.npcs.client.gui.util.GuiTooltipUtils;
import noppes.npcs.controllers.data.Availability;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import top.cnpcplus.craftingview.RecipeAvailability;

public final class SmeltingScreen extends GuiContainerNPCInterface2<ContainerSmeltingRecipes> implements ICustomScrollListener {
   private static final ResourceLocation FURNACE = ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png");
   private static final ResourceLocation SLOT = ResourceLocation.fromNamespaceAndPath("customnpcs", "textures/gui/slot.png");
   private static final int BTN_NEW = 3;
   private static final int BTN_REMOVE = 4;
   private static final int BTN_SAVE = 2;
   private static final int BTN_BLAST = 5;
   private static final int BTN_SMOKER = 6;
   private static final int BTN_GENERIC = 7;
   private static final int BTN_NAMEONLY = 8;
   private final ContainerSmeltingRecipes container;
   private GuiCustomScrollNop scroll;
   private int selectedId = -1;
   private boolean blast;
   private boolean smoker;
   private boolean generic;
   private boolean nameOnly;
   private Availability availability = new Availability();
   private SmeltingRecipeData editing = new SmeltingRecipeData();
   private int displayedId = Integer.MIN_VALUE;
   private int revision = -1;
   private boolean draft;
   private boolean pendingChange;

   public SmeltingScreen(ContainerSmeltingRecipes container, Inventory inv, Component title) {
      super(NoppesUtil.getLastNpc(), container, inv, title);
      this.container = container;
      this.drawDefaultBackground = false;
      this.setBackground("inventorymenu.png");
      this.imageWidth = 420;
      this.imageHeight = 250;
      this.title = "";
      this.selectedId = container.selectedId;
   }

   public void init() {
      if (this.displayedId == this.selectedId) {
         this.capture();
      } else {
         SmeltingRecipeData data = this.selected();
         this.editing = data == null ? new SmeltingRecipeData() : data.copy(this.minecraft.level.registryAccess());
         this.blast = this.editing.blastAllowed;
         this.smoker = this.editing.smokerAllowed;
         this.generic = this.editing.genericFuelAllowed;
         this.nameOnly = this.editing.nameOnly;
         this.availability = this.editing.availability;
         this.displayedId = this.selectedId;
      }

      super.init();
      this.guiLeft = (this.width - this.imageWidth) / 2 + SmeltingLayout.guiOffsetX();
      this.guiTop = (this.height - this.imageHeight) / 2 + SmeltingLayout.guiOffsetY();
      this.leftPos = this.guiLeft;
      this.topPos = this.guiTop;
      this.repositionMenu();
      this.renderables.clear();
      this.setBackground("inventorymenu.png");
      if (this.scroll == null) {
         this.scroll = new GuiCustomScrollNop(this, 0);
      }

      this.scroll.setSize(130, 180);
      this.scroll.guiLeft = this.guiLeft + 172;
      this.scroll.guiTop = this.guiTop + 8;
      this.addScroll(this.scroll);
      this.addTextField(
         new GuiTextFieldNop(30, this, this.guiLeft + SmeltingLayout.nameX(), this.guiTop + SmeltingLayout.nameY(), 160, 20, this.selectedName())
      );
      GuiTextFieldNop time = new GuiTextFieldNop(
         20,
         this,
         this.guiLeft + SmeltingLayout.timeX(),
         this.guiTop + SmeltingLayout.timeY(),
         SmeltingLayout.fieldWidth(),
         SmeltingLayout.fieldHeight(),
         this.selectedCookTime()
      );
      time.setFloatsOnly().setMinMaxDefault(0.01F, 100000.0F, 200.0F);
      this.addTextField(time);
      GuiTextFieldNop xp = new GuiTextFieldNop(
         21,
         this,
         this.guiLeft + SmeltingLayout.xpX(),
         this.guiTop + SmeltingLayout.xpY(),
         SmeltingLayout.fieldWidth(),
         SmeltingLayout.fieldHeight(),
         this.selectedXp()
      );
      xp.setFloatsOnly().setMinMaxDefault(-100000.0F, 100000.0F, 0.0F);
      this.addTextField(xp);
      this.addButton(new GuiButtonNop(this, 3, this.guiLeft + SmeltingLayout.btnX(), this.guiTop + SmeltingLayout.btnY(), 84, 20, "gui.add"));
      this.addButton(
         new GuiButtonNop(
            this, 4, this.guiLeft + SmeltingLayout.btnX(), this.guiTop + SmeltingLayout.btnY() + SmeltingLayout.btnSpacing(), 84, 20, "gui.remove"
         )
      );
      this.addButton(
         new GuiButtonNop(
            this, 2, this.guiLeft + SmeltingLayout.btnX(), this.guiTop + SmeltingLayout.btnY() + SmeltingLayout.btnSpacing() * 2, 84, 20, "gui.save"
         )
      );
      this.addButton(
         new GuiButtonNop(
            this,
            90,
            this.guiLeft + SmeltingLayout.btnX(),
            this.guiTop + SmeltingLayout.btnY() + SmeltingLayout.btnSpacing() * 3,
            84,
            20,
            "availability.options"
         )
      );
      this.addButton(
         new GuiIconToggleButton(
            this,
            5,
            this.guiLeft + SmeltingLayout.toggleX(),
            this.guiTop + SmeltingLayout.toggleY(),
            SmeltingLayout.toggleWidth(),
            SmeltingLayout.toggleHeight(),
            new ItemStack(Blocks.BLAST_FURNACE),
            this.blast,
            Component.translatable("cnpcplus.smelting.blast")
         )
      );
      this.addButton(
         new GuiIconToggleButton(
            this,
            6,
            this.guiLeft + SmeltingLayout.toggleX(),
            this.guiTop + SmeltingLayout.toggleY() + SmeltingLayout.toggleSpacing(),
            SmeltingLayout.toggleWidth(),
            SmeltingLayout.toggleHeight(),
            new ItemStack(Blocks.SMOKER),
            this.smoker,
            Component.translatable("cnpcplus.smelting.smoker")
         )
      );
      this.addButton(
         new GuiIconToggleButton(
            this,
            7,
            this.guiLeft + SmeltingLayout.toggleX(),
            this.guiTop + SmeltingLayout.toggleY() + SmeltingLayout.toggleSpacing() * 2,
            SmeltingLayout.toggleWidth(),
            SmeltingLayout.toggleHeight(),
            new ItemStack(Items.COAL),
            this.generic,
            Component.translatable("cnpcplus.smelting.generic")
         )
      );
      this.addButton(
         new GuiIconToggleButton(
            this,
            8,
            this.guiLeft + SmeltingLayout.slotOutputX() + 20,
            this.guiTop + SmeltingLayout.slotOutputY(),
            SmeltingLayout.toggleWidth(),
            SmeltingLayout.toggleHeight(),
            new ItemStack(Items.NAME_TAG),
            this.nameOnly,
            Component.translatable("gui.ignoreNBT")
         )
      );
      this.refreshScroll();
   }

   private void repositionMenu() {
      try {
         Field field = GuiContainerNPCInterface2.class.getDeclaredField("menu");
         field.setAccessible(true);
         Object menu = field.get(this);
         if (menu == null) {
            return;
         }

         Method initGui = menu.getClass().getMethod("initGui", int.class, int.class, int.class);
         initGui.invoke(menu, this.guiLeft, this.guiTop + this.menuYOffset, this.imageWidth);
      } catch (ReflectiveOperationException var4) {
      }
   }

   private List<SmeltingRecipeData> recipes() {
      return SmeltingClientData.get();
   }

   private SmeltingRecipeData selected() {
      for (SmeltingRecipeData d : this.recipes()) {
         if (d.id == this.selectedId) {
            return d;
         }
      }

      return null;
   }

   private String selectedName() {
      return this.editing.name;
   }

   private String selectedCookTime() {
      return Float.toString(this.editing.cookTime);
   }

   private String selectedXp() {
      return Float.toString(this.editing.xp);
   }

   private void capture() {
      if (this.getTextField(30) != null) {
         this.editing.name = this.getTextField(30).getValue();
      }

      if (this.getTextField(20) != null && this.getTextField(20).isFloat()) {
         this.editing.cookTime = this.getTextField(20).getFloat();
      }

      if (this.getTextField(21) != null && this.getTextField(21).isFloat()) {
         this.editing.xp = this.getTextField(21).getFloat();
      }
   }

   private void refreshScroll() {
      List<String> names = new ArrayList<>();
      List<SmeltingRecipeData> list = this.recipes();

      for (int i = 0; i < list.size(); i++) {
         SmeltingRecipeData data = list.get(i);
         boolean duplicate = false;

         for (int j = 0; j < list.size(); j++) {
            if (i != j && list.get(j).name.equals(data.name)) {
               duplicate = true;
               break;
            }
         }

         names.add(duplicate ? data.name + " (" + data.id + ")" : data.name);
      }

      this.scroll.setList(names);
   }

   public void buttonEvent(GuiButtonNop button) {
      this.capture();
      if (button.id == 90) {
         GuiTextFieldNop.unfocus();
         this.setSubGui(new SubGuiNpcAvailability(this.availability));
      } else if (button.id == 3) {
         this.draft = true;
         this.pendingChange = false;
         this.availability = new Availability();
         this.selectedId = -1;
         this.displayedId = Integer.MIN_VALUE;
         this.container.selectedId = -1;
         this.blast = this.smoker = this.generic = this.nameOnly = false;
         PacketDistributor.sendToServer(new PacketSmeltingAction(5, -1, "", 0.0F, 0.0F, false, false, false, false), new CustomPacketPayload[0]);
         this.init();
         if (this.getTextField(30) != null) {
            this.getTextField(30).setValue("new_recipe");
         }
      } else if (button.id == 4) {
         this.pendingChange = true;
         this.send(2);
      } else if (button.id == 2) {
         this.pendingChange = true;
         this.send(1);
      } else {
         if (button.id == 5) {
            this.blast = button.getValue() == 1;
         }

         if (button.id == 6) {
            this.smoker = button.getValue() == 1;
         }

         if (button.id == 7) {
            this.generic = button.getValue() == 1;
         }

         if (button.id == 8) {
            this.nameOnly = button.getValue() == 1;
         }
      }
   }

   private void send(int action) {
      GuiTextFieldNop name = this.getTextField(30);
      GuiTextFieldNop time = this.getTextField(20);
      GuiTextFieldNop xp = this.getTextField(21);
      float cook = time != null && time.isFloat() ? Math.max(0.01F, time.getFloat()) : 200.0F;
      float experience = xp != null && xp.isFloat() ? xp.getFloat() : 0.0F;
      PacketDistributor.sendToServer(
         new PacketSmeltingAction(
            action,
            this.selectedId,
            name == null ? "" : name.getValue(),
            cook,
            experience,
            this.blast,
            this.smoker,
            this.generic,
            this.nameOnly,
            this.availability.save(this.minecraft.level.registryAccess(), new CompoundTag())
         ),
         new CustomPacketPayload[0]
      );
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop source) {
      int index = source.getSelectedIndex();
      List<SmeltingRecipeData> list = this.recipes();
      if (index >= 0 && index < list.size()) {
         SmeltingRecipeData d = list.get(index);
         this.selectedId = d.id;
         this.container.selectedId = d.id;
         this.draft = this.pendingChange = false;
         this.displayedId = Integer.MIN_VALUE;
         this.blast = d.blastAllowed;
         this.smoker = d.smokerAllowed;
         this.generic = d.genericFuelAllowed;
         this.nameOnly = d.nameOnly;
         this.availability = RecipeAvailability.copy(d.availability);
         PacketDistributor.sendToServer(new PacketSmeltingAction(4, d.id, "", 0.0F, 0.0F, false, false, false, false), new CustomPacketPayload[0]);
         this.init();
      }
   }

   public void scrollDoubleClicked(String selection, GuiCustomScrollNop source) {
   }

   protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
      super.renderBg(graphics, partialTicks, mouseX, mouseY);
      this.drawSlotBg(graphics, 0);
      this.drawSlotBg(graphics, 1);
      this.drawSlotBg(graphics, 2);
      int ticks = Minecraft.getInstance().gui.getGuiTicks();
      int flame = ticks / 2 % 14;
      graphics.blit(FURNACE, this.guiLeft + 57, this.guiTop + 67 - flame, 176, 12 - flame, 14, flame + 1);
      int cook = Math.max(20, Math.round(this.selected() == null ? 200.0F : this.selected().cookTime));
      int width = ticks * 2 % cook * 24 / cook;
      graphics.blit(FURNACE, this.guiLeft + 79, this.guiTop + 55, 176, 14, width + 1, 16);
   }

   private void drawSlotBg(GuiGraphics g, int index) {
      if (index < this.container.slots.size()) {
         Slot slot = (Slot)this.container.slots.get(index);
         g.blit(SLOT, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 0, 0, 18, 18);
      }
   }

   public void containerTick() {
      if (SmeltingClientData.revision() != this.revision) {
         boolean initial = this.revision < 0;
         this.revision = SmeltingClientData.revision();
         if (this.pendingChange || initial && !this.draft) {
            this.selectedId = this.container.selectedId = SmeltingClientData.selectedId();
            this.displayedId = Integer.MIN_VALUE;
            this.draft = this.pendingChange = false;
         }

         this.init();
      }

      super.containerTick();
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      super.render(graphics, mouseX, mouseY, partialTicks);
      if (!this.hasSubGui()) {
         GuiTextFieldNop time = this.getTextField(20);
         GuiTextFieldNop xp = this.getTextField(21);
         if (time != null && inside(time, mouseX, mouseY)) {
            GuiTooltipUtils.renderTooltip(graphics, this.font, Component.translatable("cnpcplus.smelting.cooktime"), mouseX, mouseY);
         } else if (xp != null && inside(xp, mouseX, mouseY)) {
            GuiTooltipUtils.renderTooltip(graphics, this.font, Component.translatable("cnpcplus.smelting.xp"), mouseX, mouseY);
         }
      }
   }

   private static boolean inside(GuiTextFieldNop field, int mouseX, int mouseY) {
      return mouseX >= field.getX() && mouseX < field.getX() + field.getWidth() && mouseY >= field.getY() && mouseY < field.getY() + field.getHeight();
   }
}
