package com.mrcrayfish.furniture.refurbished.computer.app;

import com.google.common.base.Preconditions;
import com.mrcrayfish.furniture.refurbished.blockentity.IComputer;
import com.mrcrayfish.furniture.refurbished.computer.IService;
import com.mrcrayfish.furniture.refurbished.computer.Program;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessagePaddleBall;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.joml.Intersectionf;
import org.joml.Math;
import org.joml.Vector2f;

public class PaddleBall extends Program {
   public static final PaddleBall.MatchmakingService SERVICE = new PaddleBall.MatchmakingService();
   public static final int BOARD_WIDTH = 200;
   public static final int BOARD_HEIGHT = 100;
   public static final int PADDLE_WIDTH = 4;
   public static final int PADDLE_HEIGHT = 28;
   public static final float PADDLE_SPEED = 4.0F;
   public static final int RESET_COOLDOWN = 40;
   public static final int POINTS_TO_WIN = 7;
   public static final byte EVENT_GAME_START = 1;
   public static final byte EVENT_GAME_SIDE_LEFT = 2;
   public static final byte EVENT_GAME_SIDE_RIGHT = 3;
   public static final byte EVENT_GAME_WIN = 4;
   public static final byte EVENT_GAME_LOSE = 5;
   public static final byte EVENT_GAME_ROUND_WIN = 6;
   public static final byte EVENT_GAME_ROUND_LOSE = 7;
   public static final byte EVENT_GAME_OPPONENT_LEFT = 8;
   public static final byte EVENT_SOUND_HIT = 40;
   private PaddleBall.State state = PaddleBall.State.MAIN_MENU;
   @Nullable
   private PaddleBall.Game activeGame;
   @Nullable
   private PaddleBall.PlayerController controller;

   public PaddleBall(ResourceLocation id, IComputer computer) {
      super(id, computer);
   }

   @Override
   public void tick() {
      if (this.computer.isServer() && this.activeGame != null && (this.computer.getUser() == null || this.activeGame.finished)) {
         this.state = PaddleBall.State.MAIN_MENU;
         this.activeGame = null;
         this.controller = null;
      }
   }

   @Override
   public void onClose(boolean remote) {
      this.activeGame = null;
   }

   public void update(PaddleBall.Action action, byte data) {
      if (action == PaddleBall.Action.JOIN_GAME && this.activeGame == null) {
         if (data == 0) {
            this.controller = new PaddleBall.PlayerController(this.computer.getUser(), this);
            SERVICE.createAiGame(this.controller);
            this.state = PaddleBall.State.IN_GAME;
         } else if (data == 1) {
            this.controller = new PaddleBall.PlayerController(this.computer.getUser(), this);
            PaddleBall.Game game = SERVICE.createMultiplayerGame(this.controller);
            this.state = game.isRunning() ? PaddleBall.State.IN_GAME : PaddleBall.State.PENDING;
         }
      } else if (action == PaddleBall.Action.UPDATE_STATE) {
         if (data == 0) {
            this.state = PaddleBall.State.MAIN_MENU;
            this.activeGame = null;
            this.controller = null;
         } else if (data == 1) {
            this.state = PaddleBall.State.PENDING;
         } else if (data == 2) {
            this.state = PaddleBall.State.IN_GAME;
         }
      } else if (action == PaddleBall.Action.INPUT && this.controller != null) {
         this.controller.setInputUp(data == 1);
         this.controller.setInputDown(data == 2);
      }
   }

   public enum Action {
      JOIN_GAME,
      UPDATE_STATE,
      INPUT;
   }

   protected static class AiController extends PaddleBall.Controller {
      @Override
      protected String getName() {
         return "AI";
      }

      @Override
      public boolean isPlaying() {
         return true;
      }

      @Override
      public void update() {
         if (!this.game.freezePaddles && this.game.ball.velocity.x > 0.0F) {
            float tolerance = this.game.difficulty.aiTolerance;
            float paddleSpeed = this.game.difficulty.aiPaddleSpeed;
            if (this.game.ball.pos.y < this.pos.y + 14.0F - tolerance) {
               this.pos.y = this.pos.y - Math.min(paddleSpeed, this.pos.y + 14.0F - this.game.ball.pos.y);
            } else if (this.game.ball.pos.y > this.pos.y + 14.0F + tolerance) {
               this.pos.y = this.pos.y + Math.min(paddleSpeed, this.game.ball.pos.y - this.pos.y + 14.0F);
            }

            this.pos.y = Mth.clamp(this.pos.y, 3.0F, 69.0F);
            this.updateBoundingBox(this.pos.x, this.pos.y);
         }
      }
   }

