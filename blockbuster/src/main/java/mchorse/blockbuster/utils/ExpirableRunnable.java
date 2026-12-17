package mchorse.blockbuster.utils;

import mchorse.blockbuster.events.TickHandler;

public abstract class ExpirableRunnable implements TickHandler.IRunnable
{
    public boolean isDead;
    public int age;
    public int lifetime;

    public ExpirableRunnable(int lifetime)
    {
        this.lifetime = lifetime;
    }

    public int getAge()
    {
        return this.age;
    }

    public int getLifetime()
    {
        return this.lifetime;
    }

    public void setLifetime(int lifetime)
    {
        this.lifetime = lifetime;
    }

    @Override
    public void run()
    {
        if (this.age >= this.lifetime)
        {
            this.isDead = true;
        }

        this.age += 1;
    }

    @Override
    public boolean shouldRemove()
    {
        return this.isDead;
    }
}
