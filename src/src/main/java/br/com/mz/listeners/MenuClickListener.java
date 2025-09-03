package br.com.mz.listeners;

import br.com.mz.menus.SeeForestMenu;
import com.google.inject.Inject;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MenuClickListener implements Listener {
    private final SeeForestMenu _seeForestMenu;

    @Inject
    public MenuClickListener(SeeForestMenu seeForestMenu) {
        _seeForestMenu = seeForestMenu;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().title().equals(_seeForestMenu.getTitle())) {
            event.setCancelled(true);
        }
    }
}
