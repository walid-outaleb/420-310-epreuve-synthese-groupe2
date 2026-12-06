package com.cegepmv.game.game.application;

import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.GameId;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.exception.NotInGameException;

public class GetGameUseCase {

    private final GameRepository gameRepository;
    private final GameOutputMapper outputMapper;

    public GetGameUseCase(GameRepository gameRepository, GameOutputMapper outputMapper) {
        this.gameRepository = gameRepository;
        this.outputMapper = outputMapper;
    }

    public GameOutput execute(GetGameQuery query) {
        Game game = gameRepository.fetchById(new GameId(query.gameId()));
        if (!game.hasParticipantPlayedBy(query.requesterId())) {
            throw new NotInGameException();
        }
        return outputMapper.toOutput(game);
    }
}
