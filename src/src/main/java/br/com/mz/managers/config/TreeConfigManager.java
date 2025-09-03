package br.com.mz.managers.config;

import br.com.mz.Main;
import com.google.inject.Inject;

public class TreeConfigManager extends AbstractConfigManager {
    @Inject
    public TreeConfigManager(Main plugin) {
        super(plugin, "arvores.yml");
    }
}
