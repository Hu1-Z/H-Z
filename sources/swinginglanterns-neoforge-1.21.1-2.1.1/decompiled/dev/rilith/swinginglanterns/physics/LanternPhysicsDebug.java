package dev.rilith.swinginglanterns.physics;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class LanternPhysicsDebug {
   public static double spinX;
   public static double spinY;
   public static double spinZ;
   public static double frameSpeed;
   public static double frameForce;
   public static double peakCentrifugal;
   public static boolean centrifugalClamped;
   public static double stretch;
   public static double constraintError;
   public static int substeps;
   public static int colliderStride;
   public static double externalX;
   public static double externalY;
   public static double externalZ;
   public static double gravityX;
   public static double gravityY;
   public static double gravityZ;
   public static int environmentContacts;
   public static int neighbourContacts;
   public static int entityImpulses;
   public static double lastEntityImpulse;
   public static int lastEntitySegment = -1;
   public static boolean lastEntityFromPlayer;
   public static String lastEntityKind = "-";
   public static final Set<String> CANDIDATES = new LinkedHashSet<>();
   private static final int MAX_SAMPLES = 600;
   private static final List<String> SAMPLES = new ArrayList<>();
   private static long subject = Long.MIN_VALUE;
   private static int subjectScore = -1;
   private static boolean capturing;
   private static String lastFile = "";
   private static int capturedNodes;

   public static void noteCandidate(String kind) {
   }

   private LanternPhysicsDebug() {
   }

   public static void offerSubject(long packedPos, int chainCount, boolean onMovingFrame) {
   }

   public static boolean isSubject(long packedPos) {
      return false;
   }

   public static String subjectDescription() {
      return subject == Long.MIN_VALUE ? "nessuna" : (subjectScore >= 1000 ? "su veicolo, " : "ferma, ") + subjectScore % 1000 + " anelli";
   }

   public static void armCapture() {
   }

   public static void recordNodes(LanternXpbdSolver solver, int chainCount, long packedPos) {
   }

   private static void write(int chainCount) {
      capturing = false;
      String name = "swinginglanterns-nodes-" + (chainCount + 1) + "nodi.csv";

      try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(name))) {
         writer.write("substep,ext_x,ext_y,ext_z,substeps,ent_n,ent_force,ent_seg,ent_player,ent_kind,grav_x,grav_y,grav_z");

         for (int n = 0; n <= chainCount; n++) {
            writer.write(",x" + n + ",y" + n + ",z" + n);
         }

         writer.newLine();

         for (int i = 0; i < SAMPLES.size(); i++) {
            writer.write(i + SAMPLES.get(i));
            writer.newLine();
         }

         lastFile = name;
      } catch (IOException failure) {
         lastFile = "errore: " + failure.getMessage();
      }

      SAMPLES.clear();
   }

   public static String captureStatus() {
      return "off";
   }

   public static void beginUpdate() {
   }

   public static void recordCentrifugal(double magnitude, boolean clamped) {
   }

   public static void countEnvironmentContact() {
   }

   public static void countNeighbourContact() {
   }
}
