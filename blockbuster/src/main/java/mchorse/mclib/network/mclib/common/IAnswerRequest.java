package mchorse.mclib.network.mclib.common;

import mchorse.mclib.network.IMessage;

import java.io.Serializable;
import java.util.NoSuchElementException;
import java.util.Optional;

public interface IAnswerRequest<T extends Serializable> extends IMessage
{
    void setCallbackID(int callbackID);

    Optional<Integer> getCallbackID();

    PacketAnswer<T> getAnswer(T value) throws NoSuchElementException;
}
