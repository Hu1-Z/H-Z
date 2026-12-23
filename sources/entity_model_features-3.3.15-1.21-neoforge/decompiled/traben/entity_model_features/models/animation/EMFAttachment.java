package traben.entity_model_features.models.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.Arrays;

public class EMFAttachment {
   public Pose pose = null;
   private final float x;
   private final float y;
   private final float z;
   public final EMFAttachment.Type type;

   public EMFAttachment(float x, float y, float z, EMFAttachment.Type type) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.type = type;
   }

   public void translate(PoseStack entry) {
      this.type.translateForType(entry, this);
   }

   public enum Type {
      RIGHT_HAND("right_handheld_item"),
      LEFT_HAND("left_handheld_item"),
      HEAD("head_item"),
      SULFUR_CUBE("sulfur_cube_block") {
         @Override
         void translateForType(PoseStack pose, EMFAttachment attachment) {
            pose.translate(0.0F, -0.5F, 0.0F);
            super.translateForType(pose, attachment);
         }
      },
      ENDERMAN("enderman_block"),
      VILLAGER("villager_item"),
      WITCH("witch_item"),
      PANDA("panda_item"),
      DOLPHIN("dolphin_item"),
      FOX("fox_item"),
      PARROT_LEFT("parrot_left") {
         @Override
         void translateForType(PoseStack pose, EMFAttachment attachment) {
            pose.translate(0.4F, -3.0F, 0.0F);
            super.translateForType(pose, attachment);
         }
      },
      PARROT_RIGHT("parrot_right") {
         @Override
         void translateForType(PoseStack pose, EMFAttachment attachment) {
            pose.translate(-0.4F, -3.0F, 0.0F);
            super.translateForType(pose, attachment);
         }
      },
      PARROT_LEFT_AUTO("parrot_left_auto"),
      PARROT_RIGHT_AUTO("parrot_right_auto");

      public final String id;
      public static final EMFAttachment.Type[] NON_HANDS = Arrays.stream(values())
         .filter(t -> t != RIGHT_HAND && t != LEFT_HAND)
         .toArray(EMFAttachment.Type[]::new);

      Type(String id) {
         this.id = id;
      }

      void translateForType(PoseStack pose, EMFAttachment attachment) {
         pose.translate(attachment.x / 16.0F, attachment.y / 16.0F, attachment.z / 16.0F);
      }

      public boolean isHumanoidHand() {
         return this == RIGHT_HAND || this == LEFT_HAND;
      }

      public static EMFAttachment.Type of(String id) {
         for (EMFAttachment.Type t : values()) {
            if (t.id.equals(id)) {
               return t;
            }
         }

         return null;
      }
   }
}
