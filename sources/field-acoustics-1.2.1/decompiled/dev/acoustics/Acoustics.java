package dev.acoustics;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BuiltInAttachment;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod("acoustics")
public final class Acoustics {
   public static final String ID = "acoustics";
   public static final int RANGE = 128;
   public static Consumer<Acoustics.Shot> receive = var0 -> {};

   public Acoustics(IEventBus var1) {
      Flyby.register(var1);
      var1.addListener(var0 -> var0.registrar("1").playToClient(Acoustics.Shot.TYPE, Acoustics.Shot.CODEC, (var0x, var1x) -> receive.accept(var0x)));
   }

   public static boolean integral(ResourceLocation var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.getPath();
      if (!var0.getNamespace().equals("daffas_arsenal") || !var1.endsWith("_sup") && !var1.equals("ssg69s") && !var1.equals("welrod")) {
         CommonGunIndex var2 = (CommonGunIndex)TimelessAPI.getCommonGunIndex(var0).orElse(null);
         if (var2 == null) {
            return false;
         } else {
            Map var3 = var2.getGunData().getBuiltInAttachments();
            if (var3 == null) {
               return false;
            } else {
               BuiltInAttachment var4 = (BuiltInAttachment)var3.get(AttachmentType.MUZZLE);
               if (var4 != null && var4.getAttachments() != null && var4.getAttachments().size() == 1) {
                  String var5 = ((ResourceLocation)var4.getAttachments().getFirst()).getPath();
                  return var5.contains("silencer") || var5.contains("suppressor") || var5.contains("supressor");
               } else {
                  return false;
               }
            }
         }
      } else {
         return true;
      }
   }

   public static boolean broadcast(LivingEntity var0, ResourceLocation var1, ResourceLocation var2, String var3, float var4, float var5) {
      Level var7;
      if ((var7 = var0.level()) instanceof ServerLevel) {
         ServerLevel var6 = (ServerLevel)var7;
         if (var1 != null) {
            if (!var1.getNamespace().equals("tacz") && !var1.getNamespace().equals("daffas_arsenal")) {
               return false;
            }

            boolean var8 = "silence_3p".equals(var3);
            if (!var8 && !"shoot_3p".equals(var3)) {
               return false;
            }

            var8 |= integral(var1);
            if (var0.isSilent()) {
               return true;
            }

            Acoustics.Shot var9 = new Acoustics.Shot(var1, var2, var8, var0.getEyePosition(), var4, var5, var0.getId());

            for (ServerPlayer var10 : var6.players()) {
               if (var10 != var0 && var10.getEyePosition().distanceToSqr(var9.origin()) < var9.range() * var9.range()) {
                  PacketDistributor.sendToPlayer(var10, var9, new CustomPacketPayload[0]);
               }
            }

            return true;
         }
      }

      return false;
   }

   public record Shot(ResourceLocation gun, ResourceLocation display, boolean suppressed, Vec3 origin, float volume, float pitch, int shooter)
      implements CustomPacketPayload {
      static final Type<Acoustics.Shot> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("acoustics", "shot"));
      static final StreamCodec<RegistryFriendlyByteBuf, Acoustics.Shot> CODEC = StreamCodec.ofMember(Acoustics.Shot::write, Acoustics.Shot::read);

      public int range() {
         return this.suppressed ? 64 : 128;
      }

      private void write(RegistryFriendlyByteBuf var1) {
         var1.writeResourceLocation(this.gun);
         var1.writeNullable(this.display, (var0, var1x) -> var0.writeResourceLocation(var1x));
         var1.writeBoolean(this.suppressed);
         var1.writeVec3(this.origin);
         var1.writeFloat(this.volume);
         var1.writeFloat(this.pitch);
         var1.writeVarInt(this.shooter);
      }

      private static Acoustics.Shot read(RegistryFriendlyByteBuf var0) {
         return new Acoustics.Shot(
            var0.readResourceLocation(),
            (ResourceLocation)var0.readNullable(var0x -> var0x.readResourceLocation()),
            var0.readBoolean(),
            var0.readVec3(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readVarInt()
         );
      }

      public Type<Acoustics.Shot> type() {
         return TYPE;
      }
   }
}
