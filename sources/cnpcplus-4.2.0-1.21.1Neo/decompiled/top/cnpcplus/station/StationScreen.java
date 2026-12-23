package top.cnpcplus.station;

import bin.cnpcplus.smelting.client.GuiIconToggleButton;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.client.gui.SubGuiNpcAvailability;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface2;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import org.slf4j.LoggerFactory;
import top.cnpcplus.client.gui.SubGuiQuestSettings;

public final class StationScreen extends GuiContainerNPCInterface2<StationMenu> implements ICustomScrollListener {
   private final StationMenu container;
   private StationRecipe editing = new StationRecipe();
   private GuiCustomScrollNop list;
   private String notice = "";
   private int result;
   private int displayedId = Integer.MIN_VALUE;

   public StationScreen(StationMenu menu, Inventory inventory, Component title) {
      super(NoppesUtil.getLastNpc(), menu, inventory, title);
      this.container = menu;
      this.imageWidth = 420;
      this.imageHeight = 250;
      this.menuYOffset = 0;
      this.drawDefaultBackground = false;
      this.setBackground("inventorymenu.png");
   }

   public void init() {
      if (this.displayedId == this.editing.id) {
         this.capture();
      }

      this.displayedId = this.editing.id;
      super.init();
      this.guiLeft = (this.width - this.imageWidth) / 2;
      this.guiTop = (this.height - this.imageHeight) / 2 + 28;
      this.leftPos = this.guiLeft;
      this.topPos = this.guiTop;

      try {
         Field field = GuiContainerNPCInterface2.class.getDeclaredField("menu");
         field.setAccessible(true);
         Object menu = field.get(this);
         menu.getClass().getMethod("initGui", int.class, int.class, int.class).invoke(menu, this.guiLeft, this.guiTop + this.menuYOffset, this.imageWidth);
      } catch (ReflectiveOperationException e) {
         LoggerFactory.getLogger("cnpcplus").error("Station menu positioning failed", e);
      }

      this.addTextField(new GuiTextFieldNop(30, this, this.guiLeft + 8, this.guiTop + 8, 160, 20, this.editing.name));
      if (this.container.kind == 1) {
         this.addLabel(new GuiLabel(1, "cnpcplus.station.inputs", this.guiLeft + 8, this.guiTop + 30));
         this.addLabel(new GuiLabel(2, "cnpcplus.station.outputs", this.guiLeft + 110, this.guiTop + 30));
      }

      int fieldId = this.container.kind == 0 ? 32 : 31;
      this.addTextField(
         new GuiTextFieldNop(
            fieldId, this, this.guiLeft + 8, this.guiTop + 92, 40, 18, Integer.toString(this.container.kind == 0 ? this.editing.experience : this.editing.time)
         )
      );
      this.getTextField(fieldId).floatsOnly = true;
      this.getTextField(fieldId)
         .setMinMaxDefault(
            this.container.kind == 0 ? -32767.0F : 1.0F, this.container.kind == 0 ? 32767.0F : 100000.0F, this.container.kind == 0 ? 0.0F : 200.0F
         );
      if (this.list == null) {
         this.list = new GuiCustomScrollNop(this, 0);
      }

      this.list.setSize(130, 204);
      this.list.guiLeft = this.guiLeft + 178;
      this.list.guiTop = this.guiTop + 8;
      this.list.setUnsortedList(StationRecipes.CLIENT.getOrDefault(this.container.kind, List.of()).stream().map(r -> r.id + " " + r.name).toList());
      this.list.setSelected(this.editing.id + " " + this.editing.name);
      this.addScroll(this.list);
      String[] labels = new String[]{"gui.add", "gui.remove", "gui.save", "availability.options"};

      for (int i = 0; i < labels.length; i++) {
         this.addButton(new GuiButtonNop(this, i + 10, this.guiLeft + 314, this.guiTop + 8 + 24 * i, 98, 20, labels[i]));
      }

      this.addButton(
         new GuiIconToggleButton(
            this,
            14,
            this.guiLeft + 54,
            this.guiTop + 91,
            20,
            20,
            new ItemStack(Items.NAME_TAG),
            this.editing.nameOnly,
            Component.translatable("cnpcplus.nameonly")
         )
      );
      if (this.container.kind != 2) {
         this.addButton(
            new GuiButtonNop(
               this,
               15,
               this.guiLeft + 78,
               this.guiTop + 91,
               90,
               20,
               new String[]{"cnpcplus.shapeless.off", "cnpcplus.shapeless.on"},
               this.editing.shapeless ? 1 : 0
            )
         );
         this.getButton(15).setTooltip(Tooltip.create(Component.translatable("cnpcplus.shapeless.tooltip")));
      }
   }

