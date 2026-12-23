package com.moulberry.axiom.utils;

import com.moulberry.axiom.hooks.ScreenRenderHook;
import net.minecraft.class_2561;
import net.minecraft.class_4587;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public class ProjectedText {
   public static void renderProjectedText(String text, class_4587 matrix, Matrix4fc projection, float x, float y, float z) {
      Vector4f transformed = matrix.method_23760().method_23761().transform(new Vector4f(x, y, z, 1.0F));
      transformed = projection.transform(transformed);
      if (!(transformed.w < 0.0F)) {
         float screenAmountX = transformed.x / transformed.w * 0.5F + 0.5F;
         float screenAmountY = -transformed.y / transformed.w * 0.5F + 0.5F;
         ScreenRenderHook.renderText.add(new ScreenRenderHook.ScreenText(class_2561.method_43470(text), screenAmountX, screenAmountY));
      }
   }
}
