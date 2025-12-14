package com.executablesignaturefinder.ui.components;

import com.executablesignaturefinder.model.ExecutableFile;
import com.executablesignaturefinder.constants.AppConstants;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ResultTable extends JTable {
    /**
     * Модель таблицы результатов
     */
    private final ResultTableModel tableModel;

    /**
     * Формат даты для отображения
     */
    private final SimpleDateFormat dateFormat;

    /**
     * Создает новую таблицу результатов.
     */
    public ResultTable() {
        this.dateFormat = new SimpleDateFormat(AppConstants.DATE_FORMAT_PATTERN);
        this.tableModel = new ResultTableModel(dateFormat);
        setModel(tableModel);
        setAutoCreateRowSorter(true);
        setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    /**
     * Обновляет данные в таблице результатов.
     */
    public void updateData(List<ExecutableFile> results) {
        tableModel.updateData(results);
    }

    /**
     * Возвращает выбранный исполняемый файл.
     */
    public ExecutableFile getSelectedFile() {
        int selectedRow = getSelectedRow();
        if (selectedRow >= 0) {
            return tableModel.getExecutableFile(selectedRow);
        }
        return null;
    }

    /**
     * Внутренний класс модели таблицы результатов.
     */
    private static class ResultTableModel extends AbstractTableModel {
        /**
         * Список результатов
         */
        private final List<ExecutableFile> results;

        /**
         * Формат даты
         */
        private final SimpleDateFormat dateFormat;

        /**
         * Названия колонок
         */
        private final String[] columnNames = AppConstants.RESULT_TABLE_HEADERS;

        /**
         * Создает новую модель таблицы результатов.
         */
        public ResultTableModel(SimpleDateFormat dateFormat) {
            this.results = new ArrayList<>();
            this.dateFormat = dateFormat;
        }

        @Override
        public int getRowCount() {
            return results.size();
        }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            ExecutableFile file = results.get(rowIndex);
            switch (columnIndex) {
                case 0: return file.getFileName();
                case 1: return file.getFilePath();
                case 2: return formatFileSize(file.getFileSize());
                case 3: return dateFormat.format(Date.from(file.getLastModified().atZone(java.time.ZoneId.systemDefault()).toInstant()));
                case 4: return file.getMatchedSignature();
                case 5: return file.getFileType();
                default: return null;
            }
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }

        /**
         * Обновляет данные в модели.
         */
        public void updateData(List<ExecutableFile> newResults) {
            results.clear();
            results.addAll(newResults);
            fireTableDataChanged();
        }

        /**
         * Возвращает исполняемый файл по индексу.
         */
        public ExecutableFile getExecutableFile(int rowIndex) {
            if (rowIndex >= 0 && rowIndex < results.size()) {
                return results.get(rowIndex);
            }
            return null;
        }

        /**
         * Форматирует размер файла в человекочитаемый вид.
         */
        private String formatFileSize(long size) {
            if (size < 1024) return size + " B";
            if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
            if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024.0));
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }
}