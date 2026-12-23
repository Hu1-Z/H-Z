package com.moulberry.axiom.annotations;

import com.moulberry.axiom.annotations.data.AnnotationData;
import com.moulberry.axiom.render.annotations.Annotations;
import java.util.UUID;
import net.minecraft.class_2540;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public interface AnnotationUpdateAction {
   void apply();

   void write(class_2540 var1);

   static AnnotationUpdateAction read(class_2540 friendlyByteBuf) {
      byte type = friendlyByteBuf.readByte();
      if (type == 0) {
         UUID uuid = friendlyByteBuf.method_10790();
         AnnotationData annotationData = AnnotationData.read(friendlyByteBuf);
         return annotationData == null ? null : new AnnotationUpdateAction.CreateAnnotation(uuid, annotationData);
      } else if (type == 1) {
         return new AnnotationUpdateAction.DeleteAnnotation(friendlyByteBuf.method_10790());
      } else if (type == 2) {
         return new AnnotationUpdateAction.MoveAnnotation(
            friendlyByteBuf.method_10790(), new Vector3f(friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat())
         );
      } else if (type == 3) {
         return new AnnotationUpdateAction.ClearAllAnnotations();
      } else {
         return type == 4
            ? new AnnotationUpdateAction.RotateAnnotation(
               friendlyByteBuf.method_10790(),
               new Quaternionf(friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat())
            )
            : null;
      }
   }

   record ClearAllAnnotations() implements AnnotationUpdateAction {
      @Override
      public void apply() {
         Annotations.clear();
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_52997(3);
      }
   }

   record CreateAnnotation(UUID uuid, AnnotationData annotationData) implements AnnotationUpdateAction {
      @Override
      public void apply() {
         Annotations.add(this.uuid, this.annotationData);
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_52997(0);
         friendlyByteBuf.method_10797(this.uuid);
         this.annotationData.write(friendlyByteBuf);
      }
   }

   record DeleteAnnotation(UUID uuid) implements AnnotationUpdateAction {
      @Override
      public void apply() {
         Annotations.remove(this.uuid);
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_52997(1);
         friendlyByteBuf.method_10797(this.uuid);
      }
   }

   record MoveAnnotation(UUID uuid, Vector3f to) implements AnnotationUpdateAction {
      @Override
      public void apply() {
         Annotations.move(this.uuid, this.to);
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_52997(2);
         friendlyByteBuf.method_10797(this.uuid);
         friendlyByteBuf.method_52941(this.to.x);
         friendlyByteBuf.method_52941(this.to.y);
         friendlyByteBuf.method_52941(this.to.z);
      }
   }

   record RotateAnnotation(UUID uuid, Quaternionf to) implements AnnotationUpdateAction {
      @Override
      public void apply() {
         Annotations.rotate(this.uuid, this.to);
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_52997(4);
         friendlyByteBuf.method_10797(this.uuid);
         friendlyByteBuf.method_52941(this.to.x);
         friendlyByteBuf.method_52941(this.to.y);
         friendlyByteBuf.method_52941(this.to.z);
         friendlyByteBuf.method_52941(this.to.w);
      }
   }
}
