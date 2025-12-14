package com.executablesignaturefinder.ui;

import com.executablesignaturefinder.constants.AppConstants;
import com.executablesignaturefinder.exceptions.FileSearchException;
import com.executablesignaturefinder.exceptions.SignatureException;
import com.executablesignaturefinder.model.ExecutableFile;
import com.executablesignaturefinder.model.Signature;
import com.executablesignaturefinder.services.FileSearchService;
import com.executablesignaturefinder.services.SignatureDatabaseService;
import com.executablesignaturefinder.ui.components.ResultTable;
import com.executablesignaturefinder.ui.components.SignatureTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/**
 * Основное окно приложения для поиска исполняемых файлов по сигнатуре.
 * Предоставляет графический интерфейс для управления сигнатурами и поиска файлов.
 */
public class MainFrame extends JFrame {
    /**
     * Логгер для записи информации о работе окна
     */
    private static final Logger logger = LogManager.getLogger(MainFrame.class);

    /**
     * Сервис базы данных сигнатур
     */
    private final SignatureDatabaseService database;

    /**
     * Сервис поиска файлов
     */
    private final FileSearchService searcher;

    /**
     * Таблица сигнатур
     */
    private final SignatureTable signatureTable;

    /**
     * Таблица результатов
     */
    private final ResultTable resultTable;

    /**
     * Поле ввода пути для поиска
     */
    private final JTextField searchPathField;

    /**
     * Кнопка начала поиска
     */
    private final JButton searchButton;

    /**
     * Кнопка остановки поиска
     */
    private final JButton stopButton;

    /**
     * Кнопка обзора директории
     */
    private final JButton browseButton;

    /**
     * Метка статуса
     */
    private final JLabel statusLabel;

    /**
     * Прогресс бар
     */
    private final JProgressBar progressBar;

