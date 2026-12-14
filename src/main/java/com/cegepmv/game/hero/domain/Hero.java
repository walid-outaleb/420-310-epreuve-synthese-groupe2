package com.cegepmv.game.hero.domain;

import com.cegepmv.game.hero.domain.exception.EquipmentNotAllowedException;
import com.cegepmv.game.hero.domain.exception.HeroOutOfCombatException;
import com.cegepmv.game.hero.domain.exception.ItemNotUsableException;
import com.cegepmv.game.hero.domain.exception.ItemNotInInventoryException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Hero {

    private static final int STARTING_LEVEL = 1;
    private static final int STARTING_EXPERIENCE = 0;
    private static final int EXPERIENCE_PER_ELIMINATION = 300;
    private static final int PROFICIENCY_BONUS = 2;
    private static final int ATTACK_DIE_SIDES = 20;
    private static final int CRITICAL_MISS_ROLL = 1;
    private static final int[] LEVEL_THRESHOLDS = {0, 300, 900, 2700, 6500};

    private final UUID id;
    private final UUID playerId;
    private final HeroName name;
    private final Species species;
    private final HeroClass heroClass;
    private final AbilityScores abilities;
    private int level;
    private int experience;
    private HitPoints hitPoints;
    private ItemRef weapon;
    private ItemRef armor;
    private final Inventory inventory;

    private Hero(
            UUID id,
            UUID playerId,
            HeroName name,
            Species species,
            HeroClass heroClass,
            AbilityScores abilities,
            HitPoints hitPoints,
            ItemRef weapon,
            ItemRef armor) {
        this.id = Objects.requireNonNull(id);
        this.playerId = Objects.requireNonNull(playerId);
        this.name = Objects.requireNonNull(name);
        this.species = Objects.requireNonNull(species);
        this.heroClass = Objects.requireNonNull(heroClass);
        this.abilities = Objects.requireNonNull(abilities);
        this.level = STARTING_LEVEL;
        this.experience = STARTING_EXPERIENCE;
        this.hitPoints = Objects.requireNonNull(hitPoints);
        this.weapon = weapon;
        this.armor = armor;
        this.inventory = new Inventory(List.of(weapon, armor));
    }

    public static Hero create(
            UUID playerId,
            HeroName name,
            Species species,
            HeroClass heroClass,
            InitialAbilityScores initialScores,
            ItemRef startingWeapon,
            ItemRef startingArmor) {
        AbilityScores abilities = species.applyTo(initialScores);
        HitPoints hitPoints = HitPoints.full(heroClass.maxHitPointsAtLevelOne(abilities));
        return new Hero(
                UUID.randomUUID(), playerId, name, species, heroClass, abilities, hitPoints, startingWeapon, startingArmor);
    }

    public void equipWeapon(ItemRef item) {
        requireInInventory(item);
        if (!heroClass.allowsWeapon(item)) {
            throw new EquipmentNotAllowedException();
        }
        weapon = item;
    }

    public void equipArmor(ItemRef item) {
        requireInInventory(item);
        if (!heroClass.allowsArmor(item)) {
            throw new EquipmentNotAllowedException();
        }
        armor = item;
    }

    public void unequipWeapon() {
        weapon = null;
    }

    public void unequipArmor() {
        armor = null;
    }

    public void takeDamage(int amount) {
        hitPoints = hitPoints.damagedBy(amount);
    }

    public int drinkPotion(ItemRef potion, HealingRoll healing, Dice dice) {
        if (hitPoints.isDown()) {
            throw new HeroOutOfCombatException();
        }
        requireInInventory(potion);
        if (potion.kind() != ItemKind.POTION) {
            throw new ItemNotUsableException();
        }
        HitPoints healed = hitPoints.healedBy(healing.roll(dice));
        int restored = healed.current() - hitPoints.current();
        hitPoints = healed;
        inventory.removeOne(potion.id());
        return restored;
    }

    private void requireInInventory(ItemRef item) {
        if (!inventory.contains(item.id())) {
            throw new ItemNotInInventoryException();
        }
    }

    public void addToInventory(ItemRef item) {
        inventory.add(item);
    }

    public int awardEliminationExperience() {
        experience = Math.addExact(experience, EXPERIENCE_PER_ELIMINATION);
        while (level < LEVEL_THRESHOLDS.length && experience >= LEVEL_THRESHOLDS[level]) {
            hitPoints = hitPoints.increasedBy(heroClass.hitPointsPerLevel(abilities));
            level++;
        }
        return EXPERIENCE_PER_ELIMINATION;
    }

    public int abilityModifier(AttackAbility ability) {
        int score =
                switch (ability) {
                    case STRENGTH -> abilities.strength();
                    case DEXTERITY -> abilities.dexterity();
                };
        return AbilityScores.modifier(score);
    }

    public int armorClass(ArmorProfile armor) {
        int dexterityBonus = armor.addsDexterity() ? abilityModifier(AttackAbility.DEXTERITY) : 0;
        return armor.baseArmorClass() + dexterityBonus;
    }

    public AttackResult attack(WeaponProfile weapon, int targetArmorClass, Dice dice) {
        int roll = dice.roll(1, ATTACK_DIE_SIDES);
        int modifier = abilityModifier(weapon.ability());
        int attackTotal = roll + modifier + PROFICIENCY_BONUS;
        if (roll == CRITICAL_MISS_ROLL) {
            return new AttackResult(roll, attackTotal, AttackOutcome.CRITICAL_MISS, 0);
        }
        boolean critical = roll == ATTACK_DIE_SIDES;
        if (!critical && attackTotal < targetArmorClass) {
            return new AttackResult(roll, attackTotal, AttackOutcome.MISS, 0);
        }
        int diceCount = critical ? weapon.diceCount() * 2 : weapon.diceCount();
        int damage = Math.max(0, dice.roll(diceCount, weapon.diceSides()) + modifier);
        AttackOutcome outcome = critical ? AttackOutcome.CRITICAL_HIT : AttackOutcome.HIT;
        return new AttackResult(roll, attackTotal, outcome, damage);
    }

    public boolean receiveItem(ItemRef item) {
        if (inventory.isFull()) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    public void recoverAllHitPoints() {
        hitPoints = HitPoints.full(hitPoints.max());
    }

    public boolean belongsTo(UUID candidatePlayerId) {
        return playerId.equals(candidatePlayerId);
    }

    public UUID id() {
        return id;
    }

    public UUID playerId() {
        return playerId;
    }

    public HeroName name() {
        return name;
    }

    public Species species() {
        return species;
    }

    public HeroClass heroClass() {
        return heroClass;
    }

    public AbilityScores abilities() {
        return abilities;
    }

    public int level() {
        return level;
    }

    public int experience() {
        return experience;
    }

    public HitPoints hitPoints() {
        return hitPoints;
    }

    public int maxHitPoints() {
        return hitPoints.max();
    }

    public Optional<ItemRef> weapon() {
        return Optional.ofNullable(weapon);
    }

    public Optional<ItemRef> armor() {
        return Optional.ofNullable(armor);
    }

    public List<ItemRef> inventory() {
        return inventory.items();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Hero hero && id.equals(hero.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
