package top.cnpcplus.script.tools;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import noppes.npcs.api.IWorld;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.entity.IEntity;

public final class ScriptEntities {
   public ScriptEntities.Query from(IWorld world) {
      return new ScriptEntities.Query(ScriptWorld.level(world));
   }

   public ScriptEntities.EntitySnapshot snapshot(IEntity<?> wrapper) {
      ScriptWorld.server();
      Entity entity = wrapper.getMCEntity();
      return new ScriptEntities.EntitySnapshot(
         entity.getUUID().toString(),
         BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
         entity.getName().getString(),
         ScriptWorld.position(entity.position()),
         entity.isAlive(),
         List.copyOf(entity.getTags())
      );
   }

   public record EntitySnapshot(String uuid, String typeId, String name, Position position, boolean alive, List<String> tags) {
   }

   public static final class Query {
      private final ServerLevel world;
      private final List<Predicate<Entity>> filters = new ArrayList<>();
      private Position sort;
      private boolean descending;
      private int limit = Integer.MAX_VALUE;

      Query(ServerLevel world) {
         this.world = world;
      }

      public ScriptEntities.Query within(Position center, double radius) {
         return this.radius(center, radius, false);
      }

      public ScriptEntities.Query withinHorizontal(Position center, double radius) {
         return this.radius(center, radius, true);
      }

      private ScriptEntities.Query radius(Position center, double radius, boolean horizontal) {
         if (Double.isFinite(radius) && !(radius < 0.0) && ScriptWorld.valid(center)) {
            this.filters.add(entity -> {
               double dx = entity.getX() - center.x();
               double dz = entity.getZ() - center.z();
               double dy = horizontal ? 0.0 : entity.getY() - center.y();
               return dx * dx + dy * dy + dz * dz <= radius * radius;
            });
            return this;
         } else {
            throw new IllegalArgumentException("Invalid center or radius");
         }
      }

      public ScriptEntities.Query withinBox(Position min, Position max) {
         if (ScriptWorld.valid(min) && ScriptWorld.valid(max) && !(min.x() > max.x()) && !(min.y() > max.y()) && !(min.z() > max.z())) {
            this.filters
               .add(
                  entity -> entity.getX() >= min.x()
                     && entity.getX() <= max.x()
                     && entity.getY() >= min.y()
                     && entity.getY() <= max.y()
                     && entity.getZ() >= min.z()
                     && entity.getZ() <= max.z()
               );
            return this;
         } else {
            throw new IllegalArgumentException("Invalid box bounds");
         }
      }

      public ScriptEntities.Query whereType(String typeId) {
         ResourceLocation id = ResourceLocation.parse(typeId);
         this.filters.add(entity -> BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(id));
         return this;
      }

      public ScriptEntities.Query whereName(String name) {
         this.filters.add(entity -> entity.getName().getString().equals(name));
         return this;
      }

      public ScriptEntities.Query whereTag(String tag) {
         this.filters.add(entity -> entity.getTags().contains(tag));
         return this;
      }

      public ScriptEntities.Query whereAlive(boolean alive) {
         this.filters.add(entity -> entity.isAlive() == alive);
         return this;
      }

      public ScriptEntities.Query where(Predicate<IEntity<?>> predicate) {
         this.filters.add(entity -> predicate.test(NpcAPI.Instance().getIEntity(entity)));
         return this;
      }

      public ScriptEntities.Query excluding(IEntity<?> wrapper) {
         ScriptWorld.server();
         Entity ignored = wrapper.getMCEntity();
         this.filters.add(entity -> entity != ignored);
         return this;
      }

      public ScriptEntities.Query excludingTypes(String[] typeIds) {
         Set<ResourceLocation> ids = Arrays.stream(typeIds).<ResourceLocation>map(ResourceLocation::parse).collect(Collectors.toSet());
         this.filters.add(entity -> !ids.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())));
         return this;
      }

      public ScriptEntities.Query sortByDistance(Position origin) {
         this.sort = origin;
         this.descending = false;
         return this;
      }

      public ScriptEntities.Query sortByDistanceDescending(Position origin) {
         this.sort = origin;
         this.descending = true;
         return this;
      }

      public ScriptEntities.Query limit(int count) {
         if (count < 0) {
            throw new IllegalArgumentException("count must be nonnegative");
         }

         this.limit = count;
         return this;
      }

      public IEntity<?> findFirst() {
         return this.first(this.select(this.sort, this.descending, Math.min(1, this.limit)));
      }

      public IEntity<?> findNearest(Position origin) {
         return this.first(this.select(origin, false, Math.min(1, this.limit)));
      }

      public IEntity<?>[] findAll() {
         return this.select(this.sort, this.descending, this.limit).stream().map(NpcAPI.Instance()::getIEntity).toArray(IEntity[]::new);
      }

      public int count() {
         return this.select(null, false, this.limit).size();
      }

      public boolean exists() {
         return !this.select(null, false, Math.min(1, this.limit)).isEmpty();
      }

      private IEntity<?> first(List<Entity> result) {
         return result.isEmpty() ? null : NpcAPI.Instance().getIEntity(result.get(0));
      }

      private List<Entity> select(Position origin, boolean reverse, int count) {
         if (ScriptWorld.server().getLevel(this.world.dimension()) != this.world) {
            throw new IllegalStateException("CNPCPLUS.WORLD.UNAVAILABLE");
         }

         if (count == 0) {
            return List.of();
         }

         List<Entity> result = new ArrayList<>();

         for (Entity entity : this.world.getAllEntities()) {
            if (!entity.isRemoved() && this.filters.stream().allMatch(filter -> filter.test(entity))) {
               result.add(entity);
            }

            if (origin == null && result.size() == count) {
               break;
            }
         }

         if (origin != null) {
            Comparator<Entity> distance = Comparator.comparingDouble(entityx -> entityx.distanceToSqr(origin.x(), origin.y(), origin.z()));
            result.sort((reverse ? distance.reversed() : distance).thenComparing(Entity::getUUID));
         }

         return result.subList(0, Math.min(count, result.size()));
      }
   }
}
