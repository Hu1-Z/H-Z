package noppes.npcs.client.model;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class ModelClassicPlayer<T extends LivingEntity> extends PlayerModel<T> {
   public ModelClassicPlayer(ModelPart p_170821_, float scale) {
      super(p_170821_, false);
   }

   public void setupAnim(T entity, float par1, float limbSwingAmount, float par3, float par4, float par5) {
      super.setupAnim(entity, par1, limbSwingAmount, par3, par4, par5);
      float j = 2.0F;
      if (entity.isSprinting()) {
         j = 1.0F;
      }

      this.rightArm.xRot = this.rightArm.xRot + Mth.cos(par1 * 0.6662F + (float) Math.PI) * j * limbSwingAmount;
      this.leftArm.xRot = this.leftArm.xRot + Mth.cos(par1 * 0.6662F) * j * limbSwingAmount;
      this.leftArm.zRot = this.leftArm.zRot + (Mth.cos(par1 * 0.2812F) - 1.0F) * limbSwingAmount;
      this.rightArm.zRot = this.rightArm.zRot + (Mth.cos(par1 * 0.2312F) + 1.0F) * limbSwingAmount;
      this.leftSleeve.xRot = this.leftArm.xRot;
      this.leftSleeve.yRot = this.leftArm.yRot;
      this.leftSleeve.zRot = this.leftArm.zRot;
      this.rightSleeve.xRot = this.rightArm.xRot;
      this.rightSleeve.yRot = this.rightArm.yRot;
      this.rightSleeve.zRot = this.rightArm.zRot;
   }
}
