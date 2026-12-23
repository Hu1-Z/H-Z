package noppes.npcs.client.gui.custom.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import noppes.npcs.api.gui.ICustomGuiComponent;
import noppes.npcs.api.wrapper.gui.CustomGuiSliderWrapper;
import noppes.npcs.api.wrapper.gui.CustomGuiTextFieldWrapper;
import noppes.npcs.client.gui.custom.GuiCustom;
import noppes.npcs.client.gui.custom.interfaces.IGuiComponent;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketCustomGuiSliderUpdate;

public class CustomGuiSlider extends AbstractWidget implements IGuiComponent {
   ResourceLocation WIDGETS_LOCATION = new ResourceLocation("customnpcs", "textures/gui/widgets.png");
   private GuiCustom parent;
   private CustomGuiSliderWrapper component;
   private CustomGuiTextFieldWrapper tfcomponent;
   private CustomGuiTextField textfield;
   private float sliderValue;
   private float startValue;
   private long lastClickedTime = 0L;
   private float total;
   public int id;
   private boolean disablePackets = false;
   public static final int UNSET_FG_COLOR = -1;
   protected int packedFGColor = -1;

   public int getFGColor() {
      if (this.packedFGColor != -1) {
         return this.packedFGColor;
      } else {
         return this.active ? 16777215 : 10526880;
      }
   }

   public void setFGColor(int color) {
      this.packedFGColor = color;
   }

   public void clearFGColor() {
      this.packedFGColor = -1;
   }

   public CustomGuiSlider(GuiCustom parent, CustomGuiSliderWrapper component) {
      super(
         component.getPosX(),
         component.getPosY(),
         component.getWidth(),
         component.getHeight(),
         Component.translatable(component.getFormat(), new Object[]{component.getValue()})
      );
      this.component = component;
      this.parent = parent;
      this.tfcomponent = new CustomGuiTextFieldWrapper(this.id, this.getX(), this.getY(), this.width, this.height).setCharacterType(3);
      this.init();
   }

   @Override
   public void init() {
      this.id = this.component.getID();
      this.setX(this.component.getPosX());
      this.setY(this.component.getPosY());
      this.setWidth(this.component.getWidth());
      this.height = this.component.getHeight();
      this.total = this.component.getMax() - this.component.getMin();
      this.startValue = this.sliderValue = (this.component.getValue() - this.component.getMin()) / this.total;
      this.tfcomponent.setID(this.id);
      this.tfcomponent.setPos(this.component.getPosX(), this.component.getPosY());
      this.tfcomponent.setSize(this.component.getWidth(), this.component.getHeight());
      this.active = this.component.getEnabled() && this.component.getVisible();
      this.visible = this.component.getVisible();
      this.setMessage(Component.translatable(this.component.getFormat(), new Object[]{this.component.getValue()}));
   }

   public CustomGuiSlider disablePackets() {
      this.disablePackets = true;
      return this;
   }

   @Override
   public int getID() {
      return this.id;
   }

