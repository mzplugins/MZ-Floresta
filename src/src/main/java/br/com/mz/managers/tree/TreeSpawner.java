package br.com.mz.managers.tree;

import br.com.mz.Main;
import br.com.mz.managers.RegionManager;
import br.com.mz.models.CustomTreeType;
import com.google.inject.Inject;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.TreeType;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TreeSpawner {

    private final Main _plugin;
    private final RegionManager _regionManager;
    private final TreeManager _treeManager;
    private final UsedTreeManager _usedTreeManager;
    private final Random _random = new Random();

    @Inject
    public TreeSpawner(Main plugin, RegionManager regionManager, TreeManager treeManager,  UsedTreeManager usedTreeManager) {
        _plugin = plugin;
        _regionManager = regionManager;
        _treeManager = treeManager;
        _usedTreeManager = usedTreeManager;
    }

    public void populateForest(int minDistanceBetweenTrees) {
        if (!_regionManager.isValidRegion())
            return;

        _plugin.getLogger().info("Iniciando a população da floresta...");
        clearForest();

        double area = (_regionManager.getMaxX() - _regionManager.getMinX()) * (_regionManager.getMaxZ() - _regionManager.getMinZ());
        int treesToSpawn = (int) (area / 50);

        List<Location> spawnedTreeLocations = new ArrayList<>();

        _plugin.getLogger().info("Tentando gerar " + treesToSpawn + " árvores na área...");

        for (int i = 0; i < treesToSpawn; i++) {
            Location spawnLocation = findValidSpawnLocation(spawnedTreeLocations, minDistanceBetweenTrees);
            if (spawnLocation == null)
                continue;

            spawnedTreeLocations.add(spawnLocation);

            CustomTreeType treeToSpawn = selectTreeType();
            if (treeToSpawn == null)
                continue;

            new BukkitRunnable() {
                @Override
                public void run() {
                    generateNaturalTree(treeToSpawn, spawnLocation);
                }
            }.runTask(_plugin);
        }
    }

    public void clearForest() {
        World world = _regionManager.getWorld();
        if(world == null)
            return;

        _plugin.getLogger().info("Limpando a área da floresta...");

        for (int x = (int)_regionManager.getMinX(); x <= (int)_regionManager.getMaxX(); x++) {
            for (int z = (int)_regionManager.getMinZ(); z <= (int)_regionManager.getMaxZ(); z++) {
                for (int y = (int)_regionManager.getMinY(); y <= (int)_regionManager.getMaxY(); y++) {
                    Block block = world.getBlockAt(x, y, z);
                    String typeName = block.getType().name();
                    if (typeName.contains("_LOG") || typeName.contains("LEAVES") || typeName.contains("SAPLING")) {
                        block.setType(Material.AIR);
                    }
                }
            }
        }

        _usedTreeManager.clear();
    }

    public void generateNaturalTree(CustomTreeType treeType, Location location) {
        if (treeType.getSaplingItem() == Material.JUNGLE_SAPLING) {
            generateCustomJungleTree(location, treeType.getMaxHeight());
            return;
        }

        TreeType bukkitTreeType = mapToBukkitTreeType(treeType.getSaplingItem());
        if (bukkitTreeType != null) {
           location.getWorld().generateTree(location, bukkitTreeType);
        }
    }

    private void generateCustomJungleTree(Location location, int maxHeight) {
        World world = location.getWorld();
        int height = 5 + new Random().nextInt(maxHeight - 5);

        Block baseBlock = world.getBlockAt(location.getBlockX(), location.getBlockY() - 1, location.getBlockZ());
        if (baseBlock.getType() != Material.GRASS_BLOCK && baseBlock.getType() != Material.DIRT) {
            return;
        }

        for (int y = 0; y < height; y++) {
            world.getBlockAt(location.clone().add(0, y, 0)).setType(Material.JUNGLE_LOG);
        }

        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 0; y++) {
                for (int z = -2; z <= 2; z++) {
                    if (Math.abs(x) + Math.abs(z) > 3)
                        continue;

                    Location leafLocation = location.clone().add(x, height + y, z);
                    world.getBlockAt(leafLocation).setType(Material.JUNGLE_LEAVES);
                }
            }
        }
    }

    private TreeType mapToBukkitTreeType(Material saplingMaterial) {
        return switch (saplingMaterial.name()) {
            case "OAK_SAPLING" -> TreeType.TREE;
            case "BIRCH_SAPLING" -> TreeType.BIRCH;
            case "SPRUCE_SAPLING" -> TreeType.REDWOOD;
            case "JUNGLE_SAPLING" -> TreeType.JUNGLE;
            case "ACACIA_SAPLING" -> TreeType.ACACIA;
            case "DARK_OAK_SAPLING" -> TreeType.DARK_OAK;
            case "CHERRY_SAPLING" -> TreeType.CHERRY;
            case "MANGROVE_PROPAGULE" -> TreeType.MANGROVE;
            case "AZALEA", "FLOWERING_AZALEA" -> TreeType.AZALEA;
            case "CRIMSON_FUNGUS" -> TreeType.CRIMSON_FUNGUS;
            case "WARPED_FUNGUS" -> TreeType.WARPED_FUNGUS;
            default -> null;
        };
    }

    private Location findValidSpawnLocation(List<Location> existingTreeLocations, int minDistance) {
        World world = _regionManager.getWorld();
        if (world == null)
            return null;

        double minX = _regionManager.getMinX();
        double minZ = _regionManager.getMinZ();
        double maxX = _regionManager.getMaxX();
        double maxZ = _regionManager.getMaxZ();


        for (int i = 0; i < 20; i++) {
            int x = _random.nextInt((int) (maxX - minX)) + (int) minX;
            int z = _random.nextInt((int) (maxZ - minZ)) + (int) minZ;

            Block highestBlock = world.getHighestBlockAt(x, z);
            Material type = highestBlock.getType();

            if (type == Material.GRASS_BLOCK || type == Material.DIRT) {
                Location candidateLocation = highestBlock.getLocation().add(0, 1, 0);

                boolean isTooClose = false;
                double minDistanceSquared = minDistance * minDistance; // Otimização: comparar quadrados é mais rápido

                for (Location existingTree : existingTreeLocations) {
                    if (existingTree.distanceSquared(candidateLocation) < minDistanceSquared) {
                        isTooClose = true;
                        break;
                    }
                }

                if (!isTooClose) {
                    return candidateLocation;
                }
            }
        }

        return null;
    }

    private CustomTreeType selectTreeType() {

        List<CustomTreeType> trees = _treeManager.getLoadedTrees();
        int totalChance = 0;
        for (CustomTreeType tree : trees) {
            totalChance += tree.getSpawnChance();
        }

        if (totalChance == 0)
            return null;

        int randomNumber = _random.nextInt(totalChance);

        int cumulativeChance = 0;
        for (CustomTreeType tree : trees) {
            cumulativeChance += tree.getSpawnChance();
            if (randomNumber < cumulativeChance) {
                return tree;
            }
        }

        return null;
    }
}
