package fi.dy.masa.malilib.util;

import fi.dy.masa.malilib.network.MaLiLibBuf;
import io.netty.buffer.Unpooled;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;

@Deprecated(forRemoval = true)
public class PayloadUtils {
   @Nullable
   public static FriendlyByteBuf toPacketByteBuf(@Nonnull MaLiLibBuf in) {
      return in.isReadable() ? new FriendlyByteBuf(in.asByteBuf()) : null;
   }

   @Nullable
   public static RegistryFriendlyByteBuf toRegistryByteBuf(@Nonnull MaLiLibBuf in, @Nonnull RegistryAccess registryManager) {
      return in.isReadable() && !registryManager.equals(RegistryAccess.EMPTY) ? new RegistryFriendlyByteBuf(in.asByteBuf(), registryManager) : null;
   }

   @Nullable
   public static MaLiLibBuf fromPacketByteBuf(@Nonnull FriendlyByteBuf in) {
      return in.isReadable() ? new MaLiLibBuf(in.asByteBuf()) : null;
   }

   @Nullable
   public static MaLiLibBuf fromRegistryByteBuf(@Nonnull RegistryFriendlyByteBuf in) {
      return in.isReadable() ? new MaLiLibBuf(in.asByteBuf()) : null;
   }

   @Nullable
   public static Tag toNbtElement(@Nonnull MaLiLibBuf in) {
      return in.isReadable() ? in.readNbt(NbtAccounter.create(in.readableBytes())) : null;
   }

   @Nullable
   public static CompoundTag toNbtCompound(@Nonnull MaLiLibBuf in) {
      return in.isReadable() ? in.readNbt() : null;
   }

   @Nullable
   public static MaLiLibBuf fromNbtElement(@Nonnull Tag in) {
      if (in.sizeInBytes() > 0) {
         MaLiLibBuf buf = new MaLiLibBuf(Unpooled.buffer());
         buf.writeNbt(in);
         return buf;
      } else {
         return null;
      }
   }

   @Nullable
   public static MaLiLibBuf fromNbtCompound(@Nonnull CompoundTag in) {
      if (in.sizeInBytes() > 0) {
         MaLiLibBuf buf = new MaLiLibBuf(Unpooled.buffer());
         buf.writeNbt(in);
         return buf;
      } else {
         return null;
      }
   }
}