   @Override
   public void onRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      PoseStack matrixStack = graphics.pose();
      if (this.visible) {
         super.render(graphics, mouseX, mouseY, partialTicks);
         if (this.textfield != null) {
            this.textfield.onRender(graphics, mouseX, mouseY, partialTicks);
            if (!this.textfield.isFocused()) {
               this.closeTextfield();
            }
         }

         boolean hovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
         if (hovered && this.component.hasHoverText()) {
            this.parent.hoverText = this.component.getHoverTextList();
         }
      }
   }

   private void setSliderValue(float value) {
      value = Mth.clamp(value, 0.0F, 1.0F);
      if (value != this.sliderValue) {
         this.sliderValue = value;
         this.component.setValue(value * this.total + this.component.getMin());
         this.setMessage(Component.translatable(this.component.getFormat(), new Object[]{this.component.getValue()}));
         if (!this.disablePackets) {
            Packets.sendServer(new SPacketCustomGuiSliderUpdate(this.component.getUniqueID(), this.component.getValue()));
         } else {
            this.component.onChange(null);
         }
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.textfield != null && (keyCode == 257 || keyCode == 335)) {
         this.closeTextfield();
      }

      return this.textfield != null ? this.textfield.keyPressed(keyCode, scanCode, modifiers) : super.keyPressed(keyCode, scanCode, modifiers);
   }

   private void closeTextfield() {
      this.setSliderValue((this.tfcomponent.getFloat() + this.component.getMin()) / this.total);
      this.textfield = null;
   }

   public boolean charTyped(char c, int i) {
      return this.textfield != null ? this.textfield.charTyped(c, i) : super.charTyped(c, i);
   }

   protected void renderWidget(GuiGraphics p_93676_, int p_93677_, int p_93678_, float p_93679_) {
      Minecraft minecraft = Minecraft.getInstance();
      Font font = minecraft.font;
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderTexture(0, this.WIDGETS_LOCATION);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, this.alpha);
      int i = 0;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableDepthTest();
      p_93676_.blit(this.WIDGETS_LOCATION, this.getX(), this.getY(), 0, 46 + i * 20, this.width / 2, this.height);
      p_93676_.blit(this.WIDGETS_LOCATION, this.getX() + this.width / 2, this.getY(), 200 - this.width / 2, 46 + i * 20, this.width / 2, this.height);
      this.renderBg(p_93676_, minecraft, p_93677_, p_93678_);
      int j = this.getFGColor();
      p_93676_.drawCenteredString(
         font, this.getMessage(), this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2, j | Mth.ceil(this.alpha * 255.0F) << 24
      );
   }

   public void onClick(double x, double y) {
      if (this.visible && this.active) {
         long time = System.currentTimeMillis();
         if (time - this.lastClickedTime < 500L) {
            this.tfcomponent.setText(this.component.getValue() + "");
            this.textfield = new CustomGuiTextField(this.parent, this.tfcomponent);
            this.textfield.setFocused(true);
         } else if (this.textfield != null) {
            this.textfield.mouseClicked(x, y, 0);
            return;
         }

         this.lastClickedTime = time;
         this.setSliderValue((float)(x - (this.getX() + 4)) / (this.width - 8));
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
      return this.textfield != null ? this.textfield.mouseClicked(mouseX, mouseY, mouseButton) : super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double dx, double dy) {
      this.setSliderValue((float)(mouseX - (this.getX() + 4)) / (this.width - 8));
      return true;
   }

   protected void updateWidgetNarration(NarrationElementOutput p_259858_) {
   }

   public void tick() {
   }

   public void onRelease(double x, double y) {
      if (this.sliderValue != this.startValue) {
         super.playDownSound(Minecraft.getInstance().getSoundManager());
         this.startValue = this.sliderValue;
      }
   }

   public void renderBg(GuiGraphics graphics, Minecraft mc, int p_146119_2_, int p_146119_3_) {
      if (this.visible) {
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShaderTexture(0, this.WIDGETS_LOCATION);
         int lvt_4_1_ = (this.isHovered ? 2 : 1) * 20;
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, 0.0F, 10.0F);
         graphics.blit(
            this.WIDGETS_LOCATION, this.getX() + (int)((double)this.sliderValue * (this.width - 8)), this.getY(), 0, 46 + lvt_4_1_, 4, this.height / 2
         );
         graphics.blit(
            this.WIDGETS_LOCATION,
            this.getX() + (int)((double)this.sliderValue * (this.width - 8)),
            this.getY() + this.height / 2,
            0,
            46 + lvt_4_1_ + 20 - this.height / 2,
            4,
            this.height / 2
         );
         graphics.blit(
            this.WIDGETS_LOCATION, this.getX() + (int)((double)this.sliderValue * (this.width - 8)) + 4, this.getY(), 196, 46 + lvt_4_1_, 4, this.height / 2
         );
         graphics.blit(
            this.WIDGETS_LOCATION,
            this.getX() + (int)((double)this.sliderValue * (this.width - 8)) + 4,
            this.getY() + this.height / 2,
            196,
            46 + lvt_4_1_ + 20 - this.height / 2,
            4,
            this.height / 2
         );
         graphics.pose().popPose();
      }
   }

   @Override
   public ICustomGuiComponent component() {
      return this.component;
   }
}
