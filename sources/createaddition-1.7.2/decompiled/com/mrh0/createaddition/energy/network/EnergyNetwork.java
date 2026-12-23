package com.mrh0.createaddition.energy.network;

import com.mrh0.createaddition.config.CommonConfig;
import java.util.Collections;
import java.util.Set;

public class EnergyNetwork {
   private int id;
   private int inBuff;
   private int inDemand;
   private int outBuff;
   private int outBuffRetained;
   private int outDemand;
   private boolean valid;
   private int pulled = 0;
   private int pushed = 0;
   Set<PortKey> members = Collections.emptySet();

   public EnergyNetwork() {
      this.inBuff = 0;
      this.outBuff = 0;
      this.outBuffRetained = 0;
      this.inDemand = 0;
      this.outDemand = 0;
      this.valid = true;
   }

   public int getMaxBuff() {
      return Math.min(this.members.size() * (this.outDemand + this.inDemand * 2 + 10), (Integer)CommonConfig.CONNECTOR_NETWORK_INTERNAL_BUFFER.get());
   }

   public void tick(int index) {
      this.id = index;
      int t = this.outBuff;
      this.outBuff = this.inBuff;
      this.outBuffRetained = this.outBuff;
      this.inBuff = t;
      this.outDemand = this.inDemand;
      this.inDemand = 0;
      this.pulled = 0;
      this.pushed = 0;
   }

   public int getBuff() {
      return this.outBuffRetained;
   }

   public int push(int energy, boolean simulate) {
      energy = Math.min(this.getMaxBuff() - this.inBuff, energy);
      energy = Math.max(energy, 0);
      if (!simulate) {
         this.inBuff += energy;
         this.pushed += energy;
      }

      return energy;
   }

   public int push(int energy) {
      return this.push(energy, false);
   }

   public int demand(int demand) {
      this.inDemand += demand;
      return demand;
   }

   public int getDemand() {
      return this.outDemand;
   }

   public int getPulled() {
      return this.pulled;
   }

   public int getPushed() {
      return this.pushed;
   }

   public int pull(int energy, boolean simulate) {
      int r = Math.max(Math.min(energy, this.outBuff), 0);
      if (!simulate) {
         this.outBuff -= r;
         this.pulled += r;
      }

      return r;
   }

   public int pull(int max) {
      return this.pull(max, false);
   }

   void absorb(EnergyNetwork other) {
      this.restore(other.inBuff, other.outBuff);
   }

   void restore(int in, int out) {
      this.inBuff += in;
      this.outBuff += out;
      this.outBuffRetained = this.outBuff;
   }

   boolean hasStoredEnergy() {
      return this.inBuff > 0 || this.outBuff > 0;
   }

   int getStoredIn() {
      return this.inBuff;
   }

   int getStoredOut() {
      return this.outBuff;
   }

   public void invalidate() {
      this.valid = false;
   }

   public boolean isValid() {
      return this.valid;
   }

   public void removed() {
   }

   public int getId() {
      return this.id;
   }
}
