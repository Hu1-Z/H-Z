package top.cnpcplus.shader;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.api.entity.IEntity;
import org.slf4j.LoggerFactory;

public final class ShaderInstance {
   public final UUID token;
   public final ShaderDefinition definition;
   public final String target;
   public ShaderController controller;
   public String state = "LOADING";
   public String error = "";
   public int duration;
   public int fadeIn;
   public int fadeOut;
   public int priority;
   public float speed = 1.0F;
   public float time;
   public boolean loop;
   public int stopping = -1;
   public UUID followEntity;
   public final Map<String, float[]> uniforms = new LinkedHashMap<>();
   public final Map<String, String> textures = new LinkedHashMap<>();
   public final Map<String, ShaderInstance.Animation> animations = new LinkedHashMap<>();
   private Vec3 worldPosition;
   private ShaderInstance.PositionAnimation positionAnimation;

   public ShaderInstance(UUID token, ShaderDefinition definition, String target) {
      this.token = token;
      this.definition = definition;
      this.target = target;
      this.duration = definition.duration;
      this.priority = definition.priority;
      definition.uniforms.forEach((name, parameter) -> this.uniforms.put(name, (float[])parameter.defaults().clone()));
      this.worldPosition = definition.defaultWorldPosition;
      this.textures.putAll(definition.samplers);
   }

   private void changed() {
      if (this.controller != null) {
         this.controller.changed(this);
      }
   }

   public void follow(IEntity entity) {
      this.followEntity = entity.getMCEntity().getUUID();
      this.changed();
   }

   public String getId() {
      return this.definition.id;
   }

   public String getState() {
      return this.state;
   }

   public String getError() {
      return this.error;
   }

   public boolean isActive() {
      return !this.state.equals("STOPPED") && !this.state.equals("ERROR");
   }

   public boolean isPaused() {
      return this.state.equals("PAUSED");
   }

   public boolean stop() {
      if (!this.isActive()) {
         return false;
      }

      this.stopping = 0;
      this.animations.clear();
      this.positionAnimation = null;
      this.state = this.fadeOut == 0 ? "STOPPED" : "STOPPING";
      this.changed();
      return true;
   }

   public boolean pause() {
      if (this.isActive() && !this.isPaused()) {
         this.state = "PAUSED";
         this.changed();
         return true;
      } else {
         return false;
      }
   }

   public boolean resume() {
      if (!this.isPaused()) {
         return false;
      }

      this.state = this.stopping >= 0 ? "STOPPING" : "PLAYING";
      this.changed();
      return true;
   }

   public void setDuration(int ticks) {
      if (ticks == -1 || ticks >= 1 && ticks <= 1000000) {
         this.duration = ticks;
         this.changed();
      } else {
         throw new IllegalArgumentException("Duration must be -1 or 1..1000000 ticks");
      }
   }

   public int getDuration() {
      return this.duration;
   }

   public int getRemainingTime() {
      return this.duration == -1 ? -1 : Math.max(0, this.duration - (int)this.time);
   }

   public void setPriority(int value) {
      if (Math.abs((long)value) > 1000000L) {
         throw new IllegalArgumentException("Priority out of range");
      }

      this.priority = value;
      this.changed();
   }

   public int getPriority() {
      return this.priority;
   }

   public void setSpeed(float value) {
      if (Float.isFinite(value) && !(value < 0.0F) && !(value > 100.0F)) {
         this.speed = value;
         this.changed();
      } else {
         throw new IllegalArgumentException("Speed must be 0..100");
      }
   }

   public float getSpeed() {
      return this.speed;
   }

   public void setTime(float ticks) {
      if (Float.isFinite(ticks) && !(ticks < 0.0F) && !(ticks > 1000000.0F)) {
         this.time = ticks;
         this.changed();
      } else {
         throw new IllegalArgumentException("Time out of range");
      }
   }

   public float getTime() {
      return this.time;
   }

   public float getProgress() {
      return this.duration < 0 ? 0.0F : Math.min(1.0F, this.time / this.duration);
   }

   public void setFadeIn(int ticks) {
      if (ticks >= 0 && ticks <= 1000000) {
         this.fadeIn = ticks;
         this.changed();
      } else {
         throw new IllegalArgumentException("Invalid fade");
      }
   }

