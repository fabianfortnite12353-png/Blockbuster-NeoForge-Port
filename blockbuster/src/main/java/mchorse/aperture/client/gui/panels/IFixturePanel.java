package mchorse.aperture.client.gui.panels;

import mchorse.aperture.camera.fixtures.AbstractFixture;
import mchorse.aperture.camera.fixtures.PathFixture;

public interface IFixturePanel<T extends AbstractFixture>
{
    public void select(T fixture, long duration);

    public long currentOffset();
}
