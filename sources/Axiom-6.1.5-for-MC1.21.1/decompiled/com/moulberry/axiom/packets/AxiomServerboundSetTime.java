package com.moulberry.axiom.packets;

import com.moulberry.axiom.restrictions.AxiomPermission;
import net.minecraft.class_1928;
import net.minecraft.class_1937;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_5321;
import net.minecraft.class_7924;
import net.minecraft.class_1928.class_4310;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundSetTime implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:set_world_time");
   private final class_5321<class_1937> world;
   private final Integer time;
   private final Boolean freezeTime;

   public AxiomServerboundSetTime(class_5321<class_1937> world, Integer time, Boolean freezeTime) {
      this.world = world;
      this.time = time;
      this.freezeTime = freezeTime;
   }

   public AxiomServerboundSetTime(class_2540 friendlyByteBuf) {
      this.world = friendlyByteBuf.method_44112(class_7924.field_41223);
      this.time = (Integer)friendlyByteBuf.method_43827(class_2540::readInt);
      this.freezeTime = (Boolean)friendlyByteBuf.method_43827(class_2540::readBoolean);
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_44116(this.world);
      friendlyByteBuf.method_43826(this.time, class_2540::method_53002);
      friendlyByteBuf.method_43826(this.freezeTime, class_2540::method_52964);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.WORLD_TIME)) {
         if (this.time != null || this.freezeTime != null) {
            try {
               class_3218 level = server.method_3847(this.world);
               if (level != null) {
                  if (this.time != null) {
                     level.method_29199(this.time.intValue());
                  }

                  if (this.freezeTime != null) {
                     ((class_4310)level.method_8450().method_20746(class_1928.field_19396)).method_20758(!this.freezeTime, server);
                  }
               }
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundSetTime::new);
   }
}
