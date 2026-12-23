package com.mrcrayfish.furniture.refurbished;

import com.mrcrayfish.framework.api.FrameworkAPI;
import com.mrcrayfish.framework.api.event.PlayerEvents;
import com.mrcrayfish.framework.api.event.TickEvents;
import com.mrcrayfish.framework.event.IPlayerEvent.LoggedOut;
import com.mrcrayfish.framework.event.ITickEvent.EndPlayer;
import com.mrcrayfish.framework.event.ITickEvent.StartServer;
import com.mrcrayfish.furniture.refurbished.block.DoorMatBlock;
import com.mrcrayfish.furniture.refurbished.block.FryingPanBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.CuttingBoardBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.FryingPanBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.GrillBlockEntity;
import com.mrcrayfish.furniture.refurbished.computer.Computer;
import com.mrcrayfish.furniture.refurbished.computer.IService;
import com.mrcrayfish.furniture.refurbished.computer.app.CoinMiner;
import com.mrcrayfish.furniture.refurbished.computer.app.HomeControl;
import com.mrcrayfish.furniture.refurbished.computer.app.Marketplace;
import com.mrcrayfish.furniture.refurbished.computer.app.PaddleBall;
import com.mrcrayfish.furniture.refurbished.core.ModBlocks;
import com.mrcrayfish.furniture.refurbished.core.ModDataComponents;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.electricity.LinkManager;
import com.mrcrayfish.furniture.refurbished.entity.Seat;
import com.mrcrayfish.furniture.refurbished.image.PaletteImage;
import com.mrcrayfish.furniture.refurbished.item.PackageItem;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryService;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageToolAnimation;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Containers;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.phys.Vec3;

public class Bootstrap {
   public static void init() {
      Network.init();
      registerDispenserBehaviours();
      registerCauldronBehaviours();
      registerFrameworkEvents();
      FrameworkAPI.registerSyncedDataKey(Seat.LOCK_YAW);
      Computer computer = Computer.get();
      computer.installProgram(Utils.resource("paddle_ball"), PaddleBall::new);
      computer.installProgram(Utils.resource("home_control"), HomeControl::new);
      computer.installProgram(Utils.resource("marketplace"), Marketplace::new);
      computer.installProgram(Utils.resource("coin_miner"), CoinMiner::new);
      computer.installService(PaddleBall.SERVICE);
   }

   private static void registerFrameworkEvents() {
      TickEvents.START_SERVER.register((StartServer)server -> {
         DeliveryService.get(server).ifPresent(DeliveryService::serverTick);
         Computer.get().getServices().forEach(IService::tick);
      });
      TickEvents.END_PLAYER.register((EndPlayer)player -> {
         MinecraftServer server = player.getServer();
         if (server != null) {
            LinkManager.get(server).ifPresent(manager -> manager.onPlayerTick(player));
         }
      });
      PlayerEvents.LOGGED_OUT.register((LoggedOut)player -> {
         MinecraftServer server = player.getServer();
         if (server != null) {
            LinkManager.get(server).ifPresent(manager -> manager.onPlayerLoggedOut(player));
         }
      });
   }

   private static void registerDispenserBehaviours() {
      DispenserBlock.registerBehavior(
         ModItems.SPATULA::get,
         (source, stack) -> {
            Direction direction = (Direction)source.state().getValue(DispenserBlock.FACING);
            BlockPos pos = source.pos().relative(direction).below();
            if (source.level().getBlockEntity(pos) instanceof GrillBlockEntity grill && grill.flipItems()) {
               FryingPanBlock.playSpatulaScoopSound(source.level(), pos.above(), 0.0);
               Network.getPlay().sendToTrackingBlockEntity(() -> grill, new MessageToolAnimation(MessageToolAnimation.Tool.SPATULA, source.pos(), direction));
               return stack;
            } else {
               pos = source.pos().relative(direction);
               if (source.level().getBlockEntity(pos) instanceof FryingPanBlockEntity fryingPan && fryingPan.isFlippingNeeded()) {
                  fryingPan.flipItem();
                  FryingPanBlock.playSpatulaScoopSound(source.level(), pos, 0.1875);
                  Network.getPlay()
                     .sendToTrackingBlockEntity(() -> fryingPan, new MessageToolAnimation(MessageToolAnimation.Tool.SPATULA, source.pos(), direction));
                  return stack;
               } else {
                  return stack;
               }
            }
         }
      );
      DispenserBlock.registerBehavior(ModItems.KNIFE::get, (source, stack) -> {
         Direction direction = (Direction)source.state().getValue(DispenserBlock.FACING);
         BlockPos pos = source.pos().relative(direction);
         if (source.level().getBlockEntity(pos) instanceof CuttingBoardBlockEntity cuttingBoard && cuttingBoard.sliceItem(source.level(), false)) {
            stack.hurtAndBreak(1, source.level(), null, item -> stack.setCount(0));
            Network.getPlay().sendToTrackingBlockEntity(() -> cuttingBoard, new MessageToolAnimation(MessageToolAnimation.Tool.KNIFE, source.pos(), direction));
         }

         return stack;
      });
      DispenserBlock.registerBehavior(ModItems.PACKAGE::get, (source, stack) -> {
         Direction direction = (Direction)source.state().getValue(DispenserBlock.FACING);
         Vec3 pos = source.pos().relative(direction).getCenter();
         PackageItem.getPackagedItems(stack).stream().forEach(s -> Containers.dropItemStack(source.level(), pos.x, pos.y, pos.z, s));
         return ItemStack.EMPTY;
      });
   }

   private static void registerCauldronBehaviours() {
      CauldronInteraction.WATER.map().put(((DoorMatBlock)ModBlocks.DOOR_MAT.get()).asItem(), (state, level, pos, player, hand, stack) -> {
         Block block = Block.byItem(stack.getItem());
         if (block == ModBlocks.DOOR_MAT.get()) {
            PaletteImage image = (PaletteImage)stack.get((DataComponentType)ModDataComponents.PALETTE_IMAGE.get());
            if (image != null) {
               if (!level.isClientSide()) {
                  ItemStack copy = stack.copyWithCount(1);
                  copy.remove((DataComponentType)ModDataComponents.PALETTE_IMAGE.get());
                  stack.shrink(1);
                  if (stack.isEmpty()) {
                     player.setItemInHand(hand, copy);
                  } else if (player.addItem(copy)) {
                     player.inventoryMenu.sendAllDataToRemote();
                  } else {
                     player.drop(copy, false);
                  }

                  LayeredCauldronBlock.lowerFillLevel(state, level, pos);
               }

               return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }
         }

         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      });
   }
}
