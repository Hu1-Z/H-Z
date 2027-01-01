package dev.hz.undead;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

final class TrophyDrops {
    private TrophyDrops(){}
    static void drop(LivingDropsEvent event){
        if(event.isCanceled()||!ModList.get().isLoaded("hzitems"))return;
        if(!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel level))return;
        if(!(event.getSource().getEntity() instanceof ServerPlayer)||!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        var trophy=ZombieVariant.is(mob)?TrophyRules.INFECTED:mob instanceof NightStalker?TrophyRules.STALKER:TrophyRules.mutant(EliteCombat.role(mob));
        if(trophy==null||!trophy.drops(level.random.nextInt(100)))return;
        var item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("hzitems",trophy.itemId()));
        if(item==Items.AIR)return;
        var drop=new ItemEntity(level,mob.getX(),mob.getY(),mob.getZ(),new ItemStack(item));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }
}
