package com.campuscare;

import com.campuscare.model.Role;
import com.campuscare.model.User;
import com.campuscare.service.AuthService;
import com.campuscare.ui.theme.UIUtils;
import com.campuscare.ui.views.MainFrame;

import javax.swing.*;

/**
 * Validates that all Swing components, frames, views, and Graphics2D renderers
 * initialize without crashing on the Event Dispatch Thread.
 */
public class GuiSmokeTest {
    public static void main(String[] args) {
        System.out.println("Starting GUI Smoke Test...");
        SwingUtilities.invokeLater(() -> {
            try {
                UIUtils.setupLookAndFeel();

                User student = AuthService.getInstance().loginAsDemo(Role.STUDENT);
                MainFrame studentFrame = new MainFrame(student);
                studentFrame.pack();
                System.out.println("Student MainFrame packed successfully.");

                // Switch through tabs to trigger layout rendering
                studentFrame.selectNav("SUBMIT_COMPLAINT");
                studentFrame.selectNav("CAMPUS_ISSUES");
                studentFrame.selectNav("TRACK_STATUS");
                studentFrame.selectNav("STUDENT_HOME");
                studentFrame.dispose();

                User admin = AuthService.getInstance().loginAsDemo(Role.ADMIN);
                MainFrame adminFrame = new MainFrame(admin);
                adminFrame.pack();
                System.out.println("Admin MainFrame packed successfully.");

                adminFrame.selectNav("ADMIN_DASHBOARD");
                adminFrame.selectNav("ADMIN_TABLE");
                adminFrame.selectNav("CAMPUS_ISSUES");
                adminFrame.dispose();

                // Test seamless single-window login and logout transitions
                MainFrame masterFrame = new MainFrame(null);
                masterFrame.pack();
                masterFrame.showApp(student);
                masterFrame.showLogin();
                masterFrame.dispose();
                System.out.println("Single-window Login/Logout transition test passed.");

                System.out.println("GUI SMOKE TEST PASSED: All views and Swing components constructed successfully!");
                System.exit(0);
            } catch (Throwable t) {
                t.printStackTrace();
                System.exit(1);
            }
        });
    }
}