   public void setFadeOut(int ticks) {
      if (ticks >= 0 && ticks <= 1000000) {
         this.fadeOut = ticks;
         this.changed();
      } else {
         throw new IllegalArgumentException("Invalid fade");
      }
   }

   public ShaderDefinition getDefinition() {
      return this.definition;
   }

   public boolean hasUniform(String name) {
      return this.uniforms.containsKey(name);
   }

   public Object getUniform(String name) {
      float[] value = this.uniforms.get(name);
      return value == null ? null : (value.length == 1 ? value[0] : value.clone());
   }

   public String[] getUniformNames() {
      return this.definition.getUniformNames();
   }

   public String getUniformType(String name) {
      return this.definition.uniforms.containsKey(name) ? this.definition.uniforms.get(name).type() : "";
   }

   public Object getDefaultUniform(String name) {
      ShaderDefinition.Parameter parameter = this.definition.uniforms.get(name);
      return parameter == null ? null : parameter.defaults().clone();
   }

   public boolean setUniform(String name, Object value) {
      try {
         double[] precise = numericValues(value);
         float[] numbers = floats(precise);
         String type = this.getUniformType(name);
         if (type.equals("bool") != (value instanceof Boolean) && numbers.length == 1) {
            throw new IllegalArgumentException("Boolean uniform type mismatch");
         }

         this.definition.validate(name, numbers);
         if (this.definition.defaultWorldPosition != null && name.equals("WorldPosition")) {
            this.worldPosition = new Vec3(precise[0], precise[1], precise[2]);
            this.positionAnimation = null;
         }

         this.uniforms.put(name, numbers);
         this.animations.remove(name);
         this.changed();
         return true;
      } catch (IllegalArgumentException e) {
         this.error = e.getMessage();
         LoggerFactory.getLogger("cnpcplus").error("[shader] {} {}", this.getId(), this.error);
         return false;
      }
   }

   private boolean typed(String name, String type, Object value) {
      if (!this.getUniformType(name).equals(type)) {
         this.error = "Uniform type mismatch: " + name + " expected " + type;
         LoggerFactory.getLogger("cnpcplus").error("[shader] {} {}", this.getId(), this.error);
         return false;
      } else {
         return this.setUniform(name, value);
      }
   }

   public boolean setInt(String name, int value) {
      return this.typed(name, "int", value);
   }

   public boolean setFloat(String name, float value) {
      return this.typed(name, "float", value);
   }

   public boolean setBool(String name, boolean value) {
      return this.typed(name, "bool", value);
   }

   public boolean setVec2(String name, float x, float y) {
      return this.typed(name, "vec2", new float[]{x, y});
   }

   public boolean setVec3(String name, float x, float y, float z) {
      return this.typed(name, "vec3", new float[]{x, y, z});
   }

   public boolean setVec4(String name, float x, float y, float z, float w) {
      return this.typed(name, "vec4", new float[]{x, y, z, w});
   }

   public boolean setVector(String name, Object values) {
      return this.setUniform(name, values);
   }

   public boolean setMatrix4(String name, Object values) {
      return this.typed(name, "matrix4", values);
   }

   public boolean setUniforms(Map<?, ?> values) {
      boolean result = true;

      for (Entry<?, ?> entry : values.entrySet()) {
         result &= this.setUniform(entry.getKey().toString(), entry.getValue());
      }

      return result;
   }

   public boolean resetUniform(String name) {
      ShaderDefinition.Parameter parameter = this.definition.uniforms.get(name);
      if (parameter == null) {
         return false;
      }

      this.uniforms.put(name, (float[])parameter.defaults().clone());
      this.animations.remove(name);
      if (name.equals("WorldPosition")) {
         this.worldPosition = this.definition.defaultWorldPosition;
         this.positionAnimation = null;
      }

      this.changed();
      return true;
   }

   public void resetUniforms() {
      this.animations.clear();
      this.positionAnimation = null;
      this.worldPosition = this.definition.defaultWorldPosition;
      this.definition.uniforms.forEach((name, parameter) -> this.uniforms.put(name, (float[])parameter.defaults().clone()));
      this.changed();
   }

   public boolean hasTexture(String name) {
      return this.textures.containsKey(name);
   }

   public String getTexture(String name) {
      return this.textures.get(name);
   }

   public String[] getTextureNames() {
      return this.definition.getSamplerNames();
   }

