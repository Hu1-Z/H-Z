package bin.cnpcplus.mixin.puppet;

import bin.cnpcplus.puppet.JobPuppetAccessor;
import bin.cnpcplus.puppet.PartConfigAccessor;
import java.util.HashMap;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.client.gui.roles.GuiNpcPuppet;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.roles.JobPuppet;
import noppes.npcs.roles.JobPuppet.PartConfig;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiNpcPuppet.class)
public abstract class MixinGuiNpcPuppetEquipment extends GuiNPCInterface implements ITextfieldListener {
   @Shadow(remap = false)
   private JobPuppet job;
   @Shadow(remap = false)
   private String selectedName;
   @Shadow(remap = false)
   private boolean isStart;
   @Shadow(remap = false)
   public HashMap<String, PartConfig> data;
   @Unique
   private static final String[] CNPCPLUS_EQUIP_PARTS = new String[]{
      "cnpcplus.equip.mainhand",
      "cnpcplus.equip.offhand",
      "cnpcplus.equip.helmet",
      "cnpcplus.equip.chestplate",
      "cnpcplus.equip.leggings",
      "cnpcplus.equip.boots"
   };

   @Redirect(method = "init", at = @At(value = "FIELD", target = "Lnoppes/npcs/roles/JobPuppet;animationSpeed:I"), remap = false)
   private int cnpcplus$unusedSpeedButtonIndex(JobPuppet puppet) {
      return 0;
   }

