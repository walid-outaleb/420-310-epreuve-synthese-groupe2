package com.cegepmv.game.game.application;

import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.Participant;
import java.util.Optional;

public class FindActiveGameUseCase {

    private final GameRepository gameRepository;

    public FindActiveGameUseCase(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public Optional<ActiveGameOutput> execute(String heroId) {
        return gameRepository.findInProgressByHeroId(heroId).map(this::toOutput);
    }

    private ActiveGameOutput toOutput(Game game) {
        return new ActiveGameOutput(
                game.id().value(), game.participants().stream().map(Participant::heroId).toList());
    }
}
