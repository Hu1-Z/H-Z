package team.creative.creativecore.common.network.type;

import java.lang.reflect.Type;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import org.jetbrains.annotations.Nullable;

public class NetworkFieldTypeCodec<T> extends NetworkFieldType<T> {
   public final StreamCodec<? extends FriendlyByteBuf, T> codec;

   public NetworkFieldTypeCodec(StreamCodec<? extends FriendlyByteBuf, T> codec) {
      this.codec = codec;
   }

   @Override
   public void write(T content, Class classType, @Nullable Type genericType, RegistryFriendlyByteBuf buffer, PacketFlow flow) {
      this.codec.encode(buffer, content);
   }

   @Override
   public T read(Class classType, @Nullable Type genericType, RegistryFriendlyByteBuf buffer, PacketFlow flow) {
      return (T)this.codec.decode(buffer);
   }
}