   public boolean setTexture(String name, String id) {
      if (this.hasTexture(name)
         && !name.startsWith("HistorySampler")
         && !name.equals("DiffuseSampler")
         && !name.equals("DepthSampler")
         && (!name.equals("MaskSampler") || !this.definition.type.equals("RENDER"))) {
         this.textures.put(name, ShaderDefinition.resource(id));
         this.changed();
         return true;
      } else {
         return false;
      }
   }

   public boolean resetTexture(String name) {
      if (!this.hasTexture(name)) {
         return false;
      }

      this.textures.put(name, this.definition.samplers.get(name));
      this.changed();
      return true;
   }

   public ShaderInstance.Animation animateUniform(String name, Object from, Object to, int ticks, String easing) {
      double[] preciseFrom = numericValues(from);
      double[] preciseTo = numericValues(to);
      float[] start = floats(preciseFrom);
      float[] end = floats(preciseTo);
      this.definition.validate(name, start);
      this.definition.validate(name, end);
      if (this.getUniformType(name).equals("int") || this.getUniformType(name).equals("bool")) {
         throw new IllegalArgumentException("Animate float/vector/matrix uniforms only");
      }

      if (ticks >= 1 && ticks <= 1000000 && Set.of("linear", "easeIn", "easeOut", "easeInOut", "smoothstep").contains(easing)) {
         ShaderInstance.Animation animation = new ShaderInstance.Animation(start, end, ticks, easing, this.time);
         if (this.definition.defaultWorldPosition != null && name.equals("WorldPosition")) {
            this.worldPosition = new Vec3(preciseFrom[0], preciseFrom[1], preciseFrom[2]);
            this.positionAnimation = new ShaderInstance.PositionAnimation(this.worldPosition, new Vec3(preciseTo[0], preciseTo[1], preciseTo[2]));
         }

         this.animations.put(name, animation);
         this.uniforms.put(name, (float[])start.clone());
         this.changed();
         return animation;
      } else {
         throw new IllegalArgumentException("Invalid animation duration/easing");
      }
   }

   public boolean cancelAnimation(String name) {
      boolean removed = this.animations.remove(name) != null;
      if (removed) {
         if (name.equals("WorldPosition")) {
            this.positionAnimation = null;
         }

         this.changed();
      }

      return removed;
   }

   public boolean isAnimating(String name) {
      return this.animations.containsKey(name);
   }

   public ShaderInstance.Animation getAnimation(String name) {
      return this.animations.get(name);
   }

   public Vec3 worldPosition(float framePartial) {
      if (this.positionAnimation == null) {
         return this.worldPosition;
      }

      float now = this.time + (this.isPaused() ? 0.0F : framePartial * this.speed);
      return this.positionAnimation.from.lerp(this.positionAnimation.to, this.animations.get("WorldPosition").progress(now));
   }

   public float opacity(float partial) {
      float now = this.time + (this.isPaused() ? 0.0F : partial * this.speed);
      float value = this.fadeIn == 0 ? 1.0F : Math.min(1.0F, now / this.fadeIn);
      if (this.stopping >= 0) {
         value *= this.fadeOut == 0 ? 0.0F : Math.max(0.0F, 1.0F - (this.stopping + (this.isPaused() ? 0.0F : partial)) / this.fadeOut);
      } else if (this.duration > 0 && !this.loop && this.fadeOut > 0) {
         value *= Math.max(0.0F, Math.min(1.0F, (this.duration - now) / this.fadeOut));
      }

      return value;
   }

