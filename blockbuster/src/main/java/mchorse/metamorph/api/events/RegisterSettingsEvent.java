package mchorse.metamorph.api.events;

import java.util.HashMap;
import java.util.Map;

import mchorse.metamorph.api.MorphSettings;

public class RegisterSettingsEvent
{
    public Map<String, MorphSettings> settings = new HashMap<String, MorphSettings>();
}
