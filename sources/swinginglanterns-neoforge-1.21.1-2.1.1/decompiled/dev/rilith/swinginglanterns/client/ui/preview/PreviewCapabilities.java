package dev.rilith.swinginglanterns.client.ui.preview;

public final class PreviewCapabilities {
   public static final boolean ADDONS_MOVE_WITHOUT_PHYSICS = true;
   public static final PreviewCapabilities NONE = new PreviewCapabilities(false, false, false, false);
   private final boolean blockEntityParts;
   private final boolean signText;
   private final boolean nightLight;
   private final boolean signBoardModel;

   public PreviewCapabilities(boolean blockEntityParts, boolean signText, boolean nightLight, boolean signBoardModel) {
      this.blockEntityParts = blockEntityParts;
      this.signText = signText;
      this.nightLight = nightLight;
      this.signBoardModel = signBoardModel;
   }

   public static PreviewCapabilities orNone(PreviewCapabilities capabilities) {
      return capabilities != null ? capabilities : NONE;
   }

   public boolean blockEntityParts() {
      return this.blockEntityParts;
   }

   public boolean signText() {
      return this.signText && this.blockEntityParts;
   }

   public boolean nightLight() {
      return this.nightLight;
   }

   public boolean signBoardModel() {
      return this.signBoardModel;
   }

   public PreviewCapabilities withBlockEntityParts(boolean value) {
      return new PreviewCapabilities(value, this.signText, this.nightLight, this.signBoardModel);
   }

   public PreviewCapabilities withSignText(boolean value) {
      return new PreviewCapabilities(this.blockEntityParts, value, this.nightLight, this.signBoardModel);
   }

   public PreviewCapabilities withNightLight(boolean value) {
      return new PreviewCapabilities(this.blockEntityParts, this.signText, value, this.signBoardModel);
   }

   public PreviewCapabilities withSignBoardModel(boolean value) {
      return new PreviewCapabilities(this.blockEntityParts, this.signText, this.nightLight, value);
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof PreviewCapabilities other
         && other.blockEntityParts == this.blockEntityParts
         && other.signText == this.signText
         && other.nightLight == this.nightLight
         && other.signBoardModel == this.signBoardModel;
   }

   @Override
   public int hashCode() {
      return (this.blockEntityParts ? 1 : 0) | (this.signText ? 2 : 0) | (this.nightLight ? 4 : 0) | (this.signBoardModel ? 8 : 0);
   }

   @Override
   public String toString() {
      return "PreviewCapabilities[blockEntityParts="
         + this.blockEntityParts
         + ", signText="
         + this.signText
         + ", nightLight="
         + this.nightLight
         + ", signBoardModel="
         + this.signBoardModel
         + "]";
   }
}
