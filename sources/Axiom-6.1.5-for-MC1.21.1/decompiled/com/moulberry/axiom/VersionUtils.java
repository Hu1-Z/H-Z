package com.moulberry.axiom;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.DataResult;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_1255;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_1923;
import net.minecraft.class_1928;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2378;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2505;
import net.minecraft.class_2507;
import net.minecraft.class_2522;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_265;
import net.minecraft.class_2672;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_2709;
import net.minecraft.class_2769;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_338;
import net.minecraft.class_3558;
import net.minecraft.class_3730;
import net.minecraft.class_4538;
import net.minecraft.class_4590;
import net.minecraft.class_5321;
import net.minecraft.class_5455;
import net.minecraft.class_5539;
import net.minecraft.class_636;
import net.minecraft.class_6862;
import net.minecraft.class_7225;
import net.minecraft.class_7837;
import net.minecraft.class_7922;
import net.minecraft.class_1928.class_4310;
import net.minecraft.class_1928.class_4312;
import net.minecraft.class_1928.class_4313;
import net.minecraft.class_6880.class_6883;
import net.minecraft.class_6885.class_6888;
import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class VersionUtils {
   public static int ClientboundLevelChunkWithLightPacket_x(class_2672 packet) {
      return packet.method_11523();
   }

   public static int ClientboundLevelChunkWithLightPacket_z(class_2672 packet) {
      return packet.method_11524();
   }

   public static void LivingEntity_swing(class_1309 livingEntity, class_1268 hand, Dummy swingAnimation, boolean sendToSelf) {
      helperLivingEntitySwing(livingEntity, hand, swingAnimation, sendToSelf);
   }

   public static void helperLivingEntitySwing(class_1309 livingEntity, class_1268 hand, Dummy swingAnimation, boolean sendToSelf) {
      livingEntity.method_23667(hand, sendToSelf);
   }

   public static boolean BlockEntity_isValidBlockState(class_2586 blockEntity, class_2680 blockState) {
      return blockEntity.method_61176(blockState);
   }

   public static boolean BlockState_shouldChangedStateKeepBlockEntity(class_2680 newBlockState, class_2680 oldBlockState) {
      return helperShouldChangedStateKeepBlockEntity(newBlockState, oldBlockState);
   }

   public static boolean helperShouldChangedStateKeepBlockEntity(class_2680 newBlockState, class_2680 oldBlockState) {
      return false;
   }

   public static int LightCoordsUtil_FULL_BRIGHT() {
      return 15728880;
   }

   public static void MatrixUtil_svdDecompose(Matrix4fc input, Vector3f t, Quaternionf u, Vector3f s, Quaternionf v) {
      legacySvdDecompose(input, t, u, s, v);
   }

   public static void legacySvdDecompose(Matrix4fc input, Vector3f t, Quaternionf u, Vector3f s, Quaternionf v) {
      float f = 1.0F / input.m33();
      Matrix3f scaled = new Matrix3f(input).scale(f);
      Triple<Quaternionf, Vector3f, Quaternionf> triple = class_7837.method_46412(scaled);
      t.set(input.getTranslation(t).mul(f));
      u.set((Quaternionfc)triple.getLeft());
      s.set((Vector3fc)triple.getMiddle());
      v.set((Quaternionfc)triple.getRight());
   }

   public static Vector3fc Transformation_translation(class_4590 transformation) {
      return transformation.method_35865();
   }

   public static Quaternionfc Transformation_leftRotation(class_4590 transformation) {
      return transformation.method_22937();
   }

   public static Vector3fc Transformation_scale(class_4590 transformation) {
      return transformation.method_35866();
   }

   public static Quaternionfc Transformation_rightRotation(class_4590 transformation) {
      return transformation.method_35867();
   }

   public static void ChatComponent_addClientSystemMessage(class_338 chatComponent, class_2561 component) {
      chatComponent.method_1812(component);
   }

   public static class_1923 ChunkPos_unpack(long value) {
      return new class_1923(value);
   }

   public static long ChunkPos_instance_pack(class_1923 chunkPos) {
      return chunkPos.method_8324();
   }

   public static long ChunkPos_static_pack(int x, int z) {
      return class_1923.method_8331(x, z);
   }

   public static int ChunkPos_x(class_1923 chunkPos) {
      return chunkPos.field_9181;
   }

   public static int ChunkPos_z(class_1923 chunkPos) {
      return chunkPos.field_9180;
   }

   public static class_238 AABB_encapsulatingFullBlocks(class_2338 first, class_2338 second) {
      return class_238.method_54784(first, second);
   }

   public static class_238 legacyEncapsulatingFullBlocks(class_2338 first, class_2338 second) {
      return new class_238(
         Math.min(first.method_10263(), second.method_10263()),
         Math.min(first.method_10264(), second.method_10264()),
         Math.min(first.method_10260(), second.method_10260()),
         Math.max(first.method_10263(), second.method_10263()) + 1,
         Math.max(first.method_10264(), second.method_10264()) + 1,
         Math.max(first.method_10260(), second.method_10260()) + 1
      );
   }

   public static class_4590 Transformation_new(Vector3fc translation, Quaternionfc leftrot, Vector3fc scale, Quaternionfc rightrot) {
      return new class_4590(new Vector3f(translation), new Quaternionf(leftrot), new Vector3f(scale), new Quaternionf(rightrot));
   }

   public static class_2960 ResourceKey_identifier(class_5321 resourceKey) {
      return resourceKey.method_29177();
   }

   public static class_4313 GameRules_ADVANCE_WEATHER() {
      return class_1928.field_19406;
   }

   public static class_4313 GameRules_BLOCK_DROPS() {
      return class_1928.field_19392;
   }

   public static class_4313 GameRules_SPAWN_MOBS() {
      return class_1928.field_19390;
   }

   public static class_4313 GameRules_RANDOM_TICK_SPEED() {
      return class_1928.field_19399;
   }

   public static class_4313 GameRules_ADVANCE_TIME() {
      return class_1928.field_19396;
   }

   public static Boolean GameRules_getBool(class_1928 gameRules, class_4313<class_4310> rule) {
      return ((class_4310)gameRules.method_20746(rule)).method_20753();
   }

   public static void GameRules_setBool(class_1928 gameRules, class_4313<class_4310> rule, Boolean value, MinecraftServer minecraftServer) {
      ((class_4310)gameRules.method_20746(rule)).method_20758(value, minecraftServer);
   }

   public static Integer GameRules_getInt(class_1928 gameRules, class_4313<class_4312> rule) {
      return ((class_4312)gameRules.method_20746(rule)).method_20763();
   }

   public static void GameRules_setInt(class_1928 gameRules, class_4313<class_4312> rule, Integer value, MinecraftServer minecraftServer) {
      ((class_4312)gameRules.method_20746(rule)).method_35236(value, minecraftServer);
   }

   public static boolean isAlwaysFlying(class_636 gameMode) {
      return gameMode == null ? false : gameMode.method_2928();
   }

   public static boolean Level_isClientSide(class_1937 level) {
      return level.field_9236;
   }

   public static UUID GameProfile_id(GameProfile gameProfile) {
      return gameProfile.getId();
   }

   public static String GameProfile_name(GameProfile gameProfile) {
      return gameProfile.getName();
   }

   public static <T extends Comparable<T>> List<T> helperGetPossibleValues(class_2769<T> property) {
      Collection<T> possibleValues = property.method_11898();
      return possibleValues instanceof List list ? list : List.copyOf(possibleValues);
   }

   public static boolean isWithinBlockInteractionRange(class_1657 player, class_2338 blockPos, double leniency) {
      return player.method_56093(blockPos, leniency);
   }

   public static boolean legacyCanInteractWithBlock(class_1657 player, class_2338 blockPos, double leniency) {
      double distance = player.method_55754() + leniency;
      return new class_238(blockPos).method_49271(player.method_33571()) < distance * distance;
   }

   public static String Component_tryCollapseToString(class_2561 component) {
      return component.method_54160();
   }

   public static String legacyTryCollapseToString(class_2561 component) {
      return component.method_54160();
   }

   public static boolean Player_hasInfiniteMaterials(class_1657 player) {
      return player.method_56992();
   }

   public static class_4590 Transformation_new(Matrix4fc matrix4fc) throws CommandSyntaxException {
      return helperTransformationNew(matrix4fc);
   }

   public static class_4590 helperTransformationNew(Matrix4fc matrix4fc) {
      return matrix4fc instanceof Matrix4f matrix ? new class_4590(matrix) : new class_4590(new Matrix4f(matrix4fc));
   }

   public static class_2487 TagParser_parseCompoundFully(String compound) throws CommandSyntaxException {
      return class_2522.method_10718(compound);
   }

   public static int Inventory_getSelectedSlot(class_1661 inventory) {
      return inventory.field_7545;
   }

   public static class_2248 DefaultedRegistry_getBlock(class_7922<class_2248> registry, class_2960 resourceLocation) {
      return (class_2248)registry.method_10223(resourceLocation);
   }

   public static void Inventory_setSelectedSlot(class_1661 inventory, int slot) {
      inventory.field_7545 = slot;
   }

   public static void Inventory_addAndPickItem(class_1661 inventory, class_1799 itemStack) {
      inventory.method_7374(itemStack);
   }

   public static class_243 BlockState_getOffset(class_2680 blockState, class_2338 blockPos) {
      return blockState.method_26226(class_2682.field_12294, blockPos);
   }

   public static class_265 BlockState_getFaceOcclusionShape(class_2680 blockState, class_2350 direction) {
      return blockState.method_26173(class_2682.field_12294, class_2338.field_10980, direction);
   }

   public static class_1297 genericLoadEntityRecursive(
      class_2487 tag, class_1937 level, VersionUtils.LegacyEntitySpawnRequest spawnRequest, VersionUtils.LegacyEntityProcessor function
   ) {
      return class_1299.method_17842(tag, level, function::process);
   }

   private static void schedule(class_1255 blockableEventLoop, Runnable runnable) {
      blockableEventLoop.method_18858(runnable);
   }

   private static Optional<class_6888> Registry_getTag(class_2378 registry, class_6862 key) {
      return registry.method_40266(key);
   }

   private static Optional<class_6883> Registry_getReference(class_2378 registry, class_5321 key) {
      return registry.method_40264(key);
   }

   private static Optional<class_2378> RegistryAccess_lookup(class_5455 registryAccess, class_5321 key) {
      return registryAccess.method_33310(key);
   }

   private static boolean BlockState_isSolidRender(class_2680 blockState) {
      return blockState.method_26216(class_2682.field_12294, class_2338.field_10980);
   }

   public static void LevelChunk_markUnsaved(class_2818 levelChunk) {
      levelChunk.method_12008(true);
   }

   public static <T> class_7225<T> createLookup(class_2378<T> registry) {
      return registry.method_46771();
   }

   public static boolean hasDifferentLightProperties(class_1922 blockGetter, class_2338 blockPos, class_2680 blockState, class_2680 blockState2) {
      return class_3558.method_51561(blockGetter, blockPos, blockState, blockState2);
   }

   public static boolean shouldSwing(class_1269 interactionResult) {
      return interactionResult.method_23666();
   }

   public static boolean shouldRenderFace(class_2680 blockState, class_1922 blockGetter, class_2338 blockPos, class_2350 direction, class_2338 neighborPosition) {
      return class_2248.method_9607(blockState, blockGetter, blockPos, direction, neighborPosition);
   }

   public void Entity_teleportTo(
      class_1297 entity, class_3218 serverLevel, double x, double y, double z, Set<class_2709> set, float yaw, float pitch, boolean stopSpectating
   ) {
      genericTeleportTo(entity, serverLevel, x, y, z, set, yaw, pitch, stopSpectating);
   }

   public static void genericTeleportTo(
      class_1297 entity, class_3218 serverLevel, double x, double y, double z, Set<class_2709> set, float yaw, float pitch, boolean stopSpectating
   ) {
      entity.method_48105(serverLevel, x, y, z, set, yaw, pitch);
   }

   private static int LevelHeightAccessor_getMinSectionY(class_5539 levelAccessor) {
      return levelAccessor.method_32891();
   }

   private static int LevelHeightAccessor_getMaxSectionY(class_5539 levelAccessor) {
      return levelAccessor.method_31597() - 1;
   }

   private static int LevelHeightAccessor_getMinY(class_5539 levelAccessor) {
      return levelAccessor.method_31607();
   }

   private static int LevelHeightAccessor_getMaxY(class_5539 levelAccessor) {
      return levelAccessor.method_31600() - 1;
   }

   private static int LevelReader_getMinY(class_4538 levelReader) {
      return levelReader.method_31607();
   }

   private static class_2960 Identifier_withDefaultNamespace(String path) {
      return class_2960.method_60656(path);
   }

   public static class_2960 helperIdentifierWithDefaultNamespace(String path) {
      return class_2960.method_60656(path);
   }

   private static class_2960 Identifier_fromNamespaceAndPath(String namespace, String path) {
      return class_2960.method_60655(namespace, path);
   }

   private static class_2960 Identifier_parse(String string) {
      return class_2960.method_60654(string);
   }

   private static double Player_blockInteractionRange(class_1657 player) {
      return player.method_55754();
   }

   private static class_5455 Entity_registryAccess(class_1297 entity) {
      return entity.method_56673();
   }

   public static void helperLoadBlockEntity(class_2586 blockEntity, class_2487 tag, class_7874 provider) {
      throw new UnsupportedOperationException();
   }

   private static class_2487 BlockEntity_saveWithoutMetadata(class_2586 blockEntity, class_7874 provider) {
      return blockEntity.method_38244(provider);
   }

   public static <R> R getOrThrow(DataResult<R> dataResult) {
      return (R)dataResult.getOrThrow();
   }

   public static void doNothing4(Object object1, Object object2, Object object3, Object object4) {
   }

   public static <T> T wasteFirst(Object ignore, T object) {
      return object;
   }

   public static <T> T wasteSecond(T object, Object ignore) {
      return object;
   }

   private static String Display_TAG_POS_ROT_INTERPOLATION_DURATION() {
      return "teleport_duration";
   }

   private static String Display_TAG_TRANSFORMATION_INTERPOLATION_DURATION() {
      return "interpolation_duration";
   }

   private static class_2487 readCompressedNbt(Path path) throws IOException {
      return class_2507.method_30613(path, class_2505.method_53898());
   }

   private static class_2487 readCompressedNbt(InputStream inputStream) throws IOException {
      return class_2507.method_10629(inputStream, class_2505.method_53898());
   }

   private static void writeCompressedNbt(class_2487 tag, Path path) throws IOException {
      class_2507.method_30614(tag, path);
   }

   private static class_2248 Block_SHORT_GRASS() {
      return class_2246.field_10479;
   }

   @FunctionalInterface
   public interface LegacyEntityProcessor {
      class_1297 process(class_1297 var1);
   }

   public record LegacyEntitySpawnRequest(class_3730 reason, boolean ignoreChecks) {
   }
}