   @Redirect(
      method = "init",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/client/gui/roles/GuiNpcPuppet;addButton(Lnoppes/npcs/shared/client/gui/components/GuiButtonNop;)V",
         ordinal = 4
      ),
      remap = false
   )
   private void cnpcplus$addSpeedField(GuiNpcPuppet screen, GuiButtonNop oldButton) {
      GuiTextFieldNop field = new GuiTextFieldNop(34, screen, this.guiLeft + 110, oldButton.getY() + 22, 60, 18, "");
      field.setMaxLength(2);
      field.setMinMaxDefault(0, 20, this.job.animationSpeed);
      field.setFilter(value -> value.matches("[0-9]{0,2}"));
      field.setValue(Integer.toString(this.job.animationSpeed));
      field.setResponder(value -> {
         if (!value.isEmpty()) {
            this.job.setAnimationSpeed(Integer.parseInt(value));
         }
      });
      this.addWidget(field);
      this.addTextField(field);
   }

   @Redirect(
      method = "init",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/client/gui/roles/GuiNpcPuppet;addLabel(Lnoppes/npcs/shared/client/gui/components/GuiLabel;)V",
         ordinal = 4
      ),
      remap = false
   )
   private void cnpcplus$moveSpeedLabel(GuiNpcPuppet screen, GuiLabel label) {
      screen.addLabel(new GuiLabel(34, "stats.speed", this.guiLeft + 10, this.guiTop + 106, 16777215));
   }

   @Inject(
      method = "init",
      at = @At(value = "FIELD", target = "Lnoppes/npcs/client/gui/roles/GuiNpcPuppet;data:Ljava/util/HashMap;", shift = Shift.AFTER, ordinal = 0),
      remap = false
   )
   private void cnpcplus$addEquipmentParts(CallbackInfo ci) {
      JobPuppetAccessor acc = (JobPuppetAccessor)this.job;
      PartConfig[] configs = this.isStart
         ? new PartConfig[]{
            acc.cnpcplus$getMainhand(),
            acc.cnpcplus$getOffhand(),
            acc.cnpcplus$getHelmet(),
            acc.cnpcplus$getChestplate(),
            acc.cnpcplus$getLeggings(),
            acc.cnpcplus$getBoots()
         }
         : new PartConfig[]{
            acc.cnpcplus$getMainhand2(),
            acc.cnpcplus$getOffhand2(),
            acc.cnpcplus$getHelmet2(),
            acc.cnpcplus$getChestplate2(),
            acc.cnpcplus$getLeggings2(),
            acc.cnpcplus$getBoots2()
         };

      for (int i = 0; i < CNPCPLUS_EQUIP_PARTS.length; i++) {
         this.data.put(CNPCPLUS_EQUIP_PARTS[i], configs[i]);
      }
   }

   @Inject(method = "init", at = @At("TAIL"), remap = false)
   private void cnpcplus$addOffsetFields(CallbackInfo ci) {
      if (this.selectedName != null) {
         PartConfig config = this.data.get(this.selectedName);
         if (config instanceof PartConfigAccessor acc) {
            this.addLabel(new GuiLabel(110, "X", this.guiLeft + 175, this.guiTop + 19, 16777215));
            GuiTextFieldNop x = new GuiTextFieldNop(100, (Screen)this, this.guiLeft + 190, this.guiTop + 14, 50, 20, "");
            x.setFloatsOnly().setMinMaxDefault(-20.0F, 20.0F, 0.0F);
            x.setValue(String.format("%.2f", acc.cnpcplus$getOffsetX()));
            this.addTextField(x);
            this.addLabel(new GuiLabel(111, "Y", this.guiLeft + 175, this.guiTop + 41, 16777215));
            GuiTextFieldNop y = new GuiTextFieldNop(101, (Screen)this, this.guiLeft + 190, this.guiTop + 36, 50, 20, "");
            y.setFloatsOnly().setMinMaxDefault(-20.0F, 20.0F, 0.0F);
            y.setValue(String.format("%.2f", acc.cnpcplus$getOffsetY()));
            this.addTextField(y);
            this.addLabel(new GuiLabel(112, "Z", this.guiLeft + 175, this.guiTop + 63, 16777215));
            GuiTextFieldNop z = new GuiTextFieldNop(102, (Screen)this, this.guiLeft + 190, this.guiTop + 58, 50, 20, "");
            z.setFloatsOnly().setMinMaxDefault(-20.0F, 20.0F, 0.0F);
            z.setValue(String.format("%.2f", acc.cnpcplus$getOffsetZ()));
            this.addTextField(z);
         }
      }
   }

   @Inject(method = "drawSlider", at = @At("HEAD"), remap = false, cancellable = true)
   private void cnpcplus$skipNullSlider(int y, PartConfig config, CallbackInfo ci) {
      if (config == null) {
         ci.cancel();
      }
   }

   @Redirect(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/client/gui/util/GuiNPCInterface;drawNpc(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/LivingEntity;IIFI)V"
      ),
      remap = false
   )
   private void cnpcplus$movePreview(GuiNPCInterface self, GuiGraphics graphics, LivingEntity entity, int x, int y, float scale, int rot) {
      this.drawNpc(graphics, entity, 420, 80, 1.5F, rot);
   }

   public void unFocused(GuiTextFieldNop field) {
      if (field.id == 34) {
         field.setValue(Integer.toString(this.job.animationSpeed));
      } else if (this.selectedName != null) {
         PartConfig config = this.data.get(this.selectedName);
         if (config instanceof PartConfigAccessor acc) {
            if (field.id == 100) {
               acc.cnpcplus$setOffsetX(cnpcplus$parseFloat(field.getValue()));
               field.setValue(String.format("%.2f", acc.cnpcplus$getOffsetX()));
            } else if (field.id == 101) {
               acc.cnpcplus$setOffsetY(cnpcplus$parseFloat(field.getValue()));
               field.setValue(String.format("%.2f", acc.cnpcplus$getOffsetY()));
            } else if (field.id == 102) {
               acc.cnpcplus$setOffsetZ(cnpcplus$parseFloat(field.getValue()));
               field.setValue(String.format("%.2f", acc.cnpcplus$getOffsetZ()));
            }
         }
      }
   }

   @Unique
   private static float cnpcplus$parseFloat(String value) {
      try {
         return Float.parseFloat(value);
      } catch (NumberFormatException ignored) {
         return 0.0F;
      }
   }
}
