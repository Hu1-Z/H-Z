package dev.hz.undead;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

/** Per-lock player UUIDs; a PIN rotation atomically clears previous grants. */
final class RememberedAccess {
    static final int LIMIT=1024;
    private final LinkedHashSet<UUID> players=new LinkedHashSet<>();
    boolean contains(UUID id){return players.contains(id);}
    void grant(UUID id){
        if(players.contains(id))return;
        if(players.size()>=LIMIT)players.removeFirst();
        players.add(id);
    }
    void resetTo(UUID id){players.clear();grant(id);}
    void clear(){players.clear();}
    List<UUID> players(){return List.copyOf(players);}
}
