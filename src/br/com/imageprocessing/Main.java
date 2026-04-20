package br.com.imageprocessing;

import javax.swing.SwingUtilities;
import br.com.imageprocessing.ui.MainFrame;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MainFrame();
        });
    }
}