   private void capture() {
      if (this.getTextField(30) != null) {
         this.editing.name = this.getTextField(30).getValue();
      }

      if (this.getTextField(31) != null && this.getTextField(31).isFloat()) {
         this.editing.time = (int)this.getTextField(31).getFloat();
      }

      if (this.getTextField(32) != null && this.getTextField(32).isFloat()) {
         this.editing.experience = (int)this.getTextField(32).getFloat();
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      GuiTextFieldNop.unfocus();
      this.capture();
      if (button.id == 10) {
         this.displayedId = Integer.MIN_VALUE;
         this.editing = new StationRecipe();
         this.editing.name = "new" + System.currentTimeMillis() % 100000L;
         this.notice = "";
         this.send(2, -1);
         this.init();
      } else if (button.id == 11) {
         this.send(4, this.editing.id);
      } else if (button.id == 12) {
         this.notice = "";
         PacketDistributor.sendToServer(
            new StationPacket(3, this.container.kind, this.editing.saveMetadata(this.minecraft.level.registryAccess())), new CustomPacketPayload[0]
         );
      } else if (button.id == 13) {
         this.setSubGui(new SubGuiNpcAvailability(this.editing.availability));
      } else if (button.id == 14) {
         this.editing.nameOnly = button.getValue() == 1;
      } else if (button.id == 15) {
         this.editing.shapeless = button.getValue() == 1;
      }
   }

   public void subGuiClosed(Screen screen) {
      this.capture();
      this.init();
   }

   private void send(int operation, int id) {
      CompoundTag tag = new CompoundTag();
      tag.putInt("Id", id);
      PacketDistributor.sendToServer(new StationPacket(operation, this.container.kind, tag), new CustomPacketPayload[0]);
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      int index = scroll.getSelectedIndex();
      List<StationRecipe> recipes = StationRecipes.CLIENT.getOrDefault(this.container.kind, List.of());
      if (index >= 0 && index < recipes.size()) {
         this.displayedId = Integer.MIN_VALUE;
         this.editing = recipes.get(index).copy();
         this.send(2, this.editing.id);
         this.init();
      }
   }

   public void scrollDoubleClicked(String selection, GuiCustomScrollNop scroll) {
   }

   protected void renderBg(GuiGraphics graphics, float partial, int x, int y) {
      super.renderBg(graphics, partial, x, y);
      if (!this.hasSubGui()) {
         if (this.container.kind == 1) {
            ResourceLocation brewing = ResourceLocation.parse("minecraft:textures/gui/container/brewing_stand.png");
            graphics.blit(brewing, this.guiLeft + 13, this.guiTop + 47, 54, 30, 64, 30);
            graphics.blit(brewing, this.guiLeft + 108, this.guiTop + 47, 54, 30, 64, 30);
         } else if (this.container.kind == 0) {
            graphics.blit(ResourceLocation.parse("minecraft:textures/gui/container/grindstone.png"), this.guiLeft + 30, this.guiTop + 35, 30, 15, 116, 56);
         }

         if (this.container.kind != 0) {
            for (int i = 0; i < this.container.recipeSlots; i++) {
               Slot slot = this.container.getSlot(i);
               graphics.blit(ResourceLocation.parse("customnpcs:textures/gui/slot.png"), this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 0, 0, 18, 18);
            }

            graphics.blit(
               ResourceLocation.parse("minecraft:textures/gui/container/furnace.png"),
               this.guiLeft + 81,
               this.guiTop + (this.container.kind == 1 ? 68 : 62),
               176,
               14,
               24,
               16
            );
         }
      }
   }

   public void render(GuiGraphics graphics, int x, int y, float partial) {
      super.render(graphics, x, y, partial);
      if (!this.hasSubGui()) {
         if (!this.notice.isEmpty()) {
            graphics.drawWordWrap(
               this.font, Component.translatable(this.notice), this.guiLeft + 314, this.guiTop + 108, 98, this.result > 0 ? 5635925 : 16733525
            );
         }

         if (y >= this.guiTop + 92 && y < this.guiTop + 110 && x >= this.guiLeft + 8 && x < this.guiLeft + 48) {
            graphics.renderTooltip(this.font, Component.translatable(this.container.kind == 0 ? "cnpcplus.station.experience" : "cnpcplus.station.time"), x, y);
         }
      }
   }

   public static void accept(int kind, List<StationRecipe> recipes, CompoundTag tag) {
      StationRecipes.CLIENT.put(kind, recipes);
      SubGuiQuestSettings.refreshCraftRecipes();
      if (Minecraft.getInstance().screen instanceof StationScreen screen && screen.container.kind == kind) {
         screen.capture();
         if (tag.contains("EditedId") && tag.getInt("EditedId") == screen.editing.id) {
            screen.notice = tag.getString("Notice");
            screen.result = tag.getInt("Result");
            if (screen.result == 1) {
               screen.displayedId = Integer.MIN_VALUE;

               for (StationRecipe recipe : recipes) {
                  if (recipe.id == tag.getInt("SelectedId")) {
                     screen.editing = recipe.copy();
                  }
               }
            } else if (screen.result == 2) {
               screen.displayedId = Integer.MIN_VALUE;
               screen.editing = new StationRecipe();
            }
         }

         screen.init();
      }
   }
}
