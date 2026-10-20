package com.buildora.backend.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.sql.DataSource;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.buildora.backend.application.repository.ApplicationRepository;
import com.buildora.backend.listing.repository.ListingRepository;
import com.buildora.backend.user.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DataSource dataSource;

    private String ownerToken;
    private String applicantToken;
    private String thirdUserToken;
    private Long ownerId;
    private Long applicantId;
    private Long listingId;

    @BeforeEach
    void setUp() throws Exception {
        applicationRepository.deleteAll();
        listingRepository.deleteAll();
        userRepository.deleteAll();

        ownerToken = registerAndLogin("Ada", "ada@example.com", "password123");
        applicantToken = registerAndLogin("Bora", "bora@example.com", "password456");
        thirdUserToken = registerAndLogin("Cem", "cem@example.com", "password789");
        ownerId = userRepository.findByEmail("ada@example.com").orElseThrow().getId();
        applicantId = userRepository.findByEmail("bora@example.com").orElseThrow().getId();
        listingId = createListing(ownerToken, "Ada'nın ilanı");
    }

    @AfterEach
    void cleanTestData() {
        applicationRepository.deleteAll();
        listingRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createsPendingApplicationFromJwtWithoutExposingPasswords() throws Exception {
        mockMvc.perform(post("/api/listings/{listingId}/applications", listingId)
                        .header("Authorization", "Bearer " + applicantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"  İlgileniyorum  ","applicantId":999999,"status":"ACCEPTED"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.listingId").value(listingId.intValue()))
                .andExpect(jsonPath("$.applicantId").value(applicantId.intValue()))
                .andExpect(jsonPath("$.message").value("İlgileniyorum"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void applicantOnlySeesOwnApplicationsWithPagination() throws Exception {
        createApplication(listingId, applicantToken);
        Long secondListingId = createListing(ownerToken, "İkinci ilan");
        createApplication(secondListingId, applicantToken);
        Long applicantListingId = createListing(applicantToken, "Bora'nın ilanı");
        createApplication(applicantListingId, ownerToken);

        mockMvc.perform(get("/api/users/me/applications?page=0&size=1")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].applicantId").value(applicantId.intValue()));
        mockMvc.perform(get("/api/users/me/applications?page=1&size=1")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].applicantId").value(applicantId.intValue()));
        mockMvc.perform(get("/api/users/me/applications")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].applicantId").value(ownerId.intValue()));
    }

    @Test
    void onlyListingOwnerCanSeeItsApplications() throws Exception {
        createApplication(listingId, applicantToken);

        mockMvc.perform(get("/api/listings/{listingId}/applications?page=0&size=1", listingId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].listingId").value(listingId.intValue()))
                .andExpect(jsonPath("$.content[0].applicantId").value(applicantId.intValue()))
                .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist());
        mockMvc.perform(get("/api/listings/{listingId}/applications", listingId)
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void duplicateApplicationReturnsConflictAndDatabaseEnforcesUniqueness() throws Exception {
        createApplication(listingId, applicantToken);
        mockMvc.perform(post("/api/listings/{listingId}/applications", listingId)
                        .header("Authorization", "Bearer " + applicantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Tekrar"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
        assertThat(applicationRepository.count()).isEqualTo(1);

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO applications (listing_id, applicant_id, status, created_at) "
                        + "VALUES (?, ?, 'PENDING', CURRENT_TIMESTAMP)",
                listingId, applicantId))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(applicationRepository.count()).isEqualTo(1);
    }

    @Test
    void concurrentDuplicateRequestsCreateOnlyOneApplication() throws Exception {
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            java.util.concurrent.Callable<Integer> request = () -> {
                ready.countDown();
                start.await();
                return mockMvc.perform(post("/api/listings/{listingId}/applications", listingId)
                                .header("Authorization", "Bearer " + applicantToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                        .andReturn().getResponse().getStatus();
            };
            Future<Integer> first = executor.submit(request);
            Future<Integer> second = executor.submit(request);
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            assertThat(List.of(first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(201, 409);
        }
        assertThat(applicationRepository.count()).isEqualTo(1);
    }

    @Test
    void ownerCannotApplyToOwnListing() throws Exception {
        mockMvc.perform(post("/api/listings/{listingId}/applications", listingId)
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Kendi ilanım"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").exists());
        assertThat(applicationRepository.count()).isZero();
    }

    @Test
    void messageIsOptionalButLimitedToTwoThousandCharacters() throws Exception {
        mockMvc.perform(post("/api/listings/{listingId}/applications", listingId)
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.nullValue()));

        Long secondListingId = createListing(ownerToken, "İkinci ilan");
        String tooLong = "a".repeat(2001);
        mockMvc.perform(post("/api/listings/{listingId}/applications", secondListingId)
                        .header("Authorization", "Bearer " + applicantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"" + tooLong + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
        assertThat(applicationRepository.count()).isEqualTo(1);
    }

    @Test
    void missingListingReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/listings/999999/applications")
                        .header("Authorization", "Bearer " + applicantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/999999/applications")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void applicationEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(post("/api/listings/{listingId}/applications", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/users/me/applications"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/listings/{listingId}/applications", listingId))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/applications/999999/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void onlyListingOwnerCanAcceptAndResponsePreservesApplicationData() throws Exception {
        createApplication(listingId, applicantToken);
        Long applicationId = applicationRepository.findAll().get(0).getId();
        String originalMessage = applicationRepository.findById(applicationId).orElseThrow().getMessage();

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/applications/{applicationId}/status", applicationId)
                        .header("Authorization", "Bearer " + applicantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/applications/{applicationId}/status", applicationId)
                        .header("Authorization", "Bearer " + thirdUserToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/applications/{applicationId}/status", applicationId)
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(applicationId.intValue()))
                .andExpect(jsonPath("$.listingId").value(listingId.intValue()))
                .andExpect(jsonPath("$.applicantId").value(applicantId.intValue()))
                .andExpect(jsonPath("$.message").value(originalMessage))
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());

        mockMvc.perform(get("/api/listings/{listingId}/applications", listingId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("ACCEPTED"));
        mockMvc.perform(get("/api/users/me/applications")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("ACCEPTED"));
    }

    @Test
    void invalidOrRepeatedStatusChangesReturnExpectedErrorsWithoutChangingData() throws Exception {
        createApplication(listingId, applicantToken);
        Long applicationId = applicationRepository.findAll().get(0).getId();

        for (String body : List.of("{}", "{\"status\":null}", "{\"status\":\"PENDING\"}",
                "{\"status\":\"UNKNOWN\"}")) {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                            "/api/applications/{applicationId}/status", applicationId)
                            .header("Authorization", "Bearer " + ownerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());
        }
        assertThat(applicationRepository.findById(applicationId).orElseThrow().getStatus().name())
                .isEqualTo("PENDING");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/applications/{applicationId}/status", applicationId)
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/applications/{applicationId}/status", applicationId)
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isConflict());
        assertThat(applicationRepository.findById(applicationId).orElseThrow().getStatus().name())
                .isEqualTo("REJECTED");
    }

    @Test
    void missingApplicationReturnsNotFound() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/applications/999999/status")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void concurrentStatusChangesAllowOnlyOneTransition() throws Exception {
        createApplication(listingId, applicantToken);
        Long applicationId = applicationRepository.findAll().get(0).getId();
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            java.util.concurrent.Callable<Integer> request = () -> {
                ready.countDown();
                start.await();
                String statusValue = Thread.currentThread().getName().endsWith("1") ? "ACCEPTED" : "REJECTED";
                return mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                                "/api/applications/{applicationId}/status", applicationId)
                                .header("Authorization", "Bearer " + ownerToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"status\":\"" + statusValue + "\"}"))
                        .andReturn().getResponse().getStatus();
            };
            Future<Integer> first = executor.submit(request);
            Future<Integer> second = executor.submit(request);
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            assertThat(List.of(first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
        }
        assertThat(applicationRepository.findById(applicationId).orElseThrow().getStatus().name())
                .isIn("ACCEPTED", "REJECTED");
    }

    @Test
    void listingWithApplicationsCannotBeDeleted() throws Exception {
        createApplication(listingId, applicantToken);
        mockMvc.perform(delete("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
        assertThat(listingRepository.findById(listingId)).isPresent();
        assertThat(applicationRepository.count()).isEqualTo(1);
    }

    private String registerAndLogin(String name, String email, String password) throws Exception {
        String body = "{\"name\":\"" + name + "\",\"email\":\"" + email
                + "\",\"password\":\"" + password + "\"}";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
        return mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    private Long createListing(String token, String title) throws Exception {
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"description\":\"Test açıklaması\"}"))
                .andExpect(status().isCreated());
        return listingRepository.findAll().stream()
                .filter(listing -> listing.getTitle().equals(title))
                .findFirst().orElseThrow().getId();
    }

    private void createApplication(Long targetListingId, String token) throws Exception {
        mockMvc.perform(post("/api/listings/{listingId}/applications", targetListingId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Başvuruyorum"}
                                """))
                .andExpect(status().isCreated());
    }
}
