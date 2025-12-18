package com.tutorapp.ui.student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.tutorapp.ui.common.RoleSelectionFrame;

public class StudentLoginFrame extends JFrame {

    public StudentLoginFrame() {
        setTitle("ОсьмиУм");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon backgroundIcon = new ImageIcon("C:\\Users\\Admin\\Desktop\\TutorStudentPlatform\\wave_background_new.png");

        JLabel backgroundLabel = new JLabel(backgroundIcon);
        backgroundLabel.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Ученик");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginButton = new JButton("Вход");
        loginButton.setFont(new Font("SansSerif", Font.PLAIN, 24));
        loginButton.setPreferredSize(new Dimension(300, 60));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerButton = new JButton("Регистрация");
        registerButton.setFont(new Font("SansSerif", Font.PLAIN, 24));
        registerButton.setPreferredSize(new Dimension(300, 60));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton backButton = new JButton("Назад");
        backButton.setFont(new Font("SansSerif", Font.PLAIN, 24));
        backButton.setPreferredSize(new Dimension(300, 60));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(Box.createVerticalGlue());
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        contentPanel.add(loginButton);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(registerButton);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        contentPanel.add(backButton);
        contentPanel.add(Box.createVerticalGlue());

        backgroundLabel.add(contentPanel, BorderLayout.CENTER);
        add(backgroundLabel);

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                returnToRoleSelection();
            }
        });

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openLoginWindow();
            }
        });

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegistrationWindow();
            }
        });

        setVisible(true);
    }

    private void openLoginWindow() {
        StudentLoginForm loginForm = new StudentLoginForm();
        this.dispose();
    }

    private void openRegistrationWindow() {
        StudentRegistrationFrame registrationFrame = new StudentRegistrationFrame();
        this.dispose();
    }

    private void returnToRoleSelection() {
        RoleSelectionFrame roleSelectionFrame = new RoleSelectionFrame();
        this.dispose();
    }
}