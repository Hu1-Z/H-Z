package com.moulberry.axiom.core_rendering;

import net.minecraft.class_1921;

public enum AxiomShader {
   BLIT_SCREEN_OLD,
   LINES,
   AXIOM_BLOCK,
   POSITION_COLOR,
   POSITION_TEX_COLOR,
   POSITION_TEX,
   TERRAIN_SOLID,
   TERRAIN_CUTOUT,
   TERRAIN_CUTOUT_MIPPED,
   TERRAIN_TRANSLUCENT,
   TERRAIN_TRIPWIRE,
   POSITION_COLOR_NO_VERTEX_COLOR,
   BIOME_OVERLAY,
   COLLISION_MESH_OVERLAY,
   BRIGHTEN_LIGHT_TEXTURE;

   public void setupRenderState() {
      switch (this) {
         case AXIOM_BLOCK:
         case TERRAIN_TRANSLUCENT:
            class_1921.method_23583().method_23516();
         case POSITION_COLOR:
         case POSITION_TEX_COLOR:
         case POSITION_TEX:
         default:
            break;
         case TERRAIN_SOLID:
            class_1921.method_23577().method_23516();
            break;
         case TERRAIN_CUTOUT:
            class_1921.method_23581().method_23516();
            break;
         case TERRAIN_CUTOUT_MIPPED:
            class_1921.method_23579().method_23516();
            break;
         case TERRAIN_TRIPWIRE:
            class_1921.method_29997().method_23516();
      }
   }

   public void clearRenderState() {
      switch (this) {
         case AXIOM_BLOCK:
         case TERRAIN_TRANSLUCENT:
            class_1921.method_23583().method_23518();
         case POSITION_COLOR:
         case POSITION_TEX_COLOR:
         case POSITION_TEX:
         default:
            break;
         case TERRAIN_SOLID:
            class_1921.method_23577().method_23518();
            break;
         case TERRAIN_CUTOUT:
            class_1921.method_23581().method_23518();
            break;
         case TERRAIN_CUTOUT_MIPPED:
            class_1921.method_23579().method_23518();
            break;
         case TERRAIN_TRIPWIRE:
            class_1921.method_29997().method_23518();
      }
   }
}
