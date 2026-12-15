package demo.web;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.atomic.AtomicLong;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final InMemoryUserDetailsManager users; private final PasswordEncoder encoder; private final AtomicLong ids=new AtomicLong(3);
 public AuthController(InMemoryUserDetailsManager users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
 public record RegisterRequest(@NotBlank @Pattern(regexp="[a-z0-9_]{3,30}") String username,@NotBlank @Size(min=8,max=72) String password){}
 public record UserResponse(long id,String username,String role){}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
 public synchronized UserResponse register(@Valid @RequestBody RegisterRequest req){
 if(users.userExists(req.username())) throw new ResponseStatusException(HttpStatus.CONFLICT);
 if(req.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 users.createUser(User.withUsername(req.username()).password(encoder.encode(req.password())).roles("USER").build());
 return new UserResponse(ids.incrementAndGet(),req.username(),"USER"); }
}
