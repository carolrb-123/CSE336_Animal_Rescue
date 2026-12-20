package com.rescue.modules.user.controller;

import com.rescue.core.repository.Repository;
import com.rescue.modules.user.model.LookupItem;
import com.rescue.modules.user.view.LookupTableView;

import javax.swing.*;
import java.util.List;

public class LookupTableController {
    private final LookupTableView view;
    private final Repository<LookupItem> repo;

    public LookupTableController(LookupTableView view, Repository<LookupItem> repo) {
        this.view = view;
        this.repo = repo;
        loadItems();
        initListeners();
    }

    private void loadItems() {
        view.getTableModel().setRowCount(0);
        String filter = view.getSelectedFilter();
        try {
            List<LookupItem> items = repo.findAll();
            for (LookupItem item : items) {
                if (!"All".equals(filter) && !item.getCategory().equals(filter)) {
                    continue;
                }
                view.getTableModel().addRow(new Object[]{
                        item.getId(),
                        item.getCategory(),
                        item.getValue()
                });
            }
        } catch (SecurityException ex) {
            showAccessDenied(ex);
        }
    }

    private int nextId() {
        return repo.findAll().stream()
                .mapToInt(LookupItem::getId)
                .max()
                .orElse(0) + 1;
    }

    private void initListeners() {
        view.getAddBtn().addActionListener(e -> {
            String category = view.getCategory();
            String value = view.getValueText();
            if (value.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Value cannot be empty.");
                return;
            }
            try {
                repo.save(new LookupItem(nextId(), category, value));
                loadItems();
                view.clearFields();
            } catch (SecurityException ex) {
                showAccessDenied(ex);
            }
        });

        view.getUpdateBtn().addActionListener(e -> {
            int row = view.getTable().getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(view, "Select an entry to update.");
                return;
            }
            String category = view.getCategory();
            String value = view.getValueText();
            if (value.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Value cannot be empty.");
                return;
            }
            int id = (int) view.getTableModel().getValueAt(row, 0);
            try {
                repo.findById(id).ifPresent(item -> {
                    item.setCategory(category);
                    item.setValue(value);
                    repo.save(item);
                });
                loadItems();
                view.clearFields();
            } catch (SecurityException ex) {
                showAccessDenied(ex);
            }
        });

        view.getDeleteBtn().addActionListener(e -> {
            int row = view.getTable().getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(view, "Select an entry to delete.");
                return;
            }
            int id = (int) view.getTableModel().getValueAt(row, 0);
            try {
                repo.delete(id);
                loadItems();
                view.clearFields();
            } catch (SecurityException ex) {
                showAccessDenied(ex);
            }
        });

        view.getClearBtn().addActionListener(e -> view.clearFields());
        view.getFilterCombo().addActionListener(e -> loadItems());

        view.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = view.getTable().getSelectedRow();
            if (row != -1) {
                String category = (String) view.getTableModel().getValueAt(row, 1);
                String value = (String) view.getTableModel().getValueAt(row, 2);
                view.setFields(category, value);
            }
        });

        view.getBackBtn().addActionListener(e -> view.dispose());
    }

    private void showAccessDenied(SecurityException ex) {
        JOptionPane.showMessageDialog(view, ex.getMessage(), "Access Denied", JOptionPane.ERROR_MESSAGE);
    }
}