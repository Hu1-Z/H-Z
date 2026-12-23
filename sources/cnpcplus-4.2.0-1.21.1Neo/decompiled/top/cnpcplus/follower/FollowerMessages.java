package top.cnpcplus.follower;

import bin.cnpcplus.config.CnpcPlusConfig;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.roles.RoleFollower;
import noppes.npcs.shared.client.util.NoppesStringUtils;
import top.cnpcplus.config.ServerConfigAccess;

public final class FollowerMessages {
   public static final String KEY = "CNPCPlusFollowerMessages";
   public static final String LIMIT_DEFAULT = "抱歉，太多人了";
   public static final String DISMISS_DEFAULT = "祝你一路顺风";
   private static final Map<RoleFollower, FollowerMessages.Settings> VALUES = new WeakHashMap<>();

   private FollowerMessages() {
   }

   public static synchronized FollowerMessages.Settings get(RoleFollower role) {
      return VALUES.getOrDefault(role, new FollowerMessages.Settings("抱歉，太多人了", "祝你一路顺风"));
   }

   public static synchronized void put(RoleFollower role, FollowerMessages.Settings settings) {
      VALUES.put(role, settings);
   }

   public static void load(RoleFollower role, CompoundTag tag) {
      String legacy = role.npc != null && !role.npc.isClientSide() ? ServerConfigAccess.string(CnpcPlusConfig.HIRE_LIMIT_MESSAGE, "抱歉，太多人了") : "抱歉，太多人了";
      put(role, FollowerMessages.Settings.read(tag, legacy));
   }

   public static void say(RoleFollower role, ServerPlayer player, String text) {
      if (text != null && !text.isBlank() && player != null && role.npc != null) {
         String formatted = NoppesStringUtils.formatText(text, new Object[]{player, role.npc});
         if (!formatted.isBlank()) {
            player.sendSystemMessage(Component.literal(role.npc.getName().getString() + ": " + formatted));
         }
      }
   }

   public record Settings(String limit, String dismiss) {
      public Settings {
         limit = limit == null ? "抱歉，太多人了" : limit;
         dismiss = dismiss == null ? "祝你一路顺风" : dismiss;
      }

      public static FollowerMessages.Settings read(CompoundTag tag, String legacy) {
         CompoundTag messages = tag.getCompound("CNPCPlusFollowerMessages");
         String migrated = legacy != null && !legacy.isBlank() && !legacy.equals("你雇佣的人过多") ? legacy : "抱歉，太多人了";
         return new FollowerMessages.Settings(
            messages.contains("Limit") ? messages.getString("Limit") : migrated, messages.contains("Dismiss") ? messages.getString("Dismiss") : "祝你一路顺风"
         );
      }

      public void write(CompoundTag tag) {
         CompoundTag messages = new CompoundTag();
         messages.putString("Limit", this.limit);
         messages.putString("Dismiss", this.dismiss);
         tag.put("CNPCPlusFollowerMessages", messages);
      }
   }
}
