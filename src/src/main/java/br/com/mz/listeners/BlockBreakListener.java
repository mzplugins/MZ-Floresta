package br.com.mz.listeners;

import br.com.mz.Main;
import br.com.mz.managers.RegionManager;
import br.com.mz.managers.tree.TreeManager;
import br.com.mz.managers.tree.UsedTreeManager;
import br.com.mz.models.CustomTreeType;
import br.com.mz.models.TreeDrop;
import com.google.inject.Inject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BlockBreakListener implements Listener {

    private final Main _plugin;
    private final TreeManager _treeManager;
    private final UsedTreeManager _usedTreeManager;
    private final RegionManager _regionManager;
    private final Random _random = new Random();
    private final NamespacedKey _keyTesoura;

    @Inject
    public BlockBreakListener(Main plugin, TreeManager treeManager, UsedTreeManager usedTreeManager, RegionManager regionManager) {
        _plugin = plugin;
        _treeManager = treeManager;
        _usedTreeManager = usedTreeManager;
        _regionManager =  regionManager;
        _keyTesoura = new NamespacedKey(plugin, "tesoura_customizada");
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (isSapling(block.getType()) && _regionManager.isInside(player.getLocation())) {
            event.setCancelled(true);
            return;
        }

        if (!isLeavesOrLogs(block.getType()) || !_regionManager.isInside(player.getLocation())) {
            return;
        }

        CustomTreeType brokenTreeType = findWhichTreeType(block.getType());
        if (brokenTreeType == null) {
            return;
        }

        if(itemInHand.getType().name().endsWith("_HOE") && !_plugin.getConfig().getBoolean("floresta.pode_usar_enxaida", true)){
            player.sendMessage("§cVocê não pode usar uma enxaida na floresta.");
            event.setCancelled(true);
            return;
        }

        double multiplicador = 1.0;

        if (isCustomShears(itemInHand)) {
            ItemMeta meta = itemInHand.getItemMeta();
            var pdc = meta.getPersistentDataContainer();
            NamespacedKey keyDurabilidadeAtual = new NamespacedKey(_plugin, "tesoura_durabilidade_atual");
            int durabilidadeAtual = pdc.getOrDefault(keyDurabilidadeAtual, PersistentDataType.INTEGER, 0);

            if (durabilidadeAtual <= 0) {
                player.sendMessage("§cSua tesoura está sem energia!");
                event.setCancelled(true);
                return;
            }

            durabilidadeAtual--;

            NamespacedKey keyDurabilidadeMaxima = new NamespacedKey(_plugin, "tesoura_durabilidade_maxima");
            NamespacedKey keyMultiplicador = new NamespacedKey(_plugin, "tesoura_multiplicador");

            int durabilidadeMaxima = pdc.getOrDefault(keyDurabilidadeMaxima, PersistentDataType.INTEGER, 1);
            multiplicador = pdc.getOrDefault(keyMultiplicador, PersistentDataType.DOUBLE, 1.0);

            pdc.set(keyDurabilidadeAtual, PersistentDataType.INTEGER, durabilidadeAtual);

            updateShearsLore(meta, multiplicador, durabilidadeAtual, durabilidadeMaxima);
            itemInHand.setItemMeta(meta);
        }

        event.setDropItems(false);
        processDrops(player, brokenTreeType, multiplicador);

        if (block.getType().name().endsWith("_LEAVES")) {
            processNextSaplingDrop(brokenTreeType, block.getLocation());
        }
    }

    @EventHandler
    public void onLeavesDecay(LeavesDecayEvent event) {
        Block block = event.getBlock();
        if (_regionManager.isInside(block.getLocation())) {
            CustomTreeType treeType = findWhichTreeType(block.getType());
            if (treeType != null) {
                event.setCancelled(true);
                block.setType(Material.AIR, false);
            }
        }
    }

    private boolean isSapling(Material material) {
        for (CustomTreeType treeType : _treeManager.getLoadedTrees()) {
            if (treeType.getSaplingItem() == material) {
                return true;
            }
        }
        return false;
    }

    private boolean isLeavesOrLogs(Material material) {
        return material.name().endsWith("_LEAVES") || material.name().endsWith("_LOG");
    }

    private CustomTreeType findWhichTreeType(Material blockMaterial) {
        String materialName = blockMaterial.name();

        for (CustomTreeType treeType : _treeManager.getLoadedTrees()) {
            String saplingName = treeType.getSaplingItem().name();

            if (saplingName.replace("_SAPLING", "_LEAVES").equals(materialName) || saplingName.replace("_SAPLING", "_LOG").equals(materialName)) {
                return treeType;
            }
        }
        return null;
    }

    private void processDrops(Player player, CustomTreeType treeType,  double multiplier) {
        for (TreeDrop drop : treeType.getDrops()) {
            double finalChance = drop.getChance() * multiplier;
            int randomNumber = _random.nextInt(100);

            if (randomNumber < finalChance) {
                String command = drop.getCommand().replace("%player%", player.getName());
                Bukkit.getScheduler().runTask(_plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
            }
        }
    }

    private void processNextSaplingDrop(CustomTreeType currentTree, Location breakLocation) {
        Location rootLocation = findTreeRootLocation(breakLocation.getBlock());
        if (rootLocation == null) {
            return;
        }

        if (_usedTreeManager.isTreeUsed(rootLocation)) {
            return;
        }

        int chance = currentTree.getNextTreeSaplingChance();
        int randomNumber = _random.nextInt(100);

        if (randomNumber < chance) {
            CustomTreeType nextTree = _treeManager.getNextTreeInSequence(currentTree);
            if (nextTree != null) {
                World world = breakLocation.getWorld();
                int startX = breakLocation.getBlockX();
                int startZ = breakLocation.getBlockZ();

                for (int y = breakLocation.getBlockY(); y > world.getMinHeight(); y--) {
                    Block groundBlock = world.getBlockAt(startX, y, startZ);
                    Material groundType = groundBlock.getType();

                    if (groundType == Material.GRASS_BLOCK || groundType == Material.DIRT) {
                        Block plantLocationBlock = groundBlock.getRelative(0, 1, 0);

                        if (plantLocationBlock.getType() == Material.AIR) {
                            plantLocationBlock.setType(nextTree.getSaplingItem());
                            _usedTreeManager.addUsedTree(rootLocation);

                            break;
                        }
                    }
                }
            }
        }
    }

    private Location findTreeRootLocation(Block startBlock) {
        Block logBlock;

        if (startBlock.getType().name().endsWith("_LEAVES")) {
            logBlock = findNearestLogFromLeaf(startBlock);
        } else if (startBlock.getType().name().endsWith("_LOG")) {
            logBlock = startBlock;
        } else {
            return null;
        }

        if (logBlock == null) {
            return null;
        }

        Block currentLog = logBlock;
        while (currentLog.getRelative(0, -1, 0).getType().name().endsWith("_LOG")) {
            currentLog = currentLog.getRelative(0, -1, 0);
        }

        return currentLog.getLocation();
    }

    private Block findNearestLogFromLeaf(Block leafBlock) {
        int searchRadius = 4;
        int searchHeight = 6;

        for (int y = 0; y >= -searchHeight; y--) {
            for (int x = -searchRadius; x <= searchRadius; x++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;

                    Block relativeBlock = leafBlock.getRelative(x, y, z);
                    if (relativeBlock.getType().name().endsWith("_LOG")) {
                        return relativeBlock;
                    }
                }
            }
        }

        return null;
    }

    private boolean isCustomShears(ItemStack item) {
        if (item == null || item.getType() != Material.SHEARS) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(_keyTesoura, PersistentDataType.BYTE);
    }

    private void updateShearsLore(ItemMeta meta, double multiplicador, int durabilidadeAtual, int durabilidadeMaxima) {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Quebre as folhas da floresta").color(NamedTextColor.GRAY));
        lore.add(Component.text("com agilidade e eficácia.").color(NamedTextColor.GRAY));
        lore.add(Component.text(""));
        lore.add(Component.text("Multiplicador: ").color(NamedTextColor.WHITE).append(Component.text(multiplicador + "x").color(NamedTextColor.GREEN)));
        lore.add(Component.text("Durabilidade: ").color(NamedTextColor.WHITE).append(Component.text("§e" + durabilidadeAtual + "§7/§a" + durabilidadeMaxima)));
        lore.add(Component.text(""));
        lore.add(Component.text("Utilize uma ").color(NamedTextColor.GRAY).append(Component.text("Bateria").color(NamedTextColor.YELLOW)));
        lore.add(Component.text("para restaurar a durabilidade.").color(NamedTextColor.GRAY));

        meta.lore(lore);
    }
}