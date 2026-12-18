package github.nighter.smartspawner.hooks.protections.api;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Method;

public final class BharatLandsHook {
    private static volatile boolean resolved;
    private static volatile Object landManager;
    private static volatile Method isAllowedMethod;
    private static volatile Object flagBreak;
    private static volatile Object flagPlace;
    private static volatile Object flagContainer;

    private BharatLandsHook() {
    }

    public static boolean canPlayerBreakBlock(@NotNull Player player, @NotNull Location location) {
        return check(player, location, "BLOCK_BREAK");
    }

    public static boolean canPlayerStackBlock(@NotNull Player player, @NotNull Location location) {
        return check(player, location, "BLOCK_PLACE");
    }

    public static boolean canPlayerOpenMenu(@NotNull Player player, @NotNull Location location) {
        return check(player, location, "INTERACT_CONTAINER");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean check(Player player, Location location, String flagName) {
        try {
            if (!ensureResolved()) {
                return true;
            }
            Object flag = switch (flagName) {
                case "BLOCK_BREAK" -> flagBreak;
                case "BLOCK_PLACE" -> flagPlace;
                case "INTERACT_CONTAINER" -> flagContainer;
                default -> null;
            };
            if (flag == null) {
                return true;
            }
            return Boolean.TRUE.equals(isAllowedMethod.invoke(landManager, player, location, flag));
        } catch (Throwable ignored) {
            return true;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean ensureResolved() {
        if (resolved && landManager != null && isAllowedMethod != null) {
            return true;
        }
        Plugin plugin = Bukkit.getPluginManager().getPlugin("BharatLands");
        if (plugin == null || !plugin.isEnabled()) {
            return false;
        }
        try {
            Object manager = plugin.getClass().getMethod("getLandManager").invoke(plugin);
            if (manager == null) {
                return false;
            }
            Class<?> flagClass = Class.forName("com.sryel.bharatlands.model.LandFlag", true, plugin.getClass().getClassLoader());
            Method method = manager.getClass().getMethod("isAllowed", Player.class, Location.class, flagClass);
            flagBreak = Enum.valueOf((Class<Enum>) flagClass, "BLOCK_BREAK");
            flagPlace = Enum.valueOf((Class<Enum>) flagClass, "BLOCK_PLACE");
            flagContainer = Enum.valueOf((Class<Enum>) flagClass, "INTERACT_CONTAINER");
            landManager = manager;
            isAllowedMethod = method;
            resolved = true;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
