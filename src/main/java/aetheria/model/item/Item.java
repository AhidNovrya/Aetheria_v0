package aetheria.model.item;

import aetheria.exception.ItemNotFoundException;
import aetheria.model.character.Hero;

// STUB: milik Lutfi, akan diganti
public abstract class Item {
    private final String name;

    protected Item(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract String getDescription();

    // TODO(confirm-lutfi)
    public abstract String use(Hero hero) throws ItemNotFoundException;

    public abstract boolean isConsumable();
}
