package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг B — шилжилт бүрд НЭГ тест (13 шилжилт + эхлэлийн 2 + refill(n<=0)).
 * Тест бүр: эх төлөвт хүргэх бэлтгэл -> event -> очих төлөв, буцаах утга, үлдэгдэл/dispensed.
 */
class GumballMachineTest {

    /** READY төлөвтэй машин: n бохьтой, зоос орсон. */
    private static GumballMachine ready(int n) {
        GumballMachine m = new GumballMachine(n);
        m.insertCoin();
        return m;
    }

    /** SOLD_OUT төлөвтэй машин (0 бохь). */
    private static GumballMachine soldOut() {
        return new GumballMachine(0);
    }

    // ---- Эхлэлийн шилжилтүүд ----

    @Test
    void t00a_new_positive_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t00b_new_zero_toSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    // ---- IDLE (4) ----

    @Test
    void t01_idle_insertCoin_toReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t04_idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---- READY (5) ----

    @Test
    void t05_ready_insertCoin_ignored() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t06_ready_ejectCoin_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t07_ready_turnCrank_moreThanOne_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t08_ready_turnCrank_lastOne_toSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t09_ready_refill_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---- SOLD_OUT (4) ----

    @Test
    void t10_soldOut_insertCoin_rejected() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
    }

    @Test
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t13_soldOut_refill_toIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // ---- refill(n <= 0) — дурын төлөвт өөрчлөлтгүй (false) ----

    @Test
    void t14_any_refillNonPositive_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---- Хэсэг D1 — регресс: checker-ийн хамгийн богино сөрөг жишээ ----
    // start=1, [insertCoin, turnCrank] -> SOLD_OUT болсон ч hasCoin=true үлдсэн (I3 зөрчил).

    @Test
    void d1_regression_lastGumballSold_coinMustBeConsumed() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin(), "I3 violated: coin kept in SOLD_OUT (hasCoin <=> READY)");
    }
}
