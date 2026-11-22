package co.com.portalup.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

class IgnoreOriginFilterTest {

    // Solo acepta otro origen: sin el filtro, el POST con Origin del IHS daría 403 "Invalid CORS request".
    @RestController
    @CrossOrigin("https://otro.example")
    static class Echo {
        @PostMapping("/api/x")
        String x() {
            return "ok";
        }
    }

    private static final String ORIGIN = "https://waspruebas.proteccion.com.co:444";

    @Test
    void withoutFilterSpringRejects() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new Echo()).build();
        mvc.perform(post("/api/x").header("Origin", ORIGIN)).andExpect(status().isForbidden());
    }

    @Test
    void withFilterOriginIsIgnored() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new Echo()).addFilters(new IgnoreOriginFilter()).build();
        mvc.perform(post("/api/x").header("Origin", ORIGIN)).andExpect(status().isOk());
    }
}
