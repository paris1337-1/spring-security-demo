package demo.web.v1;
import demo.model.Order;
import demo.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping({"/api/orders","/api/v1/orders"})
@Deprecated
public class OrderV1Controller {
    private final OrderService service;
    public OrderV1Controller(OrderService service){this.service=service;}
    public record CreateRequest(@NotBlank String item,@Positive int quantity){}
    public record OrderResponse(long id,String owner,String item,int quantity){
        static OrderResponse of(Order o){return new OrderResponse(o.id(),o.owner(),o.product().name(),o.quantity());}
    }
    private ResponseEntity.BodyBuilder legacy(HttpStatus status,String suffix){
        return ResponseEntity.status(status).header("Deprecation","true")
            .header("Sunset","Wed, 30 Jun 2027 00:00:00 GMT")
            .header("Link","</api/v2/orders"+suffix+">; rel=\"successor-version\"");
    }
    @GetMapping public ResponseEntity<List<OrderResponse>> list(Authentication a,@RequestParam(required=false) Integer page,@RequestParam(required=false) Integer size){
        return legacy(HttpStatus.OK,"").body(service.list(a,page,size).stream().map(OrderResponse::of).toList());
    }
    @GetMapping("/{id}") @PreAuthorize("hasRole('ADMIN') or @ownership.isOwner(#id, authentication)")
    public ResponseEntity<OrderResponse> get(@PathVariable long id){return legacy(HttpStatus.OK,"/"+id).body(OrderResponse.of(service.get(id)));}
    @PostMapping public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateRequest req,Authentication a){
        return legacy(HttpStatus.CREATED,"").body(OrderResponse.of(service.create(a,req.item(),req.quantity())));
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable long id){service.delete(id);return legacy(HttpStatus.NO_CONTENT,"/"+id).build();}
}
