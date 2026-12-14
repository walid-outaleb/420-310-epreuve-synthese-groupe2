package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.application.HeroOutput.HitPointsOutput;
import com.cegepmv.game.hero.application.HeroOutput.ItemOutput;
import com.cegepmv.game.hero.domain.ArmorProfile;
import com.cegepmv.game.hero.domain.AttackResult;
import com.cegepmv.game.hero.domain.Dice;
import com.cegepmv.game.hero.domain.EquipmentGateway;
import com.cegepmv.game.hero.domain.GameGateway;
import com.cegepmv.game.hero.domain.GameGateway.ActiveGame;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.ItemRef;
import com.cegepmv.game.hero.domain.WeaponProfile;
import com.cegepmv.game.hero.domain.exception.HeroNotInGameException;
import com.cegepmv.game.hero.domain.exception.HeroOutOfCombatException;
import com.cegepmv.game.hero.domain.exception.InvalidTargetException;
import com.cegepmv.game.hero.domain.exception.TargetNotFoundException;
import com.cegepmv.game.hero.domain.exception.TargetNotInSameGameException;
import com.cegepmv.game.hero.domain.exception.TargetOutOfCombatException;
import java.util.List;
import java.util.UUID;

public class AttackUseCase {

    private static final String REWARD_ITEM_ID = "healing-potion";
    private static final String GAME_IN_PROGRESS = "IN_PROGRESS";
    private static final String GAME_FINISHED = "FINISHED";

    private final OwnedHeroes ownedHeroes;
    private final HeroRepository heroRepository;
    private final EquipmentGateway equipmentGateway;
    private final GameGateway gameGateway;
    private final Dice dice;

    public AttackUseCase(
            OwnedHeroes ownedHeroes,
            HeroRepository heroRepository,
            EquipmentGateway equipmentGateway,
            GameGateway gameGateway,
            Dice dice) {
        this.ownedHeroes = ownedHeroes;
        this.heroRepository = heroRepository;
        this.equipmentGateway = equipmentGateway;
        this.gameGateway = gameGateway;
        this.dice = dice;
    }

    public AttackOutput execute(AttackCommand command) {
        Hero attacker = ownedHeroes.fetch(command.heroId(), command.requesterId());
        Hero target = fetchTarget(attacker, command.targetHeroId());
        ActiveGame game = findSharedGame(attacker, target);
        if (attacker.hitPoints().isDown()) {
            throw new HeroOutOfCombatException();
        }
        if (target.hitPoints().isDown()) {
            throw new TargetOutOfCombatException();
        }

        int targetArmorClass = target.armorClass(armorOf(target));
        AttackResult result = attacker.attack(weaponOf(attacker), targetArmorClass, dice);
        target.takeDamage(result.damage());
        HitPointsOutput targetHitPoints =
                new HitPointsOutput(target.hitPoints().current(), target.hitPoints().max());

        boolean defeated = target.hitPoints().isDown();
        int experienceGained = 0;
        ItemOutput itemGained = null;
        if (defeated) {
            experienceGained = attacker.awardEliminationExperience();
            itemGained = rewardPotion(attacker);
        }
        heroRepository.save(target);
        heroRepository.save(attacker);

        String gameState = defeated ? concludeIfOver(game) : GAME_IN_PROGRESS;
        return new AttackOutput(
                attacker.id().toString(),
                target.id().toString(),
                result.roll(),
                result.attackTotal(),
                targetArmorClass,
                result.outcome().name(),
                result.damage(),
                targetHitPoints,
                defeated,
                experienceGained,
                itemGained,
                gameState);
    }

    private Hero fetchTarget(Hero attacker, String targetHeroId) {
        UUID targetId = parse(targetHeroId);
        if (attacker.id().equals(targetId)) {
            throw new InvalidTargetException();
        }
        return heroRepository.findById(targetId).orElseThrow(TargetNotFoundException::new);
    }

    private ActiveGame findSharedGame(Hero attacker, Hero target) {
        ActiveGame game =
                gameGateway.findActiveGameOf(attacker.id().toString()).orElseThrow(HeroNotInGameException::new);
        if (!game.heroIds().contains(target.id().toString())) {
            throw new TargetNotInSameGameException();
        }
        return game;
    }

    private WeaponProfile weaponOf(Hero hero) {
        return hero.weapon()
                .map(weapon -> equipmentGateway.weaponProfileOf(weapon.id()))
                .orElse(WeaponProfile.FISTS);
    }

    private ArmorProfile armorOf(Hero hero) {
        return hero.armor().map(armor -> equipmentGateway.armorProfileOf(armor.id())).orElse(ArmorProfile.NONE);
    }

    private ItemOutput rewardPotion(Hero attacker) {
        ItemRef potion = equipmentGateway.fetchItem(REWARD_ITEM_ID);
        return attacker.receiveItem(potion) ? new ItemOutput(potion.id(), potion.name()) : null;
    }

    private String concludeIfOver(ActiveGame game) {
        List<Hero> heroes =
                game.heroIds().stream().map(id -> heroRepository.findById(UUID.fromString(id)).orElseThrow()).toList();
        List<Hero> standing = heroes.stream().filter(hero -> !hero.hitPoints().isDown()).toList();
        if (standing.size() > 1) {
            return GAME_IN_PROGRESS;
        }
        gameGateway.finish(game.gameId(), standing.getFirst().id().toString());
        heroes.forEach(
                hero -> {
                    hero.recoverAllHitPoints();
                    heroRepository.save(hero);
                });
        return GAME_FINISHED;
    }

    private static UUID parse(String targetHeroId) {
        try {
            return UUID.fromString(targetHeroId);
        } catch (IllegalArgumentException exception) {
            throw new TargetNotFoundException();
        }
    }
}
