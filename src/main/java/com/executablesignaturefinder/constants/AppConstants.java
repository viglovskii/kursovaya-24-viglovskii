package com.executablesignaturefinder.constants;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;


public class AppConstants {

    /**
     * Кодировка по умолчанию для работы с текстом
     */
    public static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    /**
     * Название приложения
     */
    public static final String APP_TITLE = "Поиск исполняемых файлов по сигнатуре";

    /**
     * Имя файла базы данных сигнатур
     */
    public static final String DATABASE_FILE_NAME = "signatures.db";

    /**
     * Ширина окна приложения
     */
    public static final int WINDOW_WIDTH = 1000;

    /**
     * Высота окна приложения
     */
    public static final int WINDOW_HEIGHT = 700;

    /**
     * Ширина колонки имени в таблице результатов
     */
    public static final int TABLE_COLUMN_NAME_WIDTH = 150;

    /**
     * Ширина колонки пути в таблице результатов
     */
    public static final int TABLE_COLUMN_PATH_WIDTH = 300;

    /**
     * Ширина колонки размера в таблице результатов
     */
    public static final int TABLE_COLUMN_SIZE_WIDTH = 80;

    /**
     * Ширина колонки даты в таблице результатов
     */
    public static final int TABLE_COLUMN_DATE_WIDTH = 150;

    /**
     * Ширина колонки сигнатуры в таблице результатов
     */
    public static final int TABLE_COLUMN_SIGNATURE_WIDTH = 120;

    /**
     * Ширина колонки типа в таблице результатов
     */
    public static final int TABLE_COLUMN_TYPE_WIDTH = 80;

    /**
     * Паттерн формата даты
     */
    public static final String DATE_FORMAT_PATTERN = "dd.MM.yyyy HH:mm:ss";

    /**
     * Заголовок диалогового окна ошибки
     */
    public static final String ERROR_DIALOG_TITLE = "Ошибка";

    /**
     * Заголовок информационного диалогового окна
     */
    public static final String INFO_DIALOG_TITLE = "Информация";

    /**
     * Сообщение при начале поиска
     */
    public static final String SEARCH_STARTED_MESSAGE = "Поиск в процессе...";

    /**
     * Сообщение при завершении поиска
     */
    public static final String SEARCH_COMPLETED_MESSAGE = "Поиск завершен. Найдено файлов: ";

    /**
     * Сообщение при остановке поиска пользователем
     */
    public static final String SEARCH_STOPPED_MESSAGE = "Поиск остановлен пользователем";

    /**
     * Сообщение об ошибке поиска
     */
    public static final String SEARCH_ERROR_MESSAGE = "Ошибка поиска: ";

    /**
     * Сообщение об ошибке отсутствия пути
     */
    public static final String NO_PATH_ERROR_MESSAGE = "Укажите путь для поиска!";

    /**
     * Сообщение об ошибке неверного пути
     */
    public static final String INVALID_PATH_ERROR_MESSAGE = "Указанный путь не существует или не является директорией!";

    /**
     * Текст кнопки начала поиска
     */
    public static final String BUTTON_START_SEARCH = "Начать поиск";

    /**
     * Текст кнопки остановки поиска
     */
    public static final String BUTTON_STOP_SEARCH = "Остановить";

    /**
     * Заголовок колонки имени сигнатуры
     */
    public static final String COLUMN_SIGNATURE_NAME = "Название";

    /**
     * Заголовок колонки паттерна сигнатуры
     */
    public static final String COLUMN_SIGNATURE_PATTERN = "Сигнатура";

    /**
     * Заголовок колонки имени файла результата
     */
    public static final String COLUMN_RESULT_FILENAME = "Имя файла";

    /**
     * Заголовок колонки пути результата
     */
    public static final String COLUMN_RESULT_PATH = "Путь";

    /**
     * Заголовок колонки размера результата
     */
    public static final String COLUMN_RESULT_SIZE = "Размер";

    /**
     * Заголовок колонки даты результата
     */
    public static final String COLUMN_RESULT_DATE = "Дата модификации";

    /**
     * Заголовок колонки сигнатуры результата
     */
    public static final String COLUMN_RESULT_SIGNATURE = "Сигнатура";

    /**
     * Заголовок колонки типа результата
     */
    public static final String COLUMN_RESULT_TYPE = "Тип";

    /**
     * Массив заголовков таблицы сигнатур
     */
    public static final String[] SIGNATURE_TABLE_HEADERS = {
            COLUMN_SIGNATURE_NAME, COLUMN_SIGNATURE_PATTERN
    };

    /**
     * Массив заголовков таблицы результатов
     */
    public static final String[] RESULT_TABLE_HEADERS = {
            COLUMN_RESULT_FILENAME, COLUMN_RESULT_PATH, COLUMN_RESULT_SIZE,
            COLUMN_RESULT_DATE, COLUMN_RESULT_SIGNATURE, COLUMN_RESULT_TYPE
    };
}