package com.teamvoid.aspm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void frontendHealthRouteWorks() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }

    @Test
    void initialPlatformResourcesAreAvailable() throws Exception {
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/scanners"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name", is("Semgrep")));

        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications", greaterThanOrEqualTo(1)));
    }

    @Test
    void canCreateApplicationAndQueueScan() throws Exception {
        String application = mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Customer Portal\",\"repositoryUrl\":\"https://github.com/teamvoid/customer-portal\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Customer Portal")))
                .andReturn().getResponse().getContentAsString();

        String applicationId = com.jayway.jsonpath.JsonPath.read(application, "$.id");
        String scannerId = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(get("/api/scanners")).andReturn().getResponse().getContentAsString(), "$[0].id");

        mockMvc.perform(post("/api/scans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"applicationId\":\"" + applicationId + "\",\"scannerId\":\"" + scannerId + "\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status", is("QUEUED")));
    }

    @Test
    void canDeactivateApplicationAndPreventNewScans() throws Exception {
        String application = mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Legacy Portal\",\"repositoryUrl\":\"https://github.com/teamvoid/legacy-portal\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andReturn().getResponse().getContentAsString();

        String applicationId = com.jayway.jsonpath.JsonPath.read(application, "$.id");
        String scannerId = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(get("/api/scanners")).andReturn().getResponse().getContentAsString(), "$[0].id");

        mockMvc.perform(patch("/api/applications/" + applicationId + "/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(applicationId)))
                .andExpect(jsonPath("$.status", is("INACTIVE")));

        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '" + applicationId + "')].status", is(java.util.List.of("INACTIVE"))));

        mockMvc.perform(post("/api/scans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"applicationId\":\"" + applicationId + "\",\"scannerId\":\"" + scannerId + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title", is("Application is inactive")));
    }

    // Checks that registration returns an ID and that the registered client can be retrieved.
    @Test
    void canRegisterAndRetrieveScanningClient() throws Exception {
        String name = "Test Client " + java.util.UUID.randomUUID();

        String response = mockMvc.perform(post("/api/scanning-clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"operatingSystem\":\"Linux\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name", is(name)))
                .andExpect(jsonPath("$.operatingSystem", is("Linux")))
                .andReturn().getResponse().getContentAsString();

        String clientId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mockMvc.perform(get("/api/scanning-clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '" + clientId + "')].name",
                        is(java.util.List.of(name))));
    }    

    // Checks that blank required registration information is rejected with HTTP 400.
    @Test
    void rejectsScanningClientRegistrationWithBlankName() throws Exception {
        mockMvc.perform(post("/api/scanning-clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"operatingSystem\":\"Linux\"}"))
                .andExpect(status().isBadRequest());
    }
}
