package top.cnpcplus.transport;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

public interface TransportVisualMeta {
   CompoundTag cnpcplus$getFare();

   void cnpcplus$setFare(CompoundTag var1);

   UUID cnpcplus$getOwner();

   void cnpcplus$setOwner(UUID var1);

   String cnpcplus$getIcon();

   void cnpcplus$setIcon(String var1);

   String cnpcplus$getIconSel();

   void cnpcplus$setIconSel(String var1);

   String cnpcplus$getImage();

   void cnpcplus$setImage(String var1);

   int cnpcplus$getImageMode();

   void cnpcplus$setImageMode(int var1);

   String cnpcplus$getDesc();

   void cnpcplus$setDesc(String var1);

   int cnpcplus$getIconSize();

   void cnpcplus$setIconSize(int var1);

   int cnpcplus$getImageZoom();

   void cnpcplus$setImageZoom(int var1);

   int cnpcplus$getTextColor();

   void cnpcplus$setTextColor(int var1);

   int cnpcplus$getTextSize();

   void cnpcplus$setTextSize(int var1);

   int cnpcplus$getImgX();

   void cnpcplus$setImgX(int var1);

   int cnpcplus$getImgY();

   void cnpcplus$setImgY(int var1);

   int cnpcplus$getImgScale();

   void cnpcplus$setImgScale(int var1);

   int cnpcplus$getSrcW();

   void cnpcplus$setSrcW(int var1);

   int cnpcplus$getSrcH();

   void cnpcplus$setSrcH(int var1);

   String cnpcplus$getDescSpans();

   void cnpcplus$setDescSpans(String var1);

   String cnpcplus$getNameSpans();

   void cnpcplus$setNameSpans(String var1);
}
