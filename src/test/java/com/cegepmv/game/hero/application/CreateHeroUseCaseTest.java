package com.cegepmv.game.hero.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.hero.domain.AbilityScores;
import com.cegepmv.game.hero.domain.DuplicateHeroNameException;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.InitialAbilityScores;
import com.cegepmv.game.hero.domain.Species;
import com.cegepmv.game.hero.domain.StartingEquipment;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

class CreateHeroUseCaseTest {
    private final UUID player = UUID.randomUUID();
    private final UUID otherPlayer = UUID.randomUUID();
    private final InMemoryHeroRepository heroes = new InMemoryHeroRepository();
    private final CreateHeroUseCase useCase = new CreateHeroUseCase(Set.of(player, otherPlayer)::contains, heroes);

    @Test
    void createsCompleteHeroAndStoresIt() {
        Hero hero = useCase.execute(command(player, "Ada"));
        assertEquals(player, hero.playerId());
        assertEquals("Ada", hero.name().value());
        assertEquals(Species.DWARF, hero.species());
        assertEquals(HeroClass.WARRIOR, hero.heroClass());
        assertEquals(new AbilityScores(11, 10, 18, 10, 10, 10), hero.abilityScores());
        assertEquals(16, hero.statistics().health());
        assertEquals(16, hero.statistics().maxHealth());
        assertEquals(0, hero.statistics().magic());
        assertEquals(0, hero.statistics().maxMagic());
        assertEquals(1, hero.statistics().level());
        assertEquals(0, hero.statistics().experience());
        assertEquals(new StartingEquipment(StartingEquipment.Weapon.LONGSWORD, StartingEquipment.Armor.CHAIN_MAIL), hero.statistics().equipment());
        assertEquals(hero, heroes.findById(hero.id()).orElseThrow());
    }

    @Test
    void differentHeroesHaveDifferentIdentifiers() {
        Hero first = useCase.execute(command(player, "Ada"));
        Hero second = useCase.execute(command(player, "Lina"));
        assertNotEquals(first.id(), second.id());
    }

    @Test
    void refusesDuplicateNameEvenBetweenDifferentPlayers() {
        Hero first = useCase.execute(command(player, "Ada"));
        assertThrows(DuplicateHeroNameException.class, () -> useCase.execute(command(otherPlayer, "Ada")));
        assertEquals(first, heroes.findById(first.id()).orElseThrow());
    }

    @Test
    void usesProvisionalCaseSensitiveAndNormalizedNameUniqueness() {
        useCase.execute(command(player, "Élan"));
        assertThrows(DuplicateHeroNameException.class, () -> useCase.execute(command(otherPlayer, "E\u0301lan")));
        assertEquals("élan", useCase.execute(command(player, "élan")).name().value());
        useCase.execute(command(player, "Jean Luc"));
        assertEquals("Jean  Luc", useCase.execute(command(player, "Jean  Luc")).name().value());
    }

    @Test
    void unknownPlayerDoesNotReserveHeroName() {
        assertThrows(PlayerNotFoundException.class, () -> useCase.execute(command(UUID.randomUUID(), "Ada")));
        assertEquals("Ada", useCase.execute(command(player, "Ada")).name().value());
    }

    @Test
    void rejectsInvalidNameAndKeepsRepositoryUsable() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command(player, "Ada1")));
        Hero created = useCase.execute(command(player, "Ada"));
        assertTrue(heroes.findById(created.id()).isPresent());
    }

    @Test
    void concurrentRequestsCannotCreateTwoHeroesWithTheSameName() throws Exception {
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> createAfter(start, player));
            var second = executor.submit(() -> createAfter(start, otherPlayer));
            start.countDown();
            assertNotEquals(first.get(), second.get());
        }
    }

    private boolean createAfter(CountDownLatch start, UUID owner) throws InterruptedException {
        start.await();
        try {
            useCase.execute(command(owner, "Unique"));
            return true;
        } catch (DuplicateHeroNameException exception) {
            return false;
        }
    }

    private CreateHeroCommand command(UUID owner, String name) {
        return new CreateHeroCommand(owner, name, Species.DWARF, HeroClass.WARRIOR,
                new InitialAbilityScores(10, 10, 16, 10, 10, 10));
    }
}
