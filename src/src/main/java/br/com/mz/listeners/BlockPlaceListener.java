package br.com.mz.listeners;

import br.com.mz.Main;
import com.google.inject.Inject;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class BlockPlaceListener implements Listener {

    private final NamespacedKey _keyBateria;

    @Inject
    public BlockPlaceListener(Main plugin) {
        this._keyBateria = new NamespacedKey(plugin, "bateria_customizada");
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack itemInHand = event.getItemInHand();

        if (isCustomBattery(itemInHand)) {
            event.setCancelled(true);
        }
    }

    private boolean isCustomBattery(ItemStack item) {
        if (item == null || item.getType() != Material.PLAYER_HEAD) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(_keyBateria, PersistentDataType.BYTE);
    }
}