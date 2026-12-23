package frontline.combat.fcp.client.model.Khrizantema;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Bmp3.Bmp3TrackPaths;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.entity.vehicle.Khrizantema.KhrizantemaEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;

public class KhrizantemaModel extends VehicleModel<KhrizantemaEntity> {
   private static final float DOOR3_OPEN = 90.0F;
   private static final float DOOR4_OPEN = -90.0F;
   private static final float HATCH7_OPEN = -180.0F;
   private static final float MAST_RISE = 13.6F;
   private static final float ARM_RISE = 9.35F;
   private static final FCPTrackPath TRACK_PATH = Bmp3TrackPaths.BMP3.reversed();

   public float getBoneRotX(float t) {
      return TRACK_PATH.rotX(t);
   }

   public float getBoneMoveY(float t) {
      return TRACK_PATH.moveY(t);
   }

   public float getBoneMoveZ(float t) {
      return TRACK_PATH.moveZ(t);
   }

   public float getTrackDistance() {
      return TRACK_PATH.trackDistance();
   }

   public ResourceLocation getModelResource(KhrizantemaEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/khrizantema.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<KhrizantemaEntity> collectTransform(String boneName) {
      switch (boneName) {
         case "DOR3":
            return (bone, v, s) -> bone.setRotY(restY(bone) + (float) (Math.PI / 2) * doors(v, s.getPartialTick()));
         case "DOR4":
            return (bone, v, s) -> bone.setRotY(restY(bone) + (float) (-Math.PI / 2) * doors(v, s.getPartialTick()));
         case "turret2":
            return (bone, v, s) -> {
               bone.setPosY(13.6F * mast(v, s.getPartialTick()));
               bone.setRotY(restY(bone) + v.mastYaw(s.getPartialTick()) * (float) (Math.PI / 180.0));
            };
         case "barrel2":
            return (bone, v, s) -> bone.setRotX(restX(bone) + v.mastPitch(s.getPartialTick()) * (float) (Math.PI / 180.0));
         case "hatch1":
            return (bone, v, s) -> bone.setRotX(restX(bone) * (1.0F - mast(v, s.getPartialTick())));
         case "hatch7":
            return (bone, v, s) -> bone.setRotZ(restZ(bone) + (float) -Math.PI * hatch(v, s.getPartialTick()));
         case "turret":
            TransformContext<KhrizantemaEntity> yaw = super.collectTransform("turret");
            return (bone, v, s) -> {
               if (yaw != null) {
                  yaw.transform(bone, v, s);
               }

               float a = arm(v, s.getPartialTick());
               bone.setPosY(9.35F * a);
               bone.setRotX(restX(bone) * (1.0F - a));
            };
         case "barrel":
            TransformContext<KhrizantemaEntity> pitch = super.collectTransform("barrel");
            return (bone, v, s) -> {
               if (pitch != null) {
                  pitch.transform(bone, v, s);
               }

               bone.setRotX(bone.getRotX() + restX(bone) * (1.0F - arm(v, s.getPartialTick())));
            };
         case "turret3":
            return (bone, v, s) -> bone.setRotY(restY(bone) + v.sightYaw(s.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel3":
            return (bone, v, s) -> bone.setRotX(restX(bone) + v.sightPitch(s.getPartialTick()) * (float) (Math.PI / 180.0));
         case "9m123":
            return (bone, v, s) -> bone.setHidden(v.GetWeaponState("ATGM", 1));
         case "9m123_1":
            return (bone, v, s) -> bone.setHidden(v.GetWeaponState("ATGM", 0));
         case "pkt":
            return (bone, v, s) -> {
               bone.setRotY(v.pktYaw(s.getPartialTick()) * (float) (Math.PI / 180.0));
               bone.setRotX(v.pktPitch(s.getPartialTick()) * (float) (Math.PI / 180.0));
            };
         default:
            return super.collectTransform(boneName);
      }
   }

   private static float doors(KhrizantemaEntity v, float pt) {
      return ease(v.sight(pt) / 15.0F);
   }

   private static float mast(KhrizantemaEntity v, float pt) {
      return ease(v.sight(pt) / 30.0F);
   }

   private static float hatch(KhrizantemaEntity v, float pt) {
      return ease(v.arm(pt) / 50.0F);
   }

   private static float arm(KhrizantemaEntity v, float pt) {
      return ease((v.arm(pt) - 25.0F) / 101.0F);
   }

   private static float ease(float t) {
      t = Mth.clamp(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   private static float restX(GeoBone bone) {
      return bone.getInitialSnapshot().getRotX();
   }

   private static float restY(GeoBone bone) {
      return bone.getInitialSnapshot().getRotY();
   }

   private static float restZ(GeoBone bone) {
      return bone.getInitialSnapshot().getRotZ();
   }
}
