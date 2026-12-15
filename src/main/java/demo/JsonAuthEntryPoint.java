package demo;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
public class JsonAuthEntryPoint implements AuthenticationEntryPoint {
 public void commence(HttpServletRequest req,HttpServletResponse res,AuthenticationException ex) throws IOException {SecurityConfig.error(res,401,"Unauthorized");}
}
