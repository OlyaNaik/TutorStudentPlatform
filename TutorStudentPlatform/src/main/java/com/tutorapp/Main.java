package com.tutorapp;

import com.tutorapp.ui.common.RoleSelectionFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new RoleSelectionFrame();
            }
        });
    }
}