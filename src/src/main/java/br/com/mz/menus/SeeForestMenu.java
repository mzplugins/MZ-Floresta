package br.com.mz.menus;

import br.com.mz.Main;
import br.com.mz.managers.config.SeeForestConfigManager;
import com.google.inject.Inject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.stream.Collectors;

public class SeeForestMenu {
    private final SeeForestConfigManager _configManager;

    private final Component _title;
    private final int _size;

    @Inject
    public SeeForestMenu(Main plugin, SeeForestConfigManager configManager) {
        _configManager = configManager;

        String stringTitle = configManager.getConfig().getString("titulo", "&8Floresta");
        _title = LegacyComponentSerializer.legacyAmpersand().deserialize(stringTitle).decoration(TextDecoration.ITALIC, false);
        _size = configManager.getConfig().getInt("tamanho", 27);
    }

    public Component getTitle() {
        return _title;
    }

    public void openMenu(Player player) {
        Inventory inv = Bukkit.createInventory(player, _size, _title);

        ConfigurationSection itemsSection = _configManager.getConfig().getConfigurationSection("itens");
        if (itemsSection == null) {
            return;
        }

        for (String itemKey : itemsSection.getKeys(false)) {
            String path = "itens." + itemKey;
            Material material = Material.matchMaterial(_configManager.getConfig().getString(path + ".material", "STONE"));

            Component nome = LegacyComponentSerializer.legacyAmpersand().deserialize(_configManager.getConfig().getString(path + ".nome", "")).decoration(TextDecoration.ITALIC, false);
            List<Component> lore = _configManager.getConfig().getStringList(path + ".lore").stream()
                    .map(line -> LegacyComponentSerializer.legacyAmpersand().deserialize(line).decoration(TextDecoration.ITALIC, false))
                    .collect(Collectors.toList());

            assert material != null;
            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();

            meta.displayName(nome);
            meta.lore(lore);

            item.setItemMeta(meta);

            for (int slot : _configManager.getConfig().getIntegerList(path + ".slots")) {
                if (slot < _size) {
                    inv.setItem(slot, item);
                }
            }
        }

        player.openInventory(inv);
    }
}
