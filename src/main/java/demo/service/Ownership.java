package demo.service;
import org.springframework.stereotype.Component;
import org.springframework.security.core.Authentication;
@Component("ownership")
public class Ownership {
 private final OrderService service;
 public Ownership(OrderService service){this.service=service;}
 public boolean isOwner(long id,Authentication authentication){return service.owned(id,authentication.getName());}
}
