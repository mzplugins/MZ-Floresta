package br.com.mz.managers.tree;

import br.com.mz.Main;
import com.google.inject.Inject;
import org.bukkit.Location;

import java.util.HashSet;
import java.util.Set;

public class UsedTreeManager {

    private final Set<Location> _usedTreeLocations;

    @Inject
    public UsedTreeManager(Main plugin) {
        _usedTreeLocations = new HashSet<>();
    }

    public boolean isTreeUsed(Location rootLocation) {
        return _usedTreeLocations.contains(rootLocation.getBlock().getLocation());
    }

    public void addUsedTree(Location rootLocation) {
        _usedTreeLocations.add(rootLocation.getBlock().getLocation());
    }

    public void clear() {
        _usedTreeLocations.clear();
    }
}