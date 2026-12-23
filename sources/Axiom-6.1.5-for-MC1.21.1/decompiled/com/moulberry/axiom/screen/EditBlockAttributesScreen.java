package com.moulberry.axiom.screen;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_437;
import net.minecraft.class_5676;
import net.minecraft.class_7919;

public class EditBlockAttributesScreen extends class_437 {
   private static final class_2960 BACKGROUND = class_2960.method_60654("axiom:background");
   private int leftPos;
   private int topPos;
   private int menuWidth;
   private int menuHeight;
   private boolean reloadWorld = false;

   public EditBlockAttributesScreen() {
      super(class_2561.method_43471("axiom.block_attributes.title"));
   }

   protected void method_25426() {
      super.method_25426();
      this.menuWidth = 195;
      this.menuHeight = 177;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      int x = this.leftPos + 8;
      int y = this.topPos + 17;
      class_339 widget = (class_339)this.method_37063(
         class_5676.method_32613(Axiom.configuration.blockAttributes.showCollisionMesh)
            .method_32617(
               x,
               y,
               179,
               20,
               class_2561.method_43471("axiom.block_attributes.show_collision_mesh"),
               (button, bool) -> Axiom.configuration.blockAttributes.showCollisionMesh = bool
            )
      );
      widget.method_47400(createTooltip("axiom.block_attributes.show_collision_mesh"));
      y += 22;
      widget = (class_339)this.method_37063(
         class_5676.method_32613(Axiom.configuration.blockAttributes.showLightBlocks)
            .method_32617(x, y, 179, 20, class_2561.method_43471("axiom.block_attributes.show_light_blocks"), (button, bool) -> {
               Axiom.configuration.blockAttributes.showLightBlocks = bool;
               this.reloadWorld = true;
            })
      );
      widget.method_47400(createTooltip("axiom.block_attributes.show_light_blocks"));
      y += 22;
      widget = (class_339)this.method_37063(
         class_5676.method_32613(Axiom.configuration.blockAttributes.showStructureVoidBlocks)
            .method_32617(x, y, 179, 20, class_2561.method_43471("axiom.block_attributes.show_structure_void_blocks"), (button, bool) -> {
               Axiom.configuration.blockAttributes.showStructureVoidBlocks = bool;
               this.reloadWorld = true;
            })
      );
      widget.method_47400(createTooltip("axiom.block_attributes.show_structure_void_blocks"));
      y += 22;
      widget = (class_339)this.method_37063(
         class_5676.method_32613(Axiom.configuration.blockAttributes.showMovingPistonBlocks)
            .method_32617(x, y, 179, 20, class_2561.method_43471("axiom.block_attributes.show_moving_piston_blocks"), (button, bool) -> {
               Axiom.configuration.blockAttributes.showMovingPistonBlocks = bool;
               this.reloadWorld = true;
            })
      );
      widget.method_47400(createTooltip("axiom.block_attributes.show_moving_piston_blocks"));
      y += 22;
      widget = (class_339)this.method_37063(
         class_5676.method_32613(Axiom.configuration.blockAttributes.expandHitboxesToFullCube)
            .method_32617(
               x,
               y,
               179,
               20,
               class_2561.method_43471("axiom.block_attributes.expand_hitboxes_to_full_cube"),
               (button, bool) -> Axiom.configuration.blockAttributes.expandHitboxesToFullCube = bool
            )
      );
      widget.method_47400(createTooltip("axiom.block_attributes.expand_hitboxes_to_full_cube"));
      y += 22;
      widget = (class_339)this.method_37063(
         class_5676.method_32613(Axiom.configuration.blockAttributes.makeFluidHitboxesSolid)
            .method_32617(
               x,
               y,
               179,
               20,
               class_2561.method_43471("axiom.block_attributes.make_fluid_hitboxes_solid"),
               (button, bool) -> Axiom.configuration.blockAttributes.makeFluidHitboxesSolid = bool
            )
      );
      widget.method_47400(createTooltip("axiom.block_attributes.make_fluid_hitboxes_solid"));
      y += 22;
      widget = (class_339)this.method_37063(
         class_5676.method_32613(Axiom.configuration.blockAttributes.preventInteractions)
            .method_32617(
               x,
               y,
               179,
               20,
               class_2561.method_43471("axiom.block_attributes.prevent_interactions"),
               (button, bool) -> Axiom.configuration.blockAttributes.preventInteractions = bool
            )
      );
      widget.method_47400(createTooltip("axiom.block_attributes.prevent_interactions"));
   }

   private static class_7919 createTooltip(String key) {
      return class_7919.method_47407(
         class_2561.method_43473()
            .method_10852(class_2561.method_43471(key).method_27692(class_124.field_1054))
            .method_10852(class_2561.method_43470("\n"))
            .method_10852(class_2561.method_43471(key + ".description"))
      );
   }

   public void method_25420(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25420(guiGraphics, mouseX, mouseY, partialTick);
      VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, this.menuWidth, this.menuHeight);
   }

   public void method_25394(class_332 graphics, int i, int j, float f) {
      super.method_25394(graphics, i, j, f);
      graphics.method_51439(this.field_22793, this.field_22785, this.leftPos + 8, this.topPos + 6, -12566464, false);
   }

   public void method_25419() {
      super.method_25419();
      if (this.reloadWorld) {
         AxiomClient.updateItemBlockRenderTypes();
         class_310.method_1551().field_1769.method_3279();
      }
   }
}
