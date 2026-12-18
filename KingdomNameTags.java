package me.kingdomog.nametags;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.Locale;

public final class KingdomNameTags extends JavaPlugin implements Listener {
    private static final MiniMessage MM = MiniMessage.miniMessage();
    private Scoreboard board;
    private Objective below;
    private int taskId = -1;

    @Override public void onEnable() {
        saveDefaultConfig();
        if (Runtime.version().feature() < 25) {
            getLogger().severe("Paper 26.3 requires Java 25+. Disabling plugin.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        board = Bukkit.getScoreboardManager().getMainScoreboard();
        setupBelowName();
        Bukkit.getPluginManager().registerEvents(this, this);
        for (Player p : Bukkit.getOnlinePlayers()) updatePlayer(p);
        long interval = Math.max(5L, getConfig().getLong("update-interval-ticks", 20L));
        taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, this::updateAll, interval, interval);
        getLogger().info("KingdomNameTags enabled.");
    }

    @Override public void onDisable() {
        if (taskId != -1) Bukkit.getScheduler().cancelTask(taskId);
        if (board != null) {
            for (Team t : board.getTeams()) if (t.getName().startsWith("kognt_")) t.unregister();
            Objective o = board.getObjective("kognt_stat");
            if (o != null) o.unregister();
        }
    }

    private void setupBelowName() {
        if (!getConfig().getBoolean("below-name.enabled", true)) return;
        Objective old = board.getObjective("kognt_stat");
        if (old != null) old.unregister();
        below = board.registerNewObjective("kognt_stat", "dummy",
                MM.deserialize(getConfig().getString("below-name.title", "<red>Stats</red>")));
        below.setDisplaySlot(DisplaySlot.BELOW_NAME);
    }

    @EventHandler public void onJoin(PlayerJoinEvent e) {
        Bukkit.getScheduler().runTask(this, () -> updatePlayer(e.getPlayer()));
    }

    @EventHandler public void onQuit(PlayerQuitEvent e) {
        Team team = board.getTeam(teamName(e.getPlayer()));
        if (team != null) team.removeEntry(e.getPlayer().getName());
    }

    private String teamName(Player p) {
        // Stable short identifier, avoiding invalid scoreboard team names.
        return "kognt_" + Integer.toHexString(p.getUniqueId().hashCode()).replace("-", "a");
    }

    private void updateAll() {
        for (Player p : Bukkit.getOnlinePlayers()) updatePlayer(p);
    }

    private void updatePlayer(Player p) {
        String teamName = teamName(p);
        Team team = board.getTeam(teamName);
        if (team == null) team = board.registerNewTeam(teamName);
        team.addEntry(p.getName());
        team.prefix(parse(expand(getConfig().getString("nametag.prefix", ""), p)));
        team.suffix(parse(expand(getConfig().getString("nametag.suffix", ""), p)));

        if (below != null && getConfig().getBoolean("below-name.enabled", true)) {
            int value = switch (getConfig().getString("below-name.stat", "KILLS").toUpperCase(Locale.ROOT)) {
                case "DEATHS" -> p.getStatistic(org.bukkit.Statistic.DEATHS);
                case "HEALTH" -> (int) Math.ceil(p.getHealth());
                case "LEVEL" -> p.getLevel();
                default -> p.getStatistic(org.bukkit.Statistic.PLAYER_KILLS);
            };
            below.getScore(p.getName()).setScore(value);
        }
    }

    private Component parse(String s) {
        try { return MM.deserialize(s); }
        catch (Exception ex) { return Component.text(ChatColor.stripColor(s)); }
    }

    private String expand(String input, Player p) {
        if (input == null) return "";
        String out = input.replace("%player_name%", p.getName())
                .replace("%player_world%", p.getWorld().getName())
                .replace("%player_kills%", String.valueOf(p.getStatistic(org.bukkit.Statistic.PLAYER_KILLS)))
                .replace("%player_deaths%", String.valueOf(p.getStatistic(org.bukkit.Statistic.DEATHS)))
                .replace("%player_health%", String.valueOf((int)Math.ceil(p.getHealth())))
                .replace("%player_level%", String.valueOf(p.getLevel()))
                .replace("%player_ping%", String.valueOf(p.getPing()));
        // Optional PlaceholderAPI hook without making it a hard dependency.
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                Class<?> papi = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                Method method = papi.getMethod("setPlaceholders", OfflinePlayer.class, String.class);
                out = (String) method.invoke(null, p, out);
            } catch (ReflectiveOperationException ex) {
                getLogger().fine("PlaceholderAPI expansion unavailable: " + ex.getMessage());
            }
        }
        return out;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("kingdomnametags.admin")) {
            sender.sendMessage(parse(getConfig().getString("messages.no-permission", "<red>No permission.")));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            setupBelowName();
            updateAll();
            sender.sendMessage(parse(getConfig().getString("messages.reloaded", "<green>Reloaded.")));
        } else {
            sender.sendMessage(parse(getConfig().getString("messages.usage", "<yellow>Use /kogtags reload")));
        }
        return true;
    }
}