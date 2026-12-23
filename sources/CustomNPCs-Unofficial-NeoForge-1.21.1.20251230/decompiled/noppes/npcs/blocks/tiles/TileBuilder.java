package noppes.npcs.blocks.tiles;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.CustomBlocks;
import noppes.npcs.NBTTags;
import noppes.npcs.controllers.SchematicController;
import noppes.npcs.controllers.data.Availability;
import noppes.npcs.controllers.data.BlockData;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.JobBuilder;
import noppes.npcs.schematics.SchematicWrapper;

public class TileBuilder extends BlockEntity {
   private SchematicWrapper schematic = null;
   public int rotation = 0;
   public int yOffest = 0;
   public boolean enabled = false;
   public boolean started = false;
   public boolean finished = false;
   public Availability availability = new Availability();
   private Stack<Integer> positions = new Stack<>();
   private Stack<Integer> positionsSecond = new Stack<>();
   public static BlockPos DrawPos = null;
   public static boolean Compiled = false;
   private int ticks = 20;

   public TileBuilder(BlockPos pos, BlockState state) {
      super(CustomBlocks.tile_builder, pos, state);
   }

   protected void loadAdditional(CompoundTag compound, Provider registries) {
      super.loadAdditional(compound, registries);
      if (compound.contains("SchematicName")) {
         this.schematic = SchematicController.Instance.load(compound.getString("SchematicName"));
      }

      Stack<Integer> positions = new Stack<>();
      positions.addAll(NBTTags.getIntegerList(compound.getList("Positions", 10)));
      this.positions = positions;
      positions = new Stack<>();
      positions.addAll(NBTTags.getIntegerList(compound.getList("PositionsSecond", 10)));
      this.positionsSecond = positions;
      this.readPartNBT(compound);
   }

   protected void saveAdditional(CompoundTag compound, Provider registries) {
      super.saveAdditional(compound, registries);
      if (this.schematic != null) {
         compound.putString("SchematicName", this.schematic.schema.getName());
      }

      compound.put("Positions", NBTTags.nbtIntegerCollection(new ArrayList<>(this.positions)));
      compound.put("PositionsSecond", NBTTags.nbtIntegerCollection(new ArrayList<>(this.positionsSecond)));
      this.writePartNBT(compound);
   }

   public void readPartNBT(CompoundTag compound) {
      this.rotation = compound.getInt("Rotation");
      this.yOffest = compound.getInt("YOffset");
      this.enabled = compound.getBoolean("Enabled");
      this.started = compound.getBoolean("Started");
      this.finished = compound.getBoolean("Finished");
      this.availability.load(this.level.registryAccess(), compound.getCompound("Availability"));
   }

   public CompoundTag writePartNBT(CompoundTag compound) {
      compound.putInt("Rotation", this.rotation);
      compound.putInt("YOffset", this.yOffest);
      compound.putBoolean("Enabled", this.enabled);
      compound.putBoolean("Started", this.started);
      compound.putBoolean("Finished", this.finished);
      compound.put("Availability", this.availability.save(this.level.registryAccess(), new CompoundTag()));
      return compound;
   }

   @OnlyIn(Dist.CLIENT)
   public void setDrawSchematic(SchematicWrapper schematics) {
      this.schematic = schematics;
   }

   public void setSchematic(SchematicWrapper schematics) {
      this.schematic = schematics;
      if (schematics == null) {
         this.positions.clear();
         this.positionsSecond.clear();
      } else {
         Stack<Integer> positions = new Stack<>();

         for (int y = 0; y < schematics.schema.getHeight(); y++) {
            for (int z = 0; z < schematics.schema.getLength() / 2; z++) {
               for (int x = 0; x < schematics.schema.getWidth() / 2; x++) {
                  positions.add(0, this.xyzToIndex(x, y, z));
               }
            }

            for (int z = 0; z < schematics.schema.getLength() / 2; z++) {
               for (int x = schematics.schema.getWidth() / 2; x < schematics.schema.getWidth(); x++) {
                  positions.add(0, this.xyzToIndex(x, y, z));
               }
            }

            for (int z = schematics.schema.getLength() / 2; z < schematics.schema.getLength(); z++) {
               for (int x = 0; x < schematics.schema.getWidth() / 2; x++) {
                  positions.add(0, this.xyzToIndex(x, y, z));
               }
            }

            for (int z = schematics.schema.getLength() / 2; z < schematics.schema.getLength(); z++) {
               for (int x = schematics.schema.getWidth() / 2; x < schematics.schema.getWidth(); x++) {
                  positions.add(0, this.xyzToIndex(x, y, z));
               }
            }
         }

         this.positions = positions;
         this.positionsSecond.clear();
      }
   }

