package top.cnpcplus.stats;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import noppes.npcs.Resistances;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiSliderNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ISliderListener;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;

public final class SubGuiDamageResistances extends GuiBasic implements ISliderListener, ITextfieldListener {
   private final Resistances resistance;
   private int offset;
   private int rows = 7;
   private boolean dragging;
   private static final String[] ICONS = new String[]{
      "flint_and_steel",
      "lightning_rod",
      "fire_charge",
      "lava_bucket",
      "magma_block",
      "stone",
      "pig_spawn_egg",
      "water_bucket",
      "bread",
      "cactus",
      "feather",
      "elytra",
      "bedrock",
      "barrier",
      "potion",
      "wither_rose",
      "dragon_breath",
      "cod_bucket",
      "sweet_berries",
      "powder_snow_bucket",
      "pointed_dripstone",
      "sand",
      "anvil",
      "pointed_dripstone",
      "bee_spawn_egg",
      "zombie_spawn_egg",
      "wolf_spawn_egg",
      "iron_sword",
      "arrow",
      "trident",
      "bow",
      "firework_rocket",
      "fire_charge",
      "fire_charge",
      "wither_skeleton_skull",
      "snowball",
      "splash_potion",
      "enchanted_book",
      "tnt",
      "tnt",
      "sculk_shrieker",
      "respawn_anchor",
      "barrier",
      "command_block",
      "wind_charge",
      "campfire",
      "llama_spawn_egg"
   };

   public SubGuiDamageResistances(Resistances resistance) {
      this.resistance = resistance;
      this.imageWidth = 346;
      this.imageHeight = 248;
      this.drawDefaultBackground = false;
      this.setBackground("menubg.png");
   }

   public void init() {
      this.commit();
      this.rows = Math.max(2, Math.min(7, (this.height - 104) / 24));
      this.imageHeight = 68 + this.rows * 24;
      super.init();
      this.guiTop = Math.min((this.height - this.imageHeight) / 2 + 18, this.height - this.imageHeight - 6);
      this.row(-1, this.guiTop + 8);

      for (int n = 0; n < this.rows && this.offset + n < DamageResistanceTable.TYPES.length; n++) {
         this.row(this.offset + n, this.guiTop + 38 + n * 24);
      }

      this.addButton(new GuiButtonNop(this, 66, this.guiLeft + this.imageWidth - 94, this.guiTop + this.imageHeight - 26, 84, 20, "gui.done"));
   }

   private void row(int index, int y) {
      int id = index + 1;
      String name = index < 0 ? "cnpcplus.resistance.knockback" : "cnpcplus.resistance." + DamageResistanceTable.TYPES[index];
      String label = I18n.get(name, new Object[0]);
      this.addLabel(new GuiLabel(id, this.font.plainSubstrByWidth(label, 100), this.guiLeft + 27, y + 5));
      float value = index < 0 ? (this.resistance.knockback - 1.0F) * 100.0F : DamageResistanceTable.values(this.resistance)[index];
      var field = new GuiTextFieldNop(id, this, this.guiLeft + 132, y, 84, 20, Float.toString(value)) {
         public int getInnerWidth() {
            return super.getInnerWidth() - 10;
         }

         public void renderWidget(GuiGraphics graphics, int x, int yx, float partial) {
            super.renderWidget(graphics, x, yx, partial);
            graphics.drawString(SubGuiDamageResistances.this.font, "%", this.getX() + this.getWidth() - 11, this.getY() + 6, this.getTextColor(), false);
         }
      };
      field.floatsOnly = true;
      field.setMinMaxDefault(-100000.0F, 100000.0F, 0.0F);
      field.setMaxLength(14);
      this.addTextField(field);
      GuiSliderNop slider = new GuiSliderNop(this, id, this.guiLeft + 222, y, percent(value), (value + 100000.0F) / 200000.0F);
      slider.setWidth(104);
      this.addSlider(slider);
   }

   private void commit() {
      GuiTextFieldNop active = GuiTextFieldNop.getActive();
      if (active != null && active.listener == this) {
         active.unFocused();
      }

      for (GuiTextFieldNop field : List.copyOf(this.wrapper.textfields.values())) {
         this.unFocused(field);
      }
   }

   public void unFocused(GuiTextFieldNop field) {
      if (field.isFloat() && Float.isFinite(field.getFloat())) {
         float value = Math.max(-100000.0F, Math.min(100000.0F, field.getFloat()));
         if (field.id == 0) {
            this.resistance.knockback = 1.0F + value / 100.0F;
         } else {
            DamageResistanceTable.values(this.resistance)[field.id - 1] = value;
         }

         GuiSliderNop slider = this.getSlider(field.id);
         if (slider != null) {
            slider.sliderValue = (value + 100000.0F) / 200000.0F;
            slider.setString(percent(value));
         }
      }
   }

