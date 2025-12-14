package com.executablesignaturefinder.services;

import com.executablesignaturefinder.model.ExecutableFile;
import com.executablesignaturefinder.model.Signature;
import com.executablesignaturefinder.exceptions.FileSearchException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileSearchServiceTest {

    @Mock
    private SignatureDatabaseService mockDatabase;

    private FileSearchService searchService;

    @BeforeEach
    void setUp() {
        searchService = new FileSearchService(mockDatabase);
    }

    @Test
    void constructor_withNullDatabase_throwsNullPointerException() {
        // Проверяем, что конструктор выбрасывает NPE при null
        assertThrows(NullPointerException.class, () ->
                new FileSearchService(null)
        );
    }

    @Test
    void searchFilesAsync_withInvalidPath_throwsIllegalArgumentException() {
        // Проверяем, что метод выбрасывает IAE при пустом пути
        assertThrows(IllegalArgumentException.class, () ->
                searchService.searchFilesAsync("", null, null)
        );
    }

    @Test
    void isSearching_initiallyReturnsFalse() {
        // Проверяем начальное состояние
        assertFalse(searchService.isSearching());
    }

    @Test
    void stopSearch_whenNotSearching_doesNotChangeState() {
        // Проверяем, что остановка при неактивном поиске не влияет
        searchService.stopSearch();
        assertFalse(searchService.isSearching());
    }

    @Test
    void filterFilesByType_withValidInput_returnsFilteredFiles() {
        File file1 = mock(File.class);
        File file2 = mock(File.class);
        File file3 = mock(File.class);
        when(file1.getName()).thenReturn("test1.exe");
        when(file2.getName()).thenReturn("test2.dll");
        when(file3.getName()).thenReturn("test3.exe");

        ExecutableFile exe1 = new ExecutableFile(file1, "Windows PE");
        ExecutableFile dll1 = new ExecutableFile(file2, "Windows PE");
        ExecutableFile exe2 = new ExecutableFile(file3, "Windows PE");

        List<ExecutableFile> files = List.of(exe1, dll1, exe2);

        List<ExecutableFile> filtered = searchService.filterFilesByType(files, "EXE");

        assertEquals(2, filtered.size());
        assertTrue(filtered.contains(exe1));
        assertTrue(filtered.contains(exe2));
        assertFalse(filtered.contains(dll1));
    }

    @Test
    void filterFilesByType_withNullInput_returnsEmptyList() {
        List<ExecutableFile> filtered = searchService.filterFilesByType(null, "EXE");
        assertTrue(filtered.isEmpty());
    }

    @Test
    void filterFilesByType_withNullType_returnsEmptyList() {
        File file = mock(File.class);
        when(file.getName()).thenReturn("test.exe");
        ExecutableFile exe = new ExecutableFile(file, "Windows PE");
        List<ExecutableFile> filtered = searchService.filterFilesByType(List.of(exe), null);
        assertTrue(filtered.isEmpty());
    }

    @Test
    void sortFilesBySize_withAscendingOrder_sortsCorrectly() {
        File smallFile = mock(File.class);
        File largeFile = mock(File.class);
        when(smallFile.length()).thenReturn(100L);
        when(largeFile.length()).thenReturn(1000L);
        when(smallFile.getName()).thenReturn("small.exe");
        when(largeFile.getName()).thenReturn("large.exe");
        when(smallFile.getAbsolutePath()).thenReturn("/path/small.exe");
        when(largeFile.getAbsolutePath()).thenReturn("/path/large.exe");
        when(smallFile.lastModified()).thenReturn(System.currentTimeMillis());
        when(largeFile.lastModified()).thenReturn(System.currentTimeMillis());

        ExecutableFile smallExe = new ExecutableFile(smallFile, "Windows PE");
        ExecutableFile largeExe = new ExecutableFile(largeFile, "Windows PE");

        List<ExecutableFile> files = List.of(largeExe, smallExe);
        List<ExecutableFile> sorted = searchService.sortFilesBySize(files, true);

        assertEquals(100L, sorted.get(0).getFileSize());
        assertEquals(1000L, sorted.get(1).getFileSize());
    }

    @Test
    void sortFilesBySize_withDescendingOrder_sortsCorrectly() {
        File smallFile = mock(File.class);
        File largeFile = mock(File.class);
        when(smallFile.length()).thenReturn(100L);
        when(largeFile.length()).thenReturn(1000L);
        when(smallFile.getName()).thenReturn("small.exe");
        when(largeFile.getName()).thenReturn("large.exe");
        when(smallFile.getAbsolutePath()).thenReturn("/path/small.exe");
        when(largeFile.getAbsolutePath()).thenReturn("/path/large.exe");
        when(smallFile.lastModified()).thenReturn(System.currentTimeMillis());
        when(largeFile.lastModified()).thenReturn(System.currentTimeMillis());

        ExecutableFile smallExe = new ExecutableFile(smallFile, "Windows PE");
        ExecutableFile largeExe = new ExecutableFile(largeFile, "Windows PE");

        List<ExecutableFile> files = List.of(smallExe, largeExe);
        List<ExecutableFile> sorted = searchService.sortFilesBySize(files, false);

        assertEquals(1000L, sorted.get(0).getFileSize());
        assertEquals(100L, sorted.get(1).getFileSize());
    }

    @Test
    void groupFilesByType_groupsFilesCorrectly() {
        File file1 = mock(File.class);
        File file2 = mock(File.class);
        File file3 = mock(File.class);
        File file4 = mock(File.class);
        when(file1.getName()).thenReturn("test1.exe");
        when(file2.getName()).thenReturn("test1.dll");
        when(file3.getName()).thenReturn("test2.exe");
        when(file4.getName()).thenReturn("program.elf");

        ExecutableFile exe1 = new ExecutableFile(file1, "Windows PE");
        ExecutableFile dll1 = new ExecutableFile(file2, "Windows PE");
        ExecutableFile exe2 = new ExecutableFile(file3, "Windows PE");
        ExecutableFile elf1 = new ExecutableFile(file4, "Linux ELF");

        List<ExecutableFile> files = List.of(exe1, dll1, exe2, elf1);
        Map<String, List<ExecutableFile>> grouped = searchService.groupFilesByType(files);

        assertEquals(3, grouped.size()); // EXE, DLL, ELF
        assertEquals(2, grouped.get("EXE").size());
        assertEquals(1, grouped.get("DLL").size());
        assertEquals(1, grouped.get("ELF").size());
    }

    @Test
    void groupFilesByType_withNullInput_returnsEmptyMap() {
        Map<String, List<ExecutableFile>> grouped = searchService.groupFilesByType(null);
        assertTrue(grouped.isEmpty());
    }
}