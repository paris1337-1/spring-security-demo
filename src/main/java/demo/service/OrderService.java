package demo.service;
import demo.model.Order;
import demo.storage.OrderStorage;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class OrderService {
    private final OrderStorage storage;
    private final AtomicLong ids = new AtomicLong(2);
    private final boolean optimized;
    public OrderService(OrderStorage storage, @Value("${demo.optimized:true}") boolean optimized,
                        @Value("${demo.seed-count:2000}") int seedCount) {
        this.storage=storage; this.optimized=optimized;
        storage.put(Order.migrate(1,"user1","Book",2));
        storage.put(Order.migrate(2,"user2","Tea",1));
        for(int i=0;i<seedCount;i++) storage.put(Order.migrate(ids.incrementAndGet(),"user1","Item "+i,1));
    }
    public boolean admin(Authentication a) { return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN")); }
    public long count(Authentication a) { return storage.count(a.getName(), admin(a)); }
    public Order get(long id) { var o=storage.get(id); if(o==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND); return o; }
    public List<Order> list(Authentication a, Integer page, Integer size) {
        if(page==null && size==null) return storage.list(a.getName(),admin(a),0,Long.MAX_VALUE,optimized);
        int p=page==null?0:page, s=size==null?20:size;
        if(p<0 || s<1 || s>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return storage.list(a.getName(),admin(a),(long)p*s,s,optimized);
    }
    public Order create(Authentication a, String item, int quantity) { return create(a,new Order.Product(item),quantity); }
    public Order create(Authentication a, Order.Product product, int quantity) {
        var order=Order.create(ids.incrementAndGet(),a.getName(),product,quantity); storage.put(order); return order;
    }
    public void delete(long id) { if(!storage.delete(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND); }
    public boolean owned(long id,String username) { var o=storage.get(id); return o!=null && o.owner().equals(username); }
}