   public void mouseDragged(GuiSliderNop slider) {
      float value = Math.round(slider.sliderValue * 2.0F * 100000.0F - 100000.0F);
      if (slider.id == 0) {
         this.resistance.knockback = 1.0F + value / 100.0F;
      } else {
         DamageResistanceTable.values(this.resistance)[slider.id - 1] = value;
      }

      this.getTextField(slider.id).setValue(Float.toString(value));
      slider.setString(percent(value));
   }

   private static String percent(float value) {
      return (value == (int)value ? Integer.toString((int)value) : Float.toString(value)) + "%";
   }

   public void mouseReleased(GuiSliderNop slider) {
      this.mouseDragged(slider);
   }

   public void mousePressed(GuiSliderNop slider) {
      this.mouseDragged(slider);
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 66) {
         this.close();
      }
   }

   public void save() {
      this.commit();
   }

   public boolean mouseScrolled(double x, double y, double horizontal, double delta) {
      if (this.hasSubGui()) {
         return super.mouseScrolled(x, y, horizontal, delta);
      }

      this.commit();
      this.offset = Math.max(0, Math.min(DamageResistanceTable.TYPES.length - this.rows, this.offset - (int)Math.signum(delta)));
      this.init();
      return true;
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (button == 0
         && x >= this.guiLeft + this.imageWidth - 17
         && x < this.guiLeft + this.imageWidth - 4
         && y >= this.guiTop + 38
         && y < this.guiTop + 38 + this.rows * 24) {
         this.dragging = true;
         this.scrollTo(y);
         return true;
      } else {
         return super.mouseClicked(x, y, button);
      }
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      if (this.dragging) {
         this.scrollTo(y);
         return true;
      } else {
         return super.mouseDragged(x, y, button, dx, dy);
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      this.dragging = false;
      return super.mouseReleased(x, y, button);
   }

   private void scrollTo(double y) {
      this.commit();
      this.offset = Math.max(
         0,
         Math.min(
            DamageResistanceTable.TYPES.length - this.rows,
            (int)Math.round((y - this.guiTop - 38.0) / (this.rows * 24) * (DamageResistanceTable.TYPES.length - this.rows))
         )
      );
      this.init();
   }

   public void render(GuiGraphics graphics, int x, int y, float partial) {
      this.renderBackground(graphics, x, y, partial);
      ResourceLocation texture = this.background;
      this.background = null;
      graphics.blit(texture, this.guiLeft, this.guiTop, this.imageWidth, this.imageHeight, 0.0F, 0.0F, 256, 184, 256, 256);
      super.render(graphics, x, y, partial);
      this.background = texture;
      graphics.renderItem(new ItemStack(Items.IRON_CHESTPLATE), this.guiLeft + 6, this.guiTop + 10);

      for (int n = 0; n < this.rows && this.offset + n < ICONS.length; n++) {
         Item item = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(ICONS[this.offset + n]));
         graphics.renderItem(new ItemStack(item), this.guiLeft + 6, this.guiTop + 40 + n * 24);
      }

      int top = this.guiTop + 38;
      int track = this.rows * 24;
      graphics.fill(this.guiLeft + this.imageWidth - 15, top, this.guiLeft + this.imageWidth - 8, top + track, -13421773);
      int thumb = Math.max(12, track * this.rows / DamageResistanceTable.TYPES.length);
      int sy = top + this.offset * (track - thumb) / (DamageResistanceTable.TYPES.length - this.rows);
      graphics.fill(this.guiLeft + this.imageWidth - 15, sy, this.guiLeft + this.imageWidth - 8, sy + thumb, -1);
      if (x >= this.guiLeft + 27 && x < this.guiLeft + 128) {
         int index = y >= this.guiTop + 38 ? this.offset + (y - this.guiTop - 38) / 24 : -1;
         if (index == -1 && y >= this.guiTop + 8 && y < this.guiTop + 28
            || index >= this.offset && index < this.offset + this.rows && index < DamageResistanceTable.TYPES.length) {
            graphics.renderTooltip(
               this.font,
               Component.translatable(index < 0 ? "cnpcplus.resistance.knockback" : "cnpcplus.resistance." + DamageResistanceTable.TYPES[index]),
               x,
               y
            );
         }
      }
   }
}
