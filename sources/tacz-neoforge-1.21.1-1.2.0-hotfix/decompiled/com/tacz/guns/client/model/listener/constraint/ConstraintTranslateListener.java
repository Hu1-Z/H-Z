package com.tacz.guns.client.model.listener.constraint;

import com.tacz.guns.api.client.animation.AnimationListener;
import com.tacz.guns.api.client.animation.ObjectAnimationChannel;

public class ConstraintTranslateListener implements AnimationListener {
   private final ConstraintObject constraint;

   public ConstraintTranslateListener(ConstraintObject constraint) {
      this.constraint = constraint;
   }

   @Override
   public void update(float[] values, boolean blend) {
      float x = Math.abs(values[0] * 16.0F);
      float y = Math.abs(values[1] * 16.0F);
      float z = Math.abs(values[2] * 16.0F);
      if (blend) {
         this.constraint
            .translationConstraint
            .set(
               Math.max(this.constraint.translationConstraint.x(), x),
               Math.max(this.constraint.translationConstraint.y(), y),
               Math.max(this.constraint.translationConstraint.z(), z)
            );
      } else {
         this.constraint.translationConstraint.set(x, y, z);
      }
   }

   @Override
   public float[] initialValue() {
      float[] recover = new float[3];
      if (this.constraint.bonesItem != null) {
         recover[0] = this.constraint.bonesItem.getPivot().get(0) / 16.0F;
         recover[1] = -this.constraint.bonesItem.getPivot().get(1) / 16.0F;
         recover[2] = this.constraint.bonesItem.getPivot().get(2) / 16.0F;
      } else {
         recover[0] = this.constraint.node.x / 16.0F;
         recover[1] = this.constraint.node.y / 16.0F;
         recover[2] = this.constraint.node.z / 16.0F;
      }

      return recover;
   }

   @Override
   public ObjectAnimationChannel.ChannelType getType() {
      return ObjectAnimationChannel.ChannelType.TRANSLATION;
   }
}
