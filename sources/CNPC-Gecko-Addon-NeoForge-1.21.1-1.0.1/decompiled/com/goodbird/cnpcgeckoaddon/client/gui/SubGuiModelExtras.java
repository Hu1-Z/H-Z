package com.goodbird.cnpcgeckoaddon.client.gui;

import com.goodbird.cnpcgeckoaddon.data.CustomModelData;
import com.goodbird.cnpcgeckoaddon.mixin.IDataDisplay;
import com.goodbird.cnpcgeckoaddon.utils.FloatTextFieldUtils;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiButtonYesNo;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;

public class SubGuiModelExtras extends GuiNPCInterface implements ITextfieldListener {
   public SubGuiModelExtras(EntityNPCInterface npc) {
      this.npc = npc;
      this.closeOnEsc = true;
   }

   public void init() {
      super.init();
      int y = this.guiTop + 44;
      this.addLabel(new GuiLabel(1, "Head Bone Name", this.guiLeft - 85, y + 5, 16777215));
      this.addTextField(new GuiTextFieldNop(1, this, this.guiLeft + 50, y, 200, 20, this.getModelData(this.npc).getHeadBoneName()));
      y += 23;
      this.addLabel(new GuiLabel(2, "Transition Length (ticks)", this.guiLeft - 85, y + 5, 16777215));
      GuiTextFieldNop transitionLength = new GuiTextFieldNop(
         2, this, this.guiLeft + 50, y, 200, 20, this.getModelData(this.npc).getTransitionLengthTicks() + ""
      );
      transitionLength.setNumbersOnly();
      transitionLength.setMinMaxDefault(0, Integer.MAX_VALUE, this.getModelData(this.npc).getTransitionLengthTicks());
      this.addTextField(transitionLength);
      y += 23;
      this.addLabel(new GuiLabel(3, "Hitbox Width", this.guiLeft - 85, y + 5, 16777215));
      this.addTextField(new GuiTextFieldNop(3, this, this.guiLeft + 50, y, 200, 20, this.getModelData(this.npc).getWidth() + ""));
      y += 23;
      this.addLabel(new GuiLabel(4, "Hitbox Height", this.guiLeft - 85, y + 5, 16777215));
      this.addTextField(new GuiTextFieldNop(4, this, this.guiLeft + 50, y, 200, 20, this.getModelData(this.npc).getHeight() + ""));
      y += 23;
      this.addLabel(new GuiLabel(5, "Enable Hurt Tint", this.guiLeft - 85, y + 5, 16777215));
      this.addButton(new GuiButtonYesNo(this, 5, this.guiLeft + 50, y, 200, 20, this.getModelData(this.npc).isHurtTintEnabled()));
      this.addButton(new GuiButtonNop(this, 670, this.width - 22, 2, 20, 20, "X"));
   }

   public CustomModelData getModelData(EntityNPCInterface npc) {
      return ((IDataDisplay)npc.display).getCustomModelData();
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 5) {
         this.getModelData(this.npc).setHurtTintEnabled(((GuiButtonYesNo)button).getBoolean());
      }

      if (button.id == 670) {
         this.close();
      }
   }

   public void unFocused(GuiTextFieldNop textfield) {
      if (textfield.id == 1) {
         this.getModelData(this.npc).setHeadBoneName(textfield.getValue());
      }

      if (textfield.id == 2) {
         this.getModelData(this.npc).setTransitionLengthTicks(textfield.getInteger());
      }

      if (textfield.id == 3) {
         FloatTextFieldUtils.performFloatChecks(0.0F, Float.MAX_VALUE, this.getModelData(this.npc).getWidth(), textfield);
         this.getModelData(this.npc).setWidth(FloatTextFieldUtils.getFloat(textfield));
      }

      if (textfield.id == 4) {
         FloatTextFieldUtils.performFloatChecks(0.0F, Float.MAX_VALUE, this.getModelData(this.npc).getHeight(), textfield);
         this.getModelData(this.npc).setHeight(FloatTextFieldUtils.getFloat(textfield));
      }
   }
}
