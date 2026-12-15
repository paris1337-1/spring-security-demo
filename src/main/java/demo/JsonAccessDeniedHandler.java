package demo;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
public class JsonAccessDeniedHandler implements AccessDeniedHandler {
 public void handle(HttpServletRequest req,HttpServletResponse res,AccessDeniedException ex) throws IOException {SecurityConfig.error(res,403,"Forbidden");}
}
