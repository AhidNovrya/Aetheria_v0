package aetheria.model.item;

import aetheria.model.character.Hero;

// STUB: milik Lutfi, akan diganti
public class Potion extends Item {
    private final int healAmount;

    // TODO(confirm-lutfi)
    public Potion(String name, int healAmount) {
        super(name);
        this.healAmount = healAmount;
    }

    public int getHealAmount() {
        return healAmount;
    }

    @Override
    public String getDescription() {
        return getName() + " (+" + healAmount + " HP)";
    }

    @Override
    public String use(Hero hero) {
        int healed = hero.heal(healAmount);
        return hero.getName() + " used " + getName() + " and recovered " + healed + " HP.";
    }

    @Override
    public boolean isConsumable() {
        return true;
    }
}
