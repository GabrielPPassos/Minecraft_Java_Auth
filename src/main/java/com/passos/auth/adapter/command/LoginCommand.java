package com.passos.auth.adapter.command;

import com.passos.auth.application.AuthService;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Set;
import java.util.UUID;

public class LoginCommand implements CommandExecutor {

    private final Plugin plugin;
    private final AuthService authService;
    private final Set<UUID> unauthenticatedPlayers;

    public LoginCommand(Plugin plugin, AuthService authService, Set<UUID> unauthenticatedPlayers) {
        this.plugin = plugin;
        this.authService = authService;
        this.unauthenticatedPlayers = unauthenticatedPlayers;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Apenas jogadores podem usar este comando.");
            return true;
        }

        Player player = (Player) sender;
        UUID uuid = player.getUniqueId();

        if (!unauthenticatedPlayers.contains(uuid)) {
            player.sendMessage(ChatColor.RED + "Você já está logado!");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(ChatColor.RED + "Uso correto: /login <senha>");
            return true;
        }

        String rawPassword = args[0];

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            
            AuthService.LoginResult result = authService.login(uuid, rawPassword);
            
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;

                switch (result) {
                    case SUCCESS:
                        unauthenticatedPlayers.remove(uuid);
                        player.sendMessage(ChatColor.GREEN + "Autenticado com sucesso! Bom jogo.");
                        break;
                    case WRONG_PASSWORD:
                        player.sendMessage(ChatColor.RED + "Senha incorreta.");
                        break;
                    case NOT_REGISTERED:
                        player.sendMessage(ChatColor.RED + "Você não está registrado. Use /register <senha> <senha>.");
                        break;
                }
            });
        });

        return true;
    }
}
