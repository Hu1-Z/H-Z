package team.creative.creativecore.common.util.math.origin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3d;
import team.creative.creativecore.common.util.math.base.Axis;
import team.creative.creativecore.common.util.math.box.ABB;
import team.creative.creativecore.common.util.math.box.BoxCorner;
import team.creative.creativecore.common.util.math.vec.Vec3d;

public interface IOriginPose {
   double translation(Axis var1);

   void rotateWithoutCenter(Vec3d var1);

   void transform(Vec3d var1);

   void transformInverse(Vec3d var1);

   default BlockPos transform(BlockPos pos) {
      Vec3d vec = new Vec3d(pos);
      this.transform(vec);
      return vec.toBlockPos();
   }

   default BlockPos transformInverse(BlockPos pos) {
      Vec3d vec = new Vec3d(pos);
      this.transformInverse(vec);
      return vec.toBlockPos();
   }

   default Vector3d transform(Vector3d vec) {
      Vec3d real = new Vec3d(vec);
      this.transform(real);
      return new Vector3d(real.x, real.y, real.z);
   }

   default Vector3d transformInverse(Vector3d vec) {
      Vec3d real = new Vec3d(vec);
      this.transformInverse(real);
      return new Vector3d(real.x, real.y, real.z);
   }

   default Vec3 transform(Vec3 vec) {
      Vec3d real = new Vec3d(vec);
      this.transform(real);
      return new Vec3(real.x, real.y, real.z);
   }

   default Vec3 transformInverse(Vec3 vec) {
      Vec3d real = new Vec3d(vec);
      this.transformInverse(real);
      return new Vec3(real.x, real.y, real.z);
   }

   default ABB transform(AABB box) {
      ABB bb = ABB.createEmptyBox();
      Vec3d vec = new Vec3d();

      for (int i = 0; i < BoxCorner.values().length; i++) {
         BoxCorner.values()[i].set(box, vec);
         this.transform(vec);
         bb.minX = Math.min(bb.minX, vec.x);
         bb.minY = Math.min(bb.minY, vec.y);
         bb.minZ = Math.min(bb.minZ, vec.z);
         bb.maxX = Math.max(bb.maxX, vec.x);
         bb.maxY = Math.max(bb.maxY, vec.y);
         bb.maxZ = Math.max(bb.maxZ, vec.z);
      }

      return bb;
   }

   default ABB transformInverse(AABB box) {
      ABB bb = ABB.createEmptyBox();
      Vec3d vec = new Vec3d();

      for (int i = 0; i < BoxCorner.values().length; i++) {
         BoxCorner.values()[i].set(box, vec);
         this.transformInverse(vec);
         bb.minX = Math.min(bb.minX, vec.x);
         bb.minY = Math.min(bb.minY, vec.y);
         bb.minZ = Math.min(bb.minZ, vec.z);
         bb.maxX = Math.max(bb.maxX, vec.x);
         bb.maxY = Math.max(bb.maxY, vec.y);
         bb.maxZ = Math.max(bb.maxZ, vec.z);
      }

      return bb;
   }

   default ABB transform(ABB box) {
      ABB bb = ABB.createEmptyBox();
      Vec3d vec = new Vec3d();

      for (int i = 0; i < BoxCorner.values().length; i++) {
         BoxCorner.values()[i].set(box, vec);
         this.transform(vec);
         bb.minX = Math.min(bb.minX, vec.x);
         bb.minY = Math.min(bb.minY, vec.y);
         bb.minZ = Math.min(bb.minZ, vec.z);
         bb.maxX = Math.max(bb.maxX, vec.x);
         bb.maxY = Math.max(bb.maxY, vec.y);
         bb.maxZ = Math.max(bb.maxZ, vec.z);
      }

      return bb;
   }

   default ABB transformInverse(ABB box) {
      ABB bb = ABB.createEmptyBox();
      Vec3d vec = new Vec3d();

      for (int i = 0; i < BoxCorner.values().length; i++) {
         BoxCorner.values()[i].set(box, vec);
         this.transformInverse(vec);
         bb.minX = Math.min(bb.minX, vec.x);
         bb.minY = Math.min(bb.minY, vec.y);
         bb.minZ = Math.min(bb.minZ, vec.z);
         bb.maxX = Math.max(bb.maxX, vec.x);
         bb.maxY = Math.max(bb.maxY, vec.y);
         bb.maxZ = Math.max(bb.maxZ, vec.z);
      }

      return bb;
   }

   @OnlyIn(Dist.CLIENT)
   @Environment(EnvType.CLIENT)
   Vec3 setup(Matrix4fStack var1, Vec3 var2);

   @OnlyIn(Dist.CLIENT)
   @Environment(EnvType.CLIENT)
   Vec3 setup(PoseStack var1, Vec3 var2);

   Matrix4f transform(double var1, double var3, double var5);

   Matrix4f transformInverse(double var1, double var3, double var5);
}
