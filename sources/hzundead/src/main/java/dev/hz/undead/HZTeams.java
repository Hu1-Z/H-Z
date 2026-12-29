package dev.hz.undead;

import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Team membership API for future raids. It does NOT modify vanilla scoreboards,
 * friendly fire, Hearth trust lists, entity labels or any current AI. */
public final class HZTeams {
    private HZTeams(){}
    public static UUID teamId(MinecraftServer server,UUID member){return TeamData.get(server).book.teamId(member);}
    public static boolean sameTeam(MinecraftServer server,UUID a,UUID b){return TeamData.get(server).book.sameTeam(a,b);}
    public static Set<UUID> members(MinecraftServer server,UUID member){
        var t=TeamData.get(server).book.info(member);
        if(t==null)return Set.of();
        Set<UUID> ids=new LinkedHashSet<>();for(var m:t.members())ids.add(m.id());return Collections.unmodifiableSet(ids);
    }
    public static String tag(ServerPlayer p){return TeamData.get(p.serverLevel().getServer()).book.tag(p.getUUID());}
    static void register(){
        NeoForge.EVENT_BUS.addListener(TeamCommands::register);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,HZTeams::tab);
        NeoForge.EVENT_BUS.addListener(HZTeams::login);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e)->{if(e.getEntity() instanceof ServerPlayer p)p.refreshTabListName();});
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e)->{if(e.getEntity() instanceof ServerPlayer p)p.refreshTabListName();});
    }
    private static void tab(PlayerEvent.TabListNameFormat event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        String tag=tag(p);if(tag==null)return;
        Component base=event.getDisplayName();
        event.setDisplayName(TeamPresentation.withTag(base==null?p.getDisplayName():base,tag));
    }
    private static void login(PlayerEvent.PlayerLoggedInEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        TeamData data=TeamData.get(p.serverLevel().getServer());
        if(data.book.refreshName(p.getUUID(),p.getGameProfile().getName()))data.setDirty();
        p.refreshTabListName();
        TeamCommands.showPending(p,data);
    }
    static void refresh(MinecraftServer server,Collection<UUID> members){
        for(UUID id:members){
            ServerPlayer p=server.getPlayerList().getPlayer(id);if(p!=null)p.refreshTabListName();
        }
    }
}
