package demo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"demo.user-password=TestUser123!","demo.admin-password=TestAdmin123!","demo.seed-count=10"}) @AutoConfigureMockMvc
class EvolutionTest {
    @Autowired MockMvc mvc;
    @Test void legacyContractAndHeaders() throws Exception {
        mvc.perform(get("/api/v1/orders/1").with(httpBasic("user1","TestUser123!"))).andExpect(status().isOk()).andExpect(jsonPath("$.item").value("Book")).andExpect(header().string("Deprecation","true")).andExpect(header().string("Sunset","Wed, 30 Jun 2027 00:00:00 GMT")).andExpect(header().string("Link","</api/v2/orders/1>; rel=\"successor-version\""));
    }
    @Test void newContract() throws Exception {
        mvc.perform(get("/api/v2/orders/1").with(httpBasic("user1","TestUser123!"))).andExpect(status().isOk()).andExpect(jsonPath("$.item.name").value("Book"));
    }
    @Test void securityV2() throws Exception {
        mvc.perform(get("/api/v2/orders")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        mvc.perform(get("/api/v2/orders/1").with(httpBasic("user2","TestUser123!"))).andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        mvc.perform(delete("/api/v2/orders/1").with(httpBasic("user1","TestUser123!"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v2/orders").with(httpBasic("user2","TestUser123!"))).andExpect(jsonPath("$[0].owner").value("user2")).andExpect(jsonPath("$[1]").doesNotExist());
    }
    @Test void validationAndMigration() throws Exception {
        mvc.perform(post("/api/v2/orders").with(httpBasic("user1","TestUser123!")).contentType("application/json").content("{\"item\":{\"name\":\"\"},\"quantity\":0}")).andExpect(status().isBadRequest());
        var result=mvc.perform(post("/api/v2/orders").with(httpBasic("user1","TestUser123!")).contentType("application/json").content("{\"item\":{\"name\":\"Pen\"},\"quantity\":2}")).andExpect(status().isCreated()).andReturn();
        long id=new com.fasterxml.jackson.databind.ObjectMapper().readTree(result.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get("/api/v1/orders/"+id).with(httpBasic("user1","TestUser123!"))).andExpect(jsonPath("$.item").value("Pen"));
    }
}
