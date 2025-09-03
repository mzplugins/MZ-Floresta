package br.com.mz.managers.config;

import br.com.mz.Main;
import com.google.inject.Inject;

public class ConfigManager extends AbstractConfigManager
{
    @Inject
    public ConfigManager(Main plugin)
    {
        super(plugin, "config.yml");
    }
}
