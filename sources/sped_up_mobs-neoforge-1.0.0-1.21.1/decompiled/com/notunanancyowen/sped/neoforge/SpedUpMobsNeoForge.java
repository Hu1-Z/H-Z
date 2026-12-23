package com.notunanancyowen.sped.neoforge;

import com.notunanancyowen.sped.SpedUpMobs;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameRules.Category;
import net.minecraft.world.level.GameRules.IntegerValue;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod("sped_up_mobs")
public final class SpedUpMobsNeoForge {
   public SpedUpMobsNeoForge(IEventBus modBus) {
      SpedUpMobs.init();
      modBus.addListener(this::registerGamerules);
   }

   private void registerGamerules(FMLCommonSetupEvent event) {
      SpedUpMobs.MOB_AI_SPEED = GameRules.register("mobAItickRateMultiplier", Category.MOBS, IntegerValue.create(1));
      SpedUpMobs.MOB_MOVE_SPEED = GameRules.register("mobMoveSpeedMultiplier", Category.MOBS, IntegerValue.create(1));
      SpedUpMobs.MOB_ACTION_SPEED = GameRules.register("mobActionSpeedMultiplier", Category.MOBS, IntegerValue.create(1));
   }
}
