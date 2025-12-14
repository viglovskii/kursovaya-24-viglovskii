package com.executablesignaturefinder.services;

import com.executablesignaturefinder.model.Signature;
import com.executablesignaturefinder.exceptions.SignatureException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;
import com.executablesignaturefinder.constants.AppConstants;

public class SignatureDatabaseService {
    /**
     * Логгер для записи информации о работе сервиса
     */
    private static final Logger logger = LogManager.getLogger(SignatureDatabaseService.class);

    /**
     * Список сигнатур
     */
    private final List<Signature> signatures;

    /**
     * Блокировка для обеспечения потокобезопасности
     */
    private final ReentrantReadWriteLock lock;

    /**
     * Создает новый экземпляр сервиса и загружает стандартные сигнатуры.
     */
    public SignatureDatabaseService() {
        this.signatures = new ArrayList<>();
        this.lock = new ReentrantReadWriteLock();
        loadDefaultSignatures();
        logger.info("Создан сервис базы данных сигнатур. Загружено {} сигнатур.", signatures.size());
    }

    /**
     * Загружает стандартные сигнатуры исполняемых файлов.
     * Поддерживаются форматы PE, ELF, Mach-O, ZIP.
     */
    private void loadDefaultSignatures() {
        logger.debug("Загрузка стандартных сигнатур...");

        addSignatureSafely("Windows PE", new byte[]{0x4D, 0x5A}); // MZ header
        addSignatureSafely("Linux ELF", new byte[]{0x7F, 0x45, 0x4C, 0x46}); // \x7FELF
        addSignatureSafely("macOS Mach-O 32bit", new byte[]{(byte)0xFE, (byte)0xED, (byte)0xFA, (byte)0xCE});
        addSignatureSafely("macOS Mach-O 64bit", new byte[]{(byte)0xFE, (byte)0xED, (byte)0xFA, (byte)0xCF});
        addSignatureSafely("ZIP Archive", new byte[]{0x50, 0x4B, 0x03, 0x04}); // PK

        logger.debug("Стандартные сигнатуры загружены. Всего: {}", signatures.size());
    }

    /**
     * Безопасно добавляет сигнатуру, игнорируя ошибки.
     */
    private void addSignatureSafely(String name, byte[] pattern) {
        try {
            addSignature(new Signature(name, pattern));
        } catch (IllegalArgumentException e) {
            logger.warn("Ошибка добавления сигнатуры '{}': {}", name, e.getMessage());
        }
    }

    /**
     * Добавляет новую сигнатуру в базу данных.
     */
    public void addSignature(Signature signature) {
        if (signature == null) {
            throw new IllegalArgumentException("Сигнатура не может быть null");
        }

        lock.writeLock().lock();
        try {
            signatures.add(signature);
            logger.info("Добавлена новая сигнатура: {}", signature.getName());
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Удаляет сигнатуру из базы данных.
     */
    public boolean removeSignature(Signature signature) {
        if (signature == null) {
            return false;
        }

        lock.writeLock().lock();
        try {
            boolean removed = signatures.remove(signature);
            if (removed) {
                logger.info("Удалена сигнатура: {}", signature.getName());
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Возвращает все сигнатуры из базы данных.
     */
    public List<Signature> getAllSignatures() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(signatures);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Находит сигнатуру по имени.
     */
    public Optional<Signature> findSignatureByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Optional.empty();
        }

        lock.readLock().lock();
        try {
            return signatures.stream()
                    .filter(sig -> sig.getName().equals(name))
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Сохраняет базу данных сигнатур в файл.
     */
    public void saveToFile(String filename) throws SignatureException {
        if (filename == null || filename.trim().isEmpty()) {
            throw new SignatureException("Имя файла не может быть пустым");
        }

        lock.readLock().lock();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(new ArrayList<>(signatures));
            logger.info("База сигнатур сохранена в файл: {}", filename);
        } catch (IOException e) {
            logger.error("Ошибка сохранения базы сигнатур в файл: {}", filename, e);
            throw new SignatureException("Ошибка сохранения базы сигнатур", e);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Загружает базу данных сигнатур из файла.
     */
    @SuppressWarnings("unchecked")
    public void loadFromFile(String filename) throws SignatureException {
        if (filename == null || filename.trim().isEmpty()) {
            throw new SignatureException("Имя файла не может быть пустым");
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            List<Signature> loadedSignatures = (List<Signature>) ois.readObject();
            lock.writeLock().lock();
            try {
                signatures.clear();
                signatures.addAll(loadedSignatures);
                logger.info("База сигнатур загружена из файла: {}. Загружено {} сигнатур.",
                        filename, signatures.size());
            } finally {
                lock.writeLock().unlock();
            }
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Ошибка загрузки базы сигнатур из файла: {}", filename, e);
            throw new SignatureException("Ошибка загрузки базы сигнатур", e);
        }
    }

    /**
     * Возвращает количество сигнатур в базе данных.
     */
    public int getSignatureCount() {
        lock.readLock().lock();
        try {
            return signatures.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Проверяет, существует ли сигнатура с указанным именем.
     */
    public boolean hasSignatureWithName(String name) {
        return findSignatureByName(name).isPresent();
    }

    /**
     * Очищает все сигнатуры из базы данных.
     */
    public void clearAllSignatures() {
        lock.writeLock().lock();
        try {
            int count = signatures.size();
            signatures.clear();
            logger.info("Очищена база сигнатур. Удалено {} сигнатур.", count);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Фильтрует сигнатуры по имени с использованием StreamAPI.
     */
    public List<Signature> filterSignaturesByName(String nameFilter) {
        if (nameFilter == null || nameFilter.trim().isEmpty()) {
            return getAllSignatures();
        }

        lock.readLock().lock();
        try {
            return signatures.stream()
                    .filter(sig -> sig.getName().toLowerCase().contains(nameFilter.toLowerCase()))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Возвращает сигнатуры, размер шаблона которых больше указанного значения.
     */
    public List<Signature> getSignaturesWithPatternSizeGreaterThan(int minPatternSize) {
        lock.readLock().lock();
        try {
            return signatures.stream()
                    .filter(sig -> sig.getPattern().length > minPatternSize)
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
}