package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг C — мини bounded model checker.
 * 4 event-ийн гүн 0..5 хүртэлх БҮХ дараалал x 3 эхлэл (0, 1, 3 бохь) = 1365 x 3 = 4095 гүйцэтгэл.
 * Гүнийг өсгөж хайдаг (iterative deepening) тул ЭХНИЙ олдсон зөрчил нь ХАМГИЙН БОГИНО.
 */
class ExplorerTest {

    private static final String[] NAMES = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    private static final List<Consumer<GumballMachine>> EVENTS = List.of(
            GumballMachine::insertCoin,
            GumballMachine::ejectCoin,
            GumballMachine::turnCrank,
            m -> m.refill(2));
    private static final int[] STARTS = {0, 1, 3};
    private static final int MAX_DEPTH = 5;

    /** Зөрчигдсөн инвариантын нэр, эсвэл null (зөрчилгүй). */
    static String violated(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1: gumballs >= 0";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2: SOLD_OUT <=> gumballs == 0";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3: hasCoin <=> READY";
        return null;
    }

    @Test
    void allSequencesUpToDepth5_keepInvariants() {
        int checked = 0, nonEmpty = 0, violations = 0;
        String shortest = null;
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int perDepth = (int) Math.pow(EVENTS.size(), depth);
            int depthViolations = 0;
            for (int start : STARTS) {
                for (int code = 0; code < perDepth; code++) {
                    GumballMachine m = new GumballMachine(start);
                    List<String> seq = new ArrayList<>();
                    int c = code;
                    for (int i = 0; i < depth; i++) {          // code-ийг 4-тын тооллоор задлах
                        int e = c % EVENTS.size();
                        c /= EVENTS.size();
                        EVENTS.get(e).accept(m);
                        seq.add(NAMES[e]);
                    }
                    checked++;
                    if (depth > 0) nonEmpty++;
                    String v = violated(m);
                    if (v != null) {
                        violations++;
                        depthViolations++;
                        if (shortest == null) {
                            shortest = "start=" + start + " gumballs, sequence=" + seq
                                    + " -> " + v + " (state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ")";
                        }
                    }
                }
            }
            System.out.println("depth " + depth + ": " + (perDepth * STARTS.length) + " runs, violations " + depthViolations);
        }
        System.out.println("TOTAL checked: " + checked + " (non-empty sequences: " + nonEmpty + ")");
        System.out.println("TOTAL violating: " + violations);
        System.out.println("SHORTEST counterexample: " + (shortest == null ? "none - no violation up to depth " + MAX_DEPTH : shortest));
        assertEquals(0, violations, "Invariant violated. Shortest counterexample: " + shortest);
    }
}
