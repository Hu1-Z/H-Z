package noppes.npcs.api.wrapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.IContainer;
import noppes.npcs.api.INbt;
import noppes.npcs.api.IPos;
import noppes.npcs.api.IWorld;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.block.IBlock;
import noppes.npcs.api.entity.data.IData;
import noppes.npcs.blocks.BlockScripted;
import noppes.npcs.blocks.BlockScriptedDoor;
import noppes.npcs.blocks.tiles.TileNpcEntity;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.IEntityPersistentData;
import noppes.npcs.mixin.EntityIMixin;
import noppes.npcs.shared.common.util.LRUHashMap;

public class BlockWrapper implements IBlock {
   private static final Map<String, BlockWrapper> blockCache = new LRUHashMap<>(400);
   protected final IWorld level;
   protected final Block block;
   protected final BlockPos pos;
   protected final BlockPosWrapper bPos;
   protected BlockEntity tile;
   protected TileNpcEntity storage;
   private final IData tempdata = new IData() {
      @Override
      public void remove(String key) {
         if (BlockWrapper.this.storage != null) {
            BlockWrapper.this.storage.tempData.remove(key);
         }
      }

      @Override
      public void put(String key, Object value) {
         if (BlockWrapper.this.storage != null) {
            BlockWrapper.this.storage.tempData.put(key, value);
         }
      }

      @Override
      public boolean has(String key) {
         return BlockWrapper.this.storage == null ? false : BlockWrapper.this.storage.tempData.containsKey(key);
      }

      @Override
      public Object get(String key) {
         return BlockWrapper.this.storage == null ? null : BlockWrapper.this.storage.tempData.get(key);
      }

      @Override
      public void clear() {
         if (BlockWrapper.this.storage != null) {
            BlockWrapper.this.storage.tempData.clear();
         }
      }

      @Override
      public String[] getKeys() {
         return BlockWrapper.this.storage.tempData.keySet().toArray(new String[BlockWrapper.this.storage.tempData.size()]);
      }
   };
   private final IData storeddata = new IData() {
      @Override
      public void put(String key, Object value) {
         CompoundTag compound = this.getNBT();
         if (compound != null) {
            if (value instanceof Number) {
               compound.putDouble(key, ((Number)value).doubleValue());
            } else if (value instanceof String) {
               compound.putString(key, (String)value);
            }
         }
      }

      @Override
      public Object get(String key) {
         CompoundTag compound = this.getNBT();
         if (compound == null) {
            return null;
         }

         if (!compound.contains(key)) {
            return null;
         }

         Tag base = compound.get(key);
         return base instanceof NumericTag ? ((NumericTag)base).getAsDouble() : base.getAsString();
      }

      @Override
      public void remove(String key) {
         CompoundTag compound = this.getNBT();
         if (compound != null) {
            compound.remove(key);
         }
      }

      @Override
      public boolean has(String key) {
         CompoundTag compound = this.getNBT();
         return compound == null ? false : compound.contains(key);
      }

      @Override
      public void clear() {
         if (BlockWrapper.this.tile != null) {
            ((IEntityPersistentData)BlockWrapper.this.tile).getPersistentData().put("CustomNPCsData", new CompoundTag());
         }
      }

      private CompoundTag getNBT() {
         if (BlockWrapper.this.tile == null) {
            return null;
         }

         CompoundTag compound = ((IEntityPersistentData)BlockWrapper.this.tile).getPersistentData().getCompound("CustomNPCsData");
         if (compound.isEmpty() && !((IEntityPersistentData)BlockWrapper.this.tile).getPersistentData().contains("CustomNPCsData")) {
            ((IEntityPersistentData)BlockWrapper.this.tile).getPersistentData().put("CustomNPCsData", compound);
         }

         return compound;
      }

      @Override
      public String[] getKeys() {
         CompoundTag compound = this.getNBT();
         return compound == null ? new String[0] : compound.getAllKeys().toArray(new String[compound.getAllKeys().size()]);
      }
   };

   protected BlockWrapper(Level level, Block block, BlockPos pos) {
      this.level = NpcAPI.Instance().getIWorld((ServerLevel)level);
      this.block = block;
      this.pos = pos;
      this.bPos = new BlockPosWrapper(pos);
      this.setTile(level.getBlockEntity(pos));
   }

   @Override
   public int getX() {
      return this.pos.getX();
   }

   @Override
   public int getY() {
      return this.pos.getY();
   }

   @Override
   public int getZ() {
      return this.pos.getZ();
   }

   @Override
   public IPos getPos() {
      return this.bPos;
   }

   @Override
   public Object getProperty(String name) {
      BlockState state = this.getMCBlockState();

      for (Property p : state.getProperties()) {
         if (p.getName().equalsIgnoreCase(name)) {
            return state.getValue(p);
         }
      }

      throw new CustomNPCsException("Unknown property: " + name);
   }

   @Override
   public void setProperty(String name, Object val) {
      if (!(val instanceof Comparable)) {
         throw new CustomNPCsException("Not a valid property value: " + val);
      }

      BlockState state = this.getMCBlockState();

      for (Property<? extends Comparable<?>> p : state.getProperties()) {
         if (p.getName().equalsIgnoreCase(name)) {
            this.setPropertyValue(state, p, (Comparable<?>)val);
            return;
         }
      }

      throw new CustomNPCsException("Unknown property: " + name);
   }

