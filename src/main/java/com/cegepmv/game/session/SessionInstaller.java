package com.cegepmv.game.session;

import com.cegepmv.game.player.domain.PasswordHasher;
import com.cegepmv.game.player.domain.PlayerRepository;
import com.cegepmv.game.session.api.BearerAuthenticationFilter;
import com.cegepmv.game.session.api.SessionResource;
import com.cegepmv.game.session.application.CreateSessionUseCase;
import com.cegepmv.game.session.domain.SessionRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class SessionInstaller {
    private final PlayerRepository players;
    private final PasswordHasher passwords;
    private final SessionRepository sessions;

    public SessionInstaller(PlayerRepository players, PasswordHasher passwords, SessionRepository sessions) {
        this.players = players;
        this.passwords = passwords;
        this.sessions = sessions;
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new SessionResource(new CreateSessionUseCase(players, passwords, sessions)));
        resourceConfig.register(new BearerAuthenticationFilter(sessions));
    }
}
