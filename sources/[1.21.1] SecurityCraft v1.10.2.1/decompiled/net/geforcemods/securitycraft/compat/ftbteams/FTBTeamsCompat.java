package net.geforcemods.securitycraft.compat.ftbteams;

import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI.API;
import dev.ftb.mods.ftbteams.api.client.ClientTeamManager;
import dev.ftb.mods.ftbteams.api.client.KnownClientPlayer;
import dev.ftb.mods.ftbteams.api.property.TeamProperties;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.util.TeamHandler;
import net.geforcemods.securitycraft.util.TeamUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class FTBTeamsCompat implements TeamHandler {
   @Override
   public boolean areOnSameTeam(Owner owner1, Owner owner2) {
      try {
         API api = FTBTeamsAPI.api();
         if (api.isManagerLoaded()) {
            return api.getManager().arePlayersInSameTeam(UUID.fromString(owner1.getUUID()), UUID.fromString(owner2.getUUID()));
         }

         if (api.isClientManagerLoaded()) {
            ClientTeamManager manager = api.getClientManager();
            Optional<KnownClientPlayer> optional1 = manager.getKnownPlayer(UUID.fromString(owner1.getUUID()));
            if (optional1.isPresent()) {
               Optional<KnownClientPlayer> optional2 = manager.getKnownPlayer(UUID.fromString(owner2.getUUID()));
               return optional2.isPresent() && optional1.get().teamId().equals(optional2.get().teamId());
            }
         }
      } catch (IllegalArgumentException var7) {
      }

      return false;
   }

   @Override
   public TeamUtils.TeamRepresentation getTeamRepresentation(Owner owner) {
      try {
         API api = FTBTeamsAPI.api();
         Team team = null;
         if (api.isManagerLoaded()) {
            Optional<Team> optional = api.getManager().getTeamForPlayerID(UUID.fromString(owner.getUUID()));
            if (optional.isPresent()) {
               team = optional.get();
            }
         } else if (api.isClientManagerLoaded()) {
            ClientTeamManager manager = api.getClientManager();
            Optional<KnownClientPlayer> optionalPlayer = manager.getKnownPlayer(UUID.fromString(owner.getUUID()));
            if (optionalPlayer.isPresent()) {
               Optional<Team> optionalTeam = manager.getTeamByID(optionalPlayer.get().teamId());
               if (optionalTeam.isPresent()) {
                  team = optionalTeam.get();
               }
            }
         }

         if (team != null && team.getMembers().size() > 1) {
            return new TeamUtils.TeamRepresentation(
               (String)team.getProperty(TeamProperties.DISPLAY_NAME), ((Color4I)team.getProperty(TeamProperties.COLOR)).toStyle().getColor().getValue()
            );
         }
      } catch (IllegalArgumentException var7) {
      }

      return null;
   }

   @Override
   public Collection<ServerPlayer> getOnlinePlayersFromOwner(MinecraftServer server, Owner owner) {
      try {
         API api = FTBTeamsAPI.api();
         if (api.isManagerLoaded()) {
            Optional<Team> optional = api.getManager().getTeamForPlayerID(UUID.fromString(owner.getUUID()));
            if (optional.isPresent()) {
               return optional.get().getOnlineMembers();
            }
         }
      } catch (IllegalArgumentException var5) {
      }

      return new ArrayList<>();
   }
}
