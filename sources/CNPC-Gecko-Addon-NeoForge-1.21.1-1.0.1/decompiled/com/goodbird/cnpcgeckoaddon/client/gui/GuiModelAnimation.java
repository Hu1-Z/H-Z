package com.goodbird.cnpcgeckoaddon.client.gui;

import com.goodbird.cnpcgeckoaddon.data.CustomModelData;
import com.goodbird.cnpcgeckoaddon.mixin.IDataDisplay;
import com.goodbird.cnpcgeckoaddon.utils.AnimationFileUtil;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import software.bernie.geckolib.cache.GeckoLibCache;

public class GuiModelAnimation extends GuiNPCInterface implements ITextfieldListener {
   public void init() {
      super.init();
      int y = this.guiTop + 44;
      this.addSelectionBlock(1, y, "Animation File:", this.getModelData(this.npc).getAnimFile());
      y += 23;
      this.addSelectionBlock(2, y, "Idle:", this.getModelData(this.npc).getIdleAnim());
      y += 23;
      this.addSelectionBlock(3, y, "Walk:", this.getModelData(this.npc).getWalkAnim());
      this.addButton(new GuiButtonNop(this, 670, this.width - 22, 2, 20, 20, "X"));
   }

   public CustomModelData getModelData(EntityNPCInterface npc) {
      return ((IDataDisplay)npc.display).getCustomModelData();
   }

   public void addSelectionBlock(int id, int y, String label, String value) {
      this.addLabel(new GuiLabel(id, label, this.guiLeft - 85, y + 5, 16777215));
      this.addTextField(new GuiTextFieldNop(id, this, this.guiLeft - 40, y, 200, 20, value));
      this.addButton(new GuiButtonNop(this, id, this.guiLeft + 163, y, 80, 20, "mco.template.button.select"));
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 670) {
         this.close();
      }

      if (button.id == 1) {
         this.setSubGui(
            new GuiStringSelection(
               this, "Selecting geckolib animation file:", AnimationFileUtil.getAnimationFileList(), name -> this.getModelData(this.npc).setAnimFile(name)
            )
         );
      }

      if (button.id == 2) {
         this.setSubGui(
            new GuiStringSelection(
               this,
               "Selecting geckolib idle animation:",
               AnimationFileUtil.getAnimationList(this.getModelData(this.npc).getAnimFile()),
               name -> this.getModelData(this.npc).setIdleAnim(name)
            )
         );
      }

      if (button.id == 3) {
         this.setSubGui(
            new GuiStringSelection(
               this,
               "Selecting geckolib walk animation:",
               AnimationFileUtil.getAnimationList(this.getModelData(this.npc).getAnimFile()),
               name -> this.getModelData(this.npc).setWalkAnim(name)
            )
         );
      }

      if (button.id == 4) {
         this.setSubGui(
            new GuiStringSelection(
               this,
               "Selecting geckolib attack animation:",
               AnimationFileUtil.getAnimationList(this.getModelData(this.npc).getAnimFile()),
               name -> this.getModelData(this.npc).setAnimFile(name)
            )
         );
      }

      if (button.id == 5) {
         this.setSubGui(
            new GuiStringSelection(
               this,
               "Selecting geckolib hurt animation:",
               AnimationFileUtil.getAnimationList(this.getModelData(this.npc).getAnimFile()),
               name -> this.getModelData(this.npc).setHurtAnim(name)
            )
         );
      }
   }

   public boolean isValidAnimFile(String name) {
      return GeckoLibCache.getBakedAnimations().containsKey(ResourceLocation.parse(name));
   }

   public boolean isValidAnimation(String name) {
      return name.isEmpty() || AnimationFileUtil.getAnimationList(this.getModelData(this.npc).getAnimFile()).contains(name);
   }

   public void unFocused(GuiTextFieldNop textfield) {
      if (textfield.id == 1) {
         if (this.isValidAnimFile(textfield.getValue())) {
            this.getModelData(this.npc).setAnimFile(textfield.getValue());
         } else {
            textfield.setValue(this.getModelData(this.npc).getAnimFile());
         }
      }

      if (textfield.id == 2) {
         if (this.isValidAnimation(textfield.getValue())) {
            this.getModelData(this.npc).setIdleAnim(textfield.getValue());
         } else {
            textfield.setValue(this.getModelData(this.npc).getIdleAnim());
         }
      }

      if (textfield.id == 3) {
         if (this.isValidAnimation(textfield.getValue())) {
            this.getModelData(this.npc).setWalkAnim(textfield.getValue());
         } else {
            textfield.setValue(this.getModelData(this.npc).getWalkAnim());
         }
      }

      if (textfield.id == 4) {
         if (this.isValidAnimation(textfield.getValue())) {
            this.getModelData(this.npc).setAttackAnim(textfield.getValue());
         } else {
            textfield.setValue(this.getModelData(this.npc).getAttackAnim());
         }
      }

      if (textfield.id == 5) {
         if (this.isValidAnimation(textfield.getValue())) {
            this.getModelData(this.npc).setHurtAnim(textfield.getValue());
         } else {
            textfield.setValue(this.getModelData(this.npc).getHurtAnim());
         }
      }
   }
}
