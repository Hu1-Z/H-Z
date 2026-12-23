package com.raiiiden.packengine.engine.anim;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

public final class AnimationLoader {
   private AnimationLoader() {
   }

   public static Map<String, AnimationClip> load(JsonObject file, Consumer<String> warnings) {
      if (!(file.get("animations") instanceof JsonObject animationsObj)) {
         throw new JsonParseException("Animation file has no \"animations\" object");
      } else {
         LinkedHashMap clips = new LinkedHashMap();

         for (Entry<String, JsonElement> entry : animationsObj.entrySet()) {
            clips.put(entry.getKey(), bake(entry.getKey(), entry.getValue().getAsJsonObject(), warnings));
         }

         return Collections.unmodifiableMap(clips);
      }
   }

   private static AnimationClip bake(String name, JsonObject obj, Consumer<String> warnings) {
      double length = obj.has("animation_length") ? obj.get("animation_length").getAsDouble() * 20.0 : -1.0;
      LoopType loop = LoopType.fromJson(obj.get("loop"));
      if (loop == LoopType.DEFAULT) {
         loop = LoopType.PLAY_ONCE;
      }

      JsonObject bones = obj.has("bones") ? obj.getAsJsonObject("bones") : new JsonObject();
      BoneTrack[] tracks = new BoneTrack[bones.size()];
      int index = 0;

      for (Entry<String, JsonElement> entry : bones.entrySet()) {
         JsonObject boneObj = entry.getValue().getAsJsonObject();
         String context = name + "/" + entry.getKey();
         Channel scale = buildChannel(keyframes(boneObj.get("scale")), false, context, warnings);
         Channel position = buildChannel(keyframes(boneObj.get("position")), false, context, warnings);
         Channel rotation = buildChannel(keyframes(boneObj.get("rotation")), true, context, warnings);
         tracks[index++] = new BoneTrack(entry.getKey(), rotation, position, scale);
      }

      if (length == -1.0) {
         length = 0.0;

         for (BoneTrack track : tracks) {
            length = Math.max(length, track.rotation().lastKeyframeTime());
            length = Math.max(length, track.position().lastKeyframeTime());
            length = Math.max(length, track.scale().lastKeyframeTime());
         }

         if (length == 0.0) {
            length = Double.MAX_VALUE;
         }
      }

      return new AnimationClip(name, length, loop, tracks);
   }

   private static List<AnimationLoader.TimedEntry> keyframes(JsonElement element) {
      if (element == null) {
         return List.of();
      }

      if (element instanceof JsonPrimitive primitive) {
         JsonArray array = new JsonArray(3);
         array.add(primitive);
         array.add(primitive);
         array.add(primitive);
         element = array;
      }

      if (element instanceof JsonArray array) {
         return List.of(new AnimationLoader.TimedEntry(0.0, array));
      } else if (!(element instanceof JsonObject obj)) {
         throw new JsonParseException("Invalid keyframe data: " + element);
      } else {
         if (obj.has("vector")) {
            return List.of(new AnimationLoader.TimedEntry(0.0, obj));
         }

         List<AnimationLoader.TimedEntry> list = new ArrayList<>();

         for (Entry<String, JsonElement> entry : obj.entrySet()) {
            double timestamp = readTimestamp(entry.getKey());
            if (timestamp == 0.0 && !list.isEmpty()) {
               throw new JsonParseException("Invalid keyframe data - multiple starting keyframes? " + entry.getKey());
            }

            if (entry.getValue() instanceof JsonObject entryObj && !entryObj.has("vector")) {
               addBedrockKeyframes(timestamp, entryObj, list);
            } else {
               list.add(new AnimationLoader.TimedEntry(timestamp, entry.getValue()));
            }
         }

         return list;
      }
   }

   private static void addBedrockKeyframes(double timestamp, JsonObject keyframe, List<AnimationLoader.TimedEntry> out) {
      boolean added = false;
      if (keyframe.has("pre")) {
         JsonElement pre = keyframe.get("pre");
         added = true;
         out.add(
            new AnimationLoader.TimedEntry(
               timestamp == 0.0 ? timestamp : timestamp - 0.001, pre.isJsonArray() ? pre.getAsJsonArray() : vectorOf(pre.getAsJsonObject())
            )
         );
      }

      if (keyframe.has("post")) {
         JsonElement post = keyframe.get("post");
         JsonArray values = post.isJsonArray() ? post.getAsJsonArray() : vectorOf(post.getAsJsonObject());
         if (keyframe.has("lerp_mode")) {
            JsonObject withEasing = new JsonObject();
            withEasing.add("vector", values);
            withEasing.add("easing", keyframe.get("lerp_mode"));
            out.add(new AnimationLoader.TimedEntry(timestamp, withEasing));
         } else {
            out.add(new AnimationLoader.TimedEntry(timestamp, values));
         }
      } else if (!added) {
         throw new JsonParseException("Invalid keyframe data - expected array, found " + keyframe);
      }
   }

