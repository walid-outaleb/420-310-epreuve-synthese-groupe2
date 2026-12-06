package com.cegepmv.game.game.application;

import static com.cegepmv.game.game.domain.GameBuilder.aGame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.exception.GameNotFoundException;
import com.cegepmv.game.game.domain.exception.NotInGameException;
import com.cegepmv.game.game.infrastructure.InMemoryGameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GetGameUseCaseTest {

    private GameRepository gameRepository;
    private GetGameUseCase getGameUseCase;

    @BeforeEach
    void createUseCase() {
        gameRepository = new InMemoryGameRepository();
        getGameUseCase = new GetGameUseCase(gameRepository, new GameOutputMapper());
    }

    @Test
    void givenPlayerOfTheGame_whenGettingIt_thenShowsStateAndEveryHeroPublicSheet() {
        Game game = aGame().build();
        gameRepository.save(game);

        GameOutput output = getGameUseCase.execute(new GetGameQuery(game.id().value(), "p-2"));

        assertEquals("IN_PROGRESS", output.state());
        assertEquals(2, output.heroes().size());
        assertEquals("Hero2", output.heroes().get(1).name());
        assertEquals(12, output.heroes().get(1).maxHitPoints());
    }

    @Test
    void givenOutsider_whenGettingGame_thenThrowsNotInGame() {
        Game game = aGame().build();
        gameRepository.save(game);

        assertThrows(NotInGameException.class, () -> getGameUseCase.execute(new GetGameQuery(game.id().value(), "p-9")));
    }

    @Test
    void givenUnknownGame_whenGettingIt_thenThrowsGameNotFound() {
        assertThrows(GameNotFoundException.class, () -> getGameUseCase.execute(new GetGameQuery("g-404", "p-1")));
    }
}
