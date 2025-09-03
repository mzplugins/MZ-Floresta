package br.com.mz.managers;

import br.com.mz.Main;
import com.google.inject.Inject;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Objects;

public class RegionManager {

    private final Main _plugin;
    private World _world;
    private double _minX, _minY, _minZ;
    private double _maxX, _maxY, _maxZ;
    private boolean _regionValida;

    @Inject
    public RegionManager(Main plugin) {
        _plugin = plugin;
        load();
    }

    public void load() {
        _plugin.reloadConfig();
        FileConfiguration config = _plugin.getConfig();

        if (!config.contains("floresta.area.world") || !config.contains("floresta.area.inicio") || !config.contains("floresta.area.fim")) {
            _regionValida = false;
            _minX = _minY = _minZ = _maxX = _maxY = _maxZ = 0;
            return;
        }

        _world = org.bukkit.Bukkit.getWorld(Objects.requireNonNull(config.getString("floresta.area.world")));

        double x1 = config.getDouble("floresta.area.inicio.x");
        double y1 = config.getDouble("floresta.area.inicio.y");
        double z1 = config.getDouble("floresta.area.inicio.z");
        double x2 = config.getDouble("floresta.area.fim.x");
        double y2 = config.getDouble("floresta.area.fim.y");
        double z2 = config.getDouble("floresta.area.fim.z");

        _minX = Math.min(x1, x2);
        _minY = Math.min(y1, y2);
        _minZ = Math.min(z1, z2);
        _maxX = Math.max(x1, x2);
        _maxY = Math.max(y1, y2);
        _maxZ = Math.max(z1, z2);

        _regionValida = true;
        _plugin.getLogger().info("Região da floresta carregada/recarregada com sucesso!");
    }

    public boolean isInside(Location loc) {
        if (!_regionValida || !loc.getWorld().equals(_world)) {
            return false;
        }

        boolean insideX = loc.getX() >= _minX && loc.getX() <= _maxX;
        boolean insideY = loc.getY() >= _minY && loc.getY() <= _maxY;
        boolean insideZ = loc.getZ() >= _minZ && loc.getZ() <= _maxZ;

        return insideX && insideY && insideZ;
    }

    public boolean isValidRegion() {
        return _regionValida;
    }

    public World getWorld() {
        return _world;
    }

    public double  getMinX() {
        return _minX;
    }

    public double getMinY() {
        return _minY;
    }

    public double getMinZ() {
        return _minZ;
    }

    public double  getMaxX() {
        return _maxX;
    }

    public double getMaxY() {
        return _maxY;
    }

    public double getMaxZ() {
        return _maxZ;
    }
}
