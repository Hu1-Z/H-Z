package com.moulberry.axiom.world_properties;

import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.hooks.ServerLevelExt;
import com.moulberry.axiom.packets.AxiomClientboundSetWorldProperty;
import com.moulberry.axiom.world_properties.server.ServerWorldPropertiesRegistry;
import com.moulberry.axiom.world_properties.server.ServerWorldProperty;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_1928.class_4310;
import net.minecraft.class_1928.class_4313;
import net.minecraft.class_1928.class_4314;
import net.minecraft.class_1928.class_5198;
import net.minecraft.server.MinecraftServer;

public class AxiomGameRules {
   public static class_4313<class_4310> RULE_DOBLOCKDROPS;
   public static class_4313<class_4310> RULE_DOBLOCKGRAVITY;
   public static class_4313<class_4310> RULE_DOTRAMPLEFARMLAND;
   public static class_4313<class_4310> RULE_PLAYERINVULNERABILITY;

   public static void register() {
      class_4314<class_4310> doBlockDrops = GameRuleFactory.createBooleanRule(true, (minecraftServer, booleanValue) -> {
         if (minecraftServer != null) {
            setBoolean(minecraftServer, DefaultServerWorldProperties.BLOCK_DROPS, booleanValue.method_20753());
         }
      });
      RULE_DOBLOCKDROPS = GameRuleRegistry.register("axiomDoBlockDrops", class_5198.field_24097, doBlockDrops);
      class_4314<class_4310> doBlockGravity = GameRuleFactory.createBooleanRule(true, (minecraftServer, booleanValue) -> {
         if (minecraftServer != null) {
            setBoolean(minecraftServer, DefaultServerWorldProperties.BLOCK_GRAVITY, booleanValue.method_20753());
         }
      });
      RULE_DOBLOCKGRAVITY = GameRuleRegistry.register("axiomDoBlockGravity", class_5198.field_24098, doBlockGravity);
      class_4314<class_4310> doTrampleFarmland = GameRuleFactory.createBooleanRule(true, (minecraftServer, booleanValue) -> {
         if (minecraftServer != null) {
            setBoolean(minecraftServer, DefaultServerWorldProperties.TRAMPLE_FARMLAND, booleanValue.method_20753());
         }
      });
      RULE_DOTRAMPLEFARMLAND = GameRuleRegistry.register("axiomDoTrampleFarmland", class_5198.field_24098, doTrampleFarmland);
      class_4314<class_4310> playerInvulnerability = GameRuleFactory.createBooleanRule(false, (minecraftServer, booleanValue) -> {
         if (minecraftServer != null) {
            setBoolean(minecraftServer, DefaultServerWorldProperties.PLAYER_INVULNERABILITY, booleanValue.method_20753());
         }
      });
      RULE_PLAYERINVULNERABILITY = GameRuleRegistry.register("axiomPlayerInvulnerability", class_5198.field_24094, playerInvulnerability);
   }

   private static void setBoolean(MinecraftServer minecraftServer, class_2960 resourceLocation, boolean value) {
      for (class_3218 level : minecraftServer.method_3738()) {
         ServerWorldPropertiesRegistry propertiesRegistry = ((ServerLevelExt)level).axiom$getWorldProperties();
         ServerWorldProperty<?> property = propertiesRegistry.propertyMap.get(resourceLocation);
         ((ServerWorldProperty<Boolean>)property).setValue(value);
      }

      AxiomClientboundSetWorldProperty packet = new AxiomClientboundSetWorldProperty(
         resourceLocation, WorldPropertyDataType.BOOLEAN.getTypeId(), WorldPropertyDataType.BOOLEAN.serialize(value)
      );

      for (class_3222 player : minecraftServer.method_3760().method_14571()) {
         if (AxiomServer.canUseAxiom(player)) {
            packet.send(player);
         }
      }
   }
}
