package com.executablesignaturefinder.model;

import java.io.Serializable;
import java.util.Arrays;

public class Signature implements Serializable { // --- Реализуем Serializable ---

    // Добавляем версию сериализации для стабильности
    private static final long serialVersionUID = 1L;

    /**
     * Имя сигнатуры
     */
    private String name;

    /**
     * Байтовый шаблон сигнатуры
     */
    private byte[] pattern;

    /**
     * Смещение, с которого начинается сигнатура в файле
     */
    private int offset;

    /**
     * Создает новую сигнатуру с указанным именем и шаблоном.
     * Смещение по умолчанию равен 0.
     */
    public Signature(String name, byte[] pattern) {
        this(name, pattern, 0);
    }

    /**
     * Создает новую сигнатуру с указанным именем, шаблоном и смещением.
     */
    public Signature(String name, byte[] pattern, int offset) {
        this.name = validateName(name);
        this.pattern = validatePattern(pattern);
        this.offset = validateOffset(offset);
    }

    /**
     * Валидирует имя сигнатуры.
     */
    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя сигнатуры не может быть пустым");
        }
        return name.trim();
    }

    /**
     * Валидирует байтовый шаблон сигнатуры.
     */
    private byte[] validatePattern(byte[] pattern) {
        if (pattern == null || pattern.length == 0) {
            throw new IllegalArgumentException("Шаблон сигнатуры не может быть пустым");
        }
        // Создаем копию массива при создании объекта
        return Arrays.copyOf(pattern, pattern.length);
    }

    /**
     * Валидирует смещение сигнатуры.
     */
    private int validateOffset(int offset) {
        if (offset < 0) {
            throw new IllegalArgumentException("Смещение не может быть отрицательным");
        }
        return offset;
    }

    /**
     * Возвращает имя сигнатуры.
     */
    public String getName() {
        return name;
    }

    /**
     * Устанавливает новое имя сигнатуры.
     */
    public void setName(String name) {
        this.name = validateName(name);
    }

    /**
     * Возвращает копию байтового шаблона сигнатуры.
     * ВАЖНО: Копия создается при каждом вызове, чтобы предотвратить изменение внутреннего состояния.
     */
    public byte[] getPattern() {
        // Возвращаем копию массива, чтобы предотвратить изменение извне
        return Arrays.copyOf(pattern, pattern.length);
    }

    /**
     * Устанавливает новый байтовый шаблон сигнатуры.
     */
    public void setPattern(byte[] pattern) {
        this.pattern = validatePattern(pattern);
    }

    /**
     * Возвращает смещение сигнатуры.
     */
    public int getOffset() {
        return offset;
    }

    /**
     * Устанавливает новое смещение сигнатуры.
     */
    public void setOffset(int offset) {
        this.offset = validateOffset(offset);
    }

    /**
     * Возвращает строковое представление сигнатуры.
     */
    @Override
    public String toString() {
        return name + " (" + bytesToHex(pattern) + ")";
    }

    /**
     * Проверяет равенство двух сигнатур.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Signature signature = (Signature) obj;
        // Используем Arrays.equals для сравнения массивов
        return offset == signature.offset &&
                name.equals(signature.name) &&
                Arrays.equals(pattern, signature.pattern);
    }

    /**
     * Возвращает хэш-код сигнатуры.
     */
    @Override
    public int hashCode() {
        int result = name.hashCode();
        // Используем Arrays.hashCode для массива
        result = 31 * result + Arrays.hashCode(pattern);
        result = 31 * result + offset;
        return result;
    }

    /**
     * Преобразует байтовый массив в шестнадцатеричную строку.
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }
}