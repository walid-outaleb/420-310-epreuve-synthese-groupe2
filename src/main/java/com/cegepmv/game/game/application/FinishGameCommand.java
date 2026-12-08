package com.cegepmv.game.game.application;

public record FinishGameCommand(String gameId, String winnerHeroId) {}
