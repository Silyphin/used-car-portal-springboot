package com.autoxpress.usedcarportal.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FileUploadServiceTest {

    @InjectMocks
    private FileUploadService fileUploadService;

    @Mock
    private MultipartFile mockFile;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(fileUploadService, "uploadDir", tempDir.toString());
    }

    @Test
    void saveImage_ValidImage_Success() throws IOException {
        // Given
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("image/jpeg");
        when(mockFile.getOriginalFilename()).thenReturn("test.jpg");
        when(mockFile.getInputStream()).thenReturn(new ByteArrayInputStream("test data".getBytes()));

        // When
        String result = fileUploadService.saveImage(mockFile);

        // Then
        assertNotNull(result);
        assertTrue(result.startsWith("/uploads/"));
        assertTrue(result.endsWith(".jpg"));
    }

    @Test
    void saveImage_EmptyFile_ThrowsException() {
        // Given
        when(mockFile.isEmpty()).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> fileUploadService.saveImage(mockFile));
        assertEquals("File is empty", exception.getMessage());
    }

    @Test
    void saveImage_InvalidContentType_ThrowsException() {
        // Given
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("text/plain");

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> fileUploadService.saveImage(mockFile));
        assertEquals("File must be an image", exception.getMessage());
    }

    @Test
    void saveImage_NullFilename_ThrowsException() {
        // Given
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("image/jpeg");
        when(mockFile.getOriginalFilename()).thenReturn(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> fileUploadService.saveImage(mockFile));
        assertEquals("Invalid filename", exception.getMessage());
    }

    @Test
    void saveImage_InvalidExtension_ThrowsException() {
        // Given
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("image/jpeg");
        when(mockFile.getOriginalFilename()).thenReturn("test.txt");

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> fileUploadService.saveImage(mockFile));
        assertEquals("Only JPG, PNG, GIF, and WebP files are allowed", exception.getMessage());
    }

    @Test
    void deleteImage_ValidPath_Success() throws IOException {
        // Given
        String filename = "test.jpg";
        Path testFile = tempDir.resolve(filename);
        Files.createFile(testFile);
        String imagePath = "/uploads/" + filename;

        // When
        fileUploadService.deleteImage(imagePath);

        // Then
        assertFalse(Files.exists(testFile));
    }

    @Test
    void deleteImage_InvalidPath_NoException() {
        // When & Then
        assertDoesNotThrow(() -> fileUploadService.deleteImage("/invalid/path"));
    }

    @Test
    void deleteImage_NullPath_NoException() {
        // When & Then
        assertDoesNotThrow(() -> fileUploadService.deleteImage(null));
    }

    @Test
    void isValidImageFile_ValidFile_ReturnsTrue() {
        // Given
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("image/jpeg");
        when(mockFile.getOriginalFilename()).thenReturn("test.jpg");

        // When
        boolean result = fileUploadService.isValidImageFile(mockFile);

        // Then
        assertTrue(result);
    }

    @Test
    void isValidImageFile_EmptyFile_ReturnsFalse() {
        // Given
        when(mockFile.isEmpty()).thenReturn(true);

        // When
        boolean result = fileUploadService.isValidImageFile(mockFile);

        // Then
        assertFalse(result);
    }

    @Test
    void isValidImageFile_NullFile_ReturnsFalse() {
        // When
        boolean result = fileUploadService.isValidImageFile(null);

        // Then
        assertFalse(result);
    }

    @Test
    void isValidImageFile_InvalidContentType_ReturnsFalse() {
        // Given
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("text/plain");

        // When
        boolean result = fileUploadService.isValidImageFile(mockFile);

        // Then
        assertFalse(result);
    }

    @Test
    void isValidImageFile_InvalidExtension_ReturnsFalse() {
        // Given
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("image/jpeg");
        when(mockFile.getOriginalFilename()).thenReturn("test.txt");

        // When
        boolean result = fileUploadService.isValidImageFile(mockFile);

        // Then
        assertFalse(result);
    }
}