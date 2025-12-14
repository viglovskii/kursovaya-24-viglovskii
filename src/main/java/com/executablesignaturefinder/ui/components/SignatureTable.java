package com.executablesignaturefinder.ui.components;

import com.executablesignaturefinder.model.Signature;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class SignatureTable extends JTable {
    /**
     * Модель таблицы сигнатур
     */
    private final SignatureTableModel tableModel;

    /**
     * Создает новую таблицу сигнатур.
     */
    public SignatureTable() {
        this.tableModel = new SignatureTableModel();
        setModel(tableModel);
        setAutoCreateRowSorter(true);
        setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    /**
     * Обновляет данные в таблице.
     */
    public void updateData(List<Signature> signatures) {
        tableModel.updateData(signatures);
    }

    /**
     * Добавляет новую сигнатуру в таблицу.
     */
    public void addSignature(Signature signature) {
        tableModel.addSignature(signature);
    }

    /**
     * Удаляет выбранную сигнатуру из таблицы.
     */
    public void removeSelectedSignature() {
        int selectedRow = getSelectedRow();
        if (selectedRow >= 0) {
            tableModel.removeSignature(selectedRow);
        }
    }

    /**
     * Внутренний класс модели таблицы сигнатур.
     */
    private static class SignatureTableModel extends AbstractTableModel {
        /**
         * Список сигнатур
         */
        private final List<Signature> signatures;

        /**
         * Названия колонок
         */
        private final String[] columnNames = {"Название", "Сигнатура"};

        /**
         * Создает новую модель таблицы.
         */
        public SignatureTableModel() {
            this.signatures = new ArrayList<>();
        }

        @Override
        public int getRowCount() {
            return signatures.size();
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
            Signature signature = signatures.get(rowIndex);
            switch (columnIndex) {
                case 0: return signature.getName();
                case 1: return bytesToHexString(signature.getPattern());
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
        public void updateData(List<Signature> newSignatures) {
            signatures.clear();
            signatures.addAll(newSignatures);
            fireTableDataChanged();
        }

        /**
         * Добавляет сигнатуру в модель.
         */
        public void addSignature(Signature signature) {
            signatures.add(signature);
            fireTableRowsInserted(signatures.size() - 1, signatures.size() - 1);
        }

        /**
         * Удаляет сигнатуру из модели.
         */
        public void removeSignature(int index) {
            if (index >= 0 && index < signatures.size()) {
                signatures.remove(index);
                fireTableRowsDeleted(index, index);
            }
        }

        /**
         * Преобразует байтовый массив в шестнадцатеричную строку.
         */
        private String bytesToHexString(byte[] bytes) {
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02X ", b));
            }
            return sb.toString().trim();
        }
    }
}