   private static Channel buildChannel(List<AnimationLoader.TimedEntry> entries, boolean rotation, String context, Consumer<String> warnings) {
      if (entries.isEmpty()) {
         return Channel.EMPTY;
      }

      int count = entries.size();
      Keyframe[] xs = new Keyframe[count];
      Keyframe[] ys = new Keyframe[count];
      Keyframe[] zs = new Keyframe[count];
      double xPrev = 0.0;
      double yPrev = 0.0;
      double zPrev = 0.0;
      AnimationLoader.TimedEntry prevEntry = null;

      for (int i = 0; i < count; i++) {
         AnimationLoader.TimedEntry entry = entries.get(i);
         JsonElement element = entry.value();
         double delta = entry.time() - (prevEntry != null ? prevEntry.time() : 0.0);
         JsonArray vector = element instanceof JsonArray array ? array : vectorOf(element.getAsJsonObject());
         double x = readValue(vector.get(0), context, warnings);
         double y = readValue(vector.get(1), context, warnings);
         double z = readValue(vector.get(2), context, warnings);
         if (rotation) {
            x = Math.toRadians(-x);
            y = Math.toRadians(-y);
            z = Math.toRadians(z);
         }

         JsonObject entryObj = element instanceof JsonObject obj ? obj : null;
         Easing easing = entryObj != null && entryObj.has("easing") ? easingOf(entryObj.get("easing")) : Easing.LINEAR;
         double[] args = Keyframe.NO_ARGS;
         if (entryObj != null && entryObj.has("easingArgs")) {
            JsonArray argArray = entryObj.getAsJsonArray("easingArgs");
            args = new double[argArray.size()];

            for (int a = 0; a < args.length; a++) {
               args[a] = argArray.get(a).getAsDouble();
            }
         }

         double length = delta * 20.0;
         boolean first = prevEntry == null;
         xs[i] = new Keyframe(length, first ? x : xPrev, x, easing, args);
         ys[i] = new Keyframe(length, first ? y : yPrev, y, easing, args);
         zs[i] = new Keyframe(length, first ? z : zPrev, z, easing, args);
         xPrev = x;
         yPrev = y;
         zPrev = z;
         prevEntry = entry;
      }

      return new Channel(addSplineArgs(xs), addSplineArgs(ys), addSplineArgs(zs));
   }

   private static Keyframe[] addSplineArgs(Keyframe[] frames) {
      if (frames.length == 1 && frames[0].easing() != Easing.LINEAR) {
         frames[0] = frames[0].withEasing(Easing.LINEAR, Keyframe.NO_ARGS);
         return frames;
      }

      for (int i = 0; i < frames.length; i++) {
         Keyframe frame = frames[i];
         if (frame.easing() == Easing.CATMULLROM) {
            double before = i == 0 ? frame.start() : frames[i - 1].end();
            double after = i + 1 >= frames.length ? frame.end() : frames[i + 1].end();
            frames[i] = frame.withEasing(Easing.CATMULLROM, new double[]{before, after});
         }
      }

      return frames;
   }

   private static Easing easingOf(JsonElement json) {
      return json instanceof JsonPrimitive primitive && primitive.isString() ? Easing.byName(primitive.getAsString()) : Easing.LINEAR;
   }

   private static JsonArray vectorOf(JsonObject obj) {
      JsonElement vector = obj.get("vector");
      if (vector != null && vector.isJsonArray()) {
         return vector.getAsJsonArray();
      } else {
         throw new JsonParseException("Keyframe is missing a \"vector\" array: " + obj);
      }
   }

   private static double readValue(JsonElement element, String context, Consumer<String> warnings) {
      if (element instanceof JsonPrimitive primitive) {
         if (primitive.isNumber()) {
            return primitive.getAsDouble();
         }

         if (primitive.isString()) {
            String text = primitive.getAsString().trim();
            if (text.isEmpty()) {
               return 0.0;
            }

            try {
               return Double.parseDouble(text);
            } catch (NumberFormatException ignored) {
               warnings.accept("Molang expressions are not supported, using 0 for \"" + text + "\" in " + context);
               return 0.0;
            }
         }

         if (primitive.isBoolean()) {
            return primitive.getAsBoolean() ? 1.0 : 0.0;
         }
      }

      throw new JsonParseException("Invalid keyframe value in " + context + ": " + element);
   }

   private static double readTimestamp(String key) {
      try {
         return Double.parseDouble(key.trim());
      } catch (NumberFormatException e) {
         return 0.0;
      }
   }

   private record TimedEntry(double time, JsonElement value) {
   }
}
