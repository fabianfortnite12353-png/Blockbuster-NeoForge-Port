package mchorse.metamorph.api.events;

import java.util.Set;
import java.util.TreeSet;

public class RegisterBlacklistEvent
{
    public Set<String> blacklist = new TreeSet<String>();
}
