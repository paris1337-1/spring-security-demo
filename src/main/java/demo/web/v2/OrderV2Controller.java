package demo.web.v2;
import demo.model.Order;
import demo.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v2/orders")
public class OrderV2Controller {
    private final OrderService service;
    public OrderV2Controller(OrderService service){this.service=service;}
    public record ProductDto(@NotBlank String name){}
    public record CreateRequest(@NotNull @Valid ProductDto item,@Positive int quantity){}
    public record OrderResponse(long id,String owner,ProductDto item,int quantity){
        static OrderResponse of(Order o){return new OrderResponse(o.id(),o.owner(),new ProductDto(o.product().name()),o.quantity());}
    }
    public record CountResponse(long count) {}
    @GetMapping("/count") public CountResponse count(Authentication a) { return new CountResponse(service.count(a)); }
    @GetMapping public List<OrderResponse> list(Authentication a,@RequestParam(required=false) Integer page,@RequestParam(required=false) Integer size){return service.list(a,page,size).stream().map(OrderResponse::of).toList();}
    @GetMapping("/{id}") @PreAuthorize("hasRole('ADMIN') or @ownership.isOwner(#id, authentication)")
    public OrderResponse get(@PathVariable long id){return OrderResponse.of(service.get(id));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public OrderResponse create(@Valid @RequestBody CreateRequest req,Authentication a){return OrderResponse.of(service.create(a,new Order.Product(req.item().name()),req.quantity()));}
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable long id){service.delete(id);}
}
