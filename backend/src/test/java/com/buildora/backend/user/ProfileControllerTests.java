package com.buildora.backend.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.buildora.backend.application.repository.ApplicationRepository;
import com.buildora.backend.listing.repository.ListingRepository;
import com.buildora.backend.user.repository.UserProfileRepository;
import com.buildora.backend.user.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProfileControllerTests {
    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired UserProfileRepository userProfileRepository;
    @Autowired ApplicationRepository applicationRepository;
    @Autowired ListingRepository listingRepository;

    @BeforeEach
    void cleanDatabase() {
        applicationRepository.deleteAll();
        listingRepository.deleteAll();
        userProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void unauthenticatedRequestIsRejectedAndExistingUserHasEmptyProfile() throws Exception {
        mockMvc.perform(get("/api/users/me/profile")).andExpect(status().isUnauthorized());
        register("ada@example.com", "Ada");
        String token = login("ada@example.com");
        mockMvc.perform(get("/api/users/me/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Ada"))
                .andExpect(jsonPath("$.skills").isEmpty()).andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist()).andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void updateNormalizesSkillsAndProfileIsVisibleToAuthenticatedUsers() throws Exception {
        register("ada@example.com", "Ada");
        String token = login("ada@example.com");
        Long userId = userRepository.findByEmail("ada@example.com").orElseThrow().getId();
        mockMvc.perform(put("/api/users/me/profile").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bio\":\"Backend developer\",\"skills\":[\" Java \",\"\",\"java\",\"Spring\"],\"githubUrl\":\"https://github.com/ada\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.skills.length()").value(2))
                .andExpect(jsonPath("$.skills[0]").value("Java"));
        mockMvc.perform(get("/api/users/" + userId + "/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.bio").value("Backend developer"));
        mockMvc.perform(put("/api/users/me/profile").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"githubUrl\":\"ftp://invalid\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingUserReturnsNotFound() throws Exception {
        register("ada@example.com", "Ada");
        String token = login("ada@example.com");
        mockMvc.perform(get("/api/users/99999/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void profileEntriesAreOwnedByJwtUserAndDatesAreValidated() throws Exception {
        register("ada@example.com", "Ada");
        String adaToken = login("ada@example.com");
        String education = "{\"institution\":\"ODTÜ\",\"program\":\"Bilgisayar\",\"startDate\":\"2020-09-01\",\"endDate\":\"2024-06-01\",\"ongoing\":false}";
        String response = mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/users/me/profile/education")
                        .header("Authorization", "Bearer " + adaToken).contentType(MediaType.APPLICATION_JSON).content(education))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long educationId = Long.valueOf(response.replaceAll("[^0-9]", " ").trim().split("\\s+")[0]);

        register("bora@example.com", "Bora");
        String boraToken = login("bora@example.com");
        mockMvc.perform(put("/api/users/me/profile/education/{id}", educationId).header("Authorization", "Bearer " + boraToken)
                        .contentType(MediaType.APPLICATION_JSON).content(education))
                .andExpect(status().isNotFound());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/users/me/profile/education/{id}", educationId)
                        .header("Authorization", "Bearer " + boraToken)).andExpect(status().isNotFound());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/users/me/profile/education")
                        .header("Authorization", "Bearer " + adaToken).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"institution\":\"X\",\"program\":\"Y\",\"startDate\":\"2024-01-01\",\"endDate\":\"2023-01-01\",\"ongoing\":false}"))
                .andExpect(status().isBadRequest());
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
                .replaceAll(".*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }
}
