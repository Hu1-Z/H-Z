package top.cnpcplus.mixin;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.TransportLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.transport.TransportVisualMeta;

@Mixin(value = TransportLocation.class, remap = false)
public class MixinTransportLocationVisualNbt implements TransportVisualMeta {
   @Unique
   private CompoundTag cnpcplus$fare = new CompoundTag();
   @Unique
   private UUID cnpcplus$owner;
   @Unique
   private String cnpcplus$icon = "";
   @Unique
   private String cnpcplus$iconSel = "";
   @Unique
   private String cnpcplus$image = "";
   @Unique
   private int cnpcplus$imageMode = 0;
   @Unique
   private String cnpcplus$desc = "";
   @Unique
   private int cnpcplus$iconSize = 100;
   @Unique
   private int cnpcplus$imageZoom = 100;
   @Unique
   private int cnpcplus$textColor = -1;
   @Unique
   private int cnpcplus$textSize = -1;
   @Unique
   private int cnpcplus$imgX = 0;
   @Unique
   private int cnpcplus$imgY = 0;
   @Unique
   private int cnpcplus$imgScale = 100;
   @Unique
   private int cnpcplus$srcW = 0;
   @Unique
   private int cnpcplus$srcH = 0;
   @Unique
   private String cnpcplus$descSpans = "";
   @Unique
   private String cnpcplus$nameSpans = "";

   @Inject(method = "readNBT", at = @At("TAIL"), remap = false)
   private void cnpcplus$readVisual(CompoundTag compound, CallbackInfo ci) {
      if (compound != null) {
         this.cnpcplus$fare = compound.getCompound("CnpcPlusTransportFare").copy();
         this.cnpcplus$owner = compound.hasUUID("CNPCPlusTransportOwner") ? compound.getUUID("CNPCPlusTransportOwner") : null;
         if (compound.contains("Icon")) {
            this.cnpcplus$icon = compound.getString("Icon");
         }

         if (compound.contains("IconSel")) {
            this.cnpcplus$iconSel = compound.getString("IconSel");
         }

         if (compound.contains("Image")) {
            this.cnpcplus$image = compound.getString("Image");
         }

         if (compound.contains("ImageMode")) {
            this.cnpcplus$imageMode = compound.getInt("ImageMode");
            if (this.cnpcplus$imageMode < 0 || this.cnpcplus$imageMode >= 5) {
               this.cnpcplus$imageMode = 0;
            }
         }

         if (compound.contains("Desc")) {
            this.cnpcplus$desc = compound.getString("Desc");
         }

         if (compound.contains("IconSize")) {
            this.cnpcplus$iconSize = clampPct(compound.getInt("IconSize"));
         }

         if (compound.contains("ImageZoom")) {
            this.cnpcplus$imageZoom = clampPct(compound.getInt("ImageZoom"));
         }

         if (compound.contains("TextColor")) {
            this.cnpcplus$textColor = compound.getInt("TextColor");
         }

         if (compound.contains("TextSize")) {
            this.cnpcplus$textSize = compound.getInt("TextSize");
         }

         if (compound.contains("ImgX")) {
            this.cnpcplus$imgX = compound.getInt("ImgX");
         }

         if (compound.contains("ImgY")) {
            this.cnpcplus$imgY = compound.getInt("ImgY");
         }

         if (compound.contains("ImgScale")) {
            this.cnpcplus$imgScale = compound.getInt("ImgScale");
         }

         if (compound.contains("SrcW")) {
            this.cnpcplus$srcW = compound.getInt("SrcW");
         }

         if (compound.contains("SrcH")) {
            this.cnpcplus$srcH = compound.getInt("SrcH");
         }

         if (compound.contains("DescSpans")) {
            this.cnpcplus$descSpans = compound.getString("DescSpans");
         }

         if (compound.contains("NameSpans")) {
            this.cnpcplus$nameSpans = compound.getString("NameSpans");
         }
      }
   }

   @Inject(method = "writeNBT", at = @At("TAIL"), remap = false, cancellable = true)
   private void cnpcplus$writeVisual(CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag out = (CompoundTag)cir.getReturnValue();
      if (out != null) {
         if (!this.cnpcplus$fare.isEmpty()) {
            out.put("CnpcPlusTransportFare", this.cnpcplus$fare.copy());
         }

         if (this.cnpcplus$owner != null) {
            out.putUUID("CNPCPlusTransportOwner", this.cnpcplus$owner);
         }

         if (!this.cnpcplus$icon.isEmpty()) {
            out.putString("Icon", this.cnpcplus$icon);
         }

         if (!this.cnpcplus$iconSel.isEmpty()) {
            out.putString("IconSel", this.cnpcplus$iconSel);
         }

         if (!this.cnpcplus$image.isEmpty()) {
            out.putString("Image", this.cnpcplus$image);
         }

         if (this.cnpcplus$imageMode != 0) {
            out.putInt("ImageMode", this.cnpcplus$imageMode);
         }

         if (!this.cnpcplus$desc.isEmpty()) {
            out.putString("Desc", this.cnpcplus$desc);
         }

         if (this.cnpcplus$iconSize != 100) {
            out.putInt("IconSize", this.cnpcplus$iconSize);
         }

         if (this.cnpcplus$imageZoom != 100) {
            out.putInt("ImageZoom", this.cnpcplus$imageZoom);
         }

         if (this.cnpcplus$textColor >= 0) {
            out.putInt("TextColor", this.cnpcplus$textColor);
         }

         if (this.cnpcplus$textSize > 0) {
            out.putInt("TextSize", this.cnpcplus$textSize);
         }

         if (this.cnpcplus$imgX != 0) {
            out.putInt("ImgX", this.cnpcplus$imgX);
         }

         if (this.cnpcplus$imgY != 0) {
            out.putInt("ImgY", this.cnpcplus$imgY);
         }

         if (this.cnpcplus$imgScale != 100) {
            out.putInt("ImgScale", this.cnpcplus$imgScale);
         }

         if (this.cnpcplus$srcW != 0) {
            out.putInt("SrcW", this.cnpcplus$srcW);
         }

         if (this.cnpcplus$srcH != 0) {
            out.putInt("SrcH", this.cnpcplus$srcH);
         }

         if (!this.cnpcplus$descSpans.isEmpty()) {
            out.putString("DescSpans", this.cnpcplus$descSpans);
         }

         if (!this.cnpcplus$nameSpans.isEmpty()) {
            out.putString("NameSpans", this.cnpcplus$nameSpans);
         }
      }
   }

