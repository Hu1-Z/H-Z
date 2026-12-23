package com.moulberry.axiom.screen;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.configuration.FlightDirection;
import com.moulberry.axiom.editor.keybinds.KeybindDefaults;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5244;
import net.minecraft.class_5481;
import net.minecraft.class_4185.class_4241;

public class AxiomIntroductionScreen extends class_437 {
   private List<class_5481> message = new ArrayList<>();
   private class_4185 vanillaFlight = null;
   private class_4185 enhancedFlight = null;

   public AxiomIntroductionScreen() {
      super(class_2561.method_43470("Welcome to Axiom").method_27692(class_124.field_1054));
   }

   protected void method_25426() {
      super.method_25426();
      this.initStage1();
   }

   protected void method_37067() {
      super.method_37067();
      this.vanillaFlight = null;
      this.enhancedFlight = null;
   }

   private class_2561 keybind(String id) {
      return class_2561.method_43473().method_27693("[").method_10852(class_2561.method_43472(id)).method_27693("]").method_27692(class_124.field_1060);
   }

   private void initStage1() {
      this.method_37067();
      class_2561 builderMode = class_2561.method_43470("Builder Mode").method_27692(class_124.field_1076);
      class_2561 editorMode = class_2561.method_43470("Editor Mode").method_27692(class_124.field_1076);
      class_2561 text = class_2561.method_43473()
         .method_27693("It seems like this is your first time...\n\n")
         .method_27693("To access the ")
         .method_10852(builderMode)
         .method_27693(" menu, hold ")
         .method_10852(this.keybind("axiom.keybind.context"))
         .method_27693("\n")
         .method_27693("To open/close the ")
         .method_10852(editorMode)
         .method_27693(", press ")
         .method_10852(this.keybind("axiom.keybind.toggle_editor_ui"))
         .method_27693("\n\n")
         .method_27693("To view this introduction again, run ")
         .method_10852(class_2561.method_43470("/axiomintro").method_27692(class_124.field_1054))
         .method_27693("\n")
         .method_27693("To view Axiom's web documentation, run ")
         .method_10852(class_2561.method_43470("/axiomdocs").method_27692(class_124.field_1054))
         .method_27693("\n")
         .method_27693("To open Axiom's config documentation, run ")
         .method_10852(class_2561.method_43470("/axiomconfig").method_27692(class_124.field_1054))
         .method_27693("\n\n")
         .method_27693("Would you like to run through a quick introduction?");
      this.message = this.field_22793.method_1728(text, this.field_22789 - 50);
      int buttonY = this.message.size() * 9;
      int clampedY = class_3532.method_15340(90 + buttonY + 12, this.field_22790 / 6 + 96, this.field_22790 - 24);
      class_4241 cancel = button -> class_310.method_1551().method_1507(null);
      class_4241 proceed = button -> this.initStage2();
      this.method_37063(class_4185.method_46430(class_5244.field_24335, cancel).method_46434((this.field_22789 - 150) / 2, clampedY, 74, 20).method_46431());
      this.method_37063(
         class_4185.method_46430(class_5244.field_41873, proceed).method_46434((this.field_22789 - 150) / 2 + 76, clampedY, 74, 20).method_46431()
      );
   }

   private void initStage2() {
      this.method_37067();
      class_2561 editorMode = class_2561.method_43470("Editor Mode").method_27692(class_124.field_1076);
      class_2561 builderTools = class_2561.method_43470("Builder Tools").method_27692(class_124.field_1065);
      class_2561 text = class_2561.method_43473()
         .method_10852(builderTools)
         .method_27693("\n\n")
         .method_27693("These tools are simple and are intended to ease structural/small scale building where use of the more powerful ")
         .method_10852(editorMode)
         .method_27693(" is too slow\n\n")
         .method_27693("To start using the tools, scroll to the 10th slot or press ")
         .method_10852(this.keybind("axiom.keybind.builder_tool_slot"))
         .method_27693("\n")
         .method_27693("To swap to a different tool, hold ")
         .method_10852(this.keybind("axiom.keybind.context"))
         .method_27693(" and scroll");
      this.message = this.field_22793.method_1728(text, this.field_22789 - 50);
      int buttonY = this.message.size() * 9;
      int clampedY = class_3532.method_15340(90 + buttonY + 12, this.field_22790 / 6 + 96, this.field_22790 - 24);
      class_4241 cancel = button -> this.initStage1();
      class_4241 proceed = button -> this.initStage3();
      this.method_37063(class_4185.method_46430(class_5244.field_24339, cancel).method_46434((this.field_22789 - 150) / 2, clampedY, 74, 20).method_46431());
      this.method_37063(
         class_4185.method_46430(class_5244.field_41873, proceed).method_46434((this.field_22789 - 150) / 2 + 76, clampedY, 74, 20).method_46431()
      );
   }

