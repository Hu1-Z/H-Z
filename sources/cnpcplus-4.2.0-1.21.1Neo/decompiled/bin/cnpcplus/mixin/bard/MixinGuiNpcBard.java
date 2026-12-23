package bin.cnpcplus.mixin.bard;

import bin.cnpcplus.bard.SongListStore;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import noppes.npcs.client.gui.roles.GuiNpcBard;
import noppes.npcs.client.gui.select.GuiSoundSelection;
import noppes.npcs.roles.JobBard;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiNpcBard.class, remap = false)
public class MixinGuiNpcBard {
   @Shadow(remap = false)
   private JobBard job;

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$songPanel(CallbackInfo ci) {
      GuiNpcBard self = (GuiNpcBard)this;
      List<String[]> songs = SongListStore.get(this.job);
      if (songs == null) {
         songs = new ArrayList<>();
         if (!this.job.song.isEmpty()) {
            songs.add(new String[]{this.job.song, "1"});
         }

         SongListStore.set(this.job, songs);
      }

      List<String> names = new ArrayList<>();

      for (String[] e : songs) {
         names.add(e[0]);
      }

      self.addLabel(new GuiLabel(12, I18n.get("cnpcplus.bard.songs", new Object[0]), self.guiLeft + 220, self.guiTop + 2));
      GuiCustomScrollNop scroll = new GuiCustomScrollNop(self, 10);
      scroll.setSize(200, 140);
      scroll.guiLeft = self.guiLeft + 220;
      scroll.guiTop = self.guiTop + 15;
      scroll.setList(names);
      self.addScroll(scroll);
      self.addButton(new GuiButtonNop(self, 110, self.guiLeft + 220, self.guiTop + 158, 60, 20, I18n.get("cnpcplus.bard.add", new Object[0])));
      self.addButton(new GuiButtonNop(self, 111, self.guiLeft + 285, self.guiTop + 158, 60, 20, I18n.get("cnpcplus.bard.remove", new Object[0])));
      self.addLabel(new GuiLabel(13, I18n.get("cnpcplus.bard.newWeight", new Object[0]), self.guiLeft + 220, self.guiTop + 182));
      GuiTextFieldNop tf = new GuiTextFieldNop(10, self, self.guiLeft + 300, self.guiTop + 178, 40, 20, "1");
      self.addTextField(tf);
      tf.numbersOnly = true;
      this.cnpcplus$rearrange(self);
   }

   @Unique
   private static void cnpcplus$hideButton(GuiButtonNop button) {
      if (button != null) {
         button.shown = false;
         button.visible = false;
         button.active = false;
      }
   }

   @Unique
   private void cnpcplus$rearrange(GuiNpcBard self) {
      cnpcplus$hideButton(self.getButton(0));
      cnpcplus$hideButton(self.getButton(1));
      GuiLabel songLabel = self.getLabel(0);
      if (songLabel != null) {
         songLabel.setMessage(Component.empty());
      }

      for (int id : new int[]{3, 4, 6}) {
         GuiButtonNop b = self.getButton(id);
         if (b != null) {
            AbstractWidget w = b;
            w.setX(w.getX() - 20);
            if (id == 3) {
               ((AbstractWidgetAccess)b).cnpcplus$setWidth(130);
            }
         }
      }

      for (int id : new int[]{0, 6, 2, 4, 3}) {
         GuiLabel l = self.getLabel(id);
         if (l != null) {
            AbstractWidget w = l;
            w.setX(w.getX() - 20);
         }
      }

      for (int id : new int[]{2, 3}) {
         GuiTextFieldNop t = self.getTextField(id);
         if (t != null) {
            AbstractWidget w = t;
            w.setX(w.getX() - 20);
         }
      }
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$onButton(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 110) {
         ((GuiNpcBard)this).setSubGui(new GuiSoundSelection(""));
         ci.cancel();
      } else if (button.id == 111) {
         GuiNpcBard self = (GuiNpcBard)this;
         GuiCustomScrollNop scroll = self.getScroll(10);
         List<String[]> songs = SongListStore.get(this.job);
         if (scroll != null && songs != null && scroll.getSelected() != null) {
            String selected = scroll.getSelected();

            for (int i = 0; i < songs.size(); i++) {
               if (songs.get(i)[0].equals(selected)) {
                  songs.remove(i);
                  break;
               }
            }
         }

         self.init();
         ci.cancel();
      }
   }

   @Inject(method = "subGuiClosed", at = @At("TAIL"))
   private void cnpcplus$addFromSelection(Screen subgui, CallbackInfo ci) {
      GuiSoundSelection gss = (GuiSoundSelection)subgui;
      if (gss.selectedResource != null) {
         String song = gss.selectedResource.toString();
         GuiNpcBard self = (GuiNpcBard)this;
         List<String[]> songs = SongListStore.get(this.job);
         if (songs == null) {
            songs = new ArrayList<>();
            SongListStore.set(this.job, songs);
         }

         for (String[] e : songs) {
            if (e[0].equals(song)) {
               return;
            }
         }

         GuiTextFieldNop tf = self.getTextField(10);
         int weight = 1;
         if (tf != null && tf.getInteger() > 0) {
            weight = tf.getInteger();
         }

         songs.add(new String[]{song, String.valueOf(weight)});
         self.init();
      }
   }
}
