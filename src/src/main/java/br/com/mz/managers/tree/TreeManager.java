package br.com.mz.managers.tree;

import br.com.mz.Main;
import br.com.mz.managers.config.TreeConfigManager;
import br.com.mz.models.CustomTreeType;
import br.com.mz.models.TreeDrop;
import com.google.inject.Inject;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

public class TreeManager {

    private final Main _plugin;
    private final TreeConfigManager _configManager;
    private final List<CustomTreeType> _loadedTrees;

    @Inject
    public TreeManager(Main plugin, TreeConfigManager configManager) {
        _plugin = plugin;
        _configManager = configManager;
        _loadedTrees = new ArrayList<>();

        loadTreesFromConfig();
    }

    private void loadTreesFromConfig() {
        Logger logger = _plugin.getLogger();
        ConfigurationSection treesSection = _configManager.getConfig().getConfigurationSection("arvores_customizadas");

        if (treesSection == null) {
            logger.warning("A seção 'arvores_customizadas' não foi encontrada no arvores.yml! Nenhuma árvore será carregada.");
            return;
        }

        for (String treeId : treesSection.getKeys(false)) {
            ConfigurationSection currentTreeSection = treesSection.getConfigurationSection(treeId);
            if (currentTreeSection == null) continue;

            try {
                Material sapling = Material.matchMaterial(Objects.requireNonNull(currentTreeSection.getString("item_muda")));

                int spawnChance = currentTreeSection.getInt("chance_spawn");
                int nextSaplingChance = currentTreeSection.getInt("chance_muda_arvore_seguinte");
                int maxHeight = currentTreeSection.getInt("altura_maxima", 16);

                List<TreeDrop> drops = new ArrayList<>();
                ConfigurationSection dropsSection = currentTreeSection.getConfigurationSection("drops");
                if (dropsSection != null) {
                    for (String dropId : dropsSection.getKeys(false)) {
                        ConfigurationSection currentDropSection = dropsSection.getConfigurationSection(dropId);
                        if (currentDropSection != null) {
                            String command = currentDropSection.getString("comando");
                            int chance = currentDropSection.getInt("chance");
                            drops.add(new TreeDrop(command, chance));
                        }
                    }
                }

                CustomTreeType treeType = new CustomTreeType(treeId, sapling, spawnChance, nextSaplingChance, maxHeight, drops);
                _loadedTrees.add(treeType);
                logger.info("Árvore customizada carregada: " + treeId);

            } catch (Exception e) {
                logger.severe("Ocorreu um erro ao carregar a árvore customizada '" + treeId + "'. Verifique a configuração.");
                e.printStackTrace();
            }
        }
    }

    public List<CustomTreeType> getLoadedTrees() {
        return Collections.unmodifiableList(_loadedTrees);
    }

    public CustomTreeType getNextTreeInSequence(CustomTreeType currentTree) {
        int currentIndex = _loadedTrees.indexOf(currentTree);

        if (currentIndex != -1 && currentIndex < (_loadedTrees.size() - 1)) {
            return _loadedTrees.get(currentIndex + 1);
        }

        return null;
    }
}