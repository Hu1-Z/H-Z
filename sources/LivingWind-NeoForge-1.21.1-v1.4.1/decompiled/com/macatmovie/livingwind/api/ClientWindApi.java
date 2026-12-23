package com.macatmovie.livingwind.api;

import com.macatmovie.livingwind.client.ClientWindState;

public final class ClientWindApi {
   private ClientWindApi() {
   }

   public static float globalStrength() {
      return ClientWindState.strength();
   }

   public static float altitudeStrength() {
      return ClientWindState.altitudeStrength();
   }

   public static float localStrength() {
      return ClientWindState.localStrength();
   }

   public static float strengthAt(double x, double y, double z) {
      return ClientWindState.strengthAt(x, y, z);
   }

   public static float windXAt(double x, double y, double z) {
      return ClientWindState.windXAt(x, y, z);
   }

   public static float windZAt(double x, double y, double z) {
      return ClientWindState.windZAt(x, y, z);
   }

   public static float directionDegrees() {
      return ClientWindState.directionDegrees();
   }

   public static float globalWindX() {
      return ClientWindState.globalWindX();
   }

   public static float globalWindZ() {
      return ClientWindState.globalWindZ();
   }

   public static float localWindX() {
      return ClientWindState.localWindX();
   }

   public static float localWindZ() {
      return ClientWindState.localWindZ();
   }

   public static float turbulence() {
      return ClientWindState.turbulence();
   }

   public static boolean windyPeriod() {
      return ClientWindState.windyPeriod();
   }

   public static boolean stormFront() {
      return ClientWindState.stormFront();
   }

   public static boolean hasWindState() {
      return ClientWindState.hasServerState();
   }
}
