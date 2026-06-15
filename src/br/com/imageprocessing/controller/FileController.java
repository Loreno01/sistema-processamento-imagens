package br.com.imageprocessing.controller;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.*;

import br.com.imageprocessing.ui.MainFrame;
import br.com.imageprocessing.util.ImageUtils;

// Controla abertura, salvamento e restauração das imagens
public class FileController {

    private MainFrame frame;

    public FileController(MainFrame frame) {
        this.frame = frame;
    }

    public void openImage() {
        try {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                BufferedImage img = ImageUtils.ensureRgb(ImageIO.read(file));

                frame.getOriginalPanel().setImage(ImageUtils.copyImage(img));
                frame.getTransformedPanel().setImage(ImageUtils.copyImage(img));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Erro ao abrir imagem");
        }
    }

    public void saveImage() {
        try {
            BufferedImage img = frame.getTransformedPanel().getImage();
            if (img == null) {
                JOptionPane.showMessageDialog(frame, "Nenhuma imagem para salvar");
                return;
            }
            JFileChooser chooser = new JFileChooser();
            javax.swing.filechooser.FileNameExtensionFilter filter = new javax.swing.filechooser.FileNameExtensionFilter(
                    "PNG Images", "png");
            chooser.setFileFilter(filter);
            if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".png")) {
                    file = new File(file.getAbsolutePath() + ".png");
                }
                ImageIO.write(img, "png", file);
                JOptionPane.showMessageDialog(frame, "Imagem salva com sucesso!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Erro ao salvar imagem");
        }
    }

    public void resetTransformedImage() {
        BufferedImage original = frame.getOriginalPanel().getImage();

        if (original == null) {
            JOptionPane.showMessageDialog(frame, "Abra uma imagem primeiro");
            return;
        }

        frame.getTransformedPanel().setImage(ImageUtils.copyImage(original));
    }
}