    /**
     * Создает новое главное окно приложения.
     */
    public MainFrame() {
        this.database = new SignatureDatabaseService();
        this.searcher = new FileSearchService(database);
        this.signatureTable = new SignatureTable();
        this.resultTable = new ResultTable();
        this.searchPathField = new JTextField(System.getProperty("user.home"), 30);
        this.progressBar = new JProgressBar();
        this.statusLabel = new JLabel(AppConstants.SEARCH_STARTED_MESSAGE);

        this.searchButton = new JButton(AppConstants.BUTTON_START_SEARCH);
        this.stopButton = new JButton(AppConstants.BUTTON_STOP_SEARCH);
        this.browseButton = new JButton("Обзор...");
        this.stopButton.setEnabled(false);

        setupLayout();
        setupEventHandlers();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle(AppConstants.APP_TITLE);
        setSize(AppConstants.WINDOW_WIDTH, AppConstants.WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        updateSignatureTable();
        logger.info("Главное окно приложения создано");
    }

    /**
     * Настраивает обработчики событий.
     */
    private void setupEventHandlers() {
        searchButton.addActionListener(new StartSearchActionListener());
        stopButton.addActionListener(new StopSearchActionListener());
        browseButton.addActionListener(new BrowseActionListener());
    }

    /**
     * Настраивает макет окна.
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    /**
     * Создает верхнюю панель с элементами управления.
     */
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        topPanel.add(new JLabel("Путь для поиска:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        topPanel.add(searchPathField, gbc);

        gbc.gridx = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        topPanel.add(browseButton, gbc);

        gbc.gridx = 3;
        topPanel.add(searchButton, gbc);

        gbc.gridx = 4;
        topPanel.add(stopButton, gbc);

        return topPanel;
    }

    /**
     * Создает центральную панель с таблицами.
     */
    private JTabbedPane createCenterPanel() {
        JTabbedPane tabbedPane = new JTabbedPane();

        JScrollPane signatureScrollPane = new JScrollPane(signatureTable);
        tabbedPane.addTab("Сигнатуры", signatureScrollPane);

        JScrollPane resultScrollPane = new JScrollPane(resultTable);
        tabbedPane.addTab("Результаты поиска", resultScrollPane);

        return tabbedPane;
    }

    /**
     * Создает нижнюю панель с прогрессом и статусом.
     */
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(progressBar, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        return bottomPanel;
    }

    /**
     * Начинает процесс поиска файлов.
     */
    private void startSearch() {
        String path = validateSearchPath();
        if (path == null) return;

        prepareForSearch();
        performSearch(path);
    }

    /**
     * Валидирует путь для поиска.
     */
    private String validateSearchPath() {
        String path = searchPathField.getText().trim();
        if (path.isEmpty()) {
            showErrorMessage(AppConstants.NO_PATH_ERROR_MESSAGE);
            return null;
        }

        File searchDir = new File(path);
        if (!searchDir.exists() || !searchDir.isDirectory()) {
            showErrorMessage(AppConstants.INVALID_PATH_ERROR_MESSAGE);
            return null;
        }

        return path;
    }

    /**
     * Подготавливает интерфейс к поиску.
     */
    private void prepareForSearch() {
        searchButton.setEnabled(false);
        stopButton.setEnabled(true);
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        statusLabel.setText(AppConstants.SEARCH_STARTED_MESSAGE);
        resultTable.updateData(List.of()); // Очистить таблицу результатов
        logger.info("Подготовка к поиску файлов в директории: {}", searchPathField.getText());
    }

    /**
     * Выполняет асинхронный поиск файлов.
     */
    private void performSearch(String path) {
        searcher.searchFilesAsync(path,
                        this::updateStatusMessage,
                        this::handleSearchError)
                .thenAccept(this::handleSearchComplete)
                .exceptionally(this::handleSearchException);
    }

    /**
     * Обновляет сообщение статуса.
     */
    private void updateStatusMessage(String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(message));
    }

    /**
     * Обрабатывает ошибку поиска.
     */
    private void handleSearchError(Exception error) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(AppConstants.SEARCH_ERROR_MESSAGE + error.getMessage());
            showErrorMessage("Ошибка поиска: " + error.getMessage());
            logger.error("Ошибка поиска файлов", error);
        });
    }

    /**
     * Обрабатывает исключение поиска.
     */
    private Void handleSearchException(Throwable throwable) {
        if (throwable instanceof CancellationException) {
            SwingUtilities.invokeLater(() -> {
                searchButton.setEnabled(true);
                stopButton.setEnabled(false);
                progressBar.setVisible(false);
                progressBar.setIndeterminate(false);
                statusLabel.setText(AppConstants.SEARCH_STOPPED_MESSAGE);
                logger.info("Поиск файлов отменен пользователем");
            });
        } else {
            SwingUtilities.invokeLater(() -> {
                statusLabel.setText(AppConstants.SEARCH_ERROR_MESSAGE + throwable.getMessage());
                showErrorMessage("Ошибка поиска: " + throwable.getMessage());
                logger.error("Неожиданная ошибка при поиске", throwable);
            });
        }
        return null;
    }

    /**
     * Обрабатывает завершение поиска.
     */
    private void handleSearchComplete(List<ExecutableFile> results) {
        SwingUtilities.invokeLater(() -> {
            resultTable.updateData(results);
            searchButton.setEnabled(true);
            stopButton.setEnabled(false);
            progressBar.setVisible(false);
            progressBar.setIndeterminate(false);
            statusLabel.setText(AppConstants.SEARCH_COMPLETED_MESSAGE + results.size());
            logger.info("Поиск файлов завершен. Найдено {} файлов.", results.size());
        });
    }

    /**
     * Обновляет таблицу сигнатур.
     */
    private void updateSignatureTable() {
        signatureTable.updateData(database.getAllSignatures());
    }

    /**
     * Показывает сообщение об ошибке.
     */
    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message,
                AppConstants.ERROR_DIALOG_TITLE,
                JOptionPane.ERROR_MESSAGE);
        logger.error("Сообщение об ошибке: {}", message);
    }

    /**
     * Показывает информационное сообщение.
     */
    private void showInfoMessage(String message) {
        JOptionPane.showMessageDialog(this, message,
                AppConstants.INFO_DIALOG_TITLE,
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Останавливает текущий процесс поиска.
     * Этот метод вызывается из внутреннего класса StopSearchActionListener.
     */
    private void stopSearch() {
        searcher.stopSearch();
        searchButton.setEnabled(true);
        stopButton.setEnabled(false);
        progressBar.setVisible(false);
        progressBar.setIndeterminate(false);
        statusLabel.setText(AppConstants.SEARCH_STOPPED_MESSAGE);
        logger.info("Поиск файлов остановлен пользователем");
    }

    /**
     * Обработчик события начала поиска.
     */
    private class StartSearchActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            startSearch();
        }
    }

    /**
     * Обработчик события остановки поиска.
     */
    private class StopSearchActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // --- ИСПРАВЛЕНО: Вызов метода stopSearch() у внешнего класса ---
            MainFrame.this.stopSearch();
        }
    }

    /**
     * Обработчик события обзора директории.
     */
    private class BrowseActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

            int result = fileChooser.showOpenDialog(MainFrame.this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedDir = fileChooser.getSelectedFile();
                searchPathField.setText(selectedDir.getAbsolutePath());
                logger.debug("Выбрана директория для поиска: {}", selectedDir.getAbsolutePath());
            }
        }
    }
}