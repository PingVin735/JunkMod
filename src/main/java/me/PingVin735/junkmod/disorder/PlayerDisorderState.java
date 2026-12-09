package me.PingVin735.junkmod.disorder;

import me.PingVin735.junkmod.ModAttachment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class PlayerDisorderState {
    private final Player player;
    private final CompoundTag data;

    private PlayerDisorderState(Player player, CompoundTag data) {
        this.player = player;
        this.data = data;
    }

    public static PlayerDisorderState of(Player player) {
        return new PlayerDisorderState(player,
                player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_STATE)
        );
    }

    private void sync() {
        player.setAttached(ModAttachment.PLAYER_DISORDER_STATE, data.copy());
    }


    public boolean has(String key) { return data.contains(key); }


    public int getInt(String key, int def) { return data.getIntOr(key, def); }
    public void setInt(String key, int value){ data.putInt(key, value); sync(); }

    public float getFloat(String key, float def) { return data.getFloatOr(key, def); }
    public void setFloat(String key, float value){ data.putFloat(key, value); sync();  }

    public boolean getBoolean(String key, boolean def) { return data.getBooleanOr(key, def); }
    public void setBoolean(String key, boolean value){ data.putBoolean(key, value); sync();  }

}
