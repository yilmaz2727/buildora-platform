package com.buildora.backend.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.buildora.backend.user.repository.UserRepository;
import com.buildora.backend.user.repository.UserProfileRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProfilePhotoTests {
    @Autowired MockMvc mockMvc;
    @Autowired UserRepository users;
    @Autowired UserProfileRepository profiles;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM profile_photos");
        profiles.deleteAll();
        users.deleteAll();
    }

    @Test
    void uploadedPhotoIsPersistentAndOnlyOwnerCanChangeTheirPhoto() throws Exception {
        register("ada-photo@example.com", "Ada");
        register("bora-photo@example.com", "Bora");
        String ada = login("ada-photo@example.com");
        String bora = login("bora-photo@example.com");
        Long adaId = users.findByEmail("ada-photo@example.com").orElseThrow().getId();
        Long boraId = users.findByEmail("bora-photo@example.com").orElseThrow().getId();
        BufferedImage image = new BufferedImage(800, 400, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, Color.CYAN.getRGB());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", output);
        MockMultipartFile photo = new MockMultipartFile("file", "photo.png", "image/png", output.toByteArray());
        mockMvc.perform(multipart("/api/users/me/profile/photo").file(photo).header("Authorization", "Bearer " + ada))
                .andExpect(status().isOk()).andExpect(jsonPath("$.hasPhoto").value(true));
        byte[] bytes = mockMvc.perform(get("/api/users/{id}/profile/photo", adaId).header("Authorization", "Bearer " + bora))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        assertThat(ImageIO.read(new java.io.ByteArrayInputStream(bytes)).getWidth()).isEqualTo(512);
        mockMvc.perform(get("/api/users/{id}/profile", adaId).header("Authorization", "Bearer " + bora))
                .andExpect(status().isOk()).andExpect(jsonPath("$.hasPhoto").value(true));
        mockMvc.perform(delete("/api/users/me/profile/photo").header("Authorization", "Bearer " + bora))
                .andExpect(status().isOk()).andExpect(jsonPath("$.hasPhoto").value(false));
        mockMvc.perform(get("/api/users/{id}/profile/photo", adaId).header("Authorization", "Bearer " + ada))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/users/{id}/profile/photo", boraId).header("Authorization", "Bearer " + bora))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/users/me/profile/photo").header("Authorization", "Bearer " + ada))
                .andExpect(status().isOk()).andExpect(jsonPath("$.hasPhoto").value(false));
    }

    @Test
    void rejectsInvalidAndOversizedContent() throws Exception {
        register("ada-photo@example.com", "Ada");
        String token = login("ada-photo@example.com");
        mockMvc.perform(multipart("/api/users/me/profile/photo")
                .file(new MockMultipartFile("file", "fake.png", "image/png", "not an image".getBytes()))
                .header("Authorization", "Bearer " + token)).andExpect(status().isBadRequest());
        mockMvc.perform(multipart("/api/users/me/profile/photo")
                .file(new MockMultipartFile("file", "large.png", "image/png", new byte[5 * 1024 * 1024 + 1]))
                .header("Authorization", "Bearer " + token)).andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM profile_photos", Integer.class)).isZero();
    }

    @Test
    void webpReaderIsAvailableForDeclaredSupport() {
        assertThat(ImageIO.getImageReadersByFormatName("webp").hasNext()).isTrue();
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
}