   private <T extends Comparable<T>> void setPropertyValue(BlockState state, Property<T> p, Comparable<?> c) {
      this.level.getMCLevel().setBlock(this.pos, (BlockState)state.setValue(p, (Comparable)p.getValueClass().cast(c)), 3);
   }

   @Override
   public String[] getProperties() {
      Collection<Property<?>> props = this.getMCBlockState().getProperties();
      List<String> list = new ArrayList<>();

      for (Property prop : props) {
         list.add(prop.getName());
      }

      return list.toArray(new String[list.size()]);
   }

   @Override
   public void remove() {
      this.level.getMCLevel().removeBlock(this.pos, false);
   }

   @Override
   public boolean isRemoved() {
      BlockState state = this.level.getMCLevel().getBlockState(this.pos);
      return state == null ? true : state.getBlock() != this.block;
   }

   @Override
   public boolean isAir() {
      return this.level.getMCLevel().getBlockState(this.pos).isAir();
   }

   public BlockWrapper setBlock(String name) {
      Block block = (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.tryParse(name));
      if (block == null) {
         return this;
      }

      this.level.getMCLevel().setBlock(this.pos, block.defaultBlockState(), 2);
      return new BlockWrapper(this.level.getMCLevel(), block, this.pos);
   }

   public BlockWrapper setBlock(IBlock block) {
      this.level.getMCLevel().setBlock(this.pos, block.getMCBlock().defaultBlockState(), 2);
      return new BlockWrapper(this.level.getMCLevel(), block.getMCBlock(), this.pos);
   }

   @Override
   public boolean isContainer() {
      return this.tile != null && this.tile instanceof Container ? ((Container)this.tile).getContainerSize() > 0 : false;
   }

   @Override
   public IContainer getContainer() {
      if (!this.isContainer()) {
         throw new CustomNPCsException("This block is not a container");
      } else {
         return NpcAPI.Instance().getIContainer((Container)this.tile);
      }
   }

   @Override
   public IData getTempdata() {
      return this.tempdata;
   }

   @Override
   public IData getStoreddata() {
      return this.storeddata;
   }

   @Override
   public String getName() {
      return BuiltInRegistries.BLOCK.getKey(this.block).toString();
   }

   @Override
   public String getDisplayName() {
      return this.tile != null && this.tile instanceof Nameable ? ((Nameable)this.tile).getDisplayName().getString() : this.getName();
   }

   @Override
   public IWorld getWorld() {
      return this.level;
   }

   @Override
   public Block getMCBlock() {
      return this.block;
   }

   @Deprecated
   public static IBlock createNew(Level level, BlockPos pos, BlockState state) {
      Block block = state.getBlock();
      String key = state.toString() + pos.toString();
      BlockWrapper b = blockCache.get(key);
      if (b != null) {
         b.setTile(level.getBlockEntity(pos));
         return b;
      }

      if (block instanceof BlockScripted) {
         b = new BlockScriptedWrapper(level, block, pos);
      } else if (block instanceof BlockScriptedDoor) {
         b = new BlockScriptedDoorWrapper(level, block, pos);
      } else {
         b = new BlockWrapper(level, block, pos);
      }

      blockCache.put(key, b);
      return b;
   }

   public static void clearCache() {
      blockCache.clear();
   }

   @Override
   public boolean hasTileEntity() {
      return this.tile != null;
   }

   protected void setTile(BlockEntity tile) {
      this.tile = tile;
      if (tile instanceof TileNpcEntity) {
         this.storage = (TileNpcEntity)tile;
      }
   }

   @Override
   public INbt getBlockEntityNBT() {
      CompoundTag compound = this.tile.saveWithoutMetadata(this.tile.getLevel().registryAccess());
      return NpcAPI.Instance().getINbt(compound);
   }

   @Override
   public void setTileEntityNBT(INbt nbt) {
      this.tile.loadWithComponents(nbt.getMCNBT(), this.tile.getLevel().registryAccess());
      this.tile.setChanged();
      BlockState state = this.level.getMCLevel().getBlockState(this.pos);
      this.level.getMCLevel().sendBlockUpdated(this.pos, state, state, 3);
   }

   @Override
   public BlockEntity getMCTileEntity() {
      return this.tile;
   }

   @Override
   public BlockState getMCBlockState() {
      return this.level.getMCLevel().getBlockState(this.pos);
   }

   @Override
   public void blockEvent(int type, int data) {
      this.level.getMCLevel().blockEvent(this.pos, this.getMCBlock(), type, data);
   }

   @Override
   public void interact(int side) {
      Player player = EntityNPCInterface.GenericPlayer;
      Level w = this.level.getMCLevel();
      ((EntityIMixin)player).setLevel(w);
      player.setPos(this.pos.getX(), this.pos.getY(), this.pos.getZ());
      this.getMCBlockState()
         .useWithoutItem(w, EntityNPCInterface.CommandPlayer, new BlockHitResult(Vec3.ZERO, Direction.from3DDataValue(side), this.pos, true));
   }
}
