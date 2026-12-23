package xaero.map.mods.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import xaero.hud.minimap.waypoint.WaypointPurpose;
import xaero.map.animation.SlowingAnimation;

public class Waypoint implements Comparable<Waypoint> {
   private Object original;
   public static final ResourceLocation minimapTextures = ResourceLocation.fromNamespaceAndPath("xaerobetterpvp", "gui/guis.png");
   public static final int white = -1;
   private float destAlpha = 0.0F;
   private float alpha = 0.0F;
   private SlowingAnimation alphaAnim = null;
   private boolean editable;
   private String setName;
   private double dimDiv;
   private int cachedNameLength;

   public Waypoint(Object original, boolean editable, String setName, double dimDiv) {
      this.original = original;
      this.editable = editable;
      this.setName = setName;
      this.dimDiv = dimDiv;
      this.cachedNameLength = Minecraft.getInstance().font.width(this.getName());
   }

   public String getName() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getLocalizedName();
   }

   public int compareTo(Waypoint arg0) {
      int z = this.getZ();
      int otherZ = arg0.getZ();
      return z > otherZ ? 1 : (z != otherZ ? -1 : 0);
   }

   @Override
   public String toString() {
      return this.getName();
   }

   public int getX() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getX();
   }

   public int getY() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getY();
   }

   public int getZ() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getZ();
   }

   public boolean isDisabled() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).isDisabled();
   }

   @Deprecated
   public void setDisabled(boolean disabled) {
   }

   @Deprecated
   public int getType() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getWaypointType();
   }

   public WaypointPurpose getPurpose() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getPurpose();
   }

   public int getYaw() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getYaw();
   }

   @Deprecated
   public void setYaw(int yaw) {
   }

   public boolean isRotation() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).isRotation();
   }

   @Deprecated
   public void setRotation(boolean rotation) {
   }

   public boolean isEditable() {
      return this.editable;
   }

   public Object getOriginal() {
      return this.original;
   }

   public String getSymbol() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getInitials();
   }

   @Deprecated
   public void setTemporary(boolean temporary) {
   }

   @Deprecated
   public void setGlobal(boolean global) {
   }

   public String getSetName() {
      return this.setName;
   }

   public String getComparisonName() {
      String comparisonName = this.getName().toLowerCase().trim();
      if (comparisonName.startsWith("the ")) {
         comparisonName = comparisonName.substring(4);
      }

      if (comparisonName.startsWith("a ")) {
         comparisonName = comparisonName.substring(2);
      }

      return comparisonName;
   }

   public int getColor() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getWaypointColor().getHex();
   }

   public boolean isGlobal() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).isGlobal();
   }

   public double getRenderX() {
      int x = this.getX();
      return this.dimDiv == 1.0 ? x + 0.5 : Math.floor(x / this.dimDiv) + 0.5;
   }

   public double getRenderZ() {
      int z = this.getZ();
      return this.dimDiv == 1.0 ? z + 0.5 : Math.floor(z / this.dimDiv) + 0.5;
   }

   public boolean isTemporary() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).isTemporary();
   }

   public float getDestAlpha() {
      return this.destAlpha;
   }

   public void setDestAlpha(float destAlpha) {
      this.destAlpha = destAlpha;
   }

   public SlowingAnimation getAlphaAnim() {
      return this.alphaAnim;
   }

   public void setAlphaAnim(SlowingAnimation alphaAnim) {
      this.alphaAnim = alphaAnim;
   }

   public float getAlpha() {
      return this.alpha;
   }

   public void setAlpha(float alpha) {
      this.alpha = alpha;
   }

   public boolean isyIncluded() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).isYIncluded();
   }

   public int getCachedNameLength() {
      return this.cachedNameLength;
   }

   public ResourceLocation getThirdPartyOrigin() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).getThirdPartyOrigin();
   }

   public boolean isThirdParty() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).isThirdParty();
   }

   public boolean isThirdPartyDeleted() {
      return ((xaero.common.minimap.waypoints.Waypoint)this.original).isThirdPartyDeleted();
   }
}
