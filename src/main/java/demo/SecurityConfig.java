package demo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
@Configuration @EnableWebSecurity @EnableMethodSecurity
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }
 @Bean InMemoryUserDetailsManager users(PasswordEncoder encoder, @Value("${demo.user-password}") String user, @Value("${demo.admin-password}") String admin){
 return new InMemoryUserDetailsManager(User.withUsername("user1").password(encoder.encode(user)).roles("USER").build(),User.withUsername("user2").password(encoder.encode(user)).roles("USER").build(),User.withUsername("admin").password(encoder.encode(admin)).roles("ADMIN").build()); }
 static void error(HttpServletResponse response,int status,String message) throws IOException { response.setStatus(status); response.setContentType("application/json"); response.setCharacterEncoding("UTF-8"); response.getWriter().write("{\"status\":"+status+",\"error\":\""+message+"\"}"); }
 @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
 var entry = new JsonAuthEntryPoint(); var denied = new JsonAccessDeniedHandler();
 return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
 .authorizeHttpRequests(a->a.requestMatchers("/","/index.html","/actuator/health","/actuator/info").permitAll().requestMatchers(HttpMethod.POST,"/api/auth/register").permitAll().requestMatchers(HttpMethod.DELETE,"/api/orders/**","/api/v1/orders/**","/api/v2/orders/**").hasRole("ADMIN").anyRequest().authenticated())
 .exceptionHandling(e->e.authenticationEntryPoint(entry).accessDeniedHandler(denied)).httpBasic(b->b.authenticationEntryPoint(entry)).build(); }
}
