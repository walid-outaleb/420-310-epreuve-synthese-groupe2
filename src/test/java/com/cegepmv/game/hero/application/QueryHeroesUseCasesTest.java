package com.cegepmv.game.hero.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.InitialAbilityScores;
import com.cegepmv.game.hero.domain.Species;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Set;
import java.util.UUID;

class QueryHeroesUseCasesTest {
    private final UUID player = UUID.randomUUID();
    private final UUID otherPlayer = UUID.randomUUID();
    private final PlayerGateway players = Set.of(player, otherPlayer)::contains;
    private final InMemoryHeroRepository heroes = new InMemoryHeroRepository();
    private final CreateHeroUseCase create = new CreateHeroUseCase(players, heroes);
    private final ListPlayerHeroesUseCase list = new ListPlayerHeroesUseCase(players, heroes);
    private final GetHeroUseCase get = new GetHeroUseCase(players, heroes);

    @Test
    void existingPlayerWithoutHeroesGetsAnEmptyList() {
        assertTrue(list.execute(player).isEmpty());
    }

    @Test
    void listsOnlyThePlayersHeroesInCreationOrder() {
        Hero first = create(player, "Ada");
        Hero other = create(otherPlayer, "Lina");
        Hero second = create(player, "Mira");
        assertEquals(List.of(first, second), list.execute(player));
        assertEquals(List.of(other), list.execute(otherPlayer));
        assertEquals(List.of(first, second), list.execute(player));
    }

    @Test
    void retrievesTheSameCompleteHeroAcrossQueries() {
        Hero created = create(player, "Ada");
        assertEquals(created, get.execute(player, created.id()));
        assertEquals(created, list.execute(player).getFirst());
        assertEquals(created, get.execute(player, created.id()));
    }

    @Test
    void rejectsUnknownPlayerInBothQueries() {
        UUID unknown = UUID.randomUUID();
        assertThrows(PlayerNotFoundException.class, () -> list.execute(unknown));
        assertThrows(PlayerNotFoundException.class, () -> get.execute(unknown, UUID.randomUUID()));
    }

    @Test
    void rejectsUnknownHero() {
        assertThrows(HeroNotFoundException.class, () -> get.execute(player, UUID.randomUUID()));
    }

    @Test
    void doesNotReturnHeroBelongingToAnotherPlayer() {
        Hero hero = create(otherPlayer, "Ada");
        assertThrows(HeroNotFoundException.class, () -> get.execute(player, hero.id()));
        assertTrue(list.execute(player).isEmpty());
        assertEquals(hero, get.execute(otherPlayer, hero.id()));
    }

    @Test
    void listIsAnImmutableSnapshotAndReflectsNewHeroesOnNextCall() {
        Hero first = create(player, "Ada");
        List<Hero> snapshot = list.execute(player);
        Hero second = create(player, "Lina");
        assertEquals(List.of(first), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(second));
        assertEquals(List.of(first, second), list.execute(player));
    }

    private Hero create(UUID owner, String name) {
        return create.execute(new CreateHeroCommand(owner, name, Species.DWARF, HeroClass.WARRIOR,
                new InitialAbilityScores(10, 10, 16, 10, 10, 10)));
    }
}
