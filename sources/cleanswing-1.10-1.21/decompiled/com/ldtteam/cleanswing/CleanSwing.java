package com.ldtteam.cleanswing;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;

@Mod("cleanswing")
public class CleanSwing {
   public static final TagKey<Block> ignore_block = BlockTags.create(ResourceLocation.fromNamespaceAndPath("cleanswing", "ignore_block"));

   public CleanSwing() {
      NeoForge.EVENT_BUS.register(this.getClass());
   }

   @SubscribeEvent
   public static void onBlock(LeftClickBlock event) {
      if (event.getLevel().getBlockState(event.getPos()).getCollisionShape(event.getLevel(), event.getPos()).isEmpty()
         && event.getEntity() != null
         && !(event.getEntity() instanceof FakePlayer)) {
         BlockState state = event.getLevel().getBlockState(event.getPos());
         if (state.is(ignore_block)) {
            return;
         }

         VoxelShape interactionShape = state.getShape(event.getLevel(), event.getPos());
         if (interactionShape.isEmpty()) {
            return;
         }

         List<Entity> entities = event.getLevel().getEntities(null, interactionShape.bounds().move(event.getPos()));
         if (!entities.isEmpty()) {
            boolean foundEntity = false;
            boolean sweepin = event.getItemStack().canPerformAction(ItemAbilities.SWORD_SWEEP);

            for (Entity entity : entities) {
               if (entity instanceof LivingEntity
                  && entity.isAttackable()
                  && !entity.getUUID().equals(event.getEntity().getUUID())
                  && !(entity instanceof OwnableEntity ownableEntity && ownableEntity.getOwner() == event.getEntity())
                  && !(entity instanceof Villager)) {
                  if (event.getLevel().isClientSide()) {
                     Minecraft.getInstance().gameMode.attack(event.getEntity(), entity);
                  }

                  foundEntity = true;
                  if (!sweepin) {
                     break;
                  }
               }
            }

            if (foundEntity) {
               event.setCanceled(true);
               event.getEntity().swing(InteractionHand.MAIN_HAND);
            }
         }
      }
   }
}
