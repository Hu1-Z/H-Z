package dev.fieldmed.client;

import dev.fieldmed.BackRiflePolicy;
import dev.fieldmed.BackRifleSync;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

public final class BackRifleClient {
   private static ClientLevel level;
   private static final Map<String, BackRifleSync.State> STATES = new HashMap<>();

   private BackRifleClient() {
   }

   private static void world() {
      ClientLevel current = Minecraft.getInstance().level;
      if (current != level) {
         level = current;
         STATES.clear();
      }
   }

   static void register() {
      BackRifleSync.receiver = BackRifleClient::receive;
   }

   private static void receive(BackRifleSync.State state) {
      world();
      if (level != null) {
         STATES.put(state.player(), state);
      }
   }

   public static BackRifleSync.State state(Player var0) {
      world();
      if (var0 == Minecraft.getInstance().player) {
         return BackRiflePolicy.snapshot(var0, false);
      } else {
         BackRifleSync.State var1 = STATES.get(var0.getUUID().toString());
         return var1 != null && var1.managed() ? var1 : null;
      }
   }

   static void tick() {
      world();
      if (level != null && STATES.size() > 128) {
         Set<String> visible = new HashSet<>();

         for (Player p : level.players()) {
            visible.add(p.getUUID().toString());
         }

         STATES.keySet().retainAll(visible);
      }
   }
}
