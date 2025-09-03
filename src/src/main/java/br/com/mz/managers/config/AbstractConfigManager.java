package br.com.mz.managers.config;

import br.com.mz.Main;
import com.google.inject.Inject;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.logging.Level;

public class AbstractConfigManager {
    private final Main _plugin;
    private FileConfiguration _dataConfig = null;
    private File _configFile = null;
    private final String _fileName;

    public AbstractConfigManager(Main plugin, String fileName) {
        _plugin = plugin;
        _fileName = fileName;
        saveDefaultConfig();
    }

    public void reloadConfig() {
        if (_configFile == null) {
            _configFile = new File(_plugin.getDataFolder(), _fileName);
        }

        _dataConfig = YamlConfiguration.loadConfiguration(_configFile);

        InputStream defaultStream = _plugin.getResource(_fileName);
        if (defaultStream != null) {
            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defaultStream));
            _dataConfig.setDefaults(defaultConfig);
        }
    }

    public FileConfiguration getConfig() {
        if (_dataConfig == null) {
            reloadConfig();
        }

        return _dataConfig;
    }

    public void saveConfig() {
        if (_dataConfig == null || _configFile == null) {
            return;
        }
        try {
            getConfig().save(_configFile);
        } catch (IOException e) {
            _plugin.getLogger().log(Level.SEVERE, "Não foi possível salvar a configuração em " + _configFile, e);
        }
    }

    public void saveDefaultConfig() {
        if (_configFile == null) {
            _configFile = new File(_plugin.getDataFolder(), _fileName);
        }

        if (!_configFile.exists()) {
            _plugin.saveResource(_fileName, false);
        }
    }
}
