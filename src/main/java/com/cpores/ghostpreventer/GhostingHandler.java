package com.cpores.ghostpreventer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GhostingHandler implements Listener {
    private final Plugin plugin;
    private final TotemPacketListener packetListener;
    private final Set<UUID> delayedDeaths = ConcurrentHashMap.newKeySet(); 

    public GhostingHandler(Plugin plugin, TotemPacketListener packetListener) {
        this.plugin = plugin;
        this.packetListener = packetListener;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        double health = player.getHealth();
        double damage = event.getFinalDamage();

        if (health - damage <= 0) {
            UUID uuid = player.getUniqueId();
            
            if (delayedDeaths.contains(uuid)) {
                return;
            }

            event.setCancelled(true);
            delayedDeaths.add(uuid);

            int ping = player.getPing();
            long maxDelayTicks = Math.min(15L, Math.max(1L, (ping / 2) / 50L + 2L));
            long damageTime = System.currentTimeMillis();

            final org.bukkit.damage.DamageSource damageSource = event.getDamageSource();
            final double originalDamage = event.getFinalDamage();

            new BukkitRunnable() {
                int ticksPassed = 0;

                @Override
                public void run() {
                    ticksPassed++;

                    long offhand = packetListener.getLastOffhandSwap(uuid);
                    long hotbar = packetListener.getLastHotbarChange(uuid);
                    long inv = packetListener.getLastInventorySwap(uuid);

                    boolean swapDetected = (offhand > damageTime - 100) || (hotbar > damageTime - 100) || (inv > damageTime - 100);

                    if (swapDetected || ticksPassed >= maxDelayTicks) {
                        this.cancel(); 
                        
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            try {
                                if (player.isOnline() && !player.isDead()) {
                                    kill(player, originalDamage, damageSource);
                                }
                            } finally {
                                delayedDeaths.remove(uuid); 
                            }
                        }, 1L);
                    }
                }
            }.runTaskTimer(plugin, 1L, 1L);
        }
    }

    private void kill(Player player, double originalDamage, org.bukkit.damage.DamageSource damageSource) {
        if (player.getHealth() > 0.1) {
            player.setHealth(0.1); 
        }
        
        player.damage(10.0, damageSource); 
        
        packetListener.reset(player.getUniqueId());
    }
}