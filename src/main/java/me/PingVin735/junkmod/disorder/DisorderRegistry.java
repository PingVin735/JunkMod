package me.PingVin735.junkmod.disorder;

import me.PingVin735.junkmod.disorder.disorders.Megalomania;
import me.PingVin735.junkmod.disorder.disorders.Psychopathy;
import me.PingVin735.junkmod.disorder.disorders.Pyromania;

import java.util.*;


public class DisorderRegistry {
    private static final Map<String, IDisorder> DISORDERS = new HashMap<>();

    public static void register(IDisorder disorder) {
        DISORDERS.put(disorder.getId(), disorder);
    }

    public static IDisorder getDisorder(String id) {
        return  DISORDERS.getOrDefault(id, null);
    }

    public static void initialize() {
        register(new Pyromania());
        //register(new Psychopathy());
        register(new Megalomania());
    }

    public static String getRandomID() {
        List<String> keys = new ArrayList<>(DISORDERS.keySet());
        return keys.get(new Random().nextInt(keys.size()));
    }
}
