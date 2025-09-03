package br.com.mz.listeners;

import br.com.mz.managers.RegionManager;
import com.google.inject.Inject;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class PlayerListener implements Listener {

    private final RegionManager _regionManager;

    @Inject
    public PlayerListener(RegionManager regionManager) {
        _regionManager = regionManager;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockY() == event.getTo().getBlockY()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()
        ) {
            return;
        }

        handleBoundaryCross(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        handleBoundaryCross(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        handleBoundaryCross(event.getPlayer(), null, event.getPlayer().getLocation());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
            if(player.getAllowFlight()){
                player.setAllowFlight(false);
            }
        }
    }

    private void handleBoundaryCross(Player player, Location from, Location to) {
        if (!_regionManager.isValidRegion())
            return;

        boolean wasInside = from != null && _regionManager.isInside(from);
        boolean isInside = _regionManager.isInside(to);

        if (!wasInside && isInside) {
            if (!player.getAllowFlight()) {
                player.setAllowFlight(true);
            }
        } else if (wasInside && !isInside) {
            if (player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
                if (player.getAllowFlight()) {
                    player.setAllowFlight(false);
                }
            }
        }
    }
}