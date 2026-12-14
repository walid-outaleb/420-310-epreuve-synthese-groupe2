package com.cegepmv.game.hero.application;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import com.cegepmv.game.hero.application.HeroOutput.ItemOutput;
import com.cegepmv.game.hero.domain.Dice;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.ItemKind;
import com.cegepmv.game.hero.domain.ItemRef;
import com.cegepmv.game.hero.domain.ScriptedDice;
import com.cegepmv.game.hero.domain.exception.ForbiddenHeroException;
import com.cegepmv.game.hero.domain.exception.HeroNotFoundException;
import com.cegepmv.game.hero.domain.exception.HeroNotInGameException;
import com.cegepmv.game.hero.domain.exception.HeroOutOfCombatException;
import com.cegepmv.game.hero.domain.exception.InvalidTargetException;
import com.cegepmv.game.hero.domain.exception.TargetNotFoundException;
import com.cegepmv.game.hero.domain.exception.TargetNotInSameGameException;
import com.cegepmv.game.hero.domain.exception.TargetOutOfCombatException;
import com.cegepmv.game.hero.infrastructure.CatalogEquipmentGateway;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AttackUseCaseTest {

    private HeroRepository heroRepository;
    private FakeGameGateway gameGateway;
    private Hero thorin;
    private Hero eldrin;

    @BeforeEach
    void createHeroesInAGame() {
        heroRepository = new InMemoryHeroRepository();
        gameGateway = new FakeGameGateway();
        thorin = aHero().named("Thorin").build();
        eldrin = aHero().named("Eldrin").ofClass(HeroClass.RANGER).build();
        heroRepository.save(thorin);
        heroRepository.save(eldrin);
        gameGateway.startGame("g-1", id(thorin), id(eldrin));
    }

    @Test
    void givenRollOf14_whenThorinHitsEldrin_thenReportsTheRollTheArmorClassAndTheDamage() {
        AttackOutput output = attack(new ScriptedDice(14, 5), thorin, eldrin);

        assertEquals(id(thorin), output.attackerId());
        assertEquals(id(eldrin), output.targetId());
        assertEquals(14, output.roll());
        assertEquals(19, output.attackTotal());
        assertEquals(12, output.targetArmorClass());
        assertEquals("HIT", output.outcome());
        assertEquals(8, output.damage());
        assertEquals(5, output.targetHitPoints().current());
        assertEquals(13, output.targetHitPoints().max());
    }

    @Test
    void givenTargetWearingLeatherArmor_whenAttacking_thenArmorClassIsElevenPlusDexterity() {
        AttackOutput output = attack(new ScriptedDice(14, 5), thorin, eldrin);

        assertEquals(11 + 1, output.targetArmorClass());
    }

    @Test
    void givenTargetWithoutArmor_whenAttacking_thenArmorClassIsTenPlusDexterity() {
        eldrin.unequipArmor();
        heroRepository.save(eldrin);

        AttackOutput output = attack(new ScriptedDice(14, 5), thorin, eldrin);

        assertEquals(10 + 1, output.targetArmorClass());
    }

    @Test
    void givenTargetWearingChainMail_whenAttacking_thenArmorClassIsSixteen() {
        Hero tank = aHero().named("Brann").build();
        heroRepository.save(tank);
        gameGateway.startGame("g-2", id(thorin), id(tank));

        AttackOutput output = attack(new ScriptedDice(14, 5), thorin, tank);

        assertEquals(16, output.targetArmorClass());
    }

    @Test
    void givenAMiss_whenAttacking_thenNothingChangesForTheTarget() {
        AttackOutput output = attack(new ScriptedDice(3), thorin, eldrin);

        assertEquals("MISS", output.outcome());
        assertEquals(0, output.damage());
        assertEquals(eldrin.maxHitPoints(), heroRepository.findById(eldrin.id()).orElseThrow().hitPoints().current());
        assertEquals("IN_PROGRESS", output.gameState());
    }

    @Test
    void givenNaturalOne_whenAttacking_thenIsACriticalMiss() {
        assertEquals("CRITICAL_MISS", attack(new ScriptedDice(1), thorin, eldrin).outcome());
    }

    @Test
    void givenNaturalTwenty_whenAttacking_thenIsACriticalHit() {
        assertEquals("CRITICAL_HIT", attack(new ScriptedDice(20, 9), thorin, eldrin).outcome());
    }

    @Test
    void givenAttackerWithoutWeapon_whenAttacking_thenFistsDealOneDieFourPlusStrength() {
        thorin.unequipWeapon();
        heroRepository.save(thorin);

        AttackOutput output = attack(new ScriptedDice(14, 3), thorin, eldrin);

        assertEquals(6, output.damage());
    }

    @Test
    void givenWoundedTarget_whenAHitLeavesHimAtZero_thenHitPointsNeverGoBelowZeroAndHeIsDefeated() {
        eldrin.takeDamage(9);
        heroRepository.save(eldrin);

        AttackOutput output = attack(new ScriptedDice(14, 8), thorin, eldrin);

        assertTrue(output.targetDefeated());
        assertEquals(0, output.targetHitPoints().current());
    }

    @Test
    void givenLastOpponentDefeated_whenAttacking_thenAttackerWinsExperienceAPotionAndTheGameEnds() {
        eldrin.takeDamage(10);
        heroRepository.save(eldrin);

        AttackOutput output = attack(new ScriptedDice(14, 5), thorin, eldrin);

        assertEquals(300, output.experienceGained());
        assertEquals(new ItemOutput("healing-potion", "Potion de soin"), output.itemGained());
        assertEquals("FINISHED", output.gameState());
        assertEquals(List.of("g-1"), gameGateway.finishedGames());
        assertEquals(List.of(id(thorin)), gameGateway.winners());
        Hero savedThorin = heroRepository.findById(thorin.id()).orElseThrow();
        assertEquals(2, savedThorin.level());
        assertEquals(300, savedThorin.experience());
        assertEquals(3, savedThorin.inventory().size());
    }

    @Test
    void givenGameEnded_whenReadingTheHeroes_thenEveryoneRecoveredAllHitPoints() {
        eldrin.takeDamage(10);
        thorin.takeDamage(4);
        heroRepository.save(eldrin);
        heroRepository.save(thorin);

        AttackOutput output = attack(new ScriptedDice(14, 5), thorin, eldrin);

        assertEquals(0, output.targetHitPoints().current());
        Hero savedEldrin = heroRepository.findById(eldrin.id()).orElseThrow();
        Hero savedThorin = heroRepository.findById(thorin.id()).orElseThrow();
        assertEquals(savedEldrin.maxHitPoints(), savedEldrin.hitPoints().current());
        assertEquals(savedThorin.maxHitPoints(), savedThorin.hitPoints().current());
    }

    @Test
    void givenThreeHeroes_whenOneIsDefeated_thenTheGameContinuesAndHeStaysEliminated() {
        Hero brann = aHero().named("Brann").build();
        heroRepository.save(brann);
        gameGateway.startGame("g-3", id(thorin), id(eldrin), id(brann));
        eldrin.takeDamage(10);
        heroRepository.save(eldrin);

        AttackOutput output = attack(new ScriptedDice(14, 5), thorin, eldrin);

        assertTrue(output.targetDefeated());
        assertEquals(300, output.experienceGained());
        assertEquals("IN_PROGRESS", output.gameState());
        assertTrue(gameGateway.finishedGames().isEmpty());
        assertEquals(0, heroRepository.findById(eldrin.id()).orElseThrow().hitPoints().current());
    }

    @Test
    void givenFullInventory_whenDefeatingATarget_thenThePotionIsLostButExperienceIsKept() {
        ItemRef potion = new ItemRef("healing-potion", "Potion de soin", ItemKind.POTION);
        for (int count = 2; count < 10; count++) {
            thorin.addToInventory(potion);
        }
        heroRepository.save(thorin);
        eldrin.takeDamage(10);
        heroRepository.save(eldrin);

        AttackOutput output = attack(new ScriptedDice(14, 5), thorin, eldrin);

        assertNull(output.itemGained());
        assertEquals(300, output.experienceGained());
        assertEquals(10, heroRepository.findById(thorin.id()).orElseThrow().inventory().size());
    }

    @Test
    void givenNoDefeat_whenAttacking_thenNoExperienceNoItemAndGameInProgress() {
        AttackOutput output = attack(new ScriptedDice(14, 2), thorin, eldrin);

        assertEquals(0, output.experienceGained());
        assertNull(output.itemGained());
        assertEquals("IN_PROGRESS", output.gameState());
    }

    @Test
    void givenHeroAttackingHimself_whenAttacking_thenThrowsInvalidTarget() {
        assertThrows(InvalidTargetException.class, () -> attack(new ScriptedDice(14, 5), thorin, thorin));
    }

    @Test
    void givenUnknownTarget_whenAttacking_thenThrowsTargetNotFound() {
        assertThrows(
                TargetNotFoundException.class,
                () -> useCase(new ScriptedDice(14, 5)).execute(command(thorin, UUID.randomUUID().toString())));
    }

    @Test
    void givenMalformedTargetId_whenAttacking_thenThrowsTargetNotFound() {
        assertThrows(
                TargetNotFoundException.class, () -> useCase(new ScriptedDice(14, 5)).execute(command(thorin, "xyz")));
    }

    @Test
    void givenAttackerOfAnotherPlayer_whenAttacking_thenThrowsForbidden() {
        AttackCommand command = new AttackCommand(id(thorin), UUID.randomUUID().toString(), id(eldrin));

        assertThrows(ForbiddenHeroException.class, () -> useCase(new ScriptedDice(14, 5)).execute(command));
    }

    @Test
    void givenUnknownAttacker_whenAttacking_thenThrowsHeroNotFound() {
        AttackCommand command = new AttackCommand(UUID.randomUUID().toString(), id(thorin), id(eldrin));

        assertThrows(HeroNotFoundException.class, () -> useCase(new ScriptedDice(14, 5)).execute(command));
    }

    @Test
    void givenAttackerInNoGame_whenAttacking_thenThrowsHeroNotInGame() {
        Hero loner = aHero().named("Loner").build();
        heroRepository.save(loner);

        assertThrows(HeroNotInGameException.class, () -> attack(new ScriptedDice(14, 5), loner, eldrin));
    }

    @Test
    void givenTargetInAnotherGame_whenAttacking_thenThrowsTargetNotInSameGame() {
        Hero stranger = aHero().named("Stranger").build();
        Hero other = aHero().named("Other").build();
        heroRepository.save(stranger);
        heroRepository.save(other);
        gameGateway.startGame("g-9", id(stranger), id(other));

        assertThrows(TargetNotInSameGameException.class, () -> attack(new ScriptedDice(14, 5), thorin, stranger));
    }

    @Test
    void givenAttackerAtZeroHitPoints_whenAttacking_thenThrowsHeroOutOfCombat() {
        thorin.takeDamage(100);
        heroRepository.save(thorin);

        assertThrows(HeroOutOfCombatException.class, () -> attack(new ScriptedDice(14, 5), thorin, eldrin));
    }

    @Test
    void givenTargetAtZeroHitPoints_whenAttacking_thenThrowsTargetOutOfCombat() {
        eldrin.takeDamage(100);
        heroRepository.save(eldrin);

        assertThrows(TargetOutOfCombatException.class, () -> attack(new ScriptedDice(14, 5), thorin, eldrin));
    }

    private AttackOutput attack(Dice dice, Hero attacker, Hero target) {
        return useCase(dice).execute(command(attacker, id(target)));
    }

    private AttackCommand command(Hero attacker, String targetId) {
        return new AttackCommand(id(attacker), attacker.playerId().toString(), targetId);
    }

    private AttackUseCase useCase(Dice dice) {
        return new AttackUseCase(
                new OwnedHeroes(heroRepository),
                heroRepository,
                new CatalogEquipmentGateway(new InMemoryEquipmentRepository()),
                gameGateway,
                dice);
    }

    private static String id(Hero hero) {
        return hero.id().toString();
    }
}
