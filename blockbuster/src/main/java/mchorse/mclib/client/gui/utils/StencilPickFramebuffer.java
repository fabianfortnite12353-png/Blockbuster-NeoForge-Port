package mchorse.mclib.client.gui.utils;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.nio.ByteBuffer;

public class StencilPickFramebuffer
{
    private int fbo = -1;
    private int colorBuffer = -1;
    private int depthStencilBuffer = -1;

    private int width;
    private int height;

    /** Whether the framebuffer is allocated and complete at the given size. */
    public boolean isReady(int width, int height)
    {
        return this.fbo > 0 && this.width == width && this.height == height;
    }

    public boolean setup(int width, int height)
    {
        if (width <= 0 || height <= 0)
        {
            return false;
        }

        if (this.isReady(width, height))
        {
            return true;
        }

        this.delete();

        try
        {
            this.fbo = GL30.glGenFramebuffers();
            this.colorBuffer = GL30.glGenRenderbuffers();
            this.depthStencilBuffer = GL30.glGenRenderbuffers();

            int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);

            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, this.fbo);

            GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, this.colorBuffer);
            GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, GL11.GL_RGBA8, width, height);
            GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL30.GL_RENDERBUFFER, this.colorBuffer);

            GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, this.depthStencilBuffer);
            GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, GL30.GL_DEPTH24_STENCIL8, width, height);
            GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_STENCIL_ATTACHMENT, GL30.GL_RENDERBUFFER, this.depthStencilBuffer);

            int status = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);

            GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, 0);
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);

            if (status != GL30.GL_FRAMEBUFFER_COMPLETE)
            {
                this.delete();

                return false;
            }

            this.width = width;
            this.height = height;

            return true;
        }
        catch (Throwable t)
        {
            this.delete();

            return false;
        }
    }

    public int bindAndClear()
    {
        if (this.fbo <= 0)
        {
            return -1;
        }

        try
        {
            int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);

            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, this.fbo);
            GL11.glClearStencil(0);
            GL11.glClearDepth(1.0D);
            GL11.glClearColor(0F, 0F, 0F, 0F);
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_STENCIL_BUFFER_BIT);

            return previous;
        }
        catch (Throwable t)
        {
            return -1;
        }
    }

    public void unbind(int previous)
    {
        if (previous < 0)
        {
            return;
        }

        try
        {
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
        }
        catch (Throwable t)
        {}
    }

    public int readStencil(int x, int y)
    {
        try
        {
            ByteBuffer buffer = ByteBuffer.allocateDirect(1);

            GL11.glReadPixels(x, y, 1, 1, GL11.GL_STENCIL_INDEX, GL11.GL_UNSIGNED_BYTE, buffer);
            buffer.rewind();

            return buffer.get() & 0xFF;
        }
        catch (Throwable t)
        {
            return -1;
        }
    }

    public void delete()
    {
        try
        {
            if (this.fbo > 0)
            {
                GL30.glDeleteFramebuffers(this.fbo);
            }

            if (this.colorBuffer > 0)
            {
                GL30.glDeleteRenderbuffers(this.colorBuffer);
            }

            if (this.depthStencilBuffer > 0)
            {
                GL30.glDeleteRenderbuffers(this.depthStencilBuffer);
            }
        }
        catch (Throwable t)
        {}

        this.fbo = -1;
        this.colorBuffer = -1;
        this.depthStencilBuffer = -1;
        this.width = 0;
        this.height = 0;
    }
}
