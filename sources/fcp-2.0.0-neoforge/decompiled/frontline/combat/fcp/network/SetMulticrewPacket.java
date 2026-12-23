package frontline.combat.fcp.network;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.FCPConfig;
import frontline.combat.fcp.FcpWorldSettings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.entity.Entity;
import org.slf4j.LoggerFactory;

public class SetMulticrewPacket {
   private final boolean multicrew;

   public SetMulticrewPacket(boolean multicrew) {
      this.multicrew = multicrew;
   }

   public static void encode(SetMulticrewPacket msg, FriendlyByteBuf buf) {
      buf.writeBoolean(msg.multicrew);
   }

   public static SetMulticrewPacket decode(FriendlyByteBuf buf) {
      return new SetMulticrewPacket(buf.readBoolean());
   }

   public static void handle(SetMulticrewPacket msg, Supplier<NetworkEvent.Context> ctx) {
      ctx.get().enqueueWork(() -> {
         ServerPlayer player = ctx.get().getSender();
         if (player != null) {
            if (!mayEdit(player)) {
               player.displayClientMessage(Component.translatable("gui.fcp.config.denied"), true);
               sendStateTo(player);
            } else {
               ejectAllVehicleOccupants(player.server);
               FCPConfig.setMulticrew(msg.multicrew);
               reloadDataPacks(player.server);
               player.server.getPlayerList().getPlayers().forEach(SetMulticrewPacket::sendStateTo);
               player.displayClientMessage(Component.translatable(msg.multicrew ? "gui.fcp.config.multicrew_on" : "gui.fcp.config.multicrew_off"), true);
            }
         }
      });
      ctx.get().setPacketHandled(true);
   }

   public static boolean mayEdit(ServerPlayer player) {
      MinecraftServer server = player.getServer();
      return server != null && server.isSingleplayerOwner(player.getGameProfile()) ? true : player.hasPermissions(2);
   }

   public static void sendStateTo(ServerPlayer player) {
      FCPNetwork.FCP_HANDLER
         .send(FCPNetwork.player(player), new FcpConfigStatePacket(FCPConfig.multicrewEnabled(), mayEdit(player), FcpWorldSettings.current()));
   }

   public static void ejectAllVehicleOccupants(MinecraftServer server) {
      if (server != null) {
         Set<Entity> vehicles = new HashSet<>();

         for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Entity root = player.getRootVehicle();
            if (root != player && root instanceof VehicleEntity) {
               vehicles.add(root);
            }
         }

         for (Entity vehicle : vehicles) {
            List<Entity> riders = new ArrayList<>(vehicle.getPassengers());
            vehicle.ejectPassengers();

            for (Entity rider : riders) {
               if (rider.isPassenger()) {
                  rider.stopRiding();
               }

               if (rider instanceof ServerPlayer p) {
                  p.displayClientMessage(Component.translatable("gui.fcp.config.reseat"), true);
               }
            }
         }
      }
   }

   private static void reloadDataPacks(MinecraftServer server) {
      PackRepository repo = server.getPackRepository();
      List<String> selected = new ArrayList<>(repo.getSelectedIds());
      repo.reload();
      Collection<String> disabled = server.getWorldData().getDataConfiguration().dataPacks().getDisabled();

      for (String id : repo.getAvailableIds()) {
         if (!disabled.contains(id) && !selected.contains(id)) {
            selected.add(id);
         }
      }

      server.reloadResources(selected).exceptionally(err -> {
         LoggerFactory.getLogger("fcp").error("Datapack reload failed", err);
         return null;
      });
   }
}
