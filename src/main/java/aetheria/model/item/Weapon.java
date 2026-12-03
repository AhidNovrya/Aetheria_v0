package aetheria.model.item;

import aetheria.model.character.Hero;

// STUB: milik Lutfi, akan diganti
public class Weapon extends Item {
    private final int bonusAttack;

    public Weapon(String name, int bonusAttack) {
        super(name);
        this.bonusAttack = bonusAttack;
    }

    public int getBonusAttack() {
        return bonusAttack;
    }

    @Override
    public String getDescription() {
        return getName() + " (+" + bonusAttack + " ATK)";
    }

    @Override
    public String use(Hero hero) {
        return hero.getName() + " equipped " + getName() + ".";
    }

    @Override
    public boolean isConsumable() {
        return false;
    }
}
