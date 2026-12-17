package mchorse.blockbuster.client.video;

import java.util.List;

public interface FramebufferGl
{
    /** The framebuffer the client currently renders into. */
    Object currentTarget();

    /** Reassign the client's active framebuffer (the access-widened field). */
    void setTarget(Object framebuffer);

    List<Object> subFramebuffers();

    /** Resize a framebuffer to {@code width x height}. */
    void resize(Object framebuffer, int width, int height);

    /** This framebuffer's current texture width. */
    int width(Object framebuffer);

    /** This framebuffer's current texture height. */
    int height(Object framebuffer);

    /** Bind a framebuffer for writing (clears/sets viewport). */
    void beginWrite(Object framebuffer);

    /** Blit a framebuffer to the screen as a preview at the given size. */
    void draw(Object framebuffer, int width, int height);
}
