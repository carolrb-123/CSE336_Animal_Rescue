package com.rescue.modules.user.controller;

import com.rescue.core.proxy.AuditLogEntry;
import com.rescue.core.singleton.DataStore;
import com.rescue.core.singleton.UserSession;
import com.rescue.modules.user.model.Role;
import com.rescue.modules.user.view.AuditLogView;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class AuditLogController {
    private final AuditLogView view;

    public AuditLogController(AuditLogView view) {
        this.view = view;
        if (!UserSession.getInstance().hasRole(Role.ADMIN)) {
            JOptionPane.showMessageDialog(view,
                    "Access denied: Only Admins can view the Audit Log.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE);
            view.dispose();
            return;
        }
        loadLogs();
        view.getRefreshBtn().addActionListener(e -> loadLogs());
        view.getOutcomeFilter().addActionListener(e -> loadLogs());
        view.getBackBtn().addActionListener(e -> view.dispose());
    }

    private void loadLogs() {
        view.getTableModel().setRowCount(0);
        String filter = view.getSelectedOutcomeFilter();
        List<AuditLogEntry> snapshot = new ArrayList<>(DataStore.getInstance().getAuditLogs());

        // Newest entries first
        for (int i = snapshot.size() - 1; i >= 0; i--) {
            AuditLogEntry entry = snapshot.get(i);
            if (!"All".equals(filter) && !entry.outcome().equals(filter)) {
                continue;
            }
            view.getTableModel().addRow(new Object[]{
                    entry.formattedTimestamp(),
                    entry.username(),
                    entry.role(),
                    entry.resource(),
                    entry.operation(),
                    entry.outcome(),
                    entry.details()
            });
        }
    }
}