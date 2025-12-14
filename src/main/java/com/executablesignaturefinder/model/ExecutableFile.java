package com.executablesignaturefinder.model;

import java.io.File;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class ExecutableFile {
    /**
     * Абсолютный путь к файлу
     */
    private final String filePath;

    /**
     * Имя файла
     */
    private final String fileName;

    /**
     * Размер файла в байтах
     */
    private final long fileSize;

    /**
     * Дата последнего изменения файла
     */
    private final LocalDateTime lastModified;

    /**
     * Имя сигнатуры, которой соответствует файл
     */
    private final String matchedSignature;

    /**
     * Тип файла (по расширению)
     */
    private final String fileType;

    /**
     * Создает новый экземпляр исполняемого файла.
     */
    public ExecutableFile(File file, String matchedSignature) {
        this.filePath = file.getAbsolutePath();
        this.fileName = file.getName();
        this.fileSize = file.length();
        this.lastModified = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(file.lastModified()),
                ZoneId.systemDefault()
        );
        this.matchedSignature = matchedSignature;
        this.fileType = determineFileType(fileName);
    }

    /**
     * Создает новый экземпляр исполняемого файла из Path.
     */
    public ExecutableFile(Path file, String matchedSignature) {
        this(file.toFile(), matchedSignature);
    }

    /**
     * Определяет тип файла по расширению
     */
    private String determineFileType(String fileName) {
        String extension = "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            extension = fileName.substring(dotIndex + 1).toUpperCase(); // --- Убедимся, что в верхнем регистре ---
        }
        return extension.isEmpty() ? "UNKNOWN" : extension;
    }

    /**
     * Возвращает абсолютный путь к файлу.
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * Возвращает имя файла.
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Возвращает размер файла в байтах.
     */
    public long getFileSize() {
        return fileSize;
    }

    /**
     * Возвращает дату последнего изменения файла.
     */
    public LocalDateTime getLastModified() {
        return lastModified;
    }

    /**
     * Возвращает имя сигнатуры, которой соответствует файл.
     */
    public String getMatchedSignature() {
        return matchedSignature;
    }

    /**
     * Возвращает тип файла.
     */
    public String getFileType() {
        return fileType;
    }

    /**
     * Возвращает строковое представление исполняемого файла.
     */
    @Override
    public String toString() {
        return fileName + " [" + matchedSignature + "]";
    }

    /**
     * Проверяет равенство двух исполняемых файлов.
     * Сравнивает по пути, имени, размеру, дате модификации, сигнатуре и типу.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExecutableFile that = (ExecutableFile) o;
        return fileSize == that.fileSize &&
                Objects.equals(filePath, that.filePath) &&
                Objects.equals(fileName, that.fileName) &&
                Objects.equals(lastModified, that.lastModified) &&
                Objects.equals(matchedSignature, that.matchedSignature) &&
                Objects.equals(fileType, that.fileType);
    }

    /**
     * Возвращает хэш-код исполняемого файла.
     */
    @Override
    public int hashCode() {
        return Objects.hash(filePath, fileName, fileSize, lastModified, matchedSignature, fileType);
    }
}