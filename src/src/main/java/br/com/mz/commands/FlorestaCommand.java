package br.com.mz.commands;

import br.com.mz.Main;
import br.com.mz.managers.RegionManager;
import br.com.mz.managers.config.FragConfigManager;
import br.com.mz.managers.tree.TreeManager;
import br.com.mz.managers.tree.TreeSpawner;
import br.com.mz.menus.SeeForestMenu;
import br.com.mz.models.CustomTreeType;
import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.inject.Inject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FlorestaCommand implements CommandExecutor {

    private static final String BATTERY_TEXTURE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTU4NDQzMmFmNmYzODIxNjcxMjAyNThkMWVlZThjODdjNmU3NWQ5ZTQ3OWU3YjBkNGM3YjZhZDQ4Y2ZlZWYifX19";

    private final Main _plugin;
    private final RegionManager _regionManager;
    private final TreeSpawner _treeSpawner;
    private final TreeManager _treeManager;
    private final SeeForestMenu _seeForestMenu;
    private final FragConfigManager _fragConfigManager;

    @Inject
    public FlorestaCommand(Main plugin,  RegionManager regionManager,  TreeSpawner treeSpawner,  TreeManager treeManager, SeeForestMenu seeForestMenu, FragConfigManager fragConfigManager) {
        _plugin = plugin;
        _regionManager = regionManager;
        _treeSpawner = treeSpawner;
        _treeManager = treeManager;
        _seeForestMenu = seeForestMenu;
        _fragConfigManager = fragConfigManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if((sender instanceof Player player) && args.length == 0 && player.hasPermission("mz-floresta.go")) {
            teleportPlayer(player);
            return true;
        }

        if((sender instanceof Player player) && args.length == 1 && args[0].equalsIgnoreCase("ver")){
            seeForest(player);
            return true;
        }

        if(!sender.hasPermission("mz-floresta.admin")){
            sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            sender.sendMessage("§f/floresta §7- Vai ate a area de floresta.");
            sender.sendMessage("§f/floresta ver §7- Veja as informações da floresta.");
            sender.sendMessage("§8§m-------------------------------------");
            return true;
        }

        if(args.length == 2 && args[0].equalsIgnoreCase("grow")){
            growForest(sender, args[1]);
            return true;
        }

        if((sender instanceof Player player) &&  args[0].equalsIgnoreCase("set")){
            setCommand(player, args);
            return true;
        }

        if(args[0].equalsIgnoreCase("respawn")){
            respawnCommand(sender, args);
            return true;
        }

        if(args[0].equalsIgnoreCase("clear")){
            clearCommand(sender, args);
            return true;
        }

        if(args[0].equalsIgnoreCase("give")){
            giveCommand(sender, args);
            return true;
        }

        if(args[0].equalsIgnoreCase("frag")){
            if(args.length == 2 && args[1].equalsIgnoreCase("list")){
                listFragmentsCommand(sender);
                return true;
            }
        }

        sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
        sender.sendMessage("§f/floresta §7- Vai ate a area de floresta.");
        sender.sendMessage("§f/floresta set spawn §7- Define o local de entrada da floresta.");
        sender.sendMessage("§f/floresta set area §e<inicio:fim> §7- Define o range em que as árvores nascerão.");
        sender.sendMessage("§f/floresta clear trees §7- Limpa todas as árvores da floresta.");
        sender.sendMessage("§f/floresta respawn trees §7- Renasce todas as árvores da floresta.");
        sender.sendMessage("§f/floresta grow <player_gerador> §7- Transforma todas as mudas em árvores.");
        sender.sendMessage("§f/floresta give fertilizante §e<player> <quantidade> §7- Concede fertilizantes aos jogadores.");
        sender.sendMessage("§f/floresta give bateria §e<carga> <player> <quantidade> §7- Concede bateria aos jogadores.");
        sender.sendMessage("§f/floresta give tesoura §e<carga/capacidade> <player> <multiplicador> §7- Concede tesoura aos jogadores.");
        sender.sendMessage("§f/floresta give frag §e<tipo> <player> <quantidade> §7- Concede fragmentos a um jogador.");
        sender.sendMessage("§f/floresta frag list §7- Mostra os fragmentos disponíveis.");
        sender.sendMessage("§8§m-------------------------------------");

        return true;
    }

    private void listFragmentsCommand(CommandSender sender) {
        ConfigurationSection fragmentosSection = _fragConfigManager.getConfig().getConfigurationSection("fragmentos");

        if (fragmentosSection == null || fragmentosSection.getKeys(false).isEmpty()) {
            sender.sendMessage("§cNão há nenhum fragmento configurado no arquivo fragmentos.yml.");
            return;
        }

        Set<String> tiposDeFragmentos = fragmentosSection.getKeys(false);
        String listaFormatada = String.join("§7, §e", tiposDeFragmentos);

        sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
        sender.sendMessage("§7Use estes tipos no comando §f/floresta give frag §e<tipo> <player> <quantidade>");
        sender.sendMessage("§e" + listaFormatada);
        sender.sendMessage("§8§m----------------------------------------------------");
    }

    private void teleportPlayer(Player player){
        FileConfiguration config = _plugin.getConfig();

        if (!config.contains("floresta.spawn.world")) {
            player.sendMessage("§cA floresta está fechada.");
            return;
        }

        World world = Bukkit.getWorld(Objects.requireNonNull(config.getString("floresta.spawn.world")));
        double x = config.getDouble("floresta.spawn.x");
        double y = config.getDouble("floresta.spawn.y");
        double z = config.getDouble("floresta.spawn.z");

        Location spawnLocation = new Location(world, x, y, z);
        player.teleport(spawnLocation);
        player.sendMessage("§aTeleportado com sucesso.");
    }

    private void seeForest(Player player){
        _seeForestMenu.openMenu(player);
    }

    private void growForest(CommandSender sender, String causador){
        if (!_regionManager.isValidRegion()) {
            return;
        }

        Component mensagem = Component.text("Uma energia ancestral envolve a floresta e cada ").color(NamedTextColor.GREEN)
                .append(Component.text("semente plantada agora floresce em §lesplendor!").color(NamedTextColor.GREEN))
                .append(Component.text(" ")
                .append(Component.text("Uma §b§lChuva foi ativada por §b§l" + causador + "§a.")));


        Bukkit.broadcast(mensagem);
        growAllSaplings();
    }

    private void setCommand(Player player, String[] args){
        if(!args[1].equalsIgnoreCase("area") && !args[1].equalsIgnoreCase("spawn")){
            player.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            player.sendMessage("§f/floresta set spawn §7- Define o local de entrada da floresta.");
            player.sendMessage("§f/floresta set area <inicio:fim> §7- Define o range em que as árvores nascerão.");
            player.sendMessage("§8§m-------------------------------------");

            return;
        }

        Location loc = player.getLocation();

        if(args[1].equalsIgnoreCase("area")){
            if(args.length < 3 || (!args[2].equalsIgnoreCase("inicio") && !args[2].equalsIgnoreCase("fim"))){
                player.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
                player.sendMessage("§f/floresta set area <inicio:fim> §7- Define o range em que as árvores nascerão.");
                player.sendMessage("§8§m-------------------------------------");

                return;
            }

            if(args[2].equalsIgnoreCase("inicio")){
                setAreaInicio(player, loc);
                return;
            }

            if(args[2].equalsIgnoreCase("fim")){
                setAreaFim(player, loc);
                return;
            }

            return;
        }

        if(args[1].equalsIgnoreCase("spawn")){
            setSpawn(player, loc);
        }
    }

    private void respawnCommand(CommandSender sender, String[] args){
        if(args.length != 2 || !args[1].equalsIgnoreCase("trees")){
            sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            sender.sendMessage("§f/floresta respawn trees §7- Renasce todas as árvores da floresta.");
            sender.sendMessage("§8§m-------------------------------------");

            return;
        }

        sender.sendMessage("§eIniciando a repopulação manual da floresta... Isso pode levar um momento.");
        int distanciaMinima = _plugin.getConfig().getInt("floresta.distancia_minima_entre_arvores", 7);

        _treeSpawner.populateForest(distanciaMinima);

        sender.sendMessage("§aFloresta repopulada com sucesso!");
    }

    private void clearCommand(CommandSender sender, String[] args){
        if(args.length != 2 || !args[1].equalsIgnoreCase("trees")){
            sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            sender.sendMessage("§f/floresta clear trees §7- Remove todas as árvores da floresta.");
            sender.sendMessage("§8§m-------------------------------------");

            return;
        }

        sender.sendMessage("§eIniciando a remoção manual da floresta... Isso pode levar um momento.");
        _treeSpawner.clearForest();

        sender.sendMessage("§aFloresta limpada com sucesso!");
    }

    private void giveCommand(CommandSender sender, String[] args){
        if(args.length < 2
                || (!args[1].equalsIgnoreCase("fertilizante")
                && !args[1].equalsIgnoreCase("bateria")
                && !args[1].equalsIgnoreCase("tesoura")
                && !args[1].equalsIgnoreCase("frag")
        )){
            sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            sender.sendMessage("§f/floresta give fertilizante §e<player> <quantidade> §7- Concede fertilizantes aos jogadores.");
            sender.sendMessage("§f/floresta give bateria §e<carga> <player> <quantidade> §7- Concede bateria aos jogadores.");
            sender.sendMessage("§f/floresta give tesoura §e<carga/capacidade> <player> <multiplicador> §7- Concede tesoura aos jogadores.");
            sender.sendMessage("§f/floresta give frag §e<tipo> <player> <quantidade> §7- Concede fragmentos a um jogador.");
            sender.sendMessage("§8§m-------------------------------------");

            return;
        }

        if(args[1].equalsIgnoreCase("fertilizante")){
            giveFertilizanteCommand(sender, args);
            return;
        }

        if(args[1].equalsIgnoreCase("bateria")){
            giveBateriaCommand(sender, args);
            return;
        }

        if(args[1].equalsIgnoreCase("tesoura")){
            giveTesouraCommand(sender, args);
            return;
        }

        if(args[1].equalsIgnoreCase("frag")){
            giveFragCommand(sender, args);
        }
    }

    private void giveFertilizanteCommand(CommandSender sender, String[] args){
        if (args.length < 4) {
            sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            sender.sendMessage("§f/floresta give fertilizante §e<player> <quantidade> §7- Concede fertilizantes aos jogadores.");
            sender.sendMessage("§8§m-------------------------------------");

            return;
        }

        Player target = getTargerPlayer(args[2], sender);
        if (target == null) {
            return;
        }

        int quantidade;
        try {
            quantidade = Integer.parseInt(args[3]);
            if (quantidade < 1) {
                sender.sendMessage("§cA quantidade deve ser no mínimo 1.");
                return;
            }
        } catch (NumberFormatException e) {
            sender.sendMessage("§c'" + args[3] + "' não é um número válido.");
            return;
        }

        ItemStack fertilizante = new ItemStack(Material.BONE_MEAL, quantidade);
        ItemMeta meta = fertilizante.getItemMeta();
        Component componentName = LegacyComponentSerializer.legacySection().deserialize("§aFertilizante");

        meta.displayName(componentName);

        List<Component> componentLore = Stream
                .of("§7Use para crescer árvores", "§7instantaneamente.")
                .map(line -> LegacyComponentSerializer.legacySection().deserialize(line))
                .collect(Collectors.toList());

        meta.lore(componentLore);

        NamespacedKey key = new NamespacedKey(_plugin, "D9753295-C297-4541-898B-A99902EEDFE5");
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);

        fertilizante.setItemMeta(meta);

        target.getInventory().addItem(fertilizante);
    }

    private void giveBateriaCommand(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            sender.sendMessage("§f/floresta give bateria §e<carga> <player> <quantidade> §7- Concede bateria aos jogadores.");
            sender.sendMessage("§8§m-------------------------------------");
            return;
        }

        int carga;
        try {
            carga = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§c'" + args[2] + "' não é um valor de carga válido. Deve ser um número.");
            return;
        }

        Player target = getTargerPlayer(args[3], sender);
        if (target == null) {
            return;
        }

        int quantidade;
        try {
            quantidade = Integer.parseInt(args[4]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§c'" + args[4] + "' não é uma quantidade válida.");
            return;
        }

        ItemStack bateria = new ItemStack(Material.PLAYER_HEAD, quantidade);
        SkullMeta meta = (SkullMeta) bateria.getItemMeta();

        PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
        ProfileProperty property = new ProfileProperty("textures", BATTERY_TEXTURE);
        profile.setProperty(property);
        meta.setPlayerProfile(profile);

        meta.displayName(Component.text("Bateria").color(NamedTextColor.YELLOW));
        meta.lore(Arrays.asList(
                Component.text("Uma carga concentrada de energia,").color(NamedTextColor.GRAY),
                Component.text("capaz de revitalizar ferramentas desgastadas.").color(NamedTextColor.GRAY),
                Component.text(""),
                Component.text("Cargas: ").color(NamedTextColor.WHITE).append(Component.text(carga).color(NamedTextColor.GREEN)),
                Component.text(""),
                Component.text("Utilize em uma ").color(NamedTextColor.GRAY).append(Component.text("Tesoura").color(NamedTextColor.GREEN)),
                Component.text("para restaurar sua durabilidade.").color(NamedTextColor.GRAY)
        ));

        meta.getPersistentDataContainer().set(new NamespacedKey(_plugin, "bateria_customizada"), PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(new NamespacedKey(_plugin, "bateria_carga"), PersistentDataType.INTEGER, carga);

        bateria.setItemMeta(meta);
        target.getInventory().addItem(bateria);
    }

    private void giveTesouraCommand(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            sender.sendMessage("§f/floresta give tesoura §e<carga/capacidade> <player> <multiplicador> §7- Concede tesoura aos jogadores.");
            sender.sendMessage("§8§m-------------------------------------");
            return;
        }

        String[] durabilidadeArgs = args[2].split("/");
        if (durabilidadeArgs.length != 2) {
            sender.sendMessage("§cFormato inválido para durabilidade. Use: <atual/maxima>");
            return;
        }

        int durabilidadeAtual;
        int durabilidadeMaxima;
        try {
            durabilidadeAtual = Integer.parseInt(durabilidadeArgs[0]);
            durabilidadeMaxima = Integer.parseInt(durabilidadeArgs[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§cValores de durabilidade inválidos. Devem ser números.");
            return;
        }

        if(durabilidadeAtual > durabilidadeMaxima) {
            sender.sendMessage("§cA carga atual nao pode ser maior que o limite de carga.");
            return;
        }

        Player target = getTargerPlayer(args[3], sender);
        if (target == null) {
            return;
        }

        double multiplicador;
        try {
            multiplicador = Double.parseDouble(args[4]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§c'" + args[4] + "' não é um multiplicador válido. Ex: 1.5");
            return;
        }


        ItemStack tesoura = new ItemStack(Material.SHEARS, 1);
        ItemMeta meta = tesoura.getItemMeta();

        meta.displayName(Component.text("Tesoura").color(NamedTextColor.GREEN));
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

        meta.getPersistentDataContainer().set(new NamespacedKey(_plugin, "tesoura_customizada"), PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(new NamespacedKey(_plugin, "tesoura_durabilidade_atual"), PersistentDataType.INTEGER, durabilidadeAtual);
        meta.getPersistentDataContainer().set(new NamespacedKey(_plugin, "tesoura_durabilidade_maxima"), PersistentDataType.INTEGER, durabilidadeMaxima);
        meta.getPersistentDataContainer().set(new NamespacedKey(_plugin, "tesoura_multiplicador"), PersistentDataType.DOUBLE, multiplicador);

        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);

        tesoura.setItemMeta(meta);
        target.getInventory().addItem(tesoura);
    }

    private void giveFragCommand(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("§8§m------------§r §b§lMZ-Floresta §r§8§m------------");
            sender.sendMessage("§f/floresta give frag §e<tipo> <player> <quantidade> §7- Concede fragmentos a um jogador.");
            sender.sendMessage("§8§m-------------------------------------");
            return;
        }

        String fragType = args[2].toLowerCase();
        String path = "fragmentos." + fragType;

        if (!_fragConfigManager.getConfig().contains(path)) {
            sender.sendMessage("§cO tipo de fragmento '" + fragType + "' não foi encontrado na configuração.");
            return;
        }

        Player target = getTargerPlayer(args[3], sender);
        if (target == null) {
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(args[4]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§c'" + args[4] + "' não é uma quantidade válida.");
            return;
        }

        Material material = Material.matchMaterial(_fragConfigManager.getConfig().getString(path + ".material", "STONE"));
        assert material != null;
        ItemStack frag = new ItemStack(material, quantity);
        ItemMeta meta = frag.getItemMeta();

        Component name = LegacyComponentSerializer.legacyAmpersand().deserialize(Objects.requireNonNull(_fragConfigManager.getConfig().getString(path + ".nome"))).decoration(TextDecoration.ITALIC, false);
        List<Component> lore = _fragConfigManager.getConfig().getStringList(path + ".lore").stream()
                .map(line -> LegacyComponentSerializer.legacyAmpersand().deserialize(line).decoration(TextDecoration.ITALIC, false))
                .collect(Collectors.toList());

        meta.displayName(name);
        meta.lore(lore);

        String uniqueId = _fragConfigManager.getConfig().getString(path + ".id_unico");
        assert uniqueId != null;
        meta.getPersistentDataContainer().set(new NamespacedKey(_plugin, "fragmento_id"), PersistentDataType.STRING, uniqueId);

        if (meta instanceof SkullMeta skullMeta && material == Material.PLAYER_HEAD) {
            String texture = _fragConfigManager.getConfig().getString(path + ".textura_head");
            if (texture != null) {
                PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
                ProfileProperty property = new ProfileProperty("textures", texture);
                profile.setProperty(property);
                skullMeta.setPlayerProfile(profile);
            }
        }

        frag.setItemMeta(meta);
        target.getInventory().addItem(frag);
        sender.sendMessage("§a" + quantity + "x Fragmento de " + fragType + " concedido para " + target.getName());
    }

    private Player getTargerPlayer(String name, CommandSender sender) {
        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            sender.sendMessage("§cO jogador '" + name + "' não foi encontrado.");
            return null;
        }

        if (target.getInventory().firstEmpty() == -1) {
            sender.sendMessage("§cO inventário do jogador " + target.getName() + " está cheio!");
            target.sendMessage("§cVocê não recebeu um item pois seu inventário está cheio.");
            return null;
        }

        return target;
    }

    private void setAreaInicio(Player player, Location loc){
        _plugin.getConfig().set("floresta.area.world", loc.getWorld().getName());
        _plugin.getConfig().set("floresta.area.inicio.x", loc.getX());
        _plugin.getConfig().set("floresta.area.inicio.y", loc.getY());
        _plugin.getConfig().set("floresta.area.inicio.z", loc.getZ());
        _plugin.saveConfig();

        _regionManager.load();

        player.sendMessage("§aPosição 1 (início) da área da floresta definida!");
    }

    private void setAreaFim(Player player, Location loc){
        _plugin.getConfig().set("floresta.area.fim.x", loc.getX());
        _plugin.getConfig().set("floresta.area.fim.y", loc.getY());
        _plugin.getConfig().set("floresta.area.fim.z", loc.getZ());
        _plugin.saveConfig();

        _regionManager.load();

        player.sendMessage("§aPosição 2 (fim) da área da floresta definida!");
    }

    private void setSpawn(Player player, Location loc){
        _plugin.getConfig().set("floresta.spawn.world", loc.getWorld().getName());
        _plugin.getConfig().set("floresta.spawn.x", loc.getX());
        _plugin.getConfig().set("floresta.spawn.y", loc.getY());
        _plugin.getConfig().set("floresta.spawn.z", loc.getZ());
        _plugin.saveConfig();

        player.sendMessage("§aSpawn da floresta definido na sua localização atual!");
    }

    private void growAllSaplings() {
        World world = _regionManager.getWorld();
        int count = 0;

        for (int x = (int)_regionManager.getMinX(); x <= (int)_regionManager.getMaxX(); x++) {
            for (int z = (int)_regionManager.getMinZ(); z <= (int)_regionManager.getMaxZ(); z++) {
                for (int y = (int)_regionManager.getMinY(); y <= (int)_regionManager.getMaxY(); y++) {
                    Block block = world.getBlockAt(x, y, z);

                    for (CustomTreeType treeType : _treeManager.getLoadedTrees()) {
                        if (block.getType() == treeType.getSaplingItem()) {
                            Location loc = block.getLocation();
                            block.setType(Material.AIR);
                            _treeSpawner.generateNaturalTree(treeType, loc);
                            count++;
                            break;
                        }
                    }
                }
            }
        }
    }
}
