package com.moulberry.axiom.render.annotations;

import com.moulberry.axiom.annotations.AnnotationHistoryElement;
import com.moulberry.axiom.annotations.AnnotationUpdateAction;
import com.moulberry.axiom.annotations.data.AnnotationData;
import com.moulberry.axiom.annotations.data.TextAnnotationData;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.renderable.RenderableText;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4076;
import net.minecraft.class_4587;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TextAnnotation implements Annotation {
   private final TextAnnotationData data;
   private final String[] splitText;
   private final RenderableText[] renderableTexts;
   private final Gizmo gizmo;
   private final Quaternionf additionalRotation = new Quaternionf();

   public TextAnnotation(TextAnnotationData data) {
      this.data = data;
      this.splitText = data.text().split("\n");
      this.renderableTexts = new RenderableText[this.splitText.length];

      for (int i = 0; i < this.renderableTexts.length; i++) {
         this.renderableTexts[i] = new RenderableText();
      }

      this.gizmo = new Gizmo(new class_243(data.position()));
      this.gizmo.translationSnapping = 16;
      this.gizmo.enableRotation = true;
      this.gizmo.rotationSnapRadians = (float) (Math.PI / 180.0);
   }

   @Override
   public AnnotationData getData() {
      return this.data;
   }

   @Override
   public class_4076 getMinSectionY() {
      return class_4076.method_18680(new class_243(this.data.position()));
   }

   @Override
   public class_4076 getMaxSection() {
      return class_4076.method_18680(new class_243(this.data.position()));
   }

   @Nullable
   @Override
   public Gizmo getGizmo() {
      return this.gizmo;
   }

   @Override
   public void render(AxiomWorldRenderContext rc, UUID uuid, class_276 renderTarget) {
      float directionXRot;
      float directionYRot;
      switch (this.data.direction()) {
         case field_11036:
            directionXRot = -90.0F;
            directionYRot = this.data.fallbackYaw() - 180.0F;
            break;
         case field_11033:
            directionXRot = 90.0F;
            directionYRot = this.data.fallbackYaw() - 180.0F;
            break;
         default:
            directionXRot = 0.0F;
            directionYRot = this.data.direction().method_10144();
      }

      Quaternionf quaternionf = new Quaternionf();
      switch (this.data.billboardMode()) {
         case 0:
            quaternionf.rotateYXZ((float) (-Math.PI / 180.0) * directionYRot, (float) (Math.PI / 180.0) * directionXRot, 0.0F);
            break;
         case 1:
            quaternionf.rotateYXZ((float) (-Math.PI / 180.0) * directionYRot, (float) (Math.PI / 180.0) * -rc.xRot(), 0.0F);
            break;
         case 2:
            quaternionf.rotateYXZ((float) (-Math.PI / 180.0) * (rc.yRot() - 180.0F), (float) (Math.PI / 180.0) * directionXRot, 0.0F);
            break;
         default:
            quaternionf.rotateYXZ((float) (-Math.PI / 180.0) * (rc.yRot() - 180.0F), (float) (Math.PI / 180.0) * -rc.xRot(), 0.0F);
      }

      Gizmo.GizmoRotation gizmoRotation = this.gizmo.popRotation();
      if (gizmoRotation != null && gizmoRotation.radians() != 0.0F) {
         Quaternionf inverse = new Quaternionf(quaternionf).invert();
         quaternionf.premul(this.additionalRotation);
         quaternionf.premul(gizmoRotation.toQuaternion());
         Quaternionf previousRotation = new Quaternionf(this.additionalRotation);
         quaternionf.mul(inverse, this.additionalRotation);
         if (!Objects.equals(previousRotation, this.additionalRotation)) {
            Annotations.push(
               new AnnotationHistoryElement(
                  new AnnotationUpdateAction.RotateAnnotation(uuid, previousRotation),
                  new AnnotationUpdateAction.RotateAnnotation(uuid, new Quaternionf(this.additionalRotation))
               )
            );
         }
      } else {
         quaternionf.premul(this.additionalRotation);
         Gizmo.GizmoRotation peeked = this.gizmo.peekGizmoRotation();
         if (peeked != null) {
            quaternionf.premul(peeked.toQuaternion());
         }
      }

      if (!this.gizmo.isGrabbed()) {
         this.gizmo.moveToVecInstantly(new class_243(this.data.position()));
         this.additionalRotation.set(this.data.rotation());
      }

      class_4587 matrices = rc.poseStack();
      matrices.method_22903();
      Vector3f position = this.gizmo.getInterpPosition().method_46409();
      matrices.method_22904(position.x - rc.x(), position.y - rc.y(), position.z - rc.z());
      matrices.method_22907(quaternionf);
      matrices.method_22905(this.data.scale() / 16.0F, -this.data.scale() / 16.0F, this.data.scale() / 16.0F);
      class_327 font = class_310.method_1551().field_1772;
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);

      for (int i = 0; i < this.splitText.length; i++) {
         String line = this.splitText[i];
         int width = font.method_1727(line);
         float y = i * 9 - this.splitText.length * 9 / 2.0F;
         this.renderableTexts[i].render(matrices.method_23760().method_23761(), font, line, -width / 2.0F, y, this.data.colour(), this.data.shadow());
      }

      matrices.method_22909();
   }

   @Override
   public void sectionChanged() {
   }

   @Override
   public void close() {
      for (int i = 0; i < this.renderableTexts.length; i++) {
         if (this.renderableTexts[i] != null) {
            this.renderableTexts[i].close();
            this.renderableTexts[i] = null;
         }
      }
   }
}
