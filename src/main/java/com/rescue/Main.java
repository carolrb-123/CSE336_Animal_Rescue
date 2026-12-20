package com.rescue;

import com.rescue.modules.controlpanel.controller.ControlPanelController;
import com.rescue.modules.controlpanel.view.ControlPanelView;
import com.rescue.modules.user.controller.LoginController;
import com.rescue.modules.user.repository.UserRepository;
import com.rescue.modules.user.view.LoginView;


import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showLogin);
    }

    private static void showLogin() {
        LoginView loginView = new LoginView();
        new LoginController(loginView, new UserRepository(), Main::showControlPanel);
        loginView.setVisible(true);
    }

    private static void showControlPanel() {
        ControlPanelView view = new ControlPanelView();
        new ControlPanelController(view, Main::showLogin);
        view.setVisible(true);
    }

}