   public static class Ball extends PaddleBall.GameObject {
      protected Vector2f velocity = new Vector2f();

      protected Ball(PaddleBall.Game game) {
         super(4.0F, 4.0F);
         this.game = game;
         this.pos = new Vector2f(100.0F, 48.0F);
         this.updateBoundingBox();
      }

      public void randomVelocity() {
         this.velocity.x = 8.0F;
         this.reflectYVelocity(this.game.random.nextFloat());
      }

      public void move() {
         this.pos.add(this.velocity);
         this.updateBoundingBox();
         if (this.performCollision()) {
            this.game.sendUpdateToPlayers(PaddleBall.UpdateType.BALL);
            this.game.sendEventToPlayers((byte)40);
         }
      }

      @Override
      protected void updateBoundingBox() {
         this.updateBoundingBox(this.pos.x - 2.0F, this.pos.y - 2.0F);
      }

      public void reflectYVelocity(float hit) {
         hit = Math.clamp(hit, 0.0F, 1.0F);
         hit = (hit - 0.5F) * 2.0F;
         this.velocity.y = this.game.difficulty.ballYSpeed * hit;
      }

      private boolean performCollision() {
         boolean collided = false;
         if (this.velocity.y < 0.0F && this.y1 < 0.0F) {
            float startX = -100.0F;
            float endX = 300.0F;
            Vector2f point = new Vector2f();
            if (Intersectionf.intersectLineLine(startX, 0.0F, endX, 0.0F, this.x1, this.y1, this.x1 - this.velocity.x, this.y1 - this.velocity.y, point)) {
               this.pos.x = point.x + 2.0F;
               this.pos.y = point.y + 2.0F;
               this.velocity.y = -this.velocity.y;
               this.updateBoundingBox();
               collided = true;
            }
         }

         if (this.velocity.y > 0.0F && this.y2 > 100.0F) {
            float startX = -100.0F;
            float endX = 300.0F;
            Vector2f point = new Vector2f();
            if (Intersectionf.intersectLineLine(startX, 100.0F, endX, 100.0F, this.x2, this.y2, this.x2 - this.velocity.x, this.y2 - this.velocity.y, point)) {
               this.pos.x = point.x - 2.0F;
               this.pos.y = point.y - 2.0F;
               this.velocity.y = -this.velocity.y;
               this.updateBoundingBox();
               collided = true;
            }
         }

         if (this.velocity.x < 0.0F && this.x1 < this.game.host.x2) {
            boolean checkBottomCorner = true;
            Vector2f point = new Vector2f();
            if (Intersectionf.intersectLineLine(
                  this.game.host.x2,
                  this.game.host.y1,
                  this.game.host.x2,
                  this.game.host.y2,
                  this.x1,
                  this.y1,
                  this.x1 - this.velocity.x,
                  this.y1 - this.velocity.y,
                  point
               )
               && point.y >= this.game.host.y1
               && point.y < this.game.host.y2) {
               this.pos.x = point.x + 2.0F;
               this.pos.y = point.y + 2.0F;
               this.velocity.x = -this.velocity.x;
               this.reflectYVelocity((this.pos.y - this.game.host.y1) / 28.0F);
               this.updateBoundingBox();
               collided = true;
               checkBottomCorner = false;
            }

            if (checkBottomCorner
               && Intersectionf.intersectLineLine(
                  this.game.host.x2,
                  this.game.host.y1,
                  this.game.host.x2,
                  this.game.host.y2,
                  this.x1,
                  this.y2,
                  this.x1 - this.velocity.x,
                  this.y2 - this.velocity.y,
                  point
               )
               && point.y > this.game.host.y1
               && point.y < this.game.host.y2) {
               this.pos.x = point.x + 2.0F;
               this.pos.y = point.y - 2.0F;
               this.velocity.x = -this.velocity.x;
               this.reflectYVelocity((this.pos.y - this.game.host.y1) / 28.0F);
               this.updateBoundingBox();
               collided = true;
            }
         }

         if (this.velocity.x > 0.0F && this.x2 > this.game.opponent.x1) {
            boolean checkBottomCorner = true;
            Vector2f point = new Vector2f();
            if (Intersectionf.intersectLineLine(
                  this.game.opponent.x1,
                  this.game.opponent.y1,
                  this.game.opponent.x1,
                  this.game.opponent.y2,
                  this.x2,
                  this.y1,
                  this.x2 - this.velocity.x,
                  this.y1 - this.velocity.y,
                  point
               )
               && point.y > this.game.opponent.y1
               && point.y < this.game.opponent.y2) {
               this.pos.x = point.x - 2.0F;
               this.pos.y = point.y + 2.0F;
               this.velocity.x = -this.velocity.x;
               this.reflectYVelocity((this.pos.y - this.game.opponent.y1) / 28.0F);
               this.updateBoundingBox();
               collided = true;
               checkBottomCorner = false;
            }

            if (checkBottomCorner
               && Intersectionf.intersectLineLine(
                  this.game.opponent.x1,
                  this.game.opponent.y1,
                  this.game.opponent.x1,
                  this.game.opponent.y2,
                  this.x2,
                  this.y2,
                  this.x2 - this.velocity.x,
                  this.y2 - this.velocity.y,
                  point
               )
               && point.y >= this.game.opponent.y1
               && point.y <= this.game.opponent.y2) {
               this.pos.x = point.x - 2.0F;
               this.pos.y = point.y - 2.0F;
               this.velocity.x = -this.velocity.x;
               this.reflectYVelocity((this.pos.y - this.game.opponent.y1) / 28.0F);
               this.updateBoundingBox();
               collided = true;
            }
         }

         return collided;
      }
   }

