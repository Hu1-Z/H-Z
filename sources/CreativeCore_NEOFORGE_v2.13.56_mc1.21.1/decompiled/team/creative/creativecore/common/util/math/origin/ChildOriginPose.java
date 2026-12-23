package team.creative.creativecore.common.util.math.origin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaterniond;
import team.creative.creativecore.common.util.math.base.Axis;
import team.creative.creativecore.common.util.math.vec.Vec3d;

public class ChildOriginPose extends OriginPose {
   private final IOriginPose parent;

   public ChildOriginPose(IOriginPose parent, Vec3d translation, Quaterniond rotation, Vec3d center) {
      super(translation, rotation, center);
      this.parent = parent;
   }

   @Override
   public double translation(Axis axis) {
      return this.parent.translation(axis) + super.translation(axis);
   }

   @Override
   public void rotateWithoutCenter(Vec3d vec) {
      super.rotateWithoutCenter(vec);
      this.parent.rotateWithoutCenter(vec);
   }

   @Override
   public void transform(Vec3d vec) {
      super.transform(vec);
      this.parent.transform(vec);
   }

   @Override
   public void transformInverse(Vec3d vec) {
      this.parent.transformInverse(vec);
      super.transformInverse(vec);
   }

   @Override
   public Vec3 setup(Matrix4fStack matrixStack, Vec3 cam) {
      cam = this.parent.setup(matrixStack, cam);
      return super.setup(matrixStack, cam);
   }

   @Override
   public Vec3 setup(PoseStack matrixStack, Vec3 cam) {
      cam = this.parent.setup(matrixStack, cam);
      return super.setup(matrixStack, cam);
   }

   @Override
   public Matrix4f transform(double camX, double camY, double camZ) {
      Matrix4f result = this.parent.transform(camX, camY, camZ);
      result.mul(super.transform(camX, camY, camZ));
      return result;
   }

   @Override
   public Matrix4f transformInverse(double camX, double camY, double camZ) {
      Matrix4f result = super.transformInverse(camX, camY, camZ);
      result.mul(this.parent.transformInverse(camX, camY, camZ));
      return result;
   }
}
