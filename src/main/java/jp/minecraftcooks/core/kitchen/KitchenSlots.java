package jp.minecraftcooks.core.kitchen;

import java.util.*;

/**
 * 店 × 番号 でキッチンを引く表。チームには番号を割り当て、ラウンドの店と組み合わせて行き先を決める。
 * Bukkit に依らないので、単体テストできる。
 */
public final class KitchenSlots {
    /** キッチン1つぶん。ready は、スポーンと納品場所があってワールドが読み込まれているか。 */
    public record Slot(String kitchenId, String shop, int number, boolean ready) {}

    /**
     * 割り当てられなかった理由。
     * kind が "missing" なら、team が指定した number で shops のキッチンが足りない。
     * "not-enough" なら、指定のないチームに回す番号が足りない(number は使える番号の数)。
     */
    public record Problem(String kind, String team, int number, List<String> shops) {}

    public record Assignment(Map<String, Integer> numbers, Optional<Problem> problem) {}

    private final List<Slot> slots;

    public KitchenSlots(Collection<Slot> slots) {
        this.slots = List.copyOf(slots);
    }

    public Optional<Slot> find(String shop, int number) {
        return slots.stream().filter(s -> s.shop().equals(shop) && s.number() == number).findFirst();
    }

    /** その番号で、キッチンがないか準備ができていない店。 */
    public List<String> missing(int number, List<String> shops) {
        List<String> out = new ArrayList<>();
        for (String shop : shops) {
            if (find(shop, number).filter(Slot::ready).isEmpty()) out.add(shop);
        }
        return out;
    }

    /** 使う店すべてに、準備のできたキッチンがある番号。 */
    public SortedSet<Integer> usableNumbers(List<String> shops) {
        SortedSet<Integer> out = new TreeSet<>();
        for (Slot s : slots) {
            if (missing(s.number(), shops).isEmpty()) out.add(s.number());
        }
        return out;
    }

    /**
     * チームに番号を割り当てる。fixed は運営が指定した番号(そのまま使う)。
     * 指定のないチームには、使える番号のうち、ほかのチームが使っていないものをランダムに回す。
     */
    public Assignment assign(List<String> teams, Map<String, Integer> fixed, List<String> shops, Random rnd) {
        Map<String, Integer> out = new LinkedHashMap<>();
        Set<Integer> used = new HashSet<>();
        for (String t : teams) {
            Integer n = fixed.get(t);
            if (n == null) continue;
            List<String> miss = missing(n, shops);
            if (!miss.isEmpty()) return new Assignment(Map.of(), Optional.of(new Problem("missing", t, n, miss)));
            out.put(t, n);
            used.add(n);
        }
        List<Integer> free = new ArrayList<>(usableNumbers(shops));
        free.removeAll(used);
        Collections.shuffle(free, rnd);
        Iterator<Integer> it = free.iterator();
        for (String t : teams) {
            if (out.containsKey(t)) continue;
            if (!it.hasNext()) {
                return new Assignment(Map.of(), Optional.of(
                        new Problem("not-enough", t, usableNumbers(shops).size(), shops)));
            }
            out.put(t, it.next());
        }
        // 呼び出し側が teams の順で読めるように並べ直す
        Map<String, Integer> ordered = new LinkedHashMap<>();
        for (String t : teams) ordered.put(t, out.get(t));
        return new Assignment(ordered, Optional.empty());
    }
}
