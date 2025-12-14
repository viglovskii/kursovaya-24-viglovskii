package com.executablesignaturefinder.services;

import com.executablesignaturefinder.model.Signature;
import com.executablesignaturefinder.exceptions.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SignatureDatabaseServiceTest {

    private SignatureDatabaseService database;

    @TempDir
    java.nio.file.Path tempDir; // Используем TempDir для временных файлов

    @BeforeEach
    void setUp() {
        database = new SignatureDatabaseService();
    }

    @Test
    void constructor_loadsDefaultSignatures() {
        assertTrue(database.getSignatureCount() > 0, "Должны быть загружены стандартные сигнатуры");

        Optional<Signature> peSignature = database.findSignatureByName("Windows PE");
        assertTrue(peSignature.isPresent(), "Должна быть загружена сигнатура Windows PE");
    }

    @Test
    void addSignature_withValidSignature_addsSuccessfully() {
        Signature signature = new Signature("Test", new byte[]{0x00, 0x01});
        int initialCount = database.getSignatureCount();

        database.addSignature(signature);

        assertEquals(initialCount + 1, database.getSignatureCount());
        assertTrue(database.hasSignatureWithName("Test"));
    }

    @Test
    void addSignature_withNullSignature_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                database.addSignature(null));
    }

    @Test
    void removeSignature_withExistingSignature_removesSuccessfully() {
        Signature signature = new Signature("ToRemove", new byte[]{0x00, 0x01});
        database.addSignature(signature);
        int initialCount = database.getSignatureCount();

        boolean removed = database.removeSignature(signature);

        assertTrue(removed);
        assertEquals(initialCount - 1, database.getSignatureCount());
        assertFalse(database.hasSignatureWithName("ToRemove"));
    }

    @Test
    void removeSignature_withNonExistingSignature_returnsFalse() {
        Signature signature = new Signature("NonExisting", new byte[]{0x00, 0x01});

        boolean removed = database.removeSignature(signature);

        assertFalse(removed);
    }

    @Test
    void findSignatureByName_withExistingName_returnsSignature() {
        Signature signature = new Signature("FindMe", new byte[]{0x00, 0x01});
        database.addSignature(signature);

        Optional<Signature> found = database.findSignatureByName("FindMe");

        assertTrue(found.isPresent());
        assertEquals("FindMe", found.get().getName());
    }

    @Test
    void findSignatureByName_withNonExistingName_returnsEmptyOptional() {
        Optional<Signature> found = database.findSignatureByName("NonExisting");

        assertTrue(found.isEmpty());
    }

    @Test
    void findSignatureByName_withNullName_returnsEmptyOptional() {
        Optional<Signature> found = database.findSignatureByName(null);

        assertTrue(found.isEmpty());
    }

    @Test
    void findSignatureByName_withEmptyName_returnsEmptyOptional() {
        Optional<Signature> found = database.findSignatureByName("");

        assertTrue(found.isEmpty());
    }

    @Test
    void getAllSignatures_returnsCopyOfSignatures() {
        List<Signature> signatures = database.getAllSignatures();
        int initialSize = signatures.size();

        // Попытка изменить список не должна повлиять на внутреннее состояние
        try {
            signatures.add(new Signature("Temp", new byte[]{0x00}));
        } catch (UnsupportedOperationException e) {
            // Это нормально для неизменяемого списка
        }

        assertEquals(initialSize, database.getSignatureCount());
    }

    @Test
    void saveToFile_withValidFilename_savesSuccessfully() throws IOException, SignatureException {
        java.nio.file.Path tempFile = tempDir.resolve("temp_signatures_test.db");
        String tempFileName = tempFile.toString();

        assertDoesNotThrow(() -> database.saveToFile(tempFileName));

        assertTrue(java.nio.file.Files.exists(tempFile));
        assertTrue(java.nio.file.Files.size(tempFile) > 0); // Проверяем, что файл не пустой
    }

    @Test
    void saveToFile_withNullFilename_throwsSignatureException() {
        assertThrows(SignatureException.class, () ->
                database.saveToFile(null));
    }

    @Test
    void saveToFile_withEmptyFilename_throwsSignatureException() {
        assertThrows(SignatureException.class, () ->
                database.saveToFile(""));
    }

    @Test
    void filterSignaturesByName_withValidFilter_returnsFilteredSignatures() {
        database.addSignature(new Signature("Windows PE Test", new byte[]{0x4D, 0x5A}));
        database.addSignature(new Signature("Linux ELF Test", new byte[]{0x7F, 0x45}));
        database.addSignature(new Signature("Other", new byte[]{0x00, 0x01}));

        List<Signature> filtered = database.filterSignaturesByName("Test");

        assertEquals(2, filtered.size());
        assertTrue(filtered.stream().anyMatch(s -> s.getName().contains("Test")));
    }

    @Test
    void filterSignaturesByName_withNullFilter_returnsAllSignatures() {
        int totalCount = database.getSignatureCount();

        List<Signature> filtered = database.filterSignaturesByName(null);

        assertEquals(totalCount, filtered.size());
    }

    @Test
    void filterSignaturesByName_withEmptyFilter_returnsAllSignatures() {
        int totalCount = database.getSignatureCount();

        List<Signature> filtered = database.filterSignaturesByName("");

        assertEquals(totalCount, filtered.size());
    }

    @Test
    void getSignaturesWithPatternSizeGreaterThan_returnsCorrectSignatures() {
        // Очистим базу перед тестом, чтобы не было влияния стандартных сигнатур
        database.clearAllSignatures();

        database.addSignature(new Signature("Small", new byte[]{0x00}));
        database.addSignature(new Signature("Medium", new byte[]{0x00, 0x01}));
        database.addSignature(new Signature("Large", new byte[]{0x00, 0x01, 0x02, 0x03}));

        List<Signature> filtered = database.getSignaturesWithPatternSizeGreaterThan(2);

        assertEquals(1, filtered.size()); // Только "Large" имеет длину > 2
        assertEquals("Large", filtered.get(0).getName());
    }

    @Test
    void clearAllSignatures_removesAllSignatures() {
        int initialCount = database.getSignatureCount();
        assertTrue(initialCount > 0);

        database.clearAllSignatures();

        assertEquals(0, database.getSignatureCount());
    }
}