   public int xyzToIndex(int x, int y, int z) {
      return (y * this.schematic.schema.getLength() + z) * this.schematic.schema.getWidth() + x;
   }

   public SchematicWrapper getSchematic() {
      return this.schematic;
   }

   public boolean hasSchematic() {
      return this.schematic != null;
   }

   public static void tick(Level level, BlockPos pos, BlockState state, TileBuilder tile) {
      if (!level.isClientSide && tile.hasSchematic() && !tile.finished) {
         tile.ticks--;
         if (tile.ticks <= 0) {
            tile.ticks = 200;
            if (tile.positions.isEmpty() && tile.positionsSecond.isEmpty()) {
               tile.finished = true;
            } else {
               if (!tile.started) {
                  for (Player player : tile.getPlayerList()) {
                     if (tile.availability.isAvailable(player)) {
                        tile.started = true;
                        break;
                     }
                  }

                  if (!tile.started) {
                     return;
                  }
               }

               for (EntityNPCInterface npc : level.getEntitiesOfClass(
                  EntityNPCInterface.class, new AABB(pos.getCenter(), pos.getCenter()).inflate(32.0, 32.0, 32.0)
               )) {
                  if (npc.job.getType() == 10) {
                     JobBuilder job = (JobBuilder)npc.job;
                     if (job.build == null) {
                        job.build = tile;
                     }
                  }
               }
            }
         }
      }
   }

   private List<Player> getPlayerList() {
      return this.level
         .getEntitiesOfClass(
            Player.class,
            new AABB(
                  this.worldPosition.getX(),
                  this.worldPosition.getY(),
                  this.worldPosition.getZ(),
                  this.worldPosition.getX() + 1,
                  this.worldPosition.getY() + 1,
                  this.worldPosition.getZ() + 1
               )
               .inflate(10.0, 10.0, 10.0)
         );
   }

   public Stack<BlockData> getBlock() {
      if (this.enabled && !this.finished && this.hasSchematic()) {
         boolean bo = this.positions.isEmpty();
         Stack<BlockData> list = new Stack<>();
         int size = this.schematic.schema.getWidth() * this.schematic.schema.getLength() / 4;
         if (size > 30) {
            size = 30;
         }

         for (int i = 0; i < size; i++) {
            if (this.positions.isEmpty() && !bo || this.positionsSecond.isEmpty() && bo) {
               return list;
            }

            int pos = bo ? this.positionsSecond.pop() : this.positions.pop();
            if (pos < this.schematic.size) {
               int x = pos % this.schematic.schema.getWidth();
               int z = (pos - x) / this.schematic.schema.getWidth() % this.schematic.schema.getLength();
               int y = ((pos - x) / this.schematic.schema.getWidth() - z) / this.schematic.schema.getLength();
               BlockState state = this.schematic.schema.getBlockState(x, y, z);
               if (!state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) && !bo && state.getBlock() != Blocks.AIR) {
                  this.positionsSecond.add(0, pos);
               } else {
                  BlockPos blockPos = this.getBlockPos().offset(1, this.yOffest, 1).offset(this.schematic.rotatePos(x, y, z, this.rotation));
                  BlockState original = this.level.getBlockState(blockPos);
                  if (Block.getId(state) != Block.getId(original)) {
                     state = this.schematic.rotationState(state, this.rotation);
                     CompoundTag tile = null;
                     if (state.getBlock() instanceof EntityBlock) {
                        tile = this.schematic.getBlockEntity(x, y, z, blockPos);
                     }

                     list.add(0, new BlockData(blockPos, state, tile));
                  }
               }
            }
         }

         return list;
      } else {
         return null;
      }
   }

   public static void SetDrawPos(BlockPos pos) {
      DrawPos = pos;
      Compiled = false;
   }
}
