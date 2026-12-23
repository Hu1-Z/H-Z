package bin.cnpcplus.mixin.puppet;

import bin.cnpcplus.accessor.EquipmentModelDataAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.language.I18n;
import noppes.npcs.ModelPartConfig;
import noppes.npcs.client.gui.model.GuiCreationScale;
import noppes.npcs.client.gui.model.GuiCreationScreenInterface;
import noppes.npcs.constants.EnumParts;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiSliderNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiCreationScale.class, remap = false)
public abstract class MixinGuiCreationScale implements ITextfieldListener {
   @Shadow(remap = false)
   private GuiCustomScrollNop scroll;
   @Shadow(remap = false)
   private List<EnumParts> data;
   @Shadow(remap = false)
   private static EnumParts selected;
   @Unique
   private static final String[] CNPCPLUS_EQUIP_PARTS = new String[]{"mainhand", "offhand", "helmet", "chestplate", "leggings", "boots"};
   @Unique
   private static int cnpcplus$equipSelected = -1;
   @Unique
   private boolean cnpcplus$initFinished = false;
   @Unique
   private float cnpcplus$savedHeadX;
   @Unique
   private float cnpcplus$savedHeadY;
   @Unique
   private float cnpcplus$savedHeadZ;

   @ModifyArg(
      method = "init",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/shared/client/gui/components/GuiCustomScrollNop;setUnsortedList(Ljava/util/List;)V")
   )
   private List<String> cnpcplus$addEquipNames(List<String> list) {
      List<String> result = new ArrayList<>(list);

      for (String equip : CNPCPLUS_EQUIP_PARTS) {
         result.add(I18n.get("cnpcplus.equip." + equip, new Object[0]));
      }

      return result;
   }

