package com.passos.auth;

import com.passos.auth.adapter.command.LoginCommand;
import com.passos.auth.adapter.command.RegisterCommand;
import com.passos.auth.adapter.listener.AuthListener;
import com.passos.auth.application.AuthService;
import com.passos.auth.domain.AuthRepository;
import com.passos.auth.domain.PasswordEncoder;
import com.passos.auth.infrastructure.crypto.Argon2PasswordEncoder;
import com.passos.auth.infrastructure.database.SQLiteAuthRepository;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PassosAuthPlugin extends JavaPlugin {

    private final Set<UUID> unauthenticatedPlayers = new HashSet<>();

    @Override
    public void onEnable() {
        AuthRepository authRepository = new SQLiteAuthRepository(getDataFolder(), getLogger());
        PasswordEncoder passwordEncoder = new Argon2PasswordEncoder();

        AuthService authService = new AuthService(authRepository, passwordEncoder);

        getServer().getPluginManager().registerEvents(
                new AuthListener(this, authService, unauthenticatedPlayers), this);

        getCommand("register").setExecutor(new RegisterCommand(this, authService, unauthenticatedPlayers));
        getCommand("login").setExecutor(new LoginCommand(this, authService, unauthenticatedPlayers));

        getLogger().info("PassosAuth inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        unauthenticatedPlayers.clear();
        getLogger().info("PassosAuth desativado.");
    }
}