   protected abstract static class Controller extends PaddleBall.GameObject {
      protected PaddleBall.Side side = PaddleBall.Side.LEFT;
      protected int score;

      public Controller() {
         super(4.0F, 28.0F);
         this.moveToCenter();
      }

      protected abstract boolean isPlaying();

      protected abstract void update();

      protected abstract String getName();

      public void setSide(PaddleBall.Side side) {
         this.side = side;
         if (this.pos != null) {
            this.pos.x = side.getPosition();
         }
      }

      public void moveToCenter() {
         this.pos = new Vector2f(this.side.getPosition(), 36.0F);
         this.updateBoundingBox();
      }

      public void sendUpdate(PaddleBall.UpdateType type) {
      }

      public void sendEvent(byte event) {
      }
   }

   public enum Difficulty {
      EASY(3.5F, 4.0F, 5.0F),
      MEDIUM(4.0F, 8.0F, 6.0F),
      HARD(5.0F, 15.0F, 8.0F);

      private final float aiPaddleSpeed;
      private final float aiTolerance;
      private final float ballYSpeed;

      Difficulty(float aiPaddleSpeed, float aiTolerance, float ballYSpeed) {
         this.aiPaddleSpeed = aiPaddleSpeed;
         this.aiTolerance = aiTolerance;
         this.ballYSpeed = ballYSpeed;
      }
   }

   protected static class Game {
      private final RandomSource random = RandomSource.create();
      private final PaddleBall.Controller host;
      private PaddleBall.Controller opponent;
      private PaddleBall.Ball ball;
      private PaddleBall.Difficulty difficulty;
      private boolean running;
      private boolean freezePaddles;
      private boolean finished;
      private int cooldown;

      private Game(PaddleBall.PlayerController controller) {
         this.host = controller;
         controller.setSide(PaddleBall.Side.LEFT);
         controller.setGame(this);
      }

      public PaddleBall.Controller getHost() {
         return this.host;
      }

      public boolean isRunning() {
         return this.running;
      }

      public boolean isFinished() {
         return this.finished;
      }

      public void setDifficulty(PaddleBall.Difficulty difficulty) {
         this.difficulty = difficulty;
      }

      public void join(PaddleBall.Controller controller) {
         if (this.opponent == null) {
            controller.setGame(this);
            controller.setSide(PaddleBall.Side.RIGHT);
            this.opponent = controller;
            this.startNewGame();
         }
      }

      @Nullable
      protected PaddleBall.Controller getOpponent(PaddleBall.Controller self) {
         return this.host == self ? this.opponent : this.host;
      }