   @Inject(method = "init", at = @At("HEAD"))
   private void cnpcplus$onInitHead(CallbackInfo ci) {
      this.cnpcplus$initFinished = false;
      GuiCreationScreenInterface screen = (GuiCreationScreenInterface)this;
      ModelPartConfig head = screen.playerdata.getPartConfig(EnumParts.HEAD);
      this.cnpcplus$savedHeadX = head.scaleX;
      this.cnpcplus$savedHeadY = head.scaleY;
      this.cnpcplus$savedHeadZ = head.scaleZ;
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$onInitTail(CallbackInfo ci) {
      this.cnpcplus$initFinished = false;
      GuiCreationScale self = (GuiCreationScale)this;
      GuiCreationScreenInterface screen = (GuiCreationScreenInterface)this;
      if (cnpcplus$equipSelected >= 0) {
         self.wrapper.labels.remove(10);
         self.wrapper.labels.remove(11);
         self.wrapper.labels.remove(12);
         self.wrapper.labels.remove(13);
         GuiSliderNop s10 = (GuiSliderNop)self.wrapper.sliders.remove(10);
         if (s10 != null) {
            s10.visible = false;
         }

         GuiSliderNop s11 = (GuiSliderNop)self.wrapper.sliders.remove(11);
         if (s11 != null) {
            s11.visible = false;
         }

         GuiSliderNop s12 = (GuiSliderNop)self.wrapper.sliders.remove(12);
         if (s12 != null) {
            s12.visible = false;
         }

         ModelPartConfig config = this.cnpcplus$getEquipConfig(CNPCPLUS_EQUIP_PARTS[cnpcplus$equipSelected]);
         if (config == null) {
            this.cnpcplus$initFinished = true;
            return;
         }

         int y = self.guiTop + 65;
         self.addLabel(new GuiLabel(100, "cnpcplus.scale.width", self.guiLeft + 102, y + 5, 16777215));
         GuiSliderNop sw = new GuiSliderNop(self, 10, self.guiLeft + 150, y, 100, 20, 0.0F);
         self.addSlider(sw);
         GuiTextFieldNop tfW = new GuiTextFieldNop(100, self, self.guiLeft + 255, y, 55, 20, "");
         tfW.setFloatsOnly().setMinMaxDefault(0.0F, 10.0F, 1.0F);
         tfW.setValue(String.format("%.2f", config.scaleX));
         self.addTextField(tfW);
         int var10005 = self.guiLeft + 102;
         y += 22;
         self.addLabel(new GuiLabel(101, "cnpcplus.scale.height", var10005, y + 5, 16777215));
         GuiSliderNop sh = new GuiSliderNop(self, 11, self.guiLeft + 150, y, 100, 20, 0.0F);
         self.addSlider(sh);
         GuiTextFieldNop tfH = new GuiTextFieldNop(101, self, self.guiLeft + 255, y, 55, 20, "");
         tfH.setFloatsOnly().setMinMaxDefault(0.0F, 10.0F, 1.0F);
         tfH.setValue(String.format("%.2f", config.scaleY));
         self.addTextField(tfH);
         var10005 = self.guiLeft + 102;
         y += 22;
         self.addLabel(new GuiLabel(102, "cnpcplus.scale.depth", var10005, y + 5, 16777215));
         GuiSliderNop sd = new GuiSliderNop(self, 12, self.guiLeft + 150, y, 100, 20, 0.0F);
         self.addSlider(sd);
         GuiTextFieldNop tfD = new GuiTextFieldNop(102, self, self.guiLeft + 255, y, 55, 20, "");
         tfD.setFloatsOnly().setMinMaxDefault(0.0F, 10.0F, 1.0F);
         tfD.setValue(String.format("%.2f", config.scaleZ));
         self.addTextField(tfD);
         cnpcplus$fixSlider(sw, config.scaleX);
         cnpcplus$fixSlider(sh, config.scaleY);
         cnpcplus$fixSlider(sd, config.scaleZ);
         this.scroll.setSelected(I18n.get("cnpcplus.equip." + CNPCPLUS_EQUIP_PARTS[cnpcplus$equipSelected], new Object[0]));
      } else {
         ModelPartConfig config = screen.playerdata.getPartConfig(selected);
         float sx = config.scaleX;
         float sy = config.scaleY;
         float sz = config.scaleZ;
         GuiSliderNop sw = (GuiSliderNop)self.wrapper.sliders.get(10);
         if (sw != null) {
            cnpcplus$fixSlider(sw, sx);
         }

         GuiSliderNop sh = (GuiSliderNop)self.wrapper.sliders.get(11);
         if (sh != null) {
            cnpcplus$fixSlider(sh, sy);
         }

         GuiSliderNop sd = (GuiSliderNop)self.wrapper.sliders.get(12);
         if (sd != null) {
            cnpcplus$fixSlider(sd, sz);
         }

         int y = self.guiTop + 65;
         GuiCreationScale cs = (GuiCreationScale)this;
         GuiTextFieldNop tfW = new GuiTextFieldNop(100, cs, cs.guiLeft + 255, y, 55, 20, "");
         tfW.setFloatsOnly().setMinMaxDefault(0.0F, 10.0F, 1.0F);
         tfW.setValue(String.format("%.2f", sx));
         cs.addTextField(tfW);
         int var10004 = cs.guiLeft + 255;
         y += 22;
         GuiTextFieldNop tfH = new GuiTextFieldNop(101, cs, var10004, y, 55, 20, "");
         tfH.setFloatsOnly().setMinMaxDefault(0.0F, 10.0F, 1.0F);
         tfH.setValue(String.format("%.2f", sy));
         cs.addTextField(tfH);
         var10004 = cs.guiLeft + 255;
         y += 22;
         GuiTextFieldNop tfD = new GuiTextFieldNop(102, cs, var10004, y, 55, 20, "");
         tfD.setFloatsOnly().setMinMaxDefault(0.0F, 10.0F, 1.0F);
         tfD.setValue(String.format("%.2f", sz));
         cs.addTextField(tfD);
      }

      ModelPartConfig head = screen.playerdata.getPartConfig(EnumParts.HEAD);
      head.scaleX = this.cnpcplus$savedHeadX;
      head.scaleY = this.cnpcplus$savedHeadY;
      head.scaleZ = this.cnpcplus$savedHeadZ;
      this.cnpcplus$initFinished = true;
   }

   public void unFocused(GuiTextFieldNop tf) {
      if (tf.id >= 100 && tf.id <= 102) {
         float v = cnpcplus$clamp(tf.getValue(), 0.0F, 10.0F);
         GuiCreationScale self = (GuiCreationScale)this;
         GuiCreationScreenInterface screen = (GuiCreationScreenInterface)this;
         if (cnpcplus$equipSelected >= 0) {
            ModelPartConfig config = this.cnpcplus$getEquipConfig(CNPCPLUS_EQUIP_PARTS[cnpcplus$equipSelected]);
            if (config == null) {
               return;
            }

            if (tf.id == 100) {
               config.scaleX = v;
            } else if (tf.id == 101) {
               config.scaleY = v;
            } else {
               config.scaleZ = v;
            }

            tf.setValue(String.format("%.2f", v));
            GuiSliderNop slider = (GuiSliderNop)self.wrapper.sliders.get(tf.id - 90);
            if (slider != null) {
               cnpcplus$fixSlider(slider, v);
            }
         } else {
            ModelPartConfig config = screen.playerdata.getPartConfig(selected);
            if (config == null) {
               return;
            }

            if (tf.id == 100) {
               config.scaleX = v;
            } else if (tf.id == 101) {
               config.scaleY = v;
            } else {
               config.scaleZ = v;
            }

            tf.setValue(String.format("%.2f", v));
            GuiSliderNop slider = (GuiSliderNop)self.wrapper.sliders.get(tf.id - 90);
            if (slider != null) {
               cnpcplus$fixSlider(slider, v);
            }
         }
      }
   }

   @Inject(method = "scrollClicked", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$onScrollClicked(double i, double j, int k, GuiCustomScrollNop scroll, CallbackInfo ci) {
      if (scroll.hasSelected()) {
         int idx = scroll.getSelectedIndex();
         if (idx >= this.data.size()) {
            cnpcplus$equipSelected = idx - this.data.size();
            selected = EnumParts.HEAD;
            ((GuiCreationScale)this).init();
            ci.cancel();
         } else {
            cnpcplus$equipSelected = -1;
         }
      }
   }

   @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$onMouseDragged(GuiSliderNop slider, CallbackInfo ci) {
      if (slider.id >= 10 && slider.id <= 12) {
         if (!this.cnpcplus$initFinished) {
            if (cnpcplus$equipSelected >= 0) {
               ci.cancel();
            }
         } else {
            ci.cancel();
            int percent = (int)(slider.sliderValue * 1000.0F);
            slider.setString(percent + "%");
            GuiCreationScale self = (GuiCreationScale)this;
            GuiCreationScreenInterface screen = (GuiCreationScreenInterface)this;
            if (cnpcplus$equipSelected >= 0) {
               ModelPartConfig config = this.cnpcplus$getEquipConfig(CNPCPLUS_EQUIP_PARTS[cnpcplus$equipSelected]);
               if (config == null) {
                  return;
               }

               float v = slider.sliderValue * 10.0F;
               if (slider.id == 10) {
                  config.scaleX = v;
               } else if (slider.id == 11) {
                  config.scaleY = v;
               } else {
                  config.scaleZ = v;
               }

               GuiTextFieldNop tf = (GuiTextFieldNop)self.wrapper.textfields.get(slider.id + 90);
               if (tf != null) {
                  tf.setValue(String.format("%.2f", v));
               }
            } else {
               ModelPartConfig config = screen.playerdata.getPartConfig(selected);
               if (config == null) {
                  return;
               }

               float v = slider.sliderValue * 10.0F;
               if (slider.id == 10) {
                  config.scaleX = v;
               } else if (slider.id == 11) {
                  config.scaleY = v;
               } else {
                  config.scaleZ = v;
               }

               GuiTextFieldNop tf = (GuiTextFieldNop)self.wrapper.textfields.get(slider.id + 90);
               if (tf != null) {
                  tf.setValue(String.format("%.2f", v));
               }
            }
         }
      }
   }

   @Unique
   private static void cnpcplus$fixSlider(GuiSliderNop slider, float scale) {
      slider.sliderValue = scale / 10.0F;
      int pct = (int)(slider.sliderValue * 1000.0F);
      slider.setString(pct + "%");
   }

   @Unique
   private ModelPartConfig cnpcplus$getEquipConfig(String name) {
      GuiCreationScreenInterface screen = (GuiCreationScreenInterface)this;
      EquipmentModelDataAccessor accessor = (EquipmentModelDataAccessor)screen.playerdata;
      switch (name) {
         case "mainhand":
            return accessor.getMainhand();
         case "offhand":
            return accessor.getOffhand();
         case "helmet":
            return accessor.getHelmet();
         case "chestplate":
            return accessor.getChestplate();
         case "leggings":
            return accessor.getLeggings();
         case "boots":
            return accessor.getBoots();
         default:
            return null;
      }
   }

   @Unique
   private static float cnpcplus$clamp(String s, float min, float max) {
      try {
         float v = Float.parseFloat(s);
         return Math.max(min, Math.min(max, v));
      } catch (NumberFormatException e) {
         return 1.0F;
      }
   }
}
