package com.buildora.backend.user.service;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.Iterator;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.buildora.backend.common.exception.BadRequestException;
import com.buildora.backend.common.exception.NotFoundException;
import com.buildora.backend.common.exception.UnauthorizedException;
import com.buildora.backend.user.repository.UserRepository;

@Service
public class ProfilePhotoService {
    public static final long MAX_UPLOAD_BYTES = 5L * 1024 * 1024;
    private static final int MAX_SIDE = 6000;
    private static final long MAX_PIXELS = 20_000_000L;
    private static final int OUTPUT_SIDE = 512;

    private final JdbcTemplate jdbc;
    private final UserRepository users;

    public ProfilePhotoService(JdbcTemplate jdbc, UserRepository users) {
        this.jdbc = jdbc;
        this.users = users;
    }

    @Transactional
    public void save(MultipartFile file, String subject) {
        Long userId = userId(subject);
        if (!users.existsById(userId)) throw new UnauthorizedException("Kullanıcı bulunamadı.");
        if (file == null || file.isEmpty() || file.getSize() > MAX_UPLOAD_BYTES) {
            throw new BadRequestException("Fotoğraf 5 MB veya daha küçük bir JPEG, PNG ya da WebP dosyası olmalıdır.");
        }
        byte[] processed = process(file);
        int updated = jdbc.update("UPDATE profile_photos SET data = ?, content_type = ?, updated_at = ? WHERE user_id = ?",
                processed, "image/jpeg", Instant.now(), userId);
        if (updated == 0) {
            jdbc.update("INSERT INTO profile_photos (user_id, data, content_type, updated_at) VALUES (?, ?, ?, ?)",
                    userId, processed, "image/jpeg", Instant.now());
        }
    }

    @Transactional
    public void remove(String subject) {
        jdbc.update("DELETE FROM profile_photos WHERE user_id = ?", userId(subject));
    }

    @Transactional(readOnly = true)
    public boolean exists(Long userId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM profile_photos WHERE user_id = ?)", Boolean.class, userId));
    }

    @Transactional(readOnly = true)
    public byte[] read(Long userId) {
        if (!users.existsById(userId)) throw new NotFoundException("Kullanıcı bulunamadı.");
        byte[] data = jdbc.query("SELECT data FROM profile_photos WHERE user_id = ?", rs ->
                rs.next() ? rs.getBytes(1) : null, userId);
        return data == null ? missing() : data;
    }

    private byte[] missing() {
        throw new NotFoundException("Profil fotoğrafı bulunamadı.");
    }

    private byte[] process(MultipartFile file) {
        try (ImageInputStream input = ImageIO.createImageInputStream(file.getInputStream())) {
            if (input == null) throw invalidPhoto();
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw invalidPhoto();
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toUpperCase(Locale.ROOT);
                if (!format.equals("JPEG") && !format.equals("PNG") && !format.equals("WEBP")) throw invalidPhoto();
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > MAX_SIDE || height > MAX_SIDE
                        || (long) width * height > MAX_PIXELS) throw invalidPhoto();
                BufferedImage source = reader.read(0);
                if (source == null) throw invalidPhoto();
                double scale = Math.min(1.0, (double) OUTPUT_SIDE / Math.max(width, height));
                int outWidth = Math.max(1, (int) Math.round(width * scale));
                int outHeight = Math.max(1, (int) Math.round(height * scale));
                BufferedImage output = new BufferedImage(outWidth, outHeight, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = output.createGraphics();
                try {
                    graphics.setColor(Color.WHITE);
                    graphics.fillRect(0, 0, outWidth, outHeight);
                    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    graphics.drawImage(source, 0, 0, outWidth, outHeight, null);
                } finally {
                    graphics.dispose();
                }
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                if (!ImageIO.write(output, "JPEG", bytes)) throw invalidPhoto();
                return bytes.toByteArray();
            } finally {
                reader.dispose();
            }
        } catch (IOException | RuntimeException exception) {
            if (exception instanceof BadRequestException bad) throw bad;
            throw invalidPhoto();
        }
    }

    private BadRequestException invalidPhoto() {
        return new BadRequestException("Geçersiz fotoğraf. En fazla 5 MB JPEG, PNG veya WebP seçin.");
    }

    private Long userId(String subject) {
        try { return Long.valueOf(subject); }
        catch (NumberFormatException | NullPointerException exception) {
            throw new UnauthorizedException("Geçersiz kullanıcı kimliği.");
        }
    }
}
