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

public class RegisterCommand implements CommandExecutor {

    private final Plugin plugin;
    private final AuthService authService;
    private final Set<UUID> unauthenticatedPlayers;

    public RegisterCommand(Plugin plugin, AuthService authService, Set<UUID> unauthenticatedPlayers) {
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

        if (args.length != 2) {
            player.sendMessage(ChatColor.RED + "Uso correto: /register <senha> <senha>");
            return true;
        }

        String rawPassword = args[0];
        String confirmPassword = args[1];

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            
            AuthService.RegistrationResult result = authService.register(uuid, rawPassword, confirmPassword);
            
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;

                switch (result) {
                    case SUCCESS:
                        unauthenticatedPlayers.remove(uuid);
                        player.sendMessage(ChatColor.GREEN + "Registrado e logado com sucesso!");
                        break;
                    case PASSWORDS_DO_NOT_MATCH:
                        player.sendMessage(ChatColor.RED + "As senhas não coincidem. Tente novamente.");
                        break;
                    case ALREADY_REGISTERED:
                        player.sendMessage(ChatColor.RED + "Você já possui registro. Use /login <senha>.");
                        break;
                }
            });
        });

        return true;
    }
}
