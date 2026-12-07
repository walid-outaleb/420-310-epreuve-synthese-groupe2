package com.cegepmv.game.game.application;

import static com.cegepmv.game.game.domain.GameBuilder.aGame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.infrastructure.InMemoryGameRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FindActiveGameUseCaseTest {

    private GameRepository gameRepository;
    private FindActiveGameUseCase findActiveGameUseCase;

    @BeforeEach
    void createUseCase() {
        gameRepository = new InMemoryGameRepository();
        findActiveGameUseCase = new FindActiveGameUseCase(gameRepository);
    }

    @Test
    void givenHeroInAGameInProgress_whenSearching_thenReturnsTheGameAndItsHeroes() {
        Game game = aGame().build();
        gameRepository.save(game);

        ActiveGameOutput output = findActiveGameUseCase.execute("h-1").orElseThrow();

        assertEquals(game.id().value(), output.gameId());
        assertEquals(List.of("h-1", "h-2"), output.heroIds());
    }

    @Test
    void givenHeroOfAFinishedGame_whenSearching_thenIsEmpty() {
        gameRepository.save(aGame().build().finish("h-1"));

        assertTrue(findActiveGameUseCase.execute("h-1").isEmpty());
    }

    @Test
    void givenHeroInNoGame_whenSearching_thenIsEmpty() {
        assertTrue(findActiveGameUseCase.execute("h-9").isEmpty());
    }
}