      public void update() {
         if (this.host.isPlaying() && (this.opponent == null || this.opponent.isPlaying())) {
            if (this.running && !this.finished) {
               if (this.cooldown-- > 0) {
                  if (this.cooldown == 0) {
                     this.resetBoard();
                  }

                  return;
               }

               this.ball.move();
               this.host.update();
               this.opponent.update();
               this.sendUpdateToPlayers(PaddleBall.UpdateType.PADDLES);
               this.testForScore();
            }
         } else {
            this.sendEventToPlayers((byte)8);
            this.finished = true;
            this.running = false;
         }
      }

      private void startNewGame() {
         Preconditions.checkNotNull(this.opponent, "Game cannot be started without an opponent present");
         this.sendEventToPlayers((byte)1);
         this.host.sendEvent((byte)2);
         this.opponent.sendEvent((byte)3);
         this.ball = new PaddleBall.Ball(this);
         this.host.moveToCenter();
         this.opponent.moveToCenter();
         this.host.score = 0;
         this.opponent.score = 0;
         this.running = true;
         this.finished = false;
         this.freezePaddles = true;
         this.cooldown = 20;
         this.sendUpdateToPlayers(PaddleBall.UpdateType.BALL);
         this.sendUpdateToPlayers(PaddleBall.UpdateType.PADDLES);
         this.sendUpdateToPlayers(PaddleBall.UpdateType.OPPONENT_NAME);
      }

      private void resetBoard() {
         Preconditions.checkNotNull(this.opponent, "Board cannot be reset without an opponent present");
         this.ball = new PaddleBall.Ball(this);
         this.ball.randomVelocity();
         this.host.moveToCenter();
         this.opponent.moveToCenter();
         this.freezePaddles = false;
         this.sendUpdateToPlayers(PaddleBall.UpdateType.BALL);
         this.sendUpdateToPlayers(PaddleBall.UpdateType.PADDLES);
      }

      private void testForScore() {
         if (this.ball.x1 <= 0.0F) {
            this.opponent.sendEvent((byte)6);
            this.host.sendEvent((byte)7);
            if (this.scoreAndCooldown(this.opponent)) {
               this.opponent.sendEvent((byte)4);
               this.host.sendEvent((byte)5);
               this.finished = true;
            }
         } else if (this.ball.x2 >= 200.0F) {
            this.host.sendEvent((byte)6);
            this.opponent.sendEvent((byte)7);
            if (this.scoreAndCooldown(this.host)) {
               this.host.sendEvent((byte)4);
               this.opponent.sendEvent((byte)5);
               this.finished = true;
            }
         }
      }

      private boolean scoreAndCooldown(PaddleBall.Controller controller) {
         controller.score++;
         if (controller.score >= 7) {
            return true;
         }

         this.freezePaddles = true;
         this.cooldown = 40;
         return false;
      }

      private void sendUpdateToPlayers(PaddleBall.UpdateType type) {
         this.host.sendUpdate(type);
         if (this.opponent != null) {
            this.opponent.sendUpdate(type);
         }
      }

      private void sendEventToPlayers(byte event) {
         this.host.sendEvent(event);
         if (this.opponent != null) {
            this.opponent.sendEvent(event);
         }
      }

      public MessagePaddleBall.PaddlePosition createPaddlePositionMessage() {
         return new MessagePaddleBall.PaddlePosition(this.host.pos.y, this.opponent.pos.y);
      }

      public MessagePaddleBall.BallUpdate createBallUpdateMessage() {
         return new MessagePaddleBall.BallUpdate(this.ball.pos.x, this.ball.pos.y, this.ball.velocity.x, this.ball.velocity.y);
      }
   }

   protected abstract static class GameObject {
      protected final float width;
      protected final float height;
      protected float x1;
      protected float y1;
      protected float x2;
      protected float y2;
      protected Vector2f pos = new Vector2f();
      protected PaddleBall.Game game;

      public GameObject(float width, float height) {
         this.width = width;
         this.height = height;
         this.updateBoundingBox(0.0F, 0.0F);
      }

      protected void updateBoundingBox() {
         this.updateBoundingBox(this.pos.x, this.pos.y);
      }

      protected void updateBoundingBox(float x, float y) {
         this.x1 = x;
         this.y1 = y;
         this.x2 = x + this.width;
         this.y2 = y + this.height;
      }

      public void setGame(PaddleBall.Game game) {
         this.game = game;
      }
   }

