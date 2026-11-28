package com.dompetdeadline;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.out.println("Dompet Deadline siap dijalankan.");
        });
    }
}