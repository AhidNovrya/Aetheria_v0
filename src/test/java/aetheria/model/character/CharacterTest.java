package aetheria.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aetheria.model.enums.FormType;
import aetheria.model.enums.StatusType;
import aetheria.model.service.GameBalance;
import org.junit.jupiter.api.Test;

class CharacterTest {

    private static class DummyCharacter extends Character {
        DummyCharacter(String name, int hp, int atk, int def) {
            super(name, hp, atk, def);
        }

        @Override
        public String useSkill(Character target) {
            return getName() + " uses dummy skill.";
        }

        void applyForm(FormType form, int atkBonus, int defBonus) {
            setForm(form, atkBonus, defBonus);
        }
    }

    @Test
    void constructorRejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new DummyCharacter(null, 50, 10, 5));
        assertThrows(IllegalArgumentException.class, () -> new DummyCharacter("   ", 50, 10, 5));
        assertThrows(IllegalArgumentException.class, () -> new DummyCharacter("A", 0, 10, 5));
        assertThrows(IllegalArgumentException.class, () -> new DummyCharacter("A", -5, 10, 5));
        assertThrows(IllegalArgumentException.class, () -> new DummyCharacter("A", 50, -1, 5));
        assertThrows(IllegalArgumentException.class, () -> new DummyCharacter("A", 50, 10, -1));
    }

    @Test
    void takeDamageClampsAtZeroAndRejectsNegative() {
        DummyCharacter target = new DummyCharacter("Target", 20, 5, 2);
        assertThrows(IllegalArgumentException.class, () -> target.takeDamage(-1));

        assertEquals(12, target.takeDamage(12));
        assertEquals(8, target.getHp());
        assertTrue(target.isAlive());

        assertEquals(8, target.takeDamage(50));
        assertEquals(0, target.getHp());
        assertFalse(target.isAlive());
    }

    @Test
    void healClampsAtMaxHpAndRejectsNegative() {
        DummyCharacter hero = new DummyCharacter("Hero", 30, 5, 2);
        assertThrows(IllegalArgumentException.class, () -> hero.heal(-1));

        hero.takeDamage(10);
        assertEquals(5, hero.heal(5));
        assertEquals(25, hero.getHp());

        assertEquals(5, hero.heal(50));
        assertEquals(30, hero.getHp());
    }

    @Test
    void attackUsesGetAttackPowerAndTargetDefense() {
        DummyCharacter attacker = new DummyCharacter("Attacker", 50, 10, 2);
        attacker.applyForm(FormType.BEAST, 4, 0);
        DummyCharacter defender = new DummyCharacter("Defender", 50, 5, 6);

        int dealt = attacker.attack(defender);
        assertEquals(GameBalance.calculateDamage(14, 6), dealt);
        assertEquals(50 - dealt, defender.getHp());
    }

    @Test
    void statusDoesNotStackAndTicksCorrectly() {
        DummyCharacter target = new DummyCharacter("Target", 50, 10, 5);
        target.addStatus(StatusType.BURN, 2);
        target.addStatus(StatusType.BURN, 1); // shorter duration must not overwrite
        target.addStatus(StatusType.POISON, 1);

        assertTrue(target.hasStatus(StatusType.BURN));
        assertTrue(target.hasStatus(StatusType.POISON));

        int dmgTurn1 = target.tickStatusEffects();
        assertEquals(GameBalance.BURN_DAMAGE + GameBalance.POISON_DAMAGE, dmgTurn1);
        assertTrue(target.hasStatus(StatusType.BURN));
        assertFalse(target.hasStatus(StatusType.POISON));

        int dmgTurn2 = target.tickStatusEffects();
        assertEquals(GameBalance.BURN_DAMAGE, dmgTurn2);
        assertFalse(target.hasStatus(StatusType.BURN));
    }

    @Test
    void clearBattleEffectsResetsStatusesAndForm() {
        DummyCharacter druid = new DummyCharacter("Druid", 50, 10, 6);
        druid.addStatus(StatusType.ROOT, 2);
        druid.applyForm(FormType.BEAST, 4, 1);

        druid.clearBattleEffects();

        assertFalse(druid.hasStatus(StatusType.ROOT));
        assertEquals(FormType.NORMAL, druid.getForm());
        assertEquals(10, druid.getAttackPower());
        assertEquals(6, druid.getDefense());
    }
}
