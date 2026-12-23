package com.moulberry.axiom.render.renderable;

import com.moulberry.axiom.render.AxiomVertexData;
import java.util.LinkedHashMap;
import net.minecraft.class_1921;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;

public class RenderableText implements AutoCloseable {
   private final LinkedHashMap<class_1921, AxiomVertexData> vertexDataMap = new LinkedHashMap<>();
   private class_327 lastFont;
   private String lastText;
   private float lastX = 0.0F;
   private float lastY = 0.0F;
   private int lastColour = 0;
   private boolean lastShadow = false;
   private int lastPackIndex = 0;

   @Override
   public void close() {
      this.vertexDataMap.values().forEach(AxiomVertexData::close);
      this.vertexDataMap.clear();
   }

   public void render(Matrix4f modelView, class_327 font, String text, float x, float y, int colour, boolean shadow) {
      font.method_27521(text, x, y, colour, shadow, modelView, class_310.method_1551().method_22940().method_23000(), class_6415.field_33995, 0, 15728880);
   }
}
