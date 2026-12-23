package com.moulberry.axiom.editor;

import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import imgui.moulberry92.ImDrawData;
import net.minecraft.class_276;
import org.jetbrains.annotations.Nullable;

public interface CustomImGuiRenderer {
   void init();

   @Nullable
   class_276 renderDrawData(ImDrawData var1);

   long getTextureId(AxiomGpuTexture var1);

   void setSampleLinear(long var1);

   void setSampleNearest(long var1);

   void updateFontsTexture();
}
