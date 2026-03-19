package com.cpores.ghostpreventer;

import com.github.retrooper.packetevents.PacketEvents;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.plugin.java.JavaPlugin;

public class GhostPreventer extends JavaPlugin {

    @Override
    public void onLoad() {
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
    }

    @Override
    public void onEnable() {
        PacketEvents.getAPI().init();

        TotemPacketListener packetListener = new TotemPacketListener(this);
        PacketEvents.getAPI().getEventManager().registerListener(packetListener);
        getServer().getPluginManager().registerEvents(new GhostingHandler(this, packetListener), this);

        getLogger().info("GhostPreventer enabled");
    }

    @Override
    public void onDisable() {
        PacketEvents.getAPI().terminate();
    }
}
