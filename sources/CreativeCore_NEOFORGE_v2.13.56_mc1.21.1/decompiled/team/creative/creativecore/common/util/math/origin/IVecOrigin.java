package team.creative.creativecore.common.util.math.origin;

import team.creative.creativecore.common.util.math.vec.Vec3d;

public interface IVecOrigin {
   double offX();

   double offY();

   double offZ();

   double rotX();

   double rotY();

   double rotZ();

   double offXLast();

   double offYLast();

   double offZLast();

   double rotXLast();

   double rotYLast();

   double rotZLast();

   boolean isRotated();

   void setLast(double var1, double var3, double var5, double var7, double var9, double var11);

   void set(double var1, double var3, double var5, double var7, double var9, double var11);

   default void set(IVecOrigin origin) {
      this.setLast(origin.offXLast(), origin.offYLast(), origin.offZLast(), origin.rotXLast(), origin.rotYLast(), origin.rotZLast());
      this.set(origin.offX(), origin.offY(), origin.offZ(), origin.rotX(), origin.rotY(), origin.rotZ());
      this.setChanged();
   }

   Vec3d deltaMovement();

   void deltaMovement(Vec3d var1);

   Vec3d center();

   void setCenter(Vec3d var1);

   Vec3d collisionCenterCopy();

   void tick();

   IVecOrigin getParent();

   IOriginPose pose();

   IOriginPose pose(float var1);

   boolean hasChanged();

   void setChanged();

   void processedChange();

   IVecOrigin copy();

   int idPose();

   default IVecOrigin unwrap() {
      return this;
   }
}
