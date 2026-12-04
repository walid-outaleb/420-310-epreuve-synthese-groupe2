package com.cegepmv.game.player.infrastructure;

import com.cegepmv.game.player.domain.Player;
import com.cegepmv.game.player.domain.PlayerRepository;
import com.cegepmv.game.player.domain.EmailAddress;
import com.cegepmv.game.player.domain.DuplicateEmailException;
import com.cegepmv.game.player.domain.DuplicatePseudonymException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryPlayerRepository implements PlayerRepository {
    private final Map<UUID, Player> players = new HashMap<>();
    private final Map<String, UUID> pseudonyms = new HashMap<>();
    private final Map<String, UUID> emails = new HashMap<>();

    @Override
    public synchronized void save(Player player) {
        if (players.containsKey(player.id())) {
            throw new IllegalStateException("Duplicate player identifier");
        }
        String pseudonym = player.pseudonym().normalized();
        String email = player.email().normalized();
        if (pseudonyms.containsKey(pseudonym)) {
            throw new DuplicatePseudonymException();
        }
        if (emails.containsKey(email)) {
            throw new DuplicateEmailException();
        }
        players.put(player.id(), player);
        pseudonyms.put(pseudonym, player.id());
        emails.put(email, player.id());
    }

    @Override
    public synchronized Optional<Player> findById(UUID id) {
        return Optional.ofNullable(players.get(id));
    }

    @Override
    public synchronized Optional<Player> findByEmail(EmailAddress email) {
        return Optional.ofNullable(emails.get(email.normalized())).map(players::get);
    }
}
