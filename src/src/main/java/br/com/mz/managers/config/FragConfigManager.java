package br.com.mz.managers.config;

import br.com.mz.Main;
import com.google.inject.Inject;

public class FragConfigManager extends AbstractConfigManager {
    @Inject
    public FragConfigManager(Main plugin) {
        super(plugin, "fragmentos.yml");
    }
}
