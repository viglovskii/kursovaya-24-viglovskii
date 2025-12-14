package com.executablesignaturefinder.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;

class ExecutableFileTest {

    @TempDir
    Path tempDir; // Используем @TempDir для автоматического создания и удаления временной директории

    private File mockFile;
    private ExecutableFile executableFile;

    @BeforeEach
    void setUp() {
        // Создаем временный файл для тестов
        try {
            Path tempFile = tempDir.resolve("test.exe");
            Files.createFile(tempFile);
            mockFile = tempFile.toFile();
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать временный файл", e);
        }
        executableFile = new ExecutableFile(mockFile, "Windows PE");
    }

    @Test
    void constructor_withValidFile_createsExecutableFile() {
        assertEquals("test.exe", executableFile.getFileName());
        assertEquals("Windows PE", executableFile.getMatchedSignature());
        assertEquals("EXE", executableFile.getFileType());
    }

    @Test
    void constructor_withFileWithPath_createsExecutableFile() throws IOException {
        Path pathFile = tempDir.resolve("path").resolve("to").resolve("test.dll");
        Files.createDirectories(pathFile.getParent());
        Files.createFile(pathFile);
        File fileWithPath = pathFile.toFile();
        ExecutableFile exe = new ExecutableFile(fileWithPath, "Windows PE");

        assertEquals("test.dll", exe.getFileName());
        assertTrue(exe.getFilePath().endsWith("test.dll")); // Проверяем конец пути
        assertEquals("DLL", exe.getFileType());
    }

    @Test
    void constructor_withFileWithoutExtension_returnsUnknownType() throws IOException {
        Path pathFile = tempDir.resolve("testfile");
        Files.createFile(pathFile);
        File fileWithoutExt = pathFile.toFile();
        ExecutableFile exe = new ExecutableFile(fileWithoutExt, "Test");

        assertEquals("UNKNOWN", exe.getFileType());
    }

    @Test
    void constructor_withFileWithMultipleDots_returnsCorrectType() throws IOException {
        Path pathFile = tempDir.resolve("test.backup.exe");
        Files.createFile(pathFile);
        File fileWithMultipleDots = pathFile.toFile();
        ExecutableFile exe = new ExecutableFile(fileWithMultipleDots, "Windows PE");

        assertEquals("EXE", exe.getFileType());
    }

    @Test
    void getFilePath_returnsCorrectAbsolutePath() {
        assertEquals(mockFile.getAbsolutePath(), executableFile.getFilePath());
    }

    @Test
    void getFileName_returnsCorrectFileName() {
        assertEquals("test.exe", executableFile.getFileName());
    }

    @Test
    void getFileSize_returnsCorrectFileSize() {
        // Размер файла может быть 0, если он только создан, но это нормально для теста
        assertEquals(mockFile.length(), executableFile.getFileSize());
    }

    @Test
    void getMatchedSignature_returnsCorrectSignature() {
        assertEquals("Windows PE", executableFile.getMatchedSignature());
    }

    @Test
    void getFileType_returnsCorrectFileType() {
        assertEquals("EXE", executableFile.getFileType());
    }

    @Test
    void getFileType_withDifferentExtension_returnsCorrectType() throws IOException {
        Path pathFile = tempDir.resolve("test.dll");
        Files.createFile(pathFile);
        File dllFile = pathFile.toFile();
        ExecutableFile exe = new ExecutableFile(dllFile, "Windows PE");

        assertEquals("DLL", exe.getFileType());
    }

    @Test
    void getFileType_withUppercaseExtension_returnsUppercaseType() throws IOException {
        // Используем другое имя файла, чтобы избежать конфликта с setUp
        Path pathFile = tempDir.resolve("ANOTHER_FILE.EXE"); // --- Используем другое имя ---
        Files.createFile(pathFile);
        File exeFile = pathFile.toFile();
        ExecutableFile exe = new ExecutableFile(exeFile, "Windows PE");

        assertEquals("EXE", exe.getFileType());
    }

    @Test
    void getLastModified_returnsCorrectDateTime() {
        long lastModified = mockFile.lastModified();
        LocalDateTime expectedDateTime = LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(lastModified),
                ZoneId.systemDefault()
        );

        assertEquals(expectedDateTime, executableFile.getLastModified());
    }

    @Test
    void toString_returnsFormattedString() {
        String expected = "test.exe [Windows PE]";
        assertEquals(expected, executableFile.toString());
    }

    @Test
    void equals_withSameFileAndSignature_returnsTrue() throws IOException {
        // Создаем файл с другим именем, но тем же содержимым и сигнатурой
        // В реальности, если это один и тот же файл, объекты могут быть разными
        // Но для теста equals создадим два объекта из одного и того же File
        File sameFile = mockFile; // Используем файл, созданный в setUp
        ExecutableFile other = new ExecutableFile(sameFile, "Windows PE");

        // equals должен учитывать путь, имя и другие поля.
        // Если оба объекта созданы из одного и того же File, они будут равны.
        assertEquals(executableFile, other);
        assertEquals(executableFile.hashCode(), other.hashCode());
    }

    @Test
    void equals_withDifferentFiles_returnsFalse() throws IOException {
        Path pathFile = tempDir.resolve("different.exe");
        Files.createFile(pathFile);
        File differentFile = pathFile.toFile();
        ExecutableFile other = new ExecutableFile(differentFile, "Windows PE");

        assertNotEquals(executableFile, other);
    }

    @Test
    void equals_withDifferentSignatures_returnsFalse() throws IOException {
        Path pathFile = tempDir.resolve("test3.exe");
        Files.createFile(pathFile);
        File sameFile = pathFile.toFile();
        ExecutableFile other = new ExecutableFile(sameFile, "Different Signature");

        assertNotEquals(executableFile, other);
    }
}