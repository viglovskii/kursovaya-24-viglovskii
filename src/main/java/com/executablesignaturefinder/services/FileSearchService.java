package com.executablesignaturefinder.services;

import com.executablesignaturefinder.model.ExecutableFile;
import com.executablesignaturefinder.model.Signature;
import com.executablesignaturefinder.exceptions.FileSearchException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileSearchService {
    /**
     * Логгер для записи информации о работе сервиса
     */
    private static final Logger logger = LogManager.getLogger(FileSearchService.class.getName());

    /**
     * База данных сигнатур для поиска
     */
    private final SignatureDatabaseService database;

    /**
     * Флаг, указывающий, идет ли сейчас процесс поиска
     */
    private final AtomicBoolean isSearching;

    /**
     * Создает новый экземпляр сервиса поиска.
     */
    public FileSearchService(SignatureDatabaseService database) {
        this.database = Objects.requireNonNull(database, "База сигнатур не может быть null");
        this.isSearching = new AtomicBoolean(false);
        logger.info("Создан сервис поиска файлов по сигнатуре");
    }

    /**
     * Асинхронно ищет файлы по сигнатуре в указанной директории.
     */
    public CompletableFuture<List<ExecutableFile>> searchFilesAsync(
            String directoryPath,
            Consumer<String> progressCallback,
            Consumer<Exception> errorCallback) {

        if (directoryPath == null || directoryPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь поиска не может быть пустым");
        }

        logger.info("Начат асинхронный поиск файлов в директории: {}", directoryPath);

        return CompletableFuture.supplyAsync(() -> {
            List<ExecutableFile> results = new ArrayList<>();
            isSearching.set(true);

            try {
                Path startPath = Paths.get(directoryPath);
                if (!Files.exists(startPath)) {
                    String errorMessage = "Директория не существует: " + directoryPath;
                    logger.error(errorMessage);
                    throw new FileSearchException(errorMessage);
                }

                if (!Files.isDirectory(startPath)) {
                    String errorMessage = "Путь не является директорией: " + directoryPath;
                    logger.error(errorMessage);
                    throw new FileSearchException(errorMessage);
                }

                try (Stream<Path> pathStream = Files.walk(startPath)) {
                    pathStream.filter(path -> isSearching.get()) // Проверяем флаг остановки
                            .filter(Files::isRegularFile)       // Оставляем только обычные файлы
                            .filter(Files::isReadable)          // Оставляем только читаемые файлы
                            .forEach(file -> {
                                try {
                                    ExecutableFile executable = checkFileSignature(file);
                                    if (executable != null) {
                                        results.add(executable);
                                        if (progressCallback != null) {
                                            progressCallback.accept("Найден: " + executable.getFileName());
                                        }
                                        logger.debug("Найден исполняемый файл: {} (сигнатура: {})",
                                                executable.getFileName(), executable.getMatchedSignature());
                                    }
                                } catch (IOException e) {
                                    logger.warn("Ошибка при проверке файла: {}", file, e);
                                    if (errorCallback != null) {
                                        errorCallback.accept(e);
                                    }
                                }
                            });
                } catch (IOException e) {
                    if (e instanceof AccessDeniedException) {
                        logger.warn("Доступ запрещен к директории или файлу: {}. Пропускаем.", startPath, e);
                        // Не выбрасываем исключение дальше, просто логируем и продолжаем
                    } else {
                        logger.error("Ошибка при обходе директории: {}", startPath, e);
                        if (errorCallback != null) {
                            errorCallback.accept(e);
                        }
                    }
                }

            } catch (FileSearchException e) {
                logger.error("Ошибка поиска файлов", e);
                if (errorCallback != null) {
                    errorCallback.accept(e);
                }
            } catch (Exception e) {
                logger.error("Неожиданная ошибка при поиске файлов", e);
                if (errorCallback != null) {
                    errorCallback.accept(e);
                }
            } finally {
                isSearching.set(false);
                logger.info("Поиск файлов завершен. Найдено {} файлов.", results.size());
            }

            return results;
        });
    }

    /**
     * Останавливает текущий процесс поиска.
     */
    public void stopSearch() {
        boolean wasSearching = isSearching.getAndSet(false);
        if (wasSearching) {
            logger.info("Поиск файлов остановлен пользователем");
        }
    }

    /**
     * Проверяет, идет ли сейчас процесс поиска.
     */
    public boolean isSearching() {
        return isSearching.get();
    }

    /**
     * Проверяет сигнатуру файла
     */
    private ExecutableFile checkFileSignature(Path file) throws IOException {
        if (file.toFile().length() < 4) { // Минимальный размер для проверки
            return null;
        }

        byte[] buffer = readFileHeader(file);
        return matchSignature(buffer, file.toFile());
    }

    /**
     * Читает заголовок файла для проверки сигнатуры.
     */
    private byte[] readFileHeader(Path file) throws IOException {
        byte[] buffer = new byte[1024];
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
            int bytesRead = raf.read(buffer);
            return Arrays.copyOf(buffer, Math.min(bytesRead, buffer.length));
        }
    }

    /**
     * Проверяет, соответствует ли файл какой-либо сигнатуре
     */
    private ExecutableFile matchSignature(byte[] buffer, File file) throws IOException {
        List<Signature> allSignatures = database.getAllSignatures();

        // Используем StreamAPI для поиска соответствующей сигнатуры
        Optional<Signature> matchingSignature = allSignatures.stream()
                .filter(signature -> matchesSignature(buffer, signature))
                .findFirst();

        return matchingSignature.map(signature ->
                new ExecutableFile(file, signature.getName())
        ).orElse(null);
    }

    /**
     * Проверяет, соответствует ли буфер сигнатуре.
     */
    private boolean matchesSignature(byte[] buffer, Signature signature) {
        byte[] pattern = signature.getPattern();
        int offset = signature.getOffset();

        if (offset + pattern.length > buffer.length) {
            return false;
        }

        for (int i = 0; i < pattern.length; i++) {
            if (buffer[offset + i] != pattern[i]) {
                return false;
            }
        }

        return true;
    }

    /**
     * Фильтрует найденные файлы по типу с использованием StreamAPI.
     */
    public List<ExecutableFile> filterFilesByType(List<ExecutableFile> files, String fileType) {
        if (files == null || fileType == null) {
            return new ArrayList<>();
        }

        return files.stream()
                .filter(file -> file.getFileType().equalsIgnoreCase(fileType))
                .collect(Collectors.toList());
    }

    /**
     * Сортирует файлы по размеру с использованием StreamAPI.
     */
    public List<ExecutableFile> sortFilesBySize(List<ExecutableFile> files, boolean ascending) {
        if (files == null) {
            return new ArrayList<>();
        }

        return files.stream()
                .sorted((f1, f2) -> {
                    int comparison = Long.compare(f1.getFileSize(), f2.getFileSize());
                    return ascending ? comparison : -comparison;
                })
                .collect(Collectors.toList());
    }

    /**
     * Группирует файлы по типу с использованием StreamAPI.
     */
    public Map<String, List<ExecutableFile>> groupFilesByType(List<ExecutableFile> files) {
        if (files == null) {
            return new HashMap<>();
        }

        return files.stream()
                .collect(Collectors.groupingBy(ExecutableFile::getFileType));
    }
}