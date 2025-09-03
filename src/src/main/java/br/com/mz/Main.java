package br.com.mz;

import br.com.mz.commands.FlorestaCommand;
import br.com.mz.listeners.*;
import br.com.mz.managers.tree.TreeSpawner;
import com.google.inject.Guice;
import com.google.inject.Injector;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Objects;

public class Main extends JavaPlugin {
    private Injector _injector;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        _injector = Guice.createInjector(new PluginModule(this));

        Objects.requireNonNull(this.getCommand("floresta")).setExecutor(_injector.getInstance(FlorestaCommand.class));
        getServer().getPluginManager().registerEvents(_injector.getInstance(BlockBreakListener.class), this);
        getServer().getPluginManager().registerEvents(_injector.getInstance(FertilizeListener.class), this);
        getServer().getPluginManager().registerEvents(_injector.getInstance(PlayerListener.class), this);
        getServer().getPluginManager().registerEvents(_injector.getInstance(InventoryClickListener.class), this);
        getServer().getPluginManager().registerEvents(_injector.getInstance(BlockPlaceListener.class), this);
        getServer().getPluginManager().registerEvents(_injector.getInstance(MenuClickListener.class), this);

        TreeSpawner treeSpawner = _injector.getInstance(TreeSpawner.class);
        int distanciaMinima = getConfig().getInt("floresta.distancia_minima_entre_arvores", 7);
        treeSpawner.populateForest(distanciaMinima);

        if (getConfig().getBoolean("floresta.repopulacao_automatica.ativada")) {
            long minutesInterval = getConfig().getLong("floresta.repopulacao_automatica.intervalo_minutos");
            long ticksInterval = minutesInterval * 60 * 20;

            new BukkitRunnable() {
                @Override
                public void run() {
                    getLogger().info("Iniciando repopulação automática da floresta...");
                    _injector.getInstance(TreeSpawner.class).populateForest(distanciaMinima);
                }
            }.runTaskTimer(this, ticksInterval, ticksInterval);

            getLogger().info("Repopulação automática agendada para cada " + minutesInterval + " minutos.");
        }

        getLogger().info("Enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Disabled.");
    }
}
