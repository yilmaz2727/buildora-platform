package com.buildora.backend.listing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.buildora.backend.listing.repository.ListingRepository;
import com.buildora.backend.listing.entity.Listing;
import com.buildora.backend.user.repository.UserRepository;
import com.buildora.backend.project.repository.ProjectRepository;
import com.buildora.backend.application.repository.ApplicationRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ListingControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private ApplicationRepository applicationRepository;

    private String token;
    private String otherToken;
    private Long userId;

    @BeforeEach
    void registerAndLogin() throws Exception {
        listingRepository.deleteAll();
        userRepository.deleteAll();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ada","email":"ada@example.com","password":"password123"}
                                """))
                .andExpect(status().isCreated());
        userId = userRepository.findByEmail("ada@example.com").orElseThrow().getId();
        token = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ada@example.com","password":"password123"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Bora","email":"bora@example.com","password":"password456"}
                                """))
                .andExpect(status().isCreated());
        otherToken = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"bora@example.com","password":"password456"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    @AfterEach
    void cleanTestData() {
        applicationRepository.deleteAll();
        listingRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createsListingWithAuthenticatedUserAndSafeResponse() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"  Ahşap masa  ","description":"  Sağlam masa  ","createdBy":999999}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Ahşap masa"))
                .andExpect(jsonPath("$.description").value("Sağlam masa"))
                .andExpect(jsonPath("$.createdBy").value(userId.intValue()))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void listsListingsWithPagination() throws Exception {
        createListing("İlk ilan");
        createListing("İkinci ilan");

        mockMvc.perform(get("/api/listings?page=0&size=1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].createdBy").value(userId.intValue()))
                .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist());

        mockMvc.perform(get("/api/listings?page=1&size=1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void getsListingDetail() throws Exception {
        createListing("Detay ilanı");
        Long listingId = listingRepository.findAll().getFirst().getId();

        mockMvc.perform(get("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(listingId.intValue()))
                .andExpect(jsonPath("$.title").value("Detay ilanı"))
                .andExpect(jsonPath("$.description").value("Test açıklaması"))
                .andExpect(jsonPath("$.createdBy").value(userId.intValue()))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void rejectsBlankAndOverlongFields() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"   ","description":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        String longTitle = "a".repeat(201);
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + longTitle + "\",\"description\":\"Açıklama\"}"))
                .andExpect(status().isBadRequest());

        String longDescription = "a".repeat(5001);
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Başlık\",\"description\":\"" + longDescription + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForMissingListing() throws Exception {
        mockMvc.perform(get("/api/listings/999999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void requiresAuthenticationForAllListingEndpoints() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Başlık","description":"Açıklama"}
                                """))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/listings")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/listings/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void ownerUpdatesListingWithoutChangingIdentityOrCreationTime() throws Exception {
        createListing("İlk başlık");
        Listing before = listingRepository.findAll().getFirst();
        Long listingId = before.getId();
        Instant createdAt = before.getCreatedAt();
        Instant updatedAt = before.getUpdatedAt();

        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"  Yeni başlık  ","description":"  Yeni açıklama  ",
                                 "id":999999,"createdBy":999999,"createdAt":"2000-01-01T00:00:00Z"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(listingId.intValue()))
                .andExpect(jsonPath("$.title").value("Yeni başlık"))
                .andExpect(jsonPath("$.description").value("Yeni açıklama"))
                .andExpect(jsonPath("$.createdBy").value(userId.intValue()))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        Listing after = listingRepository.findById(listingId).orElseThrow();
        assertThat(after.getId()).isEqualTo(listingId);
        assertThat(after.getCreatedBy().getId()).isEqualTo(userId);
        assertThat(after.getCreatedAt()).isEqualTo(createdAt);
        assertThat(after.getUpdatedAt()).isAfter(updatedAt);
        assertThat(after.getTitle()).isEqualTo("Yeni başlık");
    }

    @Test
    void anotherUserCannotUpdateOrDeleteListingAndDataStaysUnchanged() throws Exception {
        createListing("Sahibin ilanı");
        Listing before = listingRepository.findAll().getFirst();
        Long listingId = before.getId();
        Instant updatedAt = before.getUpdatedAt();

        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Değiştirilemez","description":"Başka kullanıcı"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").exists());
        mockMvc.perform(delete("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").exists());

        Listing after = listingRepository.findById(listingId).orElseThrow();
        assertThat(after.getTitle()).isEqualTo("Sahibin ilanı");
        assertThat(after.getDescription()).isEqualTo("Test açıklaması");
        assertThat(after.getCreatedBy().getId()).isEqualTo(userId);
        assertThat(after.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void ownerDeletesListingAndItDisappearsFromListAndDetail() throws Exception {
        createListing("Silinecek ilan");
        Long listingId = listingRepository.findAll().getFirst().getId();

        mockMvc.perform(delete("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent())
                .andExpect(result -> assertThat(result.getResponse().getContentAsString()).isEmpty());

        mockMvc.perform(get("/api/listings")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidUpdateReturnsBadRequestWithoutChangingListing() throws Exception {
        createListing("Geçerli ilan");
        Listing before = listingRepository.findAll().getFirst();
        Long listingId = before.getId();
        Instant updatedAt = before.getUpdatedAt();

        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"   ","description":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
        String longTitle = "a".repeat(201);
        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + longTitle + "\",\"description\":\"Açıklama\"}"))
                .andExpect(status().isBadRequest());
        String longDescription = "a".repeat(5001);
        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Başlık\",\"description\":\"" + longDescription + "\"}"))
                .andExpect(status().isBadRequest());

        Listing after = listingRepository.findById(listingId).orElseThrow();
        assertThat(after.getTitle()).isEqualTo("Geçerli ilan");
        assertThat(after.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void missingListingReturnsNotFoundForUpdateAndDelete() throws Exception {
        mockMvc.perform(put("/api/listings/999999")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Başlık","description":"Açıklama"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
        mockMvc.perform(delete("/api/listings/999999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void updateAndDeleteRequireAuthentication() throws Exception {
        createListing("Korunan ilan");
        Long listingId = listingRepository.findAll().getFirst().getId();

        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Başlık","description":"Açıklama"}
                                """))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/listings/{id}", listingId))
                .andExpect(status().isUnauthorized());
        assertThat(listingRepository.findById(listingId)).isPresent();
    }

    @Test
    void expiredListingsStayInMineAndDetailButDisappearFromDiscoveryTotals() throws Exception {
        createListing("Süresiz ilan");
        createListing("Süresi dolan ilan");
        Long expiredId = listingRepository.findAll().stream().filter(item -> item.getTitle().equals("Süresi dolan ilan")).findFirst().orElseThrow().getId();
        jdbc.update("UPDATE listings SET application_deadline = ? WHERE id = ?", java.sql.Timestamp.from(Instant.now().minusSeconds(3600)), expiredId);
        mockMvc.perform(get("/api/listings?page=0&size=1").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
        mockMvc.perform(get("/api/listings?query=dolan").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/listings/mine?expired=true").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].expired").value(true));
        mockMvc.perform(get("/api/listings/{id}", expiredId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.expired").value(true));
        mockMvc.perform(post("/api/listings/{id}/applications", expiredId).header("Authorization", "Bearer " + otherToken)
                .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"Katılmak istiyorum\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void discoverySearchAndWorkModeFilterUseDatabasePagination() throws Exception {
        mockMvc.perform(post("/api/listings").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Backend rolü\",\"description\":\"API geliştirme\",\"workMode\":\"REMOTE\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/listings").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Frontend rolü\",\"description\":\"Arayüz geliştirme\",\"workMode\":\"OFFICE\",\"city\":\"İstanbul\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/listings?query=rol&workMode=REMOTE&page=0&size=1").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1)).andExpect(jsonPath("$.content[0].title").value("Backend rolü"));
        mockMvc.perform(get("/api/listings?workMode=HYBRID").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void rejectsPastDeadlineButAllowsUnchangedExpiredDateOnEdit() throws Exception {
        String past = Instant.now().minusSeconds(3600).truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString();
        mockMvc.perform(post("/api/listings").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Yeni\",\"description\":\"Test\",\"applicationDeadline\":\"" + past + "\"}"))
                .andExpect(status().isBadRequest());
        createListing("Eski ilan");
        Long id = listingRepository.findAll().getFirst().getId();
        jdbc.update("UPDATE listings SET application_deadline = ? WHERE id = ?", java.sql.Timestamp.from(Instant.parse(past)), id);
        mockMvc.perform(put("/api/listings/{id}", id).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Güncellendi\",\"description\":\"Test\",\"applicationDeadline\":\"" + past + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Güncellendi"));
    }

    @Test
    void cannotAttachAnotherUsersPrivateProject() throws Exception {
        String project = mockMvc.perform(post("/api/projects").header("Authorization", "Bearer " + otherToken)
                .contentType(MediaType.APPLICATION_JSON).content("""
                    {"name":"Özel proje","purpose":"Amaç","description":"Açıklama","maturityStage":"IDEA","workMode":"REMOTE","technologies":[],"collaborationTools":[]}
                    """))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long id = Long.valueOf(project.replaceAll(".*\"id\":([0-9]+).*", "$1"));
        mockMvc.perform(post("/api/listings").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Rol\",\"description\":\"Test\",\"projectId\":" + id + "}"))
                .andExpect(status().isBadRequest());
        assertThat(listingRepository.count()).isZero();
    }

    @Test
    void legacyUpdateKeepsEnrichedFieldsAndOldApplicationsRemainActionableAfterExpiry() throws Exception {
        String deadline = Instant.now().plusSeconds(3600).truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString();
        String created = mockMvc.perform(post("/api/listings").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Rol\",\"description\":\"Test\",\"technologies\":[\"Java\",\"java\"],\"applicationDeadline\":\"" + deadline + "\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.technologies.length()").value(1))
                .andReturn().getResponse().getContentAsString();
        Long id = Long.valueOf(created.replaceAll(".*\"id\":([0-9]+).*", "$1"));
        String application = mockMvc.perform(post("/api/listings/{id}/applications", id).header("Authorization", "Bearer " + otherToken)
                .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"Katılmak istiyorum\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long applicationId = Long.valueOf(application.replaceAll(".*\"id\":([0-9]+).*", "$1"));
        mockMvc.perform(put("/api/listings/{id}", id).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Yeni rol\",\"description\":\"Yeni açıklama\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.technologies[0]").value("Java"))
                .andExpect(jsonPath("$.applicationDeadline").value(deadline));
        jdbc.update("UPDATE listings SET application_deadline = ? WHERE id = ?", java.sql.Timestamp.from(Instant.now().minusSeconds(3600)), id);
        mockMvc.perform(get("/api/listings/{id}/applications", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/applications/{id}/status", applicationId)
                .header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACCEPTED"));
        assertThat(applicationRepository.count()).isEqualTo(1);
    }

    private void createListing(String title) throws Exception {
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"description\":\"Test açıklaması\"}"))
                .andExpect(status().isCreated());
    }
}