   private static int clampPct(int v) {
      return Math.max(25, Math.min(400, v));
   }

   @Override
   public String cnpcplus$getIcon() {
      return this.cnpcplus$icon;
   }

   @Override
   public CompoundTag cnpcplus$getFare() {
      return this.cnpcplus$fare;
   }

   @Override
   public void cnpcplus$setFare(CompoundTag fare) {
      this.cnpcplus$fare = fare;
   }

   @Override
   public UUID cnpcplus$getOwner() {
      return this.cnpcplus$owner;
   }

   @Override
   public void cnpcplus$setOwner(UUID owner) {
      this.cnpcplus$owner = owner;
   }

   @Override
   public void cnpcplus$setIcon(String v) {
      this.cnpcplus$icon = v == null ? "" : v;
   }

   @Override
   public String cnpcplus$getIconSel() {
      return this.cnpcplus$iconSel;
   }

   @Override
   public void cnpcplus$setIconSel(String v) {
      this.cnpcplus$iconSel = v == null ? "" : v;
   }

   @Override
   public String cnpcplus$getImage() {
      return this.cnpcplus$image;
   }

   @Override
   public void cnpcplus$setImage(String v) {
      this.cnpcplus$image = v == null ? "" : v;
   }

   @Override
   public int cnpcplus$getImageMode() {
      return this.cnpcplus$imageMode;
   }

   @Override
   public void cnpcplus$setImageMode(int v) {
      this.cnpcplus$imageMode = v >= 0 && v < 5 ? v : 0;
   }

   @Override
   public String cnpcplus$getDesc() {
      return this.cnpcplus$desc;
   }

   @Override
   public void cnpcplus$setDesc(String v) {
      this.cnpcplus$desc = v == null ? "" : v;
   }

   @Override
   public int cnpcplus$getIconSize() {
      return this.cnpcplus$iconSize;
   }

   @Override
   public void cnpcplus$setIconSize(int v) {
      this.cnpcplus$iconSize = clampPct(v);
   }

   @Override
   public int cnpcplus$getImageZoom() {
      return this.cnpcplus$imageZoom;
   }

   @Override
   public void cnpcplus$setImageZoom(int v) {
      this.cnpcplus$imageZoom = clampPct(v);
   }

   @Override
   public int cnpcplus$getTextColor() {
      return this.cnpcplus$textColor;
   }

   @Override
   public void cnpcplus$setTextColor(int v) {
      this.cnpcplus$textColor = v;
   }

   @Override
   public int cnpcplus$getTextSize() {
      return this.cnpcplus$textSize;
   }

   @Override
   public void cnpcplus$setTextSize(int v) {
      this.cnpcplus$textSize = v;
   }

   @Override
   public int cnpcplus$getImgX() {
      return this.cnpcplus$imgX;
   }

   @Override
   public void cnpcplus$setImgX(int v) {
      this.cnpcplus$imgX = v;
   }

   @Override
   public int cnpcplus$getImgY() {
      return this.cnpcplus$imgY;
   }

   @Override
   public void cnpcplus$setImgY(int v) {
      this.cnpcplus$imgY = v;
   }

   @Override
   public int cnpcplus$getImgScale() {
      return this.cnpcplus$imgScale;
   }

   @Override
   public void cnpcplus$setImgScale(int v) {
      this.cnpcplus$imgScale = v;
   }

   @Override
   public int cnpcplus$getSrcW() {
      return this.cnpcplus$srcW;
   }

   @Override
   public void cnpcplus$setSrcW(int v) {
      this.cnpcplus$srcW = v;
   }

   @Override
   public int cnpcplus$getSrcH() {
      return this.cnpcplus$srcH;
   }

   @Override
   public void cnpcplus$setSrcH(int v) {
      this.cnpcplus$srcH = v;
   }

   @Override
   public String cnpcplus$getDescSpans() {
      return this.cnpcplus$descSpans;
   }

   @Override
   public void cnpcplus$setDescSpans(String v) {
      this.cnpcplus$descSpans = v == null ? "" : v;
   }

   @Override
   public String cnpcplus$getNameSpans() {
      return this.cnpcplus$nameSpans;
   }

   @Override
   public void cnpcplus$setNameSpans(String v) {
      this.cnpcplus$nameSpans = v == null ? "" : v;
   }
}
