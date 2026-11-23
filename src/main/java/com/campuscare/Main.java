package com.campuscare;

import com.campuscare.model.User;
import com.campuscare.service.AuthService;
import com.campuscare.ui.theme.UIUtils;
import com.campuscare.ui.views.MainFrame;

import javax.swing.*;

/**
 * Main application entry point for CampusCare (BBS-UTECH).
 * Launches the modern unified HCI-compliant desktop application.
 */
public class Main {

    public static void main(String[] args) {
        // Run on Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            // 1. Initialize modern Look & Feel
            UIUtils.setupLookAndFeel();

            // 2. Check for optional direct CLI flags
            if (args != null && args.length > 0) {
                if ("--admin".equalsIgnoreCase(args[0])) {
                    User admin = AuthService.getInstance().loginAsDemo(com.campuscare.model.Role.ADMIN);
                    new MainFrame(admin).setVisible(true);
                    return;
                } else if ("--student".equalsIgnoreCase(args[0])) {
                    User student = AuthService.getInstance().loginAsDemo(com.campuscare.model.Role.STUDENT);
                    new MainFrame(student).setVisible(true);
                    return;
                }
            }

            // 3. Launch single master window starting seamlessly at Login card
            MainFrame mainFrame = new MainFrame(null);
            mainFrame.setVisible(true);
        });
    }
}
