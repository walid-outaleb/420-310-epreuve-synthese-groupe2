package com.cegepmv.game.player.api;

import com.cegepmv.game.player.domain.Player;

public final class PlayerResponse {
    public final String id;
    public final String pseudonym;
    public final String email;

    private PlayerResponse(Player player) {
        id = player.id().toString();
        pseudonym = player.pseudonym().value();
        email = player.email().value();
    }

    public static PlayerResponse from(Player player) {
        return new PlayerResponse(player);
    }
}
