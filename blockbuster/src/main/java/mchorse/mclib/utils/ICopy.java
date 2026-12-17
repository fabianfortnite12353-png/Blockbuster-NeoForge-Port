package mchorse.mclib.utils;

public interface ICopy<T>
{
    T copy();

    default void copy(T origin)
    { }
}