   public void tick() {
      if (this.isActive() && !this.isPaused()) {
         if (this.state.equals("LOADING") || this.state.equals("READY")) {
            this.state = "PLAYING";
         }

         this.time = this.time + this.speed;
         this.worldPosition = this.worldPosition(0.0F);
         Iterator<Entry<String, ShaderInstance.Animation>> iterator = this.animations.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry<String, ShaderInstance.Animation> entry = iterator.next();
            this.uniforms.put(entry.getKey(), entry.getValue().value(this.time));
            if (this.time >= entry.getValue().start + entry.getValue().duration) {
               if (entry.getKey().equals("WorldPosition")) {
                  this.positionAnimation = null;
               }

               iterator.remove();
            }
         }

         if (this.stopping >= 0 && ++this.stopping >= this.fadeOut) {
            this.state = "STOPPED";
         }

         if (this.duration > 0 && this.time >= this.duration) {
            if (this.loop) {
               this.time = this.time % this.duration;
            } else {
               this.state = "STOPPED";
            }
         }
      }
   }

   public static float[] numbers(Object value) {
      return floats(numericValues(value));
   }

   private static float[] floats(double[] values) {
      float[] result = new float[values.length];

      for (int i = 0; i < values.length; i++) {
         result[i] = (float)values[i];
      }

      return result;
   }

   private static double[] numericValues(Object value) {
      if (value instanceof Boolean bool) {
         return new double[]{bool ? 1.0 : 0.0};
      } else if (value instanceof Number number) {
         return new double[]{number.doubleValue()};
      } else {
         Object[] array;
         if (value instanceof Map<?, ?> map) {
            array = map.values().toArray();
         } else if (value instanceof Collection<?> list) {
            array = list.toArray();
         } else {
            if (value == null || !value.getClass().isArray()) {
               throw new IllegalArgumentException("Numeric scalar or array required");
            }

            int size = Array.getLength(value);
            array = new Object[size];

            for (int i = 0; i < size; i++) {
               array[i] = Array.get(value, i);
            }
         }

         if (array.length >= 1 && array.length <= 16) {
            double[] result = new double[array.length];

            for (int i = 0; i < array.length; i++) {
               if (!(array[i] instanceof Number number)) {
                  throw new IllegalArgumentException("Numeric array required");
               }

               result[i] = number.doubleValue();
            }

            return result;
         } else {
            throw new IllegalArgumentException("Uniform array length must be 1..16");
         }
      }
   }

   private static ListTag list(float[] values) {
      ListTag list = new ListTag();

      for (float value : values) {
         list.add(FloatTag.valueOf(value));
      }

      return list;
   }

   private static float[] array(ListTag list) {
      float[] result = new float[list.size()];

      for (int i = 0; i < result.length; i++) {
         result[i] = list.getFloat(i);
      }

      return result;
   }

   private static ListTag positionTag(Vec3 position) {
      ListTag list = new ListTag();
      list.add(DoubleTag.valueOf(position.x));
      list.add(DoubleTag.valueOf(position.y));
      list.add(DoubleTag.valueOf(position.z));
      return list;
   }

   private static double[] positionArray(ListTag list) {
      if (list.size() != 3) {
         throw new IllegalArgumentException("Expected three world position coordinates");
      } else {
         return new double[]{list.getDouble(0), list.getDouble(1), list.getDouble(2)};
      }
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.putUUID("Token", this.token);
      tag.putString("Id", this.getId());
      tag.putString("Target", this.target);
      tag.putString("State", this.state);
      tag.putInt("Duration", this.duration);
      tag.putInt("FadeIn", this.fadeIn);
      tag.putInt("FadeOut", this.fadeOut);
      tag.putInt("Priority", this.priority);
      tag.putFloat("Speed", this.speed);
      tag.putFloat("Time", this.time);
      tag.putBoolean("Loop", this.loop);
      tag.putInt("Stopping", this.stopping);
      if (this.followEntity != null) {
         tag.putUUID("FollowEntity", this.followEntity);
      }

      CompoundTag params = new CompoundTag();
      this.uniforms.forEach((name, value) -> params.put(name, list(value)));
      tag.put("Uniforms", params);
      if (this.worldPosition != null) {
         tag.put("PreciseWorldPosition", positionTag(this.worldPosition));
      }

      CompoundTag samplers = new CompoundTag();
      this.textures.forEach(samplers::putString);
      tag.put("Textures", samplers);
      CompoundTag anims = new CompoundTag();
      this.animations.forEach((name, value) -> {
         CompoundTag a = new CompoundTag();
         a.put("From", list(value.from));
         a.put("To", list(value.to));
         a.putInt("Duration", value.duration);
         a.putString("Easing", value.easing);
         a.putFloat("Start", value.start);
         if (this.positionAnimation != null && name.equals("WorldPosition")) {
            a.put("PreciseFrom", positionTag(this.positionAnimation.from));
            a.put("PreciseTo", positionTag(this.positionAnimation.to));
         }

         anims.put(name, a);
      });
      tag.put("Animations", anims);
      return tag;
   }

   public static ShaderInstance read(CompoundTag tag, ShaderManager manager) {
      ShaderInstance instance = new ShaderInstance(tag.getUUID("Token"), manager.get(tag.getString("Id")), tag.getString("Target"));
      instance.state = tag.getString("State");
      instance.setDuration(tag.getInt("Duration"));
      instance.setFadeIn(tag.getInt("FadeIn"));
      instance.setFadeOut(tag.getInt("FadeOut"));
      if (!Set.of("LOADING", "READY", "PLAYING", "PAUSED", "STOPPING", "STOPPED", "ERROR").contains(instance.state)) {
         throw new IllegalArgumentException("Unknown shader state");
      }

      if (instance.target.equals("post") == instance.definition.type.equals("POST")
         && (instance.target.equals("post") || instance.target.matches("(entity|item):[0-9a-f-]{36}|block:[a-z0-9_.-]+:[a-z0-9_./-]+:-?[0-9]+"))) {
         instance.setPriority(tag.getInt("Priority"));
         instance.setSpeed(tag.getFloat("Speed"));
         instance.setTime(tag.getFloat("Time"));
         instance.loop = tag.getBoolean("Loop") && instance.definition.loop;
         instance.stopping = tag.getInt("Stopping");
         if (tag.hasUUID("FollowEntity")) {
            instance.followEntity = tag.getUUID("FollowEntity");
         }

         if (instance.stopping >= -1 && instance.stopping <= 1000000) {
            CompoundTag params = tag.getCompound("Uniforms");

            for (String name : params.getAllKeys()) {
               float[] value = array(params.getList(name, 5));
               instance.definition.validate(name, value);
               instance.uniforms.put(name, value);
            }

            if (instance.worldPosition != null) {
               if (tag.contains("PreciseWorldPosition", 9)) {
                  double[] precise = positionArray(tag.getList("PreciseWorldPosition", 6));
                  instance.definition.validate("WorldPosition", floats(precise));
                  instance.worldPosition = new Vec3(precise[0], precise[1], precise[2]);
               } else if (params.contains("WorldPosition")) {
                  float[] xyz = instance.uniforms.get("WorldPosition");
                  instance.worldPosition = new Vec3(xyz[0], xyz[1], xyz[2]);
               }
            }

            CompoundTag textures = tag.getCompound("Textures");

            for (String name : textures.getAllKeys()) {
               if (!instance.hasTexture(name)) {
                  throw new IllegalArgumentException("Unknown sampler " + name);
               }

               instance.textures.put(name, ShaderDefinition.resource(textures.getString(name)));
            }

            CompoundTag anims = tag.getCompound("Animations");

            for (String name : anims.getAllKeys()) {
               CompoundTag a = anims.getCompound(name);
               boolean precise = name.equals("WorldPosition") && a.contains("PreciseFrom", 9);
               instance.animateUniform(
                  name,
                  precise ? positionArray(a.getList("PreciseFrom", 6)) : array(a.getList("From", 5)),
                  precise ? positionArray(a.getList("PreciseTo", 6)) : array(a.getList("To", 5)),
                  a.getInt("Duration"),
                  a.getString("Easing")
               );
               ShaderInstance.Animation value = instance.animations.get(name);
               instance.animations.put(name, new ShaderInstance.Animation(value.from, value.to, value.duration, value.easing, a.getFloat("Start")));
            }

            instance.worldPosition = instance.worldPosition(0.0F);
            return instance;
         } else {
            throw new IllegalArgumentException("Invalid stopping time");
         }
      } else {
         throw new IllegalArgumentException("Invalid shader target/type");
      }
   }

   public record Animation(float[] from, float[] to, int duration, String easing, float start) {
      private float progress(float now) {
         float p = Math.max(0.0F, Math.min(1.0F, (now - this.start) / this.duration));

         return switch (this.easing) {
            case "easeIn" -> p * p;
            case "easeOut" -> 1.0F - (1.0F - p) * (1.0F - p);
            case "easeInOut" -> p < 0.5F ? 2.0F * p * p : 1.0F - 2.0F * (1.0F - p) * (1.0F - p);
            case "smoothstep" -> p * p * (3.0F - 2.0F * p);
            default -> p;
         };
      }

      public float[] value(float now) {
         float p = this.progress(now);
         float[] value = new float[this.from.length];

         for (int i = 0; i < value.length; i++) {
            value[i] = this.from[i] + (this.to[i] - this.from[i]) * p;
         }

         return value;
      }
   }

   private record PositionAnimation(Vec3 from, Vec3 to) {
   }
}
