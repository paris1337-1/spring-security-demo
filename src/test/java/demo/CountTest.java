package demo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"demo.user-password=TestUser123!","demo.admin-password=TestAdmin123!","demo.seed-count=3"})
@AutoConfigureMockMvc
class CountTest {
 @Autowired MockMvc mvc;
 @Test void countRespectsOwnership() throws Exception {
   mvc.perform(get("/api/v2/orders/count")).andExpect(status().isUnauthorized());
   mvc.perform(get("/api/v2/orders/count").with(httpBasic("user1","TestUser123!"))).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(4));
   mvc.perform(get("/api/v2/orders/count").with(httpBasic("user2","TestUser123!"))).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(1));
   mvc.perform(get("/api/v2/orders/count").with(httpBasic("admin","TestAdmin123!"))).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(5));
   mvc.perform(get("/api/v1/orders/1").with(httpBasic("user1","TestUser123!"))).andExpect(status().isOk()).andExpect(jsonPath("$.item").value("Book"));
 }
}
