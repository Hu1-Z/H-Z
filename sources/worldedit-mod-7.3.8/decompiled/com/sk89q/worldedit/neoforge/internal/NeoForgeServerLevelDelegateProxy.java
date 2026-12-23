package com.sk89q.worldedit.neoforge.internal;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.MaxChangedBlocksException;
import com.sk89q.worldedit.entity.BaseEntity;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldedit.world.block.BlockTypes;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class NeoForgeServerLevelDelegateProxy implements InvocationHandler {
   private final EditSession editSession;
   private final ServerLevel serverLevel;

   private NeoForgeServerLevelDelegateProxy(EditSession editSession, ServerLevel serverLevel) {
      this.editSession = editSession;
      this.serverLevel = serverLevel;
   }

   public static WorldGenLevel newInstance(EditSession editSession, ServerLevel serverLevel) {
      return (WorldGenLevel)Proxy.newProxyInstance(
         serverLevel.getClass().getClassLoader(), serverLevel.getClass().getInterfaces(), new NeoForgeServerLevelDelegateProxy(editSession, serverLevel)
      );
   }

   @Nullable
   private BlockEntity getBlockEntity(BlockPos blockPos) {
      BlockEntity tileEntity = this.serverLevel.getChunkAt(blockPos).getBlockEntity(blockPos);
      if (tileEntity == null) {
         return null;
      }

      BlockEntity newEntity = tileEntity.getType().create(blockPos, this.getBlockState(blockPos));
      newEntity.loadWithComponents(
         NBTConverter.toNative(this.editSession.getFullBlock(NeoForgeAdapter.adapt(blockPos)).getNbtReference().getValue()), this.serverLevel.registryAccess()
      );
      return newEntity;
   }

   private BlockState getBlockState(BlockPos blockPos) {
      return NeoForgeAdapter.adapt(this.editSession.getBlock(NeoForgeAdapter.adapt(blockPos)));
   }

   private boolean setBlock(BlockPos blockPos, BlockState blockState) {
      try {
         return this.editSession.setBlock(NeoForgeAdapter.adapt(blockPos), NeoForgeAdapter.adapt(blockState));
      } catch (MaxChangedBlocksException e) {
         throw new RuntimeException(e);
      }
   }

   private boolean removeBlock(BlockPos blockPos, boolean bl) {
      try {
         return this.editSession.setBlock(NeoForgeAdapter.adapt(blockPos), BlockTypes.AIR.getDefaultState());
      } catch (MaxChangedBlocksException e) {
         throw new RuntimeException(e);
      }
   }

   private boolean addEntity(Entity entity) {
      Vector3 pos = NeoForgeAdapter.adapt(entity.getPosition(0.0F));
      Location location = new Location(NeoForgeAdapter.adapt(this.serverLevel), pos.x(), pos.y(), pos.z());
      BaseEntity baseEntity = new NeoForgeEntity(entity).getState();
      return this.editSession.createEntity(location, baseEntity) != null;
   }

   @Override
   public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
      switch (method.getName()) {
         case "getBlockState":
         case "m_8055_":
            if (args.length == 1 && args[0] instanceof BlockPos blockPos) {
               return this.getBlockState(blockPos);
            }
            break;
         case "getBlockEntity":
         case "m_7702_":
            if (args.length == 1 && args[0] instanceof BlockPos blockPos) {
               return this.getBlockEntity(blockPos);
            }
            break;
         case "setBlock":
         case "m_7731_":
            if (args.length >= 2 && args[0] instanceof BlockPos blockPos && args[1] instanceof BlockState blockState) {
               return this.setBlock(blockPos, blockState);
            }
            break;
         case "removeBlock":
         case "destroyBlock":
         case "m_7471_":
         case "m_7740_":
            if (args.length >= 2 && args[0] instanceof BlockPos blockPos && args[1] instanceof Boolean bl) {
               return this.removeBlock(blockPos, bl);
            }
            break;
         case "addEntity":
         case "m_8872_":
         case "addFreshEntityWithPassengers":
         case "m_47205_":
            if (args.length >= 1 && args[0] instanceof Entity entity) {
               return this.addEntity(entity);
            }
      }

      return method.invoke(this.serverLevel, args);
   }
}
