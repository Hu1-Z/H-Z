package top.npcpathfindinglegacy.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataAI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.npcpathfindinglegacy.pathfinding.IDataAIPathfinding;
import top.npcpathfindinglegacy.pathfinding.INpcPathfindingEntity;
import top.npcpathfindinglegacy.tactics.ITacticsData;
import top.npcpathfindinglegacy.tactics.TacticType;

@Mixin(value = DataAI.class, remap = false)
public abstract class MixinDataAI implements IDataAIPathfinding, ITacticsData {
   @Shadow
   private EntityNPCInterface npc;
   @Unique
   private int npcpathfindinglegacy$mode;
   @Unique
   private boolean npcpathfindinglegacy$allowSprint;
   @Unique
   private int npcpathfindinglegacy$walkTendency = 50;
   @Unique
   private int npcpathfindinglegacy$jumpTendency = 50;
   @Unique
   private int npcpathfindinglegacy$parkourMaxDist = 4;
   @Unique
   private int npcpathfindinglegacy$chaseJumpInterval = 40;
   @Unique
   private int npcpathfindinglegacy$tactic;
   @Unique
   private int npcpathfindinglegacy$squad;
   @Unique
   private int npcpathfindinglegacy$tacticRadius = 12;
   @Unique
   private double npcpathfindinglegacy$comfortDistance = 1.4;

   @Inject(method = "readToNBT", at = @At("TAIL"), remap = false)
   private void npcpathfindinglegacy$readSettings(CompoundTag compound, CallbackInfo ci) {
      int oldMode = this.npcpathfindinglegacy$mode;
      boolean oldSprint = this.npcpathfindinglegacy$allowSprint;
      int oldTactic = this.npcpathfindinglegacy$tactic;
      int oldSquad = this.npcpathfindinglegacy$squad;
      this.npcpathfindinglegacy$setComfortDistance(compound.contains("NPC_ComfortDistance", 99) ? compound.getDouble("NPC_ComfortDistance") : 1.4);
      this.npcpathfindinglegacy$tactic = TacticType.byId(compound.getInt("NPC_TacticVariant")).id();
      this.npcpathfindinglegacy$squad = clamp(compound.getInt("NPC_TacticSquad"), 0, 9999);
      this.npcpathfindinglegacy$tacticRadius = compound.contains("NPC_TacticRadius") ? clamp(compound.getInt("NPC_TacticRadius"), 3, 24) : 12;
      if (compound.contains("NPC_PathfindingMode")) {
         this.npcpathfindinglegacy$mode = clamp(compound.getInt("NPC_PathfindingMode"), 0, 7);
      }

      this.npcpathfindinglegacy$allowSprint = compound.getBoolean("NPC_PathfindingAllowSprint");
      if (compound.contains("NPC_WalkTendency")) {
         this.npcpathfindinglegacy$walkTendency = clamp(compound.getInt("NPC_WalkTendency"), 0, 100);
      }

      if (compound.contains("NPC_JumpTendency")) {
         this.npcpathfindinglegacy$jumpTendency = clamp(compound.getInt("NPC_JumpTendency"), 0, 100);
      }

      if (compound.contains("NPC_ParkourMaxDist")) {
         this.npcpathfindinglegacy$parkourMaxDist = clamp(compound.getInt("NPC_ParkourMaxDist"), 0, 5);
      }

      if (compound.contains("NPC_ChaseJumpInterval")) {
         this.npcpathfindinglegacy$chaseJumpInterval = clamp(compound.getInt("NPC_ChaseJumpInterval"), 0, 200);
      }

      if (oldMode != this.npcpathfindinglegacy$mode
         || oldSprint != this.npcpathfindinglegacy$allowSprint
         || oldTactic != this.npcpathfindinglegacy$tactic
         || oldSquad != this.npcpathfindinglegacy$squad) {
         this.npcpathfindinglegacy$notifyNavigationChanged();
      }
   }

   @Inject(method = "save", at = @At("RETURN"), remap = false)
   private void npcpathfindinglegacy$writeSettings(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag result = (CompoundTag)cir.getReturnValue();
      if (result == null) {
         result = compound;
      }

      result.putInt("NPC_PathfindingMode", this.npcpathfindinglegacy$mode);
      result.putBoolean("NPC_PathfindingAllowSprint", this.npcpathfindinglegacy$allowSprint);
      result.putInt("NPC_WalkTendency", this.npcpathfindinglegacy$walkTendency);
      result.putInt("NPC_JumpTendency", this.npcpathfindinglegacy$jumpTendency);
      result.putInt("NPC_ParkourMaxDist", this.npcpathfindinglegacy$parkourMaxDist);
      result.putInt("NPC_ChaseJumpInterval", this.npcpathfindinglegacy$chaseJumpInterval);
      result.putInt("NPC_TacticVariant", this.npcpathfindinglegacy$tactic);
      result.putInt("NPC_TacticSquad", this.npcpathfindinglegacy$squad);
      result.putInt("NPC_TacticRadius", this.npcpathfindinglegacy$tacticRadius);
      result.putDouble("NPC_ComfortDistance", this.npcpathfindinglegacy$comfortDistance);
   }

