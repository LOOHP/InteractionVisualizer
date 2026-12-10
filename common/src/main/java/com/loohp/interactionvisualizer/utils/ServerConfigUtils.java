package com.loohp.interactionvisualizer.utils;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

public final class ServerConfigUtils {

    private static final int DEFAULT_TRACKING_RANGE = 64;

    public static int getPlayerTrackingRange(World world) {
        YamlConfiguration config = getSpigotConfig();
        if (config != null) {
            int defaultRange = config.getInt("world-settings.default.entity-tracking-range.players", DEFAULT_TRACKING_RANGE);
            return config.getInt("world-settings." + world.getName() + ".entity-tracking-range.players", defaultRange);
        }

        // Paper 26.4 migrated this setting to its effective per-world configuration.
        try {
            Object level = world.getClass().getMethod("getHandle").invoke(world);
            Object paperConfig = level.getClass().getMethod("paperConfig").invoke(level);
            Object entities = paperConfig.getClass().getField("entities").get(paperConfig);
            Object trackingRange = entities.getClass().getField("trackingRange").get(entities);
            return trackingRange.getClass().getField("player").getInt(trackingRange);
        } catch (ReflectiveOperationException e) {
            return DEFAULT_TRACKING_RANGE;
        }
    }

    public static String getUnknownCommandMessage() {
        YamlConfiguration config = getSpigotConfig();
        return config == null ? null : config.getString("messages.unknown-command");
    }

    private static YamlConfiguration getSpigotConfig() {
        try {
            return Bukkit.spigot().getConfig();
        } catch (NoSuchMethodError e) {
            return null;
        }
    }
}
