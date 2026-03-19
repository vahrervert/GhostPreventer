package com.cpores.ghostpreventer;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;

import com.github.retrooper.packetevents.event.PacketListenerPriority;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TotemPacketListener extends PacketListenerAbstract {

    public final Map<UUID, Long> lastOffhandSwap = new ConcurrentHashMap<>();
    public final Map<UUID, Long> lastHotbarChange = new ConcurrentHashMap<>();
    public final Map<UUID, Long> lastInventorySwap = new ConcurrentHashMap<>();
    private final Plugin plugin;

    public TotemPacketListener(Plugin plugin) {
        super(PacketListenerPriority.LOWEST);
        this.plugin = plugin;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        Player player = (Player) event.getPlayer();
        if (event.getPacketType() == PacketType.Play.Client.PLAYER_DIGGING) {
            WrapperPlayClientPlayerDigging digging = new WrapperPlayClientPlayerDigging(event);

            if (digging.getAction() == com.github.retrooper.packetevents.protocol.player.DiggingAction.SWAP_ITEM_WITH_OFFHAND) {
                lastOffhandSwap.put(player.getUniqueId(), System.currentTimeMillis());
            }
        } else if (event.getPacketType() == PacketType.Play.Client.HELD_ITEM_CHANGE) {
            lastHotbarChange.put(player.getUniqueId(), System.currentTimeMillis());
        } else if (event.getPacketType() == PacketType.Play.Client.CLICK_WINDOW) {
            lastInventorySwap.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    public long getLastOffhandSwap(UUID uuid) {
        return lastOffhandSwap.getOrDefault(uuid, 0L);
    }

    public long getLastHotbarChange(UUID uuid) {
        return lastHotbarChange.getOrDefault(uuid, 0L);
    }

    public void reset(UUID uuid) {
        lastOffhandSwap.remove(uuid);
        lastHotbarChange.remove(uuid);
        lastInventorySwap.remove(uuid);
    }

    public long getLastInventorySwap(UUID uuid) {
        return lastInventorySwap.getOrDefault(uuid, 0L);
    }
}
