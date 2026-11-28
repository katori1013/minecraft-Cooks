package jp.minecraftcooks.core.kitchen;

import jp.minecraftcooks.core.kitchen.KitchenSlots.Slot;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class KitchenSlotsTest {
    private static final List<String> ALL = List.of("chinese", "french", "japanese");

    /** 番号 1〜n の3店ぶんを、全部準備ずみで作る。 */
    private static List<Slot> full(int n) {
        List<Slot> l = new ArrayList<>();
        for (int i = 1; i <= n; i++) for (String s : ALL) l.add(new Slot(s + "-" + i, s, i, true));
        return l;
    }

    @Test
    void findByShopAndNumber() {
        KitchenSlots k = new KitchenSlots(full(2));
        assertEquals("french-2", k.find("french", 2).orElseThrow().kitchenId());
        assertTrue(k.find("french", 3).isEmpty());
    }

    @Test
    void usableNeedsEveryShopReady() {
        List<Slot> l = full(3);
        l.removeIf(s -> s.kitchenId().equals("japanese-2"));
        l.replaceAll(s -> s.kitchenId().equals("french-3") ? new Slot("french-3", "french", 3, false) : s);
        KitchenSlots k = new KitchenSlots(l);
        assertEquals(Set.of(1), k.usableNumbers(ALL));
        assertEquals(List.of("japanese"), k.missing(2, ALL));
        assertEquals(List.of("french"), k.missing(3, ALL));
    }

    @Test
    void quickNeedsOnlyOneShop() {
        List<Slot> l = full(2);
        l.removeIf(s -> s.kitchenId().equals("japanese-2"));
        KitchenSlots k = new KitchenSlots(l);
        assertEquals(Set.of(1, 2), k.usableNumbers(List.of("chinese")));
    }

    @Test
    void fixedNumberKept() {
        KitchenSlots k = new KitchenSlots(full(3));
        var a = k.assign(List.of("team-1", "team-2"), Map.of("team-2", 1), ALL, new Random(1));
        assertTrue(a.problem().isEmpty());
        assertEquals(1, a.numbers().get("team-2"));
        assertNotEquals(1, a.numbers().get("team-1"));
    }

    @Test
    void fixedNumberMissingReportsShops() {
        List<Slot> l = full(2);
        l.removeIf(s -> s.kitchenId().equals("japanese-2"));
        KitchenSlots k = new KitchenSlots(l);
        var a = k.assign(List.of("team-1"), Map.of("team-1", 2), ALL, new Random(1));
        var p = a.problem().orElseThrow();
        assertEquals("missing", p.kind());
        assertEquals("team-1", p.team());
        assertEquals(2, p.number());
        assertEquals(List.of("japanese"), p.shops());
    }

    @Test
    void freeTeamsGetDistinctUnusedNumbers() {
        KitchenSlots k = new KitchenSlots(full(4));
        for (int seed = 0; seed < 20; seed++) {
            var a = k.assign(List.of("team-1", "team-2", "team-3"), Map.of("team-3", 2), ALL, new Random(seed));
            assertTrue(a.problem().isEmpty());
            assertEquals(3, new HashSet<>(a.numbers().values()).size());
            assertEquals(2, a.numbers().get("team-3"));
        }
    }

    @Test
    void notEnoughNumbers() {
        KitchenSlots k = new KitchenSlots(full(2));
        var a = k.assign(List.of("team-1", "team-2", "team-3"), Map.of(), ALL, new Random(1));
        assertEquals("not-enough", a.problem().orElseThrow().kind());
    }
}
