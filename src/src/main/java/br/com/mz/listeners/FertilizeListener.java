package br.com.mz.listeners;

import br.com.mz.Main;
import br.com.mz.managers.RegionManager;
import br.com.mz.managers.tree.TreeManager;
import br.com.mz.managers.tree.TreeSpawner;
import br.com.mz.models.CustomTreeType;
import com.google.inject.Inject;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

public class FertilizeListener implements Listener {

    private final Main _plugin;
    private final TreeManager _treeManager;
    private final RegionManager _regionManager;
    private final TreeSpawner _treeSpawner;

    public final NamespacedKey _fertilizanteKey;

    @Inject
    public FertilizeListener(Main plugin,  TreeManager treeManager, RegionManager regionManager, TreeSpawner treeSpawner) {
        _plugin = plugin;
        _treeManager = treeManager;
        _regionManager = regionManager;
        _treeSpawner = treeSpawner;

        _fertilizanteKey = new NamespacedKey(plugin, "D9753295-C297-4541-898B-A99902EEDFE5");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        Block clickedBlock = event.getClickedBlock();
        ItemStack itemInHand = event.getItem();

        if (!_regionManager.isInside(player.getLocation())) {
            return;
        }

        CustomTreeType treeType = getTreeTypeFromSapling(clickedBlock);
        if (treeType == null) {
            return;
        }

        if (!isCustomFertilizer(itemInHand)) {
            return;
        }

        if (!hasEnoughSpaceToGrow(clickedBlock)) {
            return;
        }

        event.setCancelled(true);

        itemInHand.setAmount(itemInHand.getAmount() - 1);

        assert clickedBlock != null;
        Location treeLocation = clickedBlock.getLocation();
        clickedBlock.setType(Material.AIR);

        new BukkitRunnable() {
            @Override
            public void run() {
                _treeSpawner.generateNaturalTree(treeType, treeLocation);
            }
        }.runTask(_plugin);
    }

    private boolean isCustomFertilizer(ItemStack item) {
        if (item == null || item.getType() != Material.BONE_MEAL) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        var pdc = meta.getPersistentDataContainer();
        var keys = pdc.getKeys();

        if (keys.isEmpty()) {
            return false;
        }

        for (NamespacedKey key : keys) {
            _plugin.getLogger().info(" - " + key.toString());
        }

        return pdc.has(_fertilizanteKey, PersistentDataType.BYTE);
    }

    private CustomTreeType getTreeTypeFromSapling(Block block) {
        for (CustomTreeType treeType : _treeManager.getLoadedTrees()) {
            if (treeType.getSaplingItem() == block.getType()) {
                return treeType;
            }
        }

        return null;
    }

    private boolean hasEnoughSpaceToGrow(Block saplingBlock) {
        int radius = 2;
        int height = 10;

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = 1; y <= height; y++) { // Começa em y=1 para verificar ACIMA da muda
                    Block blockToCheck = saplingBlock.getRelative(x, y, z);

                    if (blockToCheck.getType() != Material.AIR) {
                        return false;
                    }
                }
            }
        }

        return true;
    }
}