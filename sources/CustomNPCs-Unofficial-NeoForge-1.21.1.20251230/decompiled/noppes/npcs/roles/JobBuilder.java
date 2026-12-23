package noppes.npcs.roles;

import java.util.Stack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.entity.data.role.IJobBuilder;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.blocks.tiles.TileBuilder;
import noppes.npcs.controllers.data.BlockData;
import noppes.npcs.entity.EntityNPCInterface;

public class JobBuilder extends JobInterface implements IJobBuilder {
   public TileBuilder build = null;
   private BlockPos possibleBuildPos = null;
   private Stack<BlockData> placingList = null;
   private BlockData placing = null;
   private int tryTicks = 0;
   private int ticks = 0;

   public JobBuilder(EntityNPCInterface npc) {
      super(npc);
      this.overrideMainHand = true;
   }

   @Override
   public CompoundTag save(CompoundTag compound) {
      if (this.build != null) {
         compound.putInt("BuildX", this.build.getBlockPos().getX());
         compound.putInt("BuildY", this.build.getBlockPos().getY());
         compound.putInt("BuildZ", this.build.getBlockPos().getZ());
         if (this.placingList != null && !this.placingList.isEmpty()) {
            ListTag list = new ListTag();

            for (BlockData data : this.placingList) {
               list.add(data.getNBT());
            }

            if (this.placing != null) {
               list.add(this.placing.getNBT());
            }

            compound.put("Placing", list);
         }
      }

      return compound;
   }

   @Override
   public void load(CompoundTag compound) {
      if (compound.contains("BuildX")) {
         this.possibleBuildPos = new BlockPos(compound.getInt("BuildX"), compound.getInt("BuildY"), compound.getInt("BuildZ"));
      }

      if (this.possibleBuildPos != null && compound.contains("Placing")) {
         Stack<BlockData> placing = new Stack<>();
         ListTag list = compound.getList("Placing", 10);

         for (int i = 0; i < list.size(); i++) {
            BlockData data = BlockData.getData(list.getCompound(i));
            if (data != null) {
               placing.add(data);
            }
         }

         this.placingList = placing;
      }

      this.npc.ais.doorInteract = 1;
   }

   @Override
   public IItemStack getMainhand() {
      String name = this.npc.getJobData();
      ItemStack item = this.stringToItem(name);
      return item.isEmpty() ? this.npc.inventory.weapons.get(0) : NpcAPI.Instance().getIItemStack(item);
   }

   @Override
   public boolean aiShouldExecute() {
      if (this.possibleBuildPos != null) {
         BlockEntity tile = this.npc.level().getBlockEntity(this.possibleBuildPos);
         if (tile instanceof TileBuilder) {
            this.build = (TileBuilder)tile;
         } else {
            this.placingList.clear();
         }

         this.possibleBuildPos = null;
      }

      return this.build != null;
   }

   @Override
   public void aiUpdateTask() {
      if ((!this.build.finished || this.placingList != null) && this.build.enabled && !this.build.isRemoved()) {
         if (this.ticks++ >= 10) {
            this.ticks = 0;
            if ((this.placingList == null || this.placingList.isEmpty()) && this.placing == null) {
               this.placingList = this.build.getBlock();
               this.npc.setJobData("");
            } else {
               if (this.placing == null) {
                  this.placing = this.placingList.pop();
                  if (this.placing.state.getBlock() == Blocks.STRUCTURE_VOID) {
                     this.placing = null;
                     return;
                  }

                  this.tryTicks = 0;
                  this.npc.setJobData(this.blockToString(this.placing));
               }

               this.npc.getNavigation().moveTo(this.placing.pos.getX(), this.placing.pos.getY() + 1, this.placing.pos.getZ(), 1.0);
               if (this.tryTicks++ > 40 || this.npc.nearPosition(this.placing.pos)) {
                  BlockPos blockPos = this.placing.pos;
                  this.placeBlock();
                  if (this.tryTicks > 40) {
                     blockPos = NoppesUtilServer.GetClosePos(blockPos, this.npc.level());
                     this.npc.teleportTo(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5);
                  }
               }
            }
         }
      } else {
         this.build = null;
         this.npc.getNavigation().moveTo(this.npc.getStartXPos(), this.npc.getStartYPos(), this.npc.getStartZPos(), 1.0);
      }
   }

   private String blockToString(BlockData data) {
      return data.state.getBlock() == Blocks.AIR ? BuiltInRegistries.ITEM.getKey(Items.IRON_PICKAXE).toString() : this.itemToString(data.getStack());
   }

   @Override
   public void stop() {
      this.reset();
   }

   @Override
   public void reset() {
      this.build = null;
      this.npc.setJobData("");
   }

   public void placeBlock() {
      if (this.placing != null) {
         this.npc.getNavigation().stop();
         this.npc.swing(InteractionHand.MAIN_HAND);
         this.npc.level().setBlock(this.placing.pos, this.placing.state, 2);
         if (this.placing.state.getBlock() instanceof EntityBlock && this.placing.tile != null) {
            BlockEntity tile = this.npc.level().getBlockEntity(this.placing.pos);
            if (tile != null) {
               try {
                  tile.loadWithComponents(this.placing.tile, this.npc.registryAccess());
               } catch (Exception var3) {
               }
            }
         }

         this.placing = null;
      }
   }

   @Override
   public boolean isBuilding() {
      return this.build != null && this.build.enabled && !this.build.finished && this.build.started;
   }

   @Override
   public int getType() {
      return 10;
   }
}
