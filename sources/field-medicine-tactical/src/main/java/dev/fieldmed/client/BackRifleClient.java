package dev.fieldmed.client;

import dev.fieldmed.BackRifleSync;
import dev.fieldmed.Pockets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Remote equipment cache is scoped to the current client level. Local player uses live inventory. */
public final class BackRifleClient {
    private static ClientLevel level;
    private static final Map<String,BackRifleSync.State> STATES=new HashMap<>();
    private BackRifleClient(){}
    private static void world(){
        ClientLevel current=Minecraft.getInstance().level;
        if(current!=level){level=current;STATES.clear();}
    }
    static void register(){BackRifleSync.receiver=BackRifleClient::receive;}
    private static void receive(BackRifleSync.State state){
        world();
        if(level!=null)STATES.put(state.player(),state);
    }
    public static BackRifleSync.State state(Player player){
        world();
        if(player==Minecraft.getInstance().player){
            if(!KitClient.enabled())return null;
            boolean show=dev.fieldmed.BackRiflePolicy.show(player.getInventory().selected,true,player.isAlive());
            ItemStack first=show?player.getInventory().getItem(0):ItemStack.EMPTY;
            ItemStack second=show?player.getInventory().getItem(1):ItemStack.EMPTY;
            return new BackRifleSync.State(player.getUUID().toString(),true,Pockets.gun(first)?first:ItemStack.EMPTY,Pockets.gun(second)?second:ItemStack.EMPTY);
        }
        var state=STATES.get(player.getUUID().toString());
        return state!=null&&state.managed()?state:null;
    }
    static void tick(){
        world();
        if(level!=null&&STATES.size()>128){
            java.util.Set<String> visible=new java.util.HashSet<>();
            for(Player p:level.players())visible.add(p.getUUID().toString());
            STATES.keySet().retainAll(visible);
        }
    }
}
