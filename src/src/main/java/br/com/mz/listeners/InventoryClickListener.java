package br.com.mz.listeners;

import br.com.mz.Main;
import com.google.inject.Inject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class InventoryClickListener implements Listener {

    private final Main _plugin;
    private final NamespacedKey _keyBateria, _keyCarga;
    private final NamespacedKey _keyTesoura, _keyDurabilidadeAtual, _keyDurabilidadeMaxima, _keyMultiplicador;

    @Inject
    public InventoryClickListener(Main plugin) {
        _plugin = plugin;

        _keyBateria = new NamespacedKey(plugin, "bateria_customizada");
        _keyCarga = new NamespacedKey(plugin, "bateria_carga");
        _keyTesoura = new NamespacedKey(plugin, "tesoura_customizada");
        _keyDurabilidadeAtual = new NamespacedKey(plugin, "tesoura_durabilidade_atual");
        _keyDurabilidadeMaxima = new NamespacedKey(plugin, "tesoura_durabilidade_maxima");
        _keyMultiplicador = new NamespacedKey(plugin, "tesoura_multiplicador");
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        ItemStack cursorItem = event.getCursor();
        ItemStack slotItem = event.getCurrentItem();

        if (slotItem == null || cursorItem.getType() == Material.AIR) {
            return;
        }

        if (isCustomBattery(cursorItem) && !isCustomShears(slotItem)) {
            if (slotItem.getType() != Material.AIR) {
                event.getWhoClicked().sendMessage("§cA Bateria não pode ser usada nesse item.");
            }

            return;
        }

        if (isCustomBattery(cursorItem) && isCustomShears(slotItem)) {
            event.setCancelled(true);
            event.setResult(Event.Result.DENY);

            final int slotDaTesoura = event.getSlot();
            final ItemStack bateriaClonadaNoClique = cursorItem.clone();
            final org.bukkit.inventory.Inventory inventarioClicado = event.getClickedInventory();
            final Player player = (Player) event.getWhoClicked();
            final InventoryView view = event.getView();

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (inventarioClicado == null) {
                        return;
                    }

                    ItemStack slotAtual = inventarioClicado.getItem(slotDaTesoura);
                    if (!isCustomShears(slotAtual)) {
                        view.setCursor(bateriaClonadaNoClique);
                        _plugin.getServer().getScheduler().runTask(_plugin, player::updateInventory);
                        return;
                    }

                    ItemMeta tesouraMeta = slotAtual.getItemMeta();
                    var tesouraPDC = tesouraMeta.getPersistentDataContainer();
                    int durabilidadeAtual = tesouraPDC.getOrDefault(_keyDurabilidadeAtual, PersistentDataType.INTEGER, 0);
                    int durabilidadeMaxima = tesouraPDC.getOrDefault(_keyDurabilidadeMaxima, PersistentDataType.INTEGER, 50);

                    if (durabilidadeAtual >= durabilidadeMaxima) {
                        player.sendMessage("§cSua tesoura já está com a carga máxima!");
                        view.setCursor(bateriaClonadaNoClique);
                        _plugin.getServer().getScheduler().runTask(_plugin, player::updateInventory);
                        return;
                    }

                    ItemMeta bateriaMeta = bateriaClonadaNoClique.getItemMeta();
                    if (bateriaMeta == null) {
                        view.setCursor(bateriaClonadaNoClique);
                        _plugin.getServer().getScheduler().runTask(_plugin, player::updateInventory);
                        return;
                    }
                    var bateriaPDC = bateriaMeta.getPersistentDataContainer();
                    int cargaDaBateria = bateriaPDC.getOrDefault(_keyCarga, PersistentDataType.INTEGER, 0);
                    int durabilidadeNecessaria = Math.max(0, durabilidadeMaxima - durabilidadeAtual);

                    if (cargaDaBateria > durabilidadeNecessaria) {
                        tesouraPDC.set(_keyDurabilidadeAtual, PersistentDataType.INTEGER, durabilidadeMaxima);

                        ItemStack bateriaSobra = bateriaClonadaNoClique.clone(); bateriaSobra.setAmount(1);
                        ItemMeta sobraMeta = bateriaSobra.getItemMeta();
                        int cargaRestante = cargaDaBateria - durabilidadeNecessaria;

                        sobraMeta.getPersistentDataContainer().set(_keyBateria, PersistentDataType.BYTE, (byte) 1);
                        sobraMeta.getPersistentDataContainer().set(_keyCarga, PersistentDataType.INTEGER, cargaRestante);
                        updateBatteryLore(sobraMeta, cargaRestante);
                        bateriaSobra.setItemMeta(sobraMeta);

                        ItemStack stackDoCursor = bateriaClonadaNoClique.clone();
                        stackDoCursor.setAmount(stackDoCursor.getAmount() - 1);

                        if (stackDoCursor.getAmount() > 0) {
                            view.setCursor(stackDoCursor);
                        } else {
                            view.setCursor(null);
                        }

                        if (!player.getInventory().addItem(bateriaSobra).isEmpty()) {
                            player.getWorld().dropItemNaturally(player.getLocation(), bateriaSobra);
                        }
                    } else {
                        int novaDur = Math.min(durabilidadeMaxima, durabilidadeAtual + cargaDaBateria);
                        tesouraPDC.set(_keyDurabilidadeAtual, PersistentDataType.INTEGER, novaDur);

                        if (bateriaClonadaNoClique.getAmount() > 1) {
                            ItemStack stackRestante = bateriaClonadaNoClique.clone();
                            stackRestante.setAmount(bateriaClonadaNoClique.getAmount() - 1);
                            view.setCursor(stackRestante);
                        } else {
                            view.setCursor(null);
                        }
                    }

                    int novaDurabilidade = tesouraPDC.getOrDefault(_keyDurabilidadeAtual, PersistentDataType.INTEGER, 0);
                    double multiplicador = tesouraPDC.getOrDefault(_keyMultiplicador, PersistentDataType.DOUBLE, 1.0);
                    updateShearsLore(tesouraMeta, multiplicador, novaDurabilidade, durabilidadeMaxima);
                    slotAtual.setItemMeta(tesouraMeta);

                    inventarioClicado.setItem(slotDaTesoura, slotAtual);

                    _plugin.getServer().getScheduler().runTask(_plugin, player::updateInventory);
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.7f, 1.5f);
                }
            }.runTask(_plugin);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        ItemStack cursorItem = player.getItemOnCursor();

        if (isCustomBattery(cursorItem)) {
            int cursorAmount = cursorItem.getAmount();

            for (int i = 0; i < player.getInventory().getStorageContents().length; i++) {
                ItemStack itemNoSlot = player.getInventory().getItem(i);

                if (cursorItem.isSimilar(itemNoSlot)) {
                    int slotAmount = itemNoSlot.getAmount();

                    if (slotAmount > cursorAmount) {
                        itemNoSlot.setAmount(slotAmount - cursorAmount);
                    } else {
                        player.getInventory().clear(i);
                    }
                }
            }
        }
    }


    private boolean isCustomBattery(ItemStack item) {
        if (item == null || item.getType() != Material.PLAYER_HEAD)
            return false;

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(_keyBateria, PersistentDataType.BYTE);
    }

    private boolean isCustomShears(ItemStack item) {
        if (item == null || item.getType() != Material.SHEARS)
            return false;

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(_keyTesoura, PersistentDataType.BYTE);

    }

    private void updateBatteryLore(ItemMeta meta, int carga) {
        meta.lore(Arrays.asList(
                Component.text("Uma carga concentrada de energia,").color(NamedTextColor.GRAY),
                Component.text("capaz de revitalizar ferramentas desgastadas.").color(NamedTextColor.GRAY),
                Component.text(""),
                Component.text("Cargas: ").color(NamedTextColor.WHITE).append(Component.text(carga).color(NamedTextColor.GREEN)),
                Component.text(""),
                Component.text("Utilize em uma ").color(NamedTextColor.GRAY).append(Component.text("Tesoura").color(NamedTextColor.GREEN)),
                Component.text("para restaurar sua durabilidade.").color(NamedTextColor.GRAY)
        ));
    }

    private void updateShearsLore(ItemMeta meta, double multiplicador, int durabilidadeAtual, int durabilidadeMaxima) {
        meta.lore(Arrays.asList(
                Component.text("Quebre as folhas da floresta").color(NamedTextColor.GRAY),
                Component.text("com agilidade e eficácia.").color(NamedTextColor.GRAY),
                Component.text(""),
                Component.text("Multiplicador: ").color(NamedTextColor.WHITE).append(Component.text(multiplicador + "x").color(NamedTextColor.GREEN)),
                Component.text("Durabilidade: ").color(NamedTextColor.WHITE).append(Component.text("§e" + durabilidadeAtual + "§7/§a" + durabilidadeMaxima)),
                Component.text(""),
                Component.text("Utilize uma ").color(NamedTextColor.GRAY).append(Component.text("Bateria").color(NamedTextColor.YELLOW)),
                Component.text("para restaurar a durabilidade.").color(NamedTextColor.GRAY)
        ));
    }
}