   @Override
   public int npcpathfindinglegacy$getTactic() {
      return this.npcpathfindinglegacy$tactic;
   }

   @Override
   public double npcpathfindinglegacy$getComfortDistance() {
      return this.npcpathfindinglegacy$comfortDistance;
   }

   @Override
   public void npcpathfindinglegacy$setComfortDistance(double distance) {
      this.npcpathfindinglegacy$comfortDistance = Double.isFinite(distance) ? Math.max(0.0, Math.min(8.0, distance)) : 1.4;
   }

   @Override
   public void npcpathfindinglegacy$setTactic(int id) {
      int next = TacticType.byId(id).id();
      if (next != this.npcpathfindinglegacy$tactic) {
         this.npcpathfindinglegacy$tactic = next;
         this.npcpathfindinglegacy$notifyNavigationChanged();
      }
   }

   @Override
   public int npcpathfindinglegacy$getSquad() {
      return this.npcpathfindinglegacy$squad;
   }

   @Override
   public void npcpathfindinglegacy$setSquad(int squad) {
      this.npcpathfindinglegacy$squad = clamp(squad, 0, 9999);
      this.npcpathfindinglegacy$notifyNavigationChanged();
   }

   @Override
   public int npcpathfindinglegacy$getTacticRadius() {
      return this.npcpathfindinglegacy$tacticRadius;
   }

   @Override
   public void npcpathfindinglegacy$setTacticRadius(int radius) {
      this.npcpathfindinglegacy$tacticRadius = clamp(radius, 3, 24);
   }

   @Override
   public int npcpathfindinglegacy$getMode() {
      return this.npcpathfindinglegacy$mode;
   }

   @Override
   public void npcpathfindinglegacy$setMode(int mode) {
      int normalized = clamp(mode, 0, 7);
      if (this.npcpathfindinglegacy$mode != normalized) {
         this.npcpathfindinglegacy$mode = normalized;
         this.npcpathfindinglegacy$notifyNavigationChanged();
      }
   }

   @Override
   public boolean npcpathfindinglegacy$getAllowSprint() {
      return this.npcpathfindinglegacy$allowSprint;
   }

   @Override
   public void npcpathfindinglegacy$setAllowSprint(boolean allowed) {
      if (this.npcpathfindinglegacy$allowSprint != allowed) {
         this.npcpathfindinglegacy$allowSprint = allowed;
         this.npcpathfindinglegacy$notifyNavigationChanged();
      }
   }

   @Override
   public int npcpathfindinglegacy$getWalkTendency() {
      return this.npcpathfindinglegacy$walkTendency;
   }

   @Override
   public void npcpathfindinglegacy$setWalkTendency(int value) {
      this.npcpathfindinglegacy$walkTendency = clamp(value, 0, 100);
   }

   @Override
   public int npcpathfindinglegacy$getJumpTendency() {
      return this.npcpathfindinglegacy$jumpTendency;
   }

   @Override
   public void npcpathfindinglegacy$setJumpTendency(int value) {
      this.npcpathfindinglegacy$jumpTendency = clamp(value, 0, 100);
   }

   @Override
   public int npcpathfindinglegacy$getParkourMaxDist() {
      return this.npcpathfindinglegacy$parkourMaxDist;
   }

   @Override
   public void npcpathfindinglegacy$setParkourMaxDist(int value) {
      this.npcpathfindinglegacy$parkourMaxDist = clamp(value, 0, 5);
   }

   @Override
   public int npcpathfindinglegacy$getChaseJumpInterval() {
      return this.npcpathfindinglegacy$chaseJumpInterval;
   }

   @Override
   public void npcpathfindinglegacy$setChaseJumpInterval(int value) {
      this.npcpathfindinglegacy$chaseJumpInterval = clamp(value, 0, 200);
   }

   @Unique
   private void npcpathfindinglegacy$notifyNavigationChanged() {
      if (this.npc != null) {
         if (this.npc instanceof INpcPathfindingEntity pathing) {
            pathing.npcpathfindinglegacy$clearEnhancedState();
            pathing.npcpathfindinglegacy$refreshNavigationMode();
         }

         this.npc.updateAI = true;
      }
   }

   @Unique
   private static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }
}
