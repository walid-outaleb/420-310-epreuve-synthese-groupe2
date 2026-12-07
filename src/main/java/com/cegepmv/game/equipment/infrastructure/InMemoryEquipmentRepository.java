package com.cegepmv.game.equipment.infrastructure;

import com.cegepmv.game.equipment.domain.Ability;
import com.cegepmv.game.equipment.domain.Armor;
import com.cegepmv.game.equipment.domain.ArmorCategory;
import com.cegepmv.game.equipment.domain.DiceRoll;
import com.cegepmv.game.equipment.domain.Equipment;
import com.cegepmv.game.equipment.domain.EquipmentId;
import com.cegepmv.game.equipment.domain.EquipmentRepository;
import com.cegepmv.game.equipment.domain.Potion;
import com.cegepmv.game.equipment.domain.Weapon;
import com.cegepmv.game.equipment.domain.exception.EquipmentNotFoundException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryEquipmentRepository implements EquipmentRepository {

    private final Map<String, Equipment> catalog = new LinkedHashMap<>();

    public InMemoryEquipmentRepository() {
        add(new Weapon(new EquipmentId("longsword"), "Épée longue", DiceRoll.of(1, 8), Ability.STRENGTH));
        add(new Weapon(new EquipmentId("axe"), "Hache", DiceRoll.of(1, 10), Ability.STRENGTH));
        add(new Weapon(new EquipmentId("mace"), "Masse", DiceRoll.of(1, 6), Ability.STRENGTH));
        add(new Weapon(new EquipmentId("dagger"), "Dague", DiceRoll.of(1, 4), Ability.DEXTERITY));
        add(new Weapon(new EquipmentId("bow"), "Arc", DiceRoll.of(1, 8), Ability.DEXTERITY));
        add(new Weapon(new EquipmentId("staff"), "Bâton", DiceRoll.of(1, 6), Ability.STRENGTH));
        add(
                new Armor(
                        new EquipmentId("leather-armor"),
                        "Armure de cuir",
                        ArmorCategory.LIGHT,
                        11,
                        Optional.of(Ability.DEXTERITY)));
        add(
                new Armor(
                        new EquipmentId("chain-mail"),
                        "Armure de mailles",
                        ArmorCategory.HEAVY,
                        16,
                        Optional.empty()));
        add(new Potion(new EquipmentId("healing-potion"), "Potion de soin", DiceRoll.of(2, 4, 2)));
    }

    @Override
    public List<Equipment> findAll() {
        return List.copyOf(catalog.values());
    }

    @Override
    public Equipment fetchById(EquipmentId id) {
        Equipment equipment = catalog.get(id.value());
        if (equipment == null) {
            throw new EquipmentNotFoundException();
        }
        return equipment;
    }

    private void add(Equipment equipment) {
        catalog.put(equipment.id().value(), equipment);
    }
}
