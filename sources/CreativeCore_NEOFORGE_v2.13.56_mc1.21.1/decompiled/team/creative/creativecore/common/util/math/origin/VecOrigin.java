package team.creative.creativecore.common.util.math.origin;

import org.joml.Quaterniond;
import team.creative.creativecore.common.util.math.vec.Vec3d;

public class VecOrigin implements IVecOrigin {
   protected boolean rotated = false;
   protected boolean changed = true;
   protected final Vec3d center;
   private int poseIncrement;
   private IOriginPose pose;
   private IOriginPose renderPose;
   private float renderPoseTick = -1.0F;
   protected double rotX;
   protected double rotY;
   protected double rotZ;
   protected double rotXLast;
   protected double rotYLast;
   protected double rotZLast;
   protected double offX;
   protected double offY;
   protected double offZ;
   protected double offXLast;
   protected double offYLast;
   protected double offZLast;
   protected Vec3d deltaMovement;

   public VecOrigin(Vec3d center) {
      this.center = center;
      this.updatePose();
   }

   @Override
   public double offX() {
      return this.offX;
   }

   @Override
   public double offY() {
      return this.offY;
   }

   @Override
   public double offZ() {
      return this.offZ;
   }

   @Override
   public double rotX() {
      return this.rotX;
   }

   @Override
   public double rotY() {
      return this.rotY;
   }

   @Override
   public double rotZ() {
      return this.rotZ;
   }

   @Override
   public boolean isRotated() {
      return this.rotated;
   }

   @Override
   public void setLast(double offX, double offY, double offZ, double rotX, double rotY, double rotZ) {
      this.offXLast = offX;
      this.offYLast = offY;
      this.offZLast = offZ;
      this.rotXLast = rotX;
      this.rotYLast = rotY;
      this.rotZLast = rotZ;
      this.renderPose = null;
      this.renderPoseTick = -1.0F;
   }

   @Override
   public void set(double offX, double offY, double offZ, double rotX, double rotY, double rotZ) {
      this.offX = offX;
      this.offY = offY;
      this.offZ = offZ;
      this.rotX = rotX;
      this.rotY = rotY;
      this.rotZ = rotZ;
      this.updatePose();
   }

   protected void updatePose() {
      this.rotated = this.rotX % 360.0 != 0.0 || this.rotY % 360.0 != 0.0 || this.rotZ % 360.0 != 0.0;
      this.pose = this.generatePose(this.offX, this.offY, this.offZ, this.rotX, this.rotY, this.rotZ);
      this.renderPose = null;
      this.renderPoseTick = -1.0F;
      this.poseIncrement++;
   }

   protected IOriginPose generatePose(double offX, double offY, double offZ, double rotX, double rotY, double rotZ) {
      return new OriginPose(
         new Vec3d(offX, offY, offZ), new Quaterniond().rotationXYZ(Math.toRadians(rotX), Math.toRadians(rotY), Math.toRadians(rotZ)), this.center.copy()
      );
   }

   protected IOriginPose generatePose(double offX, double offY, double offZ, double rotX, double rotY, double rotZ, float partialTick) {
      return new OriginPose(
         new Vec3d(offX, offY, offZ), new Quaterniond().rotationXYZ(Math.toRadians(rotX), Math.toRadians(rotY), Math.toRadians(rotZ)), this.center.copy()
      );
   }

   @Override
   public IOriginPose pose() {
      return this.pose;
   }

   @Override
   public IOriginPose pose(float partialTick) {
      if (partialTick == this.renderPoseTick) {
         return this.renderPose;
      }

      if (partialTick == 1.0F) {
         return this.pose;
      }

      this.renderPose = this.generatePose(
         this.offXLast + (this.offX - this.offXLast()) * partialTick,
         this.offYLast + (this.offY - this.offYLast()) * partialTick,
         this.offZLast + (this.offZ - this.offZLast()) * partialTick,
         this.rotXLast + (this.rotX - this.rotXLast()) * partialTick,
         this.rotYLast + (this.rotY - this.rotYLast()) * partialTick,
         this.rotZLast + (this.rotZ - this.rotZLast()) * partialTick,
         partialTick
      );
      this.renderPoseTick = partialTick;
      return this.renderPose;
   }

   @Override
   public Vec3d deltaMovement() {
      return this.deltaMovement;
   }

   @Override
   public void deltaMovement(Vec3d value) {
      this.deltaMovement = value;
   }

   @Override
   public Vec3d center() {
      return this.center;
   }

   @Override
   public Vec3d collisionCenterCopy() {
      return this.center.copy();
   }

   @Override
   public void setCenter(Vec3d vec) {
      this.center.set(vec);
      this.setChanged();
   }

   @Override
   public double offXLast() {
      return this.offXLast;
   }

   @Override
   public double offYLast() {
      return this.offYLast;
   }

   @Override
   public double offZLast() {
      return this.offZLast;
   }

   @Override
   public double rotXLast() {
      return this.rotXLast;
   }

   @Override
   public double rotYLast() {
      return this.rotYLast;
   }

   @Override
   public double rotZLast() {
      return this.rotZLast;
   }

   @Override
   public void tick() {
      this.rotXLast = this.rotX;
      this.rotYLast = this.rotY;
      this.rotZLast = this.rotZ;
      this.offXLast = this.offX;
      this.offYLast = this.offY;
      this.offZLast = this.offZ;
      this.renderPose = null;
      this.renderPoseTick = -1.0F;
   }

   protected VecOrigin createInternalCopy() {
      return new VecOrigin(new Vec3d(this.center));
   }

   @Override
   public IVecOrigin copy() {
      VecOrigin copy = this.createInternalCopy();
      copy.set(this);
      return copy;
   }

   @Override
   public IVecOrigin getParent() {
      return null;
   }

   @Override
   public int idPose() {
      return this.poseIncrement;
   }

   @Override
   public void setChanged() {
      this.changed = true;
      this.updatePose();
   }

   @Override
   public void processedChange() {
      this.changed = false;
   }

   @Override
   public boolean hasChanged() {
      return this.changed
         || this.offXLast != this.offX
         || this.offYLast != this.offY
         || this.offZLast != this.offZ
         || this.rotXLast != this.rotX
         || this.rotYLast != this.rotY
         || this.rotZLast != this.rotZ;
   }
}
