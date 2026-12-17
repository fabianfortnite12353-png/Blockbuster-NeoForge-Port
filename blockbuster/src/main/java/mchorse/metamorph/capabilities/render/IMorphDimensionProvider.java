package mchorse.metamorph.capabilities.render;

public interface IMorphDimensionProvider
{
    void metamorph$applyMorphSize(float width, float height, float eyeHeight, boolean applyEye);

    void metamorph$clearMorphSize();

    boolean metamorph$hasMorphSize();

    float metamorph$morphWidth();

    float metamorph$morphHeight();

    float metamorph$morphEyeHeight();

    boolean metamorph$applyMorphEye();
}
