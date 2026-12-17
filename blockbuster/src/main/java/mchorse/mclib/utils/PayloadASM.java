package mchorse.mclib.utils;

import mchorse.mclib.McLib;

import java.util.function.IntSupplier;

public class PayloadASM
{
    public static final int MIN_SIZE = 32767;

    public static IntSupplier maxPacketSize = () -> McLib.maxPacketSize.get();

    public static int getPayloadSize()
    {
        return Math.max(MIN_SIZE, maxPacketSize == null ? MIN_SIZE : maxPacketSize.getAsInt());
    }
}
