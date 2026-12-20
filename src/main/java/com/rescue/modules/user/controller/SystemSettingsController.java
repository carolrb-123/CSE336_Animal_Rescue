package com.rescue.modules.user.controller;

import com.rescue.core.proxy.AuditLogEntry;
import com.rescue.core.proxy.Operation;
import com.rescue.core.singleton.AppConfig;
import com.rescue.core.singleton.DataStore;
import com.rescue.core.singleton.UserSession;
import com.rescue.modules.user.model.Role;
import com.rescue.modules.user.view.SystemSettingsView;

import javax.swing.*;
import java.time.LocalDateTime;

public class SystemSettingsController {
    private final SystemSettingsView view;

    public SystemSettingsController(SystemSettingsView view) {
        this.view = view;
        if (!UserSession.getInstance().hasRole(Role.ADMIN)) {
            JOptionPane.showMessageDialog(view,
                    "Access denied: Only Admins can edit System Settings.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE);
            view.dispose();
            return;
        }
        loadSettings();
        initListeners();
    }

    private void loadSettings() {
        AppConfig config = AppConfig.getInstance();
        view.setFields(config.getOrgName(), config.getContactEmail());
    }

    private void initListeners() {
        view.getSaveBtn().addActionListener(e -> {
            String orgName = view.getOrgName();
            String email = view.getContactEmail();

            if (orgName.isEmpty() || email.isEmpty() || !email.contains("@")) {
                JOptionPane.showMessageDialog(view, "Enter a valid organization name and email address.");
                return;
            }

            AppConfig config = AppConfig.getInstance();
            config.setOrgName(orgName);
            config.setContactEmail(email);

            DataStore.getInstance().getAuditLogs().add(new AuditLogEntry(
                    LocalDateTime.now(),
                    UserSession.getInstance().getCurrentUsername(),
                    Role.ADMIN.getDisplayName(),
                    "settings",
                    Operation.WRITE,
                    "ALLOWED",
                    "Updated orgName='" + orgName + "', contactEmail='" + email + "'"
            ));

            view.showStatus("Settings saved.");
        });

        view.getBackBtn().addActionListener(e -> view.dispose());
    }
}