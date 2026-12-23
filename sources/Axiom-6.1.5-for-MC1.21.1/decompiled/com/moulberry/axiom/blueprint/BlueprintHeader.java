package com.moulberry.axiom.blueprint;

import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.utils.NbtHelper;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2246;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_2520;
import net.minecraft.class_2540;
import net.minecraft.class_2680;

public record BlueprintHeader(
   int version,
   String name,
   String author,
   List<String> tags,
   float thumbnailYaw,
   float thumbnailPitch,
   boolean lockedThumbnail,
   int blockCount,
   boolean containsAir
) {
   public static final int CURRENT_VERSION = 2;

   public BlueprintHeader(
      String name, String author, List<String> tags, float thumbnailYaw, float thumbnailPitch, boolean lockedThumbnail, int blockCount, boolean containsAir
   ) {
      this(2, name, author, tags, thumbnailYaw, thumbnailPitch, lockedThumbnail, blockCount, containsAir);
   }

   public class_2680 emptyBlockState() {
      return this.version <= 1 ? class_2246.field_10369.method_9564() : class_2246.field_10243.method_9564();
   }

   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10804(2);
      friendlyByteBuf.method_10814(this.name);
      friendlyByteBuf.method_10814(this.author);
      NetworkHelper.writeCollection(friendlyByteBuf, this.tags, class_2540::method_10814);
      friendlyByteBuf.method_53002(this.blockCount);
      friendlyByteBuf.method_52964(this.containsAir);
   }

   public static BlueprintHeader read(class_2540 friendlyByteBuf) {
      int version = friendlyByteBuf.method_10816();
      String name = friendlyByteBuf.method_19772();
      String author = friendlyByteBuf.method_19772();
      List<String> tags = NetworkHelper.readList(friendlyByteBuf, class_2540::method_19772);
      int blockCount = friendlyByteBuf.readInt();
      boolean containsAir = friendlyByteBuf.readBoolean();
      return new BlueprintHeader(version, name, author, tags, 0.0F, 0.0F, true, blockCount, containsAir);
   }

   public static BlueprintHeader load(class_2487 tag) {
      int version = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "Version", 0);
      String name = VersionUtilsNbt.helperCompoundTagGetStringOr(tag, "Name", "");
      String author = VersionUtilsNbt.helperCompoundTagGetStringOr(tag, "Author", "");
      float thumbnailYaw = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "ThumbnailYaw", 135.0F);
      float thumbnailPitch = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "ThumbnailPitch", 30.0F);
      boolean lockedThumbnail = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "LockedThumbnail", false);
      int blockCount = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "BlockCount", 0);
      boolean containsAir = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "ContainsAir", false);
      List<String> tags = new ArrayList<>();

      for (class_2520 string : NbtHelper.getList(tag, "Tags", 8)) {
         VersionUtilsNbt.helperTagAsString(string).ifPresent(tags::add);
      }

      return new BlueprintHeader(version, name, author, tags, thumbnailYaw, thumbnailPitch, lockedThumbnail, blockCount, containsAir);
   }

   public class_2487 save(class_2487 tag) {
      class_2499 listTag = new class_2499();

      for (String string : this.tags) {
         listTag.add(class_2519.method_23256(string));
      }

      tag.method_10569("Version", 2);
      tag.method_10582("Name", this.name);
      tag.method_10582("Author", this.author);
      tag.method_10566("Tags", listTag);
      tag.method_10548("ThumbnailYaw", this.thumbnailYaw);
      tag.method_10548("ThumbnailPitch", this.thumbnailPitch);
      tag.method_10556("LockedThumbnail", this.lockedThumbnail);
      tag.method_10569("BlockCount", this.blockCount);
      tag.method_10556("ContainsAir", this.containsAir);
      return tag;
   }
}
