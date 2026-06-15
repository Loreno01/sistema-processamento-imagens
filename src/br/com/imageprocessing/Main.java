package br.com.imageprocessing;

import javax.swing.SwingUtilities;

import br.com.imageprocessing.ui.MainFrame;

// Ponto de entrada da aplicação
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}