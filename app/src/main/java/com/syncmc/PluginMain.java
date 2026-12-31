package com.syncmc;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class PluginMain extends JavaPlugin implements Listener {
    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(this, this);
    }
}