   public static class MatchmakingService implements IService {
      private final Queue<PaddleBall.Game> pendingGames = new ArrayDeque<>();
      private final List<PaddleBall.Game> activeGames = new ArrayList<>();

      protected PaddleBall.Game createAiGame(PaddleBall.PlayerController controller) {
         PaddleBall.Game game = new PaddleBall.Game(controller);
         game.setDifficulty(PaddleBall.Difficulty.HARD);
         game.join(new PaddleBall.AiController());
         this.activeGames.add(game);
         return game;
      }

      protected PaddleBall.Game createMultiplayerGame(PaddleBall.PlayerController controller) {
         if (!this.pendingGames.isEmpty()) {
            PaddleBall.Game game = this.pendingGames.poll();
            game.join(controller);
            this.activeGames.add(game);
            return game;
         } else {
            PaddleBall.Game game = new PaddleBall.Game(controller);
            game.setDifficulty(PaddleBall.Difficulty.HARD);
            this.pendingGames.offer(game);
            return game;
         }
      }

      @Override
      public void tick() {
         this.pendingGames.removeIf(game -> !game.getHost().isPlaying());
         this.activeGames.removeIf(PaddleBall.Game::isFinished);
         this.activeGames.forEach(PaddleBall.Game::update);
      }
   }

   protected static class PlayerController extends PaddleBall.Controller {
      protected final Player player;
      protected final PaddleBall program;
      protected boolean inputUp;
      protected boolean inputDown;

      private PlayerController(Player player, PaddleBall program) {
         this.player = player;
         this.program = program;
      }

      public void setInputUp(boolean inputUp) {
         this.inputUp = inputUp;
      }

      public void setInputDown(boolean inputDown) {
         this.inputDown = inputDown;
      }

      @Override
      protected String getName() {
         return Optional.ofNullable(this.player.getGameProfile().getName()).orElse("Player");
      }

      @Override
      public boolean isPlaying() {
         IComputer computer = this.program.getComputer();
         return this.player.equals(computer.getUser()) && computer.getProgram() == this.program && this.program.activeGame == this.game;
      }

      @Override
      public void update() {
         if (!this.game.freezePaddles) {
            this.pos.y = this.pos.y + (this.inputUp && !this.inputDown ? -4.0F : (!this.inputUp && this.inputDown ? 4.0F : 0.0F));
            this.pos.y = Mth.clamp(this.pos.y, 3.0F, 69.0F);
            this.updateBoundingBox();
         }
      }

      @Override
      public void sendUpdate(PaddleBall.UpdateType type) {
         if (this.isPlaying()) {
            if (PaddleBall.UpdateType.BALL.is(type)) {
               ServerPlayer player = (ServerPlayer)this.player;
               Network.getPlay().sendToPlayer(() -> player, this.game.createBallUpdateMessage());
            }

            if (PaddleBall.UpdateType.PADDLES.is(type)) {
               ServerPlayer player = (ServerPlayer)this.player;
               Network.getPlay().sendToPlayer(() -> player, this.game.createPaddlePositionMessage());
            }

            if (PaddleBall.UpdateType.OPPONENT_NAME.is(type)) {
               PaddleBall.Controller opponent = this.game.getOpponent(this);
               if (opponent != null) {
                  ServerPlayer player = (ServerPlayer)this.player;
                  Network.getPlay().sendToPlayer(() -> player, new MessagePaddleBall.OpponentName(opponent.getName()));
               }
            }
         }
      }

      @Override
      public void sendEvent(byte event) {
         if (this.isPlaying()) {
            ServerPlayer player = (ServerPlayer)this.player;
            Network.getPlay().sendToPlayer(() -> player, new MessagePaddleBall.Event(event));
         }
      }

      @Override
      public void setGame(PaddleBall.Game game) {
         super.setGame(game);
         this.program.activeGame = game;
      }
   }

   public enum Side {
      LEFT(4),
      RIGHT(192);

      private final int position;

      Side(int position) {
         this.position = position;
      }

      public int getPosition() {
         return this.position;
      }
   }

   public enum State {
      MAIN_MENU,
      PENDING,
      IN_GAME;
   }

   public enum UpdateType {
      BALL,
      PADDLES,
      OPPONENT_NAME;

      public boolean is(PaddleBall.UpdateType type) {
         return this == type;
      }
   }
}
