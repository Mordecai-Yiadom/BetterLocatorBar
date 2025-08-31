package me.krousant.betterlocatorbar;


import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;

import java.util.*;


public class BetterLocatorBarPlugin extends JavaPlugin
{
    protected static Plugin PLUGIN;
    private static Map<ChatColor, String> SUPPORTED_COLORS;

    private static List<Team> INTERNAL_COLORED_TEAMS;


    @Override
    public void onEnable()
    {
        //Init static variables
        PLUGIN = Bukkit.getPluginManager().getPlugin("BetterLocatorBar");
        INTERNAL_COLORED_TEAMS = new ArrayList<>();
        SUPPORTED_COLORS = new HashMap<>();

        //Init SupportedColors Map
        int fieldIndex = 0;
        for (ChatColor chatColor : ChatColor.values()) {
            if (chatColor.isColor())
            {
                String chatColorName = ChatColor.class.getFields()[fieldIndex].getName().toLowerCase();
                SUPPORTED_COLORS.put(chatColor, chatColorName);

                Team team = Bukkit.getScoreboardManager().getMainScoreboard().registerNewTeam(chatColorName);
                team.setDisplayName(chatColor + team.getName());
                team.setColor(chatColor);
                INTERNAL_COLORED_TEAMS.add(team);
            }
            ++fieldIndex;
        }


        //Register Event Executor(s)
        PlayerJoinEvent.getHandlerList()
                .register(new RegisteredListener(new BetterLocatorBarHelper(), new BetterLocatorBarHelper(),
                        EventPriority.NORMAL, PLUGIN, true));

        //Debug Message
        Bukkit.getConsoleSender().sendMessage(ChatColor.GREEN + "Enabled BetterLocatorBar");

        //Add all current online players to a colored team
        for(Player player : Bukkit.getOnlinePlayers())
            try
            {
                addPlayerToTeam(player);
            }
            catch(Exception ex){ex.printStackTrace();}
    }

    @Override
    public void onDisable()
    {
        //Unregister all colored teams
        for(Team team : INTERNAL_COLORED_TEAMS) team.unregister();

        //Debug Message
        Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "Disabled BetterLocatorBar");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args)
    {
        return true;
    }

    //TODO: Make this method more efficient
    private static void addPlayerToTeam(@NotNull Player player)
    {
        Team team = null;

        for(Team currTeam : INTERNAL_COLORED_TEAMS)
        {
            if(currTeam == null) continue;
            if(currTeam.hasEntry(player.getName()))
            {
                team = currTeam;
                break;
            }
        }

        if(team == null) team = getNextTeamToFill();

        team.addEntry(player.getName());

        //Add Update Waypoint
        String waypointCommand = String.format("waypoint modify %s color %s", player.getName(),
                SUPPORTED_COLORS.get(team.getColor()));
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), waypointCommand);

        //Recolor Display Name
        player.setDisplayName(team.getColor() + ChatColor.stripColor(player.getDisplayName()));
    }

    private static Team getNextTeamToFill()
    {
        Team nextTeamToFill = INTERNAL_COLORED_TEAMS.getFirst();

        for(Team currentTeam : INTERNAL_COLORED_TEAMS)
        {
            if(currentTeam == null) continue;

            if(currentTeam.getSize() == 0) return currentTeam;
            else if(currentTeam.getSize() < nextTeamToFill.getSize())
                nextTeamToFill = currentTeam;
        }
        return nextTeamToFill;
    }


    private static class BetterLocatorBarHelper implements EventExecutor, Listener
    {
        @Override
        public void execute(Listener listener, Event event)
        {
            if(event instanceof PlayerJoinEvent)
                try
                {
                    addPlayerToTeam(((PlayerJoinEvent) event).getPlayer());

                }
                catch(Exception ex)
                {
                    ex.printStackTrace();
                }
        }
    }
}
