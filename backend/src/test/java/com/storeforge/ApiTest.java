package com.storeforge;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test",
        "storeforge.output-dir=target/test-zips"
})
@AutoConfigureMockMvc
class ApiTest {

    @Autowired
    private MockMvc mvc;

    private ResultActions createBuild(String json) throws Exception {
        return mvc.perform(post("/api/builds").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void listsSixModules() throws Exception {
        mvc.perform(get("/api/modules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[2].dependencies[0]").value("PRODUCTS"));
    }

    @Test
    void createsGeneratesAndDownloadsABuild() throws Exception {
        String body = createBuild("""
                {"projectName":"MyStore","selectedModules":["PRODUCTS","ACCOUNTS","CART"]}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(body, "$.buildId");

        mvc.perform(get("/api/builds/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.selectedModules.length()").value(3));
        mvc.perform(get("/api/builds/" + id + "/zip")).andExpect(status().isNotFound());
        mvc.perform(post("/api/builds/" + id + "/generate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(get("/api/builds/" + id + "/zip"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/zip"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"MyStore.zip\""));
    }

    @Test
    void rejectsBadRequests() throws Exception {
        createBuild("{\"projectName\":\"A\",\"selectedModules\":[]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Select at least one module"));
        createBuild("{\"projectName\":\"A\",\"selectedModules\":[\"WRONG\"]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid module: WRONG"));
        createBuild("{\"projectName\":\"A\",\"selectedModules\":[\"CART\"]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing dependencies: PRODUCTS (required by CART), ACCOUNTS (required by CART)"));
        createBuild("{\"projectName\":\"../x\",\"selectedModules\":[\"PRODUCTS\"]}")
                .andExpect(status().isBadRequest());
        createBuild("not json").andExpect(status().isBadRequest());
    }

    @Test
    void unknownBuildIsNotFound() throws Exception {
        mvc.perform(get("/api/builds/9999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/builds/9999/generate")).andExpect(status().isNotFound());
        mvc.perform(get("/api/builds/9999/zip")).andExpect(status().isNotFound());
    }

    @Test
    void allowsReactDevServer() throws Exception {
        mvc.perform(options("/api/builds")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