   private void initStage3() {
      this.method_37067();
      class_2561 builderMode = class_2561.method_43470("Builder Mode").method_27692(class_124.field_1076);
      class_2561 text = class_2561.method_43473()
         .method_27693("Would you like to try Enhanced Flight?\n")
         .method_27693("Enhanced Flight changes flight direction to be 3D and removes momentum\n")
         .method_27693("You can always adjust the flight settings in the ")
         .method_10852(builderMode)
         .method_27693(" toolbox later");
      this.message = this.field_22793.method_1728(text, this.field_22789 - 50);
      int buttonY = this.message.size() * 9;
      int clampedY = class_3532.method_15340(90 + buttonY + 12, this.field_22790 / 6 + 96, this.field_22790 - 24);
      class_4241 vanilla = button -> {
         Axiom.configuration.movement.flightMomentum = 100;
         Axiom.configuration.movement.flightDirection = FlightDirection.HORIZONTAL;
      };
      class_4241 enhanced = button -> {
         Axiom.configuration.movement.flightMomentum = 0;
         Axiom.configuration.movement.flightDirection = FlightDirection.CAMERA;
      };
      this.vanillaFlight = (class_4185)this.method_37063(
         class_4185.method_46430(class_2561.method_43470("Vanilla"), vanilla).method_46434((this.field_22789 - 150) / 2, clampedY, 74, 20).method_46431()
      );
      this.enhancedFlight = (class_4185)this.method_37063(
         class_4185.method_46430(class_2561.method_43470("Enhanced"), enhanced)
            .method_46434((this.field_22789 - 150) / 2 + 76, clampedY, 74, 20)
            .method_46431()
      );
      class_4241 back = button -> this.initStage2();
      class_4241 proceed = button -> this.initStage4();
      this.method_37063(class_4185.method_46430(class_5244.field_24339, back).method_46434((this.field_22789 - 150) / 2, clampedY + 42, 74, 20).method_46431());
      this.method_37063(
         class_4185.method_46430(class_5244.field_41873, proceed).method_46434((this.field_22789 - 150) / 2 + 76, clampedY + 42, 74, 20).method_46431()
      );
   }

   private void initStage4() {
      this.method_37067();
      class_2561 editorMode = class_2561.method_43470("Editor Mode").method_27692(class_124.field_1076);
      class_2561 text = class_2561.method_43473()
         .method_10852(editorMode)
         .method_27693(" default keybinds\n\n")
         .method_27693("Would you like to use the default Axiom keybinds or Blender-like keybinds?\n")
         .method_27693("You can always adjust the keybinds later in the ")
         .method_10852(editorMode)
         .method_27693(" through Help > Keybinds");
      this.message = this.field_22793.method_1728(text, this.field_22789 - 50);
      int buttonY = this.message.size() * 9;
      int clampedY = class_3532.method_15340(90 + buttonY + 12, this.field_22790 / 6 + 96, this.field_22790 - 24);
      class_4241 axiomDefaults = button -> KeybindDefaults.loadAxiom();
      class_4241 blenderLike = button -> KeybindDefaults.loadBlender();
      this.method_37063(
         class_4185.method_46430(class_2561.method_43470("Axiom Default"), axiomDefaults)
            .method_46434((this.field_22789 - 150) / 2, clampedY, 74, 20)
            .method_46431()
      );
      this.method_37063(
         class_4185.method_46430(class_2561.method_43470("Blender-like"), blenderLike)
            .method_46434((this.field_22789 - 150) / 2 + 76, clampedY, 74, 20)
            .method_46431()
      );
      class_4241 back = button -> this.initStage3();
      class_4241 proceed = button -> this.initStage5();
      this.method_37063(class_4185.method_46430(class_5244.field_24339, back).method_46434((this.field_22789 - 150) / 2, clampedY + 42, 74, 20).method_46431());
      this.method_37063(
         class_4185.method_46430(class_5244.field_41873, proceed).method_46434((this.field_22789 - 150) / 2 + 76, clampedY + 42, 74, 20).method_46431()
      );
   }

   private void initStage5() {
      this.method_37067();
      class_2561 text = class_2561.method_43473()
         .method_10852(class_2561.method_43470("That's it for this short introduction!").method_27692(class_124.field_1065))
         .method_27693("\n\n")
         .method_27693("I hope you enjoy using Axiom\n\n")
         .method_27693("To view this introduction again, run ")
         .method_10852(class_2561.method_43470("/axiomintro").method_27692(class_124.field_1054))
         .method_27693("\n")
         .method_27693("To view Axiom's web documentation, run ")
         .method_10852(class_2561.method_43470("/axiomdocs").method_27692(class_124.field_1054));
      this.message = this.field_22793.method_1728(text, this.field_22789 - 50);
      int buttonY = this.message.size() * 9;
      int clampedY = class_3532.method_15340(90 + buttonY + 12, this.field_22790 / 6 + 96, this.field_22790 - 24);
      class_4241 back = button -> this.initStage4();
      class_4241 done = button -> class_310.method_1551().method_1507(null);
      this.method_37063(class_4185.method_46430(class_5244.field_24339, back).method_46434((this.field_22789 - 150) / 2, clampedY, 74, 20).method_46431());
      this.method_37063(class_4185.method_46430(class_5244.field_24334, done).method_46434((this.field_22789 - 150) / 2 + 76, clampedY, 74, 20).method_46431());
   }

   public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      int flightMomentum = Axiom.configuration.movement.flightMomentum;
      FlightDirection flightDirection = Axiom.configuration.movement.flightDirection;
      if (this.vanillaFlight != null) {
         this.vanillaFlight.field_22763 = flightMomentum != 100 || flightDirection != FlightDirection.HORIZONTAL;
      }

      if (this.enhancedFlight != null) {
         this.enhancedFlight.field_22763 = flightMomentum != 0 || flightDirection != FlightDirection.CAMERA;
      }

      super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
      guiGraphics.method_27534(this.field_22793, this.field_22785, this.field_22789 / 2, 70, -1);
      int y = 90;

      for (class_5481 line : this.message) {
         guiGraphics.method_35719(this.field_22793, line, this.field_22789 / 2, y, -1);
         y += 9;
      }
   }
}
