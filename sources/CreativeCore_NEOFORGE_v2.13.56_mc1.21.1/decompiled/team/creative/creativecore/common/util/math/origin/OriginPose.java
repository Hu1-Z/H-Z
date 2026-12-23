package team.creative.creativecore.common.util.math.origin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import team.creative.creativecore.common.util.math.base.Axis;
import team.creative.creativecore.common.util.math.vec.Vec3d;

public class OriginPose implements IOriginPose {
   private final Vec3d translation;
   private final Quaterniond rotation;
   private final Vec3d center;

   public OriginPose(Vec3d translation, Quaterniond rotation, Vec3d center) {
      this.translation = translation;
      this.rotation = rotation;
      this.center = center;
   }

   @Override
   public double translation(Axis axis) {
      return this.translation.get(axis);
   }

   @Override
   public void rotateWithoutCenter(Vec3d vec) {
      vec.transform(this.rotation);
   }

   @Override
   public void transform(Vec3d vec) {
      vec.sub(this.center);
      vec.transform(this.rotation);
      vec.add(this.center);
      vec.add(this.translation);
   }

   @Override
   public void transformInverse(Vec3d vec) {
      vec.sub(this.translation);
      vec.sub(this.center);
      vec.transformInverse(this.rotation);
      vec.add(this.center);
   }

   @OnlyIn(Dist.CLIENT)
   @Environment(EnvType.CLIENT)
   @Override
   public Vec3 setup(Matrix4fStack matrixStack, Vec3 cam) {
      matrixStack.translate((float)this.translation.x, (float)this.translation.y, (float)this.translation.z);
      matrixStack.translate((float)(this.center.x - cam.x), (float)(this.center.y - cam.y), (float)(this.center.z - cam.z));
      matrixStack.rotate(new Quaternionf(this.rotation));
      matrixStack.translate((float)(-this.center.x + cam.x), (float)(-this.center.y + cam.y), (float)(-this.center.z + cam.z));
      return cam;
   }

   @OnlyIn(Dist.CLIENT)
   @Environment(EnvType.CLIENT)
   @Override
   public Vec3 setup(PoseStack matrixStack, Vec3 cam) {
      matrixStack.translate((float)this.translation.x, (float)this.translation.y, (float)this.translation.z);
      matrixStack.translate((float)(this.center.x - cam.x), (float)(this.center.y - cam.y), (float)(this.center.z - cam.z));
      matrixStack.mulPose(new Quaternionf(this.rotation));
      matrixStack.translate((float)(-this.center.x + cam.x), (float)(-this.center.y + cam.y), (float)(-this.center.z + cam.z));
      return cam;
   }

   @Override
   public Matrix4f transform(double camX, double camY, double camZ) {
      Matrix4f matrix = new Matrix4f();
      matrix.translate((float)this.translation.x, (float)this.translation.y, (float)this.translation.z);
      matrix.translate((float)(this.center.x - camX), (float)(this.center.y - camY), (float)(this.center.z - camZ));
      matrix.rotate(new Quaternionf(this.rotation));
      matrix.translate((float)(-this.center.x + camX), (float)(-this.center.y + camY), (float)(-this.center.z + camZ));
      return matrix;
   }

   @Override
   public Matrix4f transformInverse(double camX, double camY, double camZ) {
      Matrix4f matrix = new Matrix4f();
      matrix.translate((float)(this.center.x - camX), (float)(this.center.y - camY), (float)(this.center.z - camZ));
      matrix.rotate(new Quaternionf(this.rotation).invert());
      matrix.translate((float)(-this.center.x + camX), (float)(-this.center.y + camY), (float)(-this.center.z + camZ));
      matrix.translate((float)(-this.translation.x), (float)(-this.translation.y), (float)(-this.translation.z));
      return matrix;
   }
}
