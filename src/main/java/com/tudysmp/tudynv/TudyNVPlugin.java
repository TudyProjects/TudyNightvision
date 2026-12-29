package com.tudysmp.tudynv;

import com.tudysmp.tudynv.service.MessageService;
import com.tudysmp.tudynv.util.UpdateChecker;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class TudyNVPlugin extends JavaPlugin implements TabExecutor, Listener {

    private static final PotionEffect INFINITE_NV = new PotionEffect(
            PotionEffectType.NIGHT_VISION,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false,
            false
    );

    private MessageService messageService;
    private NamespacedKey nvKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.nvKey = new NamespacedKey(this, "nv_enabled");
        this.messageService = new MessageService(this);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (isNightVisionEnabled(online.getUniqueId())) {
                online.getScheduler().run(this, t -> applyEffect(online, true), null);
            }
        }

        getServer().getPluginManager().registerEvents(this, this);

        for (String cmdName : List.of("nv", "tudynv")) {
            PluginCommand cmd = getCommand(cmdName);
            if (cmd != null) {
                cmd.setExecutor(this);
                cmd.setTabCompleter(this);
            }
        }

        new UpdateChecker(this).checkAsync();
        getComponentLogger().info(Component.text("TudyNightvision enabled!", NamedTextColor.AQUA));
    }

    public boolean isNightVisionEnabled(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return false;
        Byte val = player.getPersistentDataContainer().get(nvKey, PersistentDataType.BYTE);
        return val != null && val != 0;
    }

    public boolean toggleNightVision(UUID uuid) {
        boolean next = !isNightVisionEnabled(uuid);
        Player online = Bukkit.getPlayer(uuid);
        if (online != null && online.isOnline()) {
            online.getPersistentDataContainer().set(nvKey, PersistentDataType.BYTE, (byte) (next ? 1 : 0));
            online.getScheduler().run(this, t -> applyEffect(online, next), null);
        }
        return next;
    }

    private void applyEffect(Player player, boolean enabled) {
        if (enabled) {
            player.addPotionEffect(INFINITE_NV);
        } else {
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (isNightVisionEnabled(player.getUniqueId())) {
            player.getScheduler().runDelayed(this, t -> applyEffect(player, true), null, 5L);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (isNightVisionEnabled(player.getUniqueId())) {
            player.getScheduler().runDelayed(this, t -> applyEffect(player, true), null, 2L);
        }
    }

    @EventHandler
    public void onMilkDrink(PlayerItemConsumeEvent event) {
        if (event.getItem().getType() == Material.MILK_BUCKET) {
            Player player = event.getPlayer();
            if (isNightVisionEnabled(player.getUniqueId())) {
                player.getScheduler().runDelayed(this, t -> applyEffect(player, true), null, 2L);
            }
        }
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if ("tudynv".equalsIgnoreCase(command.getName())) {
            if (!sender.hasPermission("tudynv.admin")) {
                messageService.send(sender, "no-permission");
                return true;
            }
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                reloadConfig();
                messageService.reload();
                messageService.send(sender, "reloaded");
                return true;
            }
            sender.sendMessage(messageService.parse("<gray>Usage: <white>/tudynv reload</white></gray>"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            messageService.send(sender, "only-players");
            return true;
        }

        boolean enabled = toggleNightVision(player.getUniqueId());
        messageService.send(player, enabled ? "nv-enabled" : "nv-disabled");
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if ("tudynv".equalsIgnoreCase(command.getName()) && args.length == 1 && sender.hasPermission("tudynv.admin")) {
            return "reload".startsWith(args[0].toLowerCase(Locale.ROOT)) ? List.of("reload") : List.of();
        }
        return List.of();
    }
}
