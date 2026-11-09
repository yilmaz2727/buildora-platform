package com.buildora.backend.user.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.buildora.backend.user.service.ProfilePhotoService;

import com.buildora.backend.user.dto.UserResponse;
import com.buildora.backend.user.dto.ProfileResponse;
import com.buildora.backend.user.dto.UpdateProfileRequest;
import com.buildora.backend.user.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final ProfilePhotoService photoService;

    public UserController(UserService userService, ProfilePhotoService photoService) {
        this.userService = userService;
        this.photoService = photoService;
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return userService.findByAuthenticatedUser(authentication.getName());
    }

    @GetMapping("/me/profile")
    public ProfileResponse myProfile(Authentication authentication) {
        return userService.findMyProfile(authentication.getName());
    }

    @PutMapping("/me/profile")
    public ProfileResponse updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        return userService.updateMyProfile(request, authentication.getName());
    }

    @GetMapping("/{id}/profile")
    public ProfileResponse profile(@PathVariable Long id) {
        return userService.findProfile(id);
    }

    @PostMapping(value = "/me/profile/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProfileResponse uploadPhoto(@RequestPart("file") MultipartFile file, Authentication authentication) {
        photoService.save(file, authentication.getName());
        return userService.findMyProfile(authentication.getName());
    }

    @DeleteMapping("/me/profile/photo")
    public ProfileResponse deletePhoto(Authentication authentication) {
        photoService.remove(authentication.getName());
        return userService.findMyProfile(authentication.getName());
    }

    @GetMapping(value = "/{id}/profile/photo", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> photo(@PathVariable Long id) {
        return ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noStore())
                .contentType(MediaType.IMAGE_JPEG)
                .body(photoService.read(id));
    }
}
