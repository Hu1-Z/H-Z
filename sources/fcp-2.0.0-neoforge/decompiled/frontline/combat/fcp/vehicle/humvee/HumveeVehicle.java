package frontline.combat.fcp.vehicle.humvee;

public interface HumveeVehicle {
   int getAttachmentIndex(String var1);

   void cycleAttachment(String var1, int var2);

   String humveeName();
}
