package net.mehvahdjukaar.supplementaries.common.utils.fake_level;

import net.mehvahdjukaar.moonlight.api.misc.fake_level.FakeLevel;
import net.mehvahdjukaar.moonlight.api.misc.fake_level.FakeLevelManager;
import net.mehvahdjukaar.moonlight.api.misc.fake_level.FakeServerLevel;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public interface IEntityInterceptFakeLevel {
   static <L extends Level & IEntityInterceptFakeLevel> L get(Level level) {
      return (L)FakeLevelManager.get("projectile_test_level", level, IEntityInterceptFakeLevel.ClientSide::new, IEntityInterceptFakeLevel.ServerSide::new);
   }

   void setup();

   @Nullable
   Entity getIntercepted();

   Level cast();

   class ClientSide extends FakeLevel implements IEntityInterceptFakeLevel {
      @Nullable
      public Entity projectile = null;

      public ClientSide(String name, RegistryAccess ra) {
         super(true, name, ra);
      }

      @Override
      public void setup() {
         this.projectile = null;
      }

      @Override
      public Level cast() {
         return this;
      }

      @Nullable
      @Override
      public Entity getIntercepted() {
         return this.projectile;
      }

      public boolean addFreshEntity(Entity entity) {
         this.projectile = entity;
         return true;
      }
   }

   class ServerSide extends FakeServerLevel implements IEntityInterceptFakeLevel {
      @Nullable
      public Entity projectile = null;

      public ServerSide(String name, ServerLevel original) {
         super(name, original);
      }

      @Override
      public void setup() {
         this.projectile = null;
      }

      @Override
      public Level cast() {
         return this;
      }

      public boolean addFreshEntity(Entity entity) {
         this.projectile = entity;
         return true;
      }

      @Nullable
      @Override
      public Entity getIntercepted() {
         return this.projectile;
      }
   }
}
