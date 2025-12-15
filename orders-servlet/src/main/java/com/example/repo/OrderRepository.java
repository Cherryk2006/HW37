package main.java.com.example.repo;

import com.example.orders.model.Order;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class OrderRepository {
    private final Map<Long, Order> store = new HashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(idGen.getAndIncrement());
        }
        store.put(order.getId(), order);
        return order;
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Order> findAll() {
        return new ArrayList<>(store.values());
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }

    public void clear() { store.clear(); }
}
