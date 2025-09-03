package br.com.mz.managers.config;

import br.com.mz.Main;
import com.google.inject.Inject;

public class SeeForestConfigManager extends AbstractConfigManager {
    @Inject
    public SeeForestConfigManager(Main plugin) {
        super(plugin, "ver_menu.yml");
    }
}
