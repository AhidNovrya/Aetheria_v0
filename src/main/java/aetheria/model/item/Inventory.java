package aetheria.model.item;

import aetheria.exception.InventoryFullException;
import aetheria.exception.ItemNotFoundException;
import aetheria.model.service.GameBalance;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

// STUB: milik Lutfi, akan diganti
public class Inventory {
    private final List<Item> items = new ArrayList<>();
    private Weapon equippedWeapon;

    // TODO(confirm-lutfi)
    public void addItem(Item item) throws InventoryFullException {
        if (isFull()) {
            throw new InventoryFullException("Inventory is full.");
        }
        items.add(item);
    }

    // TODO(confirm-lutfi)
    public void removeItem(Item item) throws ItemNotFoundException {
        if (!items.remove(item)) {
            throw new ItemNotFoundException("Item not found in inventory.");
        }
    }

    // TODO(confirm-lutfi)
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    // TODO(confirm-lutfi)
    public void equipWeapon(Weapon weapon) throws ItemNotFoundException {
        if (!items.contains(weapon)) {
            throw new ItemNotFoundException("Weapon not found in inventory.");
        }
        this.equippedWeapon = weapon;
    }

    public Optional<Weapon> getEquippedWeapon() {
        return Optional.ofNullable(equippedWeapon);
    }

    // TODO(confirm-lutfi)
    public int getWeaponBonus() {
        return equippedWeapon != null ? equippedWeapon.getBonusAttack() : 0;
    }

    public boolean isFull() {
        return items.size() >= GameBalance.MAX_INVENTORY_SIZE;
    }
}
