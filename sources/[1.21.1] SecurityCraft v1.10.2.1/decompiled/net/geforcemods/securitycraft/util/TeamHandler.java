package net.geforcemods.securitycraft.util;

import java.util.Collection;
import net.geforcemods.securitycraft.api.Owner;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public interface TeamHandler {
   boolean areOnSameTeam(Owner var1, Owner var2);

   TeamUtils.TeamRepresentation getTeamRepresentation(Owner var1);

   Collection<ServerPlayer> getOnlinePlayersFromOwner(MinecraftServer var1, Owner var2);
}
