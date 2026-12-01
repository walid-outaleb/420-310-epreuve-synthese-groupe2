package com.cegepmv.game.lobby.infrastructure;

import com.cegepmv.game.lobby.domain.PlayerGateway;
import com.cegepmv.game.lobby.domain.PlayerId;
import com.cegepmv.game.lobby.domain.Pseudonym;
import com.cegepmv.game.lobby.domain.exception.InvalidPlayerException;
import com.cegepmv.game.player.domain.PlayerRepository;
import java.util.UUID;

public class RegisteredPlayerGateway implements PlayerGateway {
    private final PlayerRepository players;

    public RegisteredPlayerGateway(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public Pseudonym fetchPseudonymOf(PlayerId playerId) {
        UUID id;
        try {
            id = UUID.fromString(playerId.value());
        } catch (IllegalArgumentException exception) {
            throw new InvalidPlayerException();
        }
        return players.findById(id).map(player -> new Pseudonym(player.pseudonym().value()))
                .orElseThrow(InvalidPlayerException::new);
    }
}
