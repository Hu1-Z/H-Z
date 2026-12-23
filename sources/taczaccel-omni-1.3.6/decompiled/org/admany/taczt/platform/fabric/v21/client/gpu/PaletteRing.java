package org.admany.taczt.platform.fabric.v21.client.gpu;

import java.nio.ByteBuffer;
import org.lwjgl.opengl.ARBBufferStorage;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.MemoryUtil;

public final class PaletteRing implements AutoCloseable {
   public final int buffer;
   public final int texture;
   public final int slotBytes;
   public final boolean persistent;
   private final ByteBuffer memory;
   private final long[] fences = new long[3];
   private int slot = -1;
   private int cursor;
   private int start;
   private boolean ready;
   public long busyFrames;

   public PaletteRing(boolean requestPersistent) {
      GLCapabilities caps = GL.getCapabilities();
      this.persistent = requestPersistent && (caps.OpenGL44 || caps.GL_ARB_buffer_storage);
      int requestedMiB = Math.max(1, Math.min(16, Integer.getInteger("taczt.render.paletteMiB", 8)));
      this.slotBytes = Math.min(requestedMiB * 1024 * 1024, GL11.glGetInteger(35883) / 3 * 16) & -256;
      if (this.slotBytes < 256) {
         throw new IllegalStateException("Texture buffer limit too small");
      }

      this.buffer = GL15.glGenBuffers();
      this.texture = GL11.glGenTextures();
      int previous = GL11.glGetInteger(35882);
      int oldTexture = GL11.glGetInteger(35884);
      ByteBuffer allocated = null;

      try {
         GL15.glBindBuffer(35882, this.buffer);
         if (this.persistent) {
            int flags = 194;
            ARBBufferStorage.glBufferStorage(35882, this.slotBytes * 3L, flags);
            allocated = GL30.glMapBufferRange(35882, 0L, this.slotBytes * 3L, flags);
            if (allocated == null) {
               throw new IllegalStateException("Palette mapping failed");
            }
         } else {
            GL15.glBufferData(35882, this.slotBytes * 3L, 35040);
            allocated = MemoryUtil.memAlloc(this.slotBytes * 3);
         }

         GL11.glBindTexture(35882, this.texture);
         GL31.glTexBuffer(35882, 34836, this.buffer);
         this.memory = allocated;
      } catch (Throwable failure) {
         if (allocated != null) {
            if (this.persistent) {
               GL15.glUnmapBuffer(35882);
            } else {
               MemoryUtil.memFree(allocated);
            }
         }

         GL11.glDeleteTextures(this.texture);
         GL15.glDeleteBuffers(this.buffer);
         throw failure;
      } finally {
         GL11.glBindTexture(35882, oldTexture);
         GL15.glBindBuffer(35882, previous);
      }
   }

   public boolean begin() {
      this.slot = (this.slot + 1) % 3;
      if (this.fences[this.slot] != 0L) {
         int status = GL32.glClientWaitSync(this.fences[this.slot], 0, 0L);
         if (status != 37146 && status != 37148) {
            this.busyFrames++;
            return this.ready = false;
         }

         GL32.glDeleteSync(this.fences[this.slot]);
         this.fences[this.slot] = 0L;
      }

      if (!this.persistent) {
         int previous = GL11.glGetInteger(35882);
         GL15.glBindBuffer(35882, this.buffer);
         GL15.glBufferData(35882, this.slotBytes * 3L, 35040);
         GL15.glBindBuffer(35882, previous);
      }

      this.cursor = this.start = this.slot * this.slotBytes;
      return this.ready = true;
   }

   public int reserve(int bytes) {
      if (this.ready && bytes > 0 && bytes <= this.start + this.slotBytes - this.cursor) {
         int offset = this.cursor;
         this.cursor += bytes;
         MemoryUtil.memSet(MemoryUtil.memAddress(this.memory) + offset, 0, bytes);
         return offset;
      } else {
         return -1;
      }
   }

   public ByteBuffer memory() {
      return this.memory;
   }

   public void upload(int offset, int bytes) {
      if (!this.persistent) {
         int previous = GL11.glGetInteger(35882);
         GL15.glBindBuffer(35882, this.buffer);
         GL15.glBufferSubData(35882, offset, MemoryUtil.memSlice(this.memory, offset, bytes));
         GL15.glBindBuffer(35882, previous);
      }
   }

   public void end() {
      if (this.ready && this.cursor > this.start) {
         this.fences[this.slot] = GL32.glFenceSync(37143, 0);
      }

      this.ready = false;
   }

   @Override
   public void close() {
      for (long fence : this.fences) {
         if (fence != 0L) {
            GL32.glDeleteSync(fence);
         }
      }

      if (this.persistent) {
         int previous = GL11.glGetInteger(35882);
         GL15.glBindBuffer(35882, this.buffer);
         GL15.glUnmapBuffer(35882);
         GL15.glBindBuffer(35882, previous);
      } else {
         MemoryUtil.memFree(this.memory);
      }

      GL11.glDeleteTextures(this.texture);
      GL15.glDeleteBuffers(this.buffer);
   }
}
