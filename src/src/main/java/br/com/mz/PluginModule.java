package br.com.mz;

import br.com.mz.managers.RegionManager;
import br.com.mz.managers.config.ConfigManager;
import br.com.mz.managers.config.FragConfigManager;
import br.com.mz.managers.config.SeeForestConfigManager;
import br.com.mz.managers.config.TreeConfigManager;
import br.com.mz.managers.tree.TreeManager;
import br.com.mz.managers.tree.TreeSpawner;
import br.com.mz.managers.tree.UsedTreeManager;
import com.google.inject.AbstractModule;
import com.google.inject.Scopes;

public class PluginModule extends AbstractModule {
    private final Main _plugin;

    public PluginModule(Main plugin) {
        _plugin = plugin;
    }

    @Override
    protected void configure() {
        bind(Main.class).toInstance(_plugin);

        bind(ConfigManager.class).in(Scopes.SINGLETON);
        bind(TreeConfigManager.class).in(Scopes.SINGLETON);
        bind(SeeForestConfigManager.class).in(Scopes.SINGLETON);
        bind(FragConfigManager.class).in(Scopes.SINGLETON);
        bind(RegionManager.class).in(Scopes.SINGLETON);
        bind(TreeManager.class).in(Scopes.SINGLETON);
        bind(UsedTreeManager.class).in(Scopes.SINGLETON);
        bind(TreeSpawner.class).in(Scopes.SINGLETON);
    }
}
