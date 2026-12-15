package demo.storage;
import demo.model.Order;
import java.util.*;
import org.springframework.stereotype.Repository;
@Repository
public class OrderStorage {
    private final NavigableMap<Long,Order> all = new TreeMap<>();
    private final Map<String,NavigableMap<Long,Order>> byOwner = new HashMap<>();
    public synchronized void put(Order order) {
        all.put(order.id(),order);
        byOwner.computeIfAbsent(order.owner(), k -> new TreeMap<>()).put(order.id(),order);
    }
    public synchronized long count(String owner, boolean admin) {
        return admin ? all.size() : byOwner.getOrDefault(owner, Collections.emptyNavigableMap()).size();
    }
    public synchronized Order get(long id) { return all.get(id); }
    public synchronized boolean delete(long id) {
        Order order = all.remove(id);
        if(order == null) return false;
        byOwner.get(order.owner()).remove(id); return true;
    }
    public synchronized List<Order> list(String owner, boolean admin, long skip, long limit, boolean optimized) {
        if (!optimized) return all.values().stream().filter(o -> admin || o.owner().equals(owner))
            .sorted(Comparator.comparingLong(Order::id)).toList().stream().skip(skip).limit(limit).toList();
        var source = admin ? all : byOwner.getOrDefault(owner, Collections.emptyNavigableMap());
        return source.values().stream().skip(skip).limit(limit).toList();
    }
}
