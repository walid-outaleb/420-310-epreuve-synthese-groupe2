package com.cegepmv.game.hero.infrastructure;

import com.cegepmv.game.game.application.FindActiveGameUseCase;
import com.cegepmv.game.game.application.FinishGameCommand;
import com.cegepmv.game.game.application.FinishGameUseCase;
import com.cegepmv.game.hero.domain.GameGateway;
import java.util.Optional;

public class GameModuleGateway implements GameGateway {

    private final FindActiveGameUseCase findActiveGameUseCase;
    private final FinishGameUseCase finishGameUseCase;

    public GameModuleGateway(FindActiveGameUseCase findActiveGameUseCase, FinishGameUseCase finishGameUseCase) {
        this.findActiveGameUseCase = findActiveGameUseCase;
        this.finishGameUseCase = finishGameUseCase;
    }

    @Override
    public Optional<ActiveGame> findActiveGameOf(String heroId) {
        return findActiveGameUseCase.execute(heroId).map(game -> new ActiveGame(game.gameId(), game.heroIds()));
    }

    @Override
    public void finish(String gameId, String winnerHeroId) {
        finishGameUseCase.execute(new FinishGameCommand(gameId, winnerHeroId));
    }
}
