package aetheria.model.character;

import aetheria.exception.InsufficientGoldException;
import aetheria.exception.InventoryFullException;
import aetheria.exception.ItemNotFoundException;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.item.Inventory;
import aetheria.model.item.Item;
import aetheria.model.item.Weapon;
import aetheria.model.service.GameBalance;
import java.util.Collections;
import java.util.List;

/**
 * Abstract base class for playable heroes, adding progression, currency, and encapsulated inventory.
 */
public abstract class Hero extends Character {
    private int level;
    private int exp;
    private int expToNextLevel;
    private int gold;
    private final Inventory inventory;
    private final HeroClass heroClass;
    private final HeroRace race;

    /**
     * Constructs a hero at level 1 with an empty inventory and applies racial stat bonuses once.
     *
     * @param name      the hero's name
     * @param heroClass the hero's class
     * @param race      the hero's race
     * @param hp        the class base HP
     * @param atk       the class base attack power
     * @param def       the class base defense
     */
    protected Hero(String name, HeroClass heroClass, HeroRace race, int hp, int atk, int def) {
        super(name, hp, atk, def);
        if (heroClass == null) {
            throw new IllegalArgumentException("HeroClass must not be null.");
        }
        if (race == null) {
            throw new IllegalArgumentException("HeroRace must not be null.");
        }
        this.level = 1;
        this.exp = 0;
        this.expToNextLevel = GameBalance.expToNextLevel(this.level);
        this.gold = 0;
        this.inventory = new Inventory();
        this.heroClass = heroClass;
        this.race = race;
        applyRaceBonuses();
    }

    private void applyRaceBonuses() {
        increaseStats(race.getBonusHp(), race.getBonusAttack(), race.getBonusDefense());
    }

    /**
     * Returns this hero's class.
     *
     * @return the hero class
     */
    public HeroClass getHeroClass() {
        return heroClass;
    }

    /**
     * Returns this hero's race.
     *
     * @return the hero race
     */
    public HeroRace getRace() {
        return race;
    }

    /**
     * Returns the display name of this hero's signature skill.
     *
     * @return the skill name
     */
    public abstract String getSkillName();

    /**
     * Grants experience points and processes all resulting level-ups.
     *
     * @param amount experience gained (must be positive)
     * @return number of levels gained
     */
    public int gainExp(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("EXP amount must be positive.");
        }
        this.exp += amount;
        int levelsGained = 0;
        while (this.exp >= this.expToNextLevel) {
            this.exp -= this.expToNextLevel;
            levelUp();
            levelsGained++;
        }
        return levelsGained;
    }

    /**
     * Adds gold to the hero's purse.
     *
     * @param amount gold to add (must be positive)
     */
    public void addGold(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Gold amount must be positive.");
        }
        this.gold += amount;
    }

    /**
     * Spends gold from the hero's purse.
     *
     * @param amount gold to spend (must be positive)
     * @throws InsufficientGoldException if the hero does not have enough gold
     */
    public void spendGold(int amount) throws InsufficientGoldException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Gold amount must be positive.");
        }
        if (this.gold < amount) {
            throw new InsufficientGoldException(
                    "Insufficient gold: needed " + amount + ", available " + this.gold + ".");
        }
        this.gold -= amount;
    }

    /**
     * Returns effective attack power including form bonuses and equipped weapon bonus.
     *
     * @return total effective attack power
     */
    @Override
    public int getAttackPower() {
        return super.getAttackPower() + inventory.getWeaponBonus(); // TODO(confirm-lutfi)
    }

    private void levelUp() {
        this.level++;
        this.expToNextLevel = GameBalance.expToNextLevel(this.level);
        applyLevelUpGrowth();
        heal(getMaxHp() - getHp());
    }

    /**
     * Applies class-specific stat growth when leveling up.
     */
    protected abstract void applyLevelUpGrowth();

    /**
     * Adds an item to the hero's inventory.
     *
     * @param item the item to add
     * @throws InventoryFullException if the inventory has reached maximum capacity
     */
    public void addItem(Item item) throws InventoryFullException {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null.");
        }
        inventory.addItem(item); // TODO(confirm-lutfi)
    }

    /**
     * Uses an item from the hero's inventory, removing it if consumable.
     *
     * @param item the item to use
     * @return description of the item effect
     * @throws ItemNotFoundException if the item is not in the inventory
     */
    public String useItem(Item item) throws ItemNotFoundException {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null.");
        }
        if (!inventory.getItems().contains(item)) {
            throw new ItemNotFoundException("Item not found in inventory: " + item.getName());
        }
        String result = item.use(this); // TODO(confirm-lutfi)
        if (item.isConsumable()) {
            inventory.removeItem(item); // TODO(confirm-lutfi)
        }
        return result;
    }

    /**
     * Equips a weapon from the hero's inventory.
     *
     * @param weapon the weapon to equip
     * @throws ItemNotFoundException if the weapon is not in the inventory
     */
    public void equipWeapon(Weapon weapon) throws ItemNotFoundException {
        if (weapon == null) {
            throw new IllegalArgumentException("Weapon must not be null.");
        }
        inventory.equipWeapon(weapon); // TODO(confirm-lutfi)
    }

    /**
     * Returns an unmodifiable view of the items in the hero's inventory.
     *
     * @return unmodifiable list of items
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(inventory.getItems()); // TODO(confirm-lutfi)
    }

    /**
     * Returns the hero's current level.
     *
     * @return current level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Returns the hero's current experience points toward the next level.
     *
     * @return current EXP
     */
    public int getExp() {
        return exp;
    }

    /**
     * Returns the experience required to reach the next level.
     *
     * @return EXP threshold for next level
     */
    public int getExpToNextLevel() {
        return expToNextLevel;
    }

    /**
     * Returns the hero's current gold amount.
     *
     * @return current gold
     */
    public int getGold() {
        return gold;
    }
}
