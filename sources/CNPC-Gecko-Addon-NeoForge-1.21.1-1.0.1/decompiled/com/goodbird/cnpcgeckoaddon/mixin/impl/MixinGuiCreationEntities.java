package com.goodbird.cnpcgeckoaddon.mixin.impl;

import com.goodbird.cnpcgeckoaddon.client.gui.GuiModelAnimation;
import com.goodbird.cnpcgeckoaddon.client.gui.GuiStringSelection;
import com.goodbird.cnpcgeckoaddon.client.gui.SubGuiModelExtras;
import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import com.goodbird.cnpcgeckoaddon.mixin.IDataDisplay;
import java.util.Vector;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.client.gui.model.GuiCreationEntities;
import noppes.npcs.client.gui.model.GuiCreationScreenInterface;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.cache.GeckoLibCache;

@Mixin(GuiCreationEntities.class)
public class MixinGuiCreationEntities extends GuiCreationScreenInterface {
   public MixinGuiCreationEntities() {
      super(null);
   }

   @Inject(method = "init", at = @At("TAIL"))
   public void init(CallbackInfo ci) {
      if (this.npc instanceof EntityCustomNpc && ((EntityCustomNpc)this.npc).modelData.getEntity(this.npc) instanceof EntityCustomModel) {
         EntityCustomModel customModel = (EntityCustomModel)((EntityCustomNpc)this.npc).modelData.getEntity(this.npc);
         Vector<String> list = new Vector<>();

         for (ResourceLocation resLoc : GeckoLibCache.getBakedModels().keySet()) {
            list.add(resLoc.toString());
         }

         this.addLabel(new GuiLabel(212, "Model:", this.guiLeft + 124, this.guiTop + 26, 16777215));
         this.addButton(
            new GuiButtonNop(
               this,
               202,
               this.guiLeft + 160,
               this.guiTop + 20,
               150,
               20,
               customModel.modelResLoc.getPath(),
               b -> this.setSubGui(new GuiStringSelection(this, "Selecting geckolib model:", list, name -> {
                  ((IDataDisplay)this.npc.display).getCustomModelData().setModel(name);
                  this.getButton(202).setDisplayText(name);
               }))
            )
         );
         this.addLabel(new GuiLabel(213, "Model Animation:", this.guiLeft + 124, this.guiTop + 46, 16777215));
         this.addButton(
            new GuiButtonNop(this, 212, this.guiLeft + 210, this.guiTop + 40, 100, 20, "selectServer.edit", b -> this.setSubGui(new GuiModelAnimation()))
         );
         this.addButton(
            new GuiButtonNop(this, 213, this.guiLeft + 124, this.guiTop + 60, 187, 20, "Extras", b -> this.setSubGui(new SubGuiModelExtras(this.npc)))
         );
      }
   }

   public void drawNpc(GuiGraphics graphics, LivingEntity entity, int x, int y, float zoomed, int rotation) {
      if (this.wrapper.subgui == null) {
         super.drawNpc(graphics, entity, x, y, zoomed, rotation);
      }
   }
}
