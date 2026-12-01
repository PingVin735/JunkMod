package me.PingVin735.junkmod.disorder;

import java.util.HashMap;
import java.util.Map;

public class DisorderRegistry {
    private static final Map<String, IDisorder> DISORDERS = new HashMap<>();

    public static void register(IDisorder disorder) {
        DISORDERS.put(disorder.getId(), disorder);
    }

    public static IDisorder get(String id) {
        return  DISORDERS.get(id);
    }

    public static void initialize() {
        register(new Psychopathy());
    }
}
