package team.creative.creativecore.common.util.math.origin;

import org.joml.Quaterniond;
import team.creative.creativecore.common.util.math.vec.Vec3d;

public class ChildVecOrigin extends VecOrigin {
   protected IVecOrigin parent;
   private int parentPoseId;

   public ChildVecOrigin(IVecOrigin parent, Vec3d center) {
      super(center);
      this.parent = parent;
      this.updatePose();
   }

   public void setParent(IVecOrigin parent) {
      this.parent = parent;
      this.setChanged();
   }

   @Override
   protected IOriginPose generatePose(double offX, double offY, double offZ, double rotX, double rotY, double rotZ) {
      if (this.parent == null) {
         return null;
      }

      this.parentPoseId = this.parent.idPose();
      return new ChildOriginPose(
         this.parent.pose(),
         new Vec3d(offX, offY, offZ),
         new Quaterniond().rotationXYZ(Math.toRadians(rotX), Math.toRadians(rotY), Math.toRadians(rotZ)),
         this.center.copy()
      );
   }

   @Override
   protected IOriginPose generatePose(double offX, double offY, double offZ, double rotX, double rotY, double rotZ, float partialTick) {
      if (this.parent == null) {
         return null;
      }

      this.parentPoseId = this.parent.idPose();
      return new ChildOriginPose(
         this.parent.pose(partialTick),
         new Vec3d(offX, offY, offZ),
         new Quaterniond().rotationXYZ(Math.toRadians(rotX), Math.toRadians(rotY), Math.toRadians(rotZ)),
         this.center.copy()
      );
   }

   @Override
   public IOriginPose pose() {
      if (this.parentPoseId != this.parent.idPose()) {
         this.updatePose();
      }

      return super.pose();
   }

   @Override
   public IOriginPose pose(float partialTick) {
      if (this.parentPoseId != this.parent.idPose()) {
         this.updatePose();
      }

      return super.pose(partialTick);
   }

   @Override
   public boolean hasChanged() {
      return super.hasChanged() || this.parent.hasChanged();
   }

   @Override
   public IVecOrigin getParent() {
      return this.parent;
   }

   @Override
   protected VecOrigin createInternalCopy() {
      return new ChildVecOrigin(this.parent, new Vec3d(this.center));
   }
}
