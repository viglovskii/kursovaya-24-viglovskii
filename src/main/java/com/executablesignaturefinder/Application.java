package com.executablesignaturefinder;

import com.executablesignaturefinder.constants.AppConstants;
import com.executablesignaturefinder.ui.MainFrame;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;


public class Application {
    /**
     * Логгер для записи информации о работе приложения
     */
    private static final Logger logger = LogManager.getLogger(Application.class);

    /**
     * Точка входа в приложение.
     * Устанавливает системные свойства, настраивает внешний вид
     * и создает главное окно приложения.
     */
    public static void main(String[] args) {
        logger.info("Запуск приложения: {}", AppConstants.APP_TITLE);
        setupSystemProperties();

        SwingUtilities.invokeLater(() -> {
            try {
                setupLookAndFeel();
                logger.debug("Look & Feel успешно установлен");
            } catch (Exception e) {
                logger.error("Ошибка установки Look & Feel", e);
            }

            try {
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
                logger.info("Главное окно приложения показано");
            } catch (Exception e) {
                logger.error("Ошибка запуска приложения", e);
                System.err.println("Ошибка запуска приложения: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * Устанавливает системные свойства приложения.
     * В Java 17+ System.setProperty("file.encoding", charsetName) не выбрасывает UnsupportedEncodingException
     * при передаче стандартного имени кодировки.
     */
    private static void setupSystemProperties() {
        System.setProperty("file.encoding", AppConstants.DEFAULT_CHARSET.name());
        logger.debug("Установлена кодировка: {}", AppConstants.DEFAULT_CHARSET.name());
    }

    /**
     * Настраивает внешний вид Swing компонентов.
     */
    private static void setupLookAndFeel() throws ClassNotFoundException,
            InstantiationException,
            IllegalAccessException,
            UnsupportedLookAndFeelException {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); // Возвращает String
        } catch (ClassNotFoundException | InstantiationException |
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            logger.warn("Системный Look & Feel недоступен, пробуем Nimbus", e);

            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        logger.debug("Установлен Nimbus Look & Feel");
                        break;
                    }
                }
            } catch (Exception fallbackException) {
                logger.warn("Nimbus Look & Feel также недоступен, используем Cross Platform", fallbackException);
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); // Возвращает String
            }
        }
    }
}