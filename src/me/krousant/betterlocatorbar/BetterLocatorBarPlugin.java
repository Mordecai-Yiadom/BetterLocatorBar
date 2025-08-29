package me.krousant.betterlocatorbar;

import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.protocol.packet.Chat;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.VersionCommand;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.checkerframework.checker.units.qual.A;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BetterLocatorBarPlugin extends JavaPlugin
{
    protected static Plugin PLUGIN;
    private static Map<Player, ChatColor> PLAYER_WAYPOINT_COLOR_MAP;
    private static Map<ChatColor, String> SUPPORTED_COLORS;

    @Override
    public void onEnable()
    {
        //Init static variables
        PLUGIN = Bukkit.getPluginManager().getPlugin("BetterLocatorBar");
        PLAYER_WAYPOINT_COLOR_MAP = new HashMap<>();
        SUPPORTED_COLORS = new HashMap<>();

        //Init SupportedColors Map
        int fieldIndex = 0;
        for(ChatColor chatColor : ChatColor.values())
        {
            if(chatColor.isColor())
            {
                SUPPORTED_COLORS.put(chatColor,
                        ChatColor.class.getFields()[fieldIndex].getName().toLowerCase());
            }
            ++fieldIndex;
        }

        //Register Event Executor(s)
        PlayerJoinEvent.getHandlerList()
                .register(new RegisteredListener(new BetterLocatorBarHelper(), new BetterLocatorBarHelper(),
                        EventPriority.NORMAL, PLUGIN, true));
        PlayerQuitEvent.getHandlerList()
                .register(new RegisteredListener(new BetterLocatorBarHelper(), new BetterLocatorBarHelper(),
                        EventPriority.NORMAL, PLUGIN, true));

        //Debug Message
        Bukkit.getConsoleSender().sendMessage(ChatColor.GREEN + "Enabled BetterLocatorBar");
    }

    @Override
    public void onDisable()
    {
        //Debug Message
        Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "Disabled BetterLocatorBar");

        Bukkit.getScheduler().cancelTasks(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args)
    {
        return true;
    }

    protected static void updatePlayerList()
    {
        for(World world : Bukkit.getServer().getWorlds())
        {
            if(world.getGameRuleValue(GameRule.LOCATOR_BAR).booleanValue())
            {
                for(Player player : world.getPlayers())
                {

                    if(PLAYER_WAYPOINT_COLOR_MAP.get(player) == null)
                        PLAYER_WAYPOINT_COLOR_MAP.put(player, SUPPORTED_COLORS.keySet()
                            .toArray(new ChatColor[0])[Math.min(world.getPlayers().indexOf(player),
                            SUPPORTED_COLORS.size()-1)]);
                    else
                        PLAYER_WAYPOINT_COLOR_MAP.replace(player, SUPPORTED_COLORS.keySet()
                                .toArray(new ChatColor[0])[Math.min(world.getPlayers().indexOf(player),
                                SUPPORTED_COLORS.size()-1)]);

                    player.setDisplayName(PLAYER_WAYPOINT_COLOR_MAP.get(player) + player.getDisplayName());

                    String waypointCommand = String.format("waypoint modify %s color %s",
                            player.getName(), SUPPORTED_COLORS.get(PLAYER_WAYPOINT_COLOR_MAP.get(player)));
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), waypointCommand);

                    player.setPlayerListName(PLAYER_WAYPOINT_COLOR_MAP.get(player) +
                            player.getDisplayName());
                }
            }
        }
    }



    private static class BetterLocatorBarHelper implements EventExecutor, Listener
    {
        @Override
        public void execute(Listener listener, Event event)
        {
            if(event instanceof PlayerJoinEvent)
                updatePlayerList();
            else if(event instanceof PlayerQuitEvent)
            {
                PLAYER_WAYPOINT_COLOR_MAP.remove(((PlayerQuitEvent) event).getPlayer());
                updatePlayerList();
            }
        }
    }
}
