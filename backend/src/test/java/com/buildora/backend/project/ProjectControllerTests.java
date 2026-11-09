package com.buildora.backend.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.buildora.backend.project.repository.ProjectRepository;
import com.buildora.backend.user.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectControllerTests {
    @Autowired MockMvc mockMvc;
    @Autowired ProjectRepository projectRepository;
    @Autowired UserRepository userRepository;

    private String ownerToken;
    private String otherToken;
    private Long ownerId;

    @BeforeEach
    void prepare() throws Exception {
        projectRepository.deleteAll();
        register("owner@example.com", "Owner");
        register("other@example.com", "Other");
        ownerId = userRepository.findByEmail("owner@example.com").orElseThrow().getId();
        ownerToken = login("owner@example.com");
        otherToken = login("other@example.com");
    }

    @AfterEach
    void clean() {
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createsOwnerOnlyDraftAndKeepsItPrivate() throws Exception {
        String created = mockMvc.perform(post("/api/projects").header("Authorization", bearer(ownerToken))
                .contentType(MediaType.APPLICATION_JSON).content(validPayload()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(ownerId.intValue()))
                .andExpect(jsonPath("$.workStatus").value("DRAFT"))
                .andExpect(jsonPath("$.technologies[0]").value("React"))
                .andExpect(jsonPath("$.collaborationTools[0]").value("GitHub"))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        Long id = Long.valueOf(created.replaceAll(".*\"id\":([0-9]+).*", "$1"));

        mockMvc.perform(get("/api/projects/{id}", id).header("Authorization", bearer(otherToken)))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/projects/{id}", id).header("Authorization", bearer(otherToken))
                .contentType(MediaType.APPLICATION_JSON).content(validPayload()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/projects").header("Authorization", bearer(otherToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/projects?page=0&size=1").header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(id.intValue()));
        mockMvc.perform(get("/api/projects/{id}", id).header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Buildora"));
        mockMvc.perform(get("/api/projects")).andExpect(status().isUnauthorized());
        assertThat(projectRepository.findById(id)).isPresent();
    }

    @Test
    void updatePreservesIdentityOwnershipStatusAndTimestamps() throws Exception {
        Long id = createProject();
        var before = projectRepository.findById(id).orElseThrow();
        var createdAt = before.getCreatedAt();
        mockMvc.perform(put("/api/projects/{id}", id).header("Authorization", bearer(ownerToken))
                .contentType(MediaType.APPLICATION_JSON).content("""
                    {"name":"Yeni ad","purpose":"Yeni amaç","description":"Yeni açıklama",
                     "maturityStage":"MVP","workMode":"HYBRID","city":"İstanbul",
                     "startDate":null,"estimatedEndDate":null,
                     "technologies":["Java"],"collaborationTools":["Notion"],
                     "ownerId":999999,"workStatus":"LIVE"}
                    """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Yeni ad"))
                .andExpect(jsonPath("$.ownerId").value(ownerId.intValue()))
                .andExpect(jsonPath("$.workStatus").value("DRAFT"))
                .andExpect(jsonPath("$.technologies[0]").value("Java"));
        mockMvc.perform(get("/api/projects/{id}", id).header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Yeni açıklama"))
                .andExpect(jsonPath("$.collaborationTools[0]").value("Notion"));
        assertThat(projectRepository.findById(id).orElseThrow().getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void invalidDateCityAndItemInputsDoNotChangeStoredDraft() throws Exception {
        Long id = createProject();
        String badDate = validPayload().replace("\"estimatedEndDate\":\"2026-12-01\"", "\"estimatedEndDate\":\"2026-01-01\"");
        String missingCity = validPayload().replace("\"workMode\":\"REMOTE\"", "\"workMode\":\"OFFICE\"");
        String duplicate = validPayload().replace("\"technologies\":[\" React \"]", "\"technologies\":[\"React\",\"react\"]");
        String blank = validPayload().replace("\"technologies\":[\" React \"]", "\"technologies\":[\"  \"]");
        for (String payload : new String[] {badDate, missingCity, duplicate, blank}) {
            mockMvc.perform(put("/api/projects/{id}", id).header("Authorization", bearer(ownerToken))
                    .contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(get("/api/projects/{id}", id).header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Buildora"))
                .andExpect(jsonPath("$.technologies[0]").value("React"));
    }

    private Long createProject() throws Exception {
        String body = mockMvc.perform(post("/api/projects").header("Authorization", bearer(ownerToken))
                .contentType(MediaType.APPLICATION_JSON).content(validPayload()))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return Long.valueOf(body.replaceAll(".*\"id\":([0-9]+).*", "$1"));
    }

    private String validPayload() {
        return """
            {"name":"Buildora","purpose":"Ekip bulmak","description":"Proje açıklaması",
             "maturityStage":"IDEA","workMode":"REMOTE","city":null,
             "startDate":"2026-10-01","estimatedEndDate":"2026-12-01",
             "technologies":[" React "],"collaborationTools":[" GitHub "]}
            """;
    }

    private void register(String email, String name) throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated());
    }

    private String login(String email) throws Exception {
        return mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    private String bearer(String token) { return "Bearer " + token; }
}
