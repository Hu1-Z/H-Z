package frontline.combat.fcp.network;

import frontline.combat.fcp.FcpWorldSettings;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

public class SetWorldSettingPacket {
   public static final float MIN_MULTIPLIER = 0.05F;
   public static final float MAX_MULTIPLIER = 20.0F;
   private final SetWorldSettingPacket.Kind kind;
   private final String vehicle;
   private final float value;

   public SetWorldSettingPacket(SetWorldSettingPacket.Kind kind, String vehicle, float value) {
      this.kind = kind;
      this.vehicle = vehicle;
      this.value = value;
   }

   public static void encode(SetWorldSettingPacket msg, FriendlyByteBuf buf) {
      buf.writeEnum(msg.kind);
      buf.writeUtf(msg.vehicle);
      buf.writeFloat(msg.value);
   }

   public static SetWorldSettingPacket decode(FriendlyByteBuf buf) {
      return new SetWorldSettingPacket((SetWorldSettingPacket.Kind)buf.readEnum(SetWorldSettingPacket.Kind.class), buf.readUtf(), buf.readFloat());
   }

   public static void handle(SetWorldSettingPacket msg, Supplier<NetworkEvent.Context> ctx) {
      ctx.get().enqueueWork(() -> {
         ServerPlayer player = ctx.get().getSender();
         if (player != null) {
            if (!SetMulticrewPacket.mayEdit(player)) {
               player.displayClientMessage(Component.translatable("gui.fcp.config.denied"), true);
               SetMulticrewPacket.sendStateTo(player);
            } else {
               FcpWorldSettings settings = FcpWorldSettings.get(player.server);
               float multiplier = Float.isFinite(msg.value) ? Mth.clamp(msg.value, 0.05F, 20.0F) : 1.0F;
               switch (msg.kind) {
                  case LOCK_INVENTORIES:
                     settings.setLockInventories(msg.value != 0.0F);
                     break;
                  case FILL_NEW_VEHICLES:
                     settings.setFillNewVehicles(msg.value != 0.0F);
                     break;
                  case ARMOR_MODEL:
                     settings.setArmorModel(msg.value != 0.0F);
                     break;
                  case ARTILLERY_WORLD:
                     settings.setArtilleryWorld(multiplier);
                     break;
                  case ARTILLERY_VEHICLE:
                     settings.setArtillery(msg.vehicle, multiplier);
               }

               player.server.getPlayerList().getPlayers().forEach(SetMulticrewPacket::sendStateTo);
            }
         }
      });
      ctx.get().setPacketHandled(true);
   }

   public enum Kind {
      LOCK_INVENTORIES,
      FILL_NEW_VEHICLES,
      ARMOR_MODEL,
      ARTILLERY_WORLD,
      ARTILLERY_VEHICLE;
   }
}
