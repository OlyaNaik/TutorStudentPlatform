package com.tutorapp.ui.common;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.tutorapp.ui.tutor.TutorLoginFrame;
import com.tutorapp.ui.student.StudentLoginFrame;

public class RoleSelectionFrame extends JFrame {

    public RoleSelectionFrame() {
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

        JLabel titleLabel = new JLabel("Кто вы?");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton tutorButton = new JButton("Я репетитор");
        tutorButton.setFont(new Font("SansSerif", Font.PLAIN, 24));
        tutorButton.setPreferredSize(new Dimension(300, 60));
        tutorButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton studentButton = new JButton("Я ученик");
        studentButton.setFont(new Font("SansSerif", Font.PLAIN, 24));
        studentButton.setPreferredSize(new Dimension(300, 60));
        studentButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        tutorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TutorLoginFrame tutorWindow = new TutorLoginFrame();
                dispose();
            }
        });

        studentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StudentLoginFrame studentWindow = new StudentLoginFrame();
                dispose();
            }
        });

        contentPanel.add(Box.createVerticalGlue());
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        contentPanel.add(tutorButton);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(studentButton);
        contentPanel.add(Box.createVerticalGlue());

        backgroundLabel.add(contentPanel, BorderLayout.CENTER);
        add(backgroundLabel);

        setVisible(true);
    }
}