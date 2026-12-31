package com.syncmc;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import com.syncmc.commands.TPA;

public final class PluginMain extends JavaPlugin implements Listener {
    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(this, this);

        this.registerCommand("tpa", new TPA(this));
    }
}