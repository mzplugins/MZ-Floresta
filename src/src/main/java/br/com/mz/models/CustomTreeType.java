package br.com.mz.models;

import org.bukkit.Material;
import java.util.List;

public class CustomTreeType {

    private final String id;
    private final Material saplingItem;
    private final int spawnChance;
    private final int nextTreeSaplingChance;
    private final int maxHeight;
    private final List<TreeDrop> drops;

    public CustomTreeType(String id, Material saplingItem, int spawnChance, int nextTreeSaplingChance, int maxHeight, List<TreeDrop> drops) {
        this.id = id;
        this.saplingItem = saplingItem;
        this.spawnChance = spawnChance;
        this.nextTreeSaplingChance = nextTreeSaplingChance;
        this.drops = drops;
        this.maxHeight = maxHeight;
    }

    public String getId() {
        return id;
    }

    public Material getSaplingItem() {
        return saplingItem;
    }

    public int getSpawnChance() {
        return spawnChance;
    }

    public int getNextTreeSaplingChance() {
        return nextTreeSaplingChance;
    }

    public int getMaxHeight() {
        return maxHeight;
    }

    public List<TreeDrop> getDrops() {
        return drops;
    }
}