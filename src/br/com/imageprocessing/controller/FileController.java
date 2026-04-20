package br.com.imageprocessing.controller;

import br.com.imageprocessing.ui.MainFrame;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class FileController {

    private MainFrame frame;

    public FileController(MainFrame frame){
        this.frame = frame;
    }

    public void openImage(){

        try{
            JFileChooser chooser = new JFileChooser();

            if(chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION){

                File file = chooser.getSelectedFile();
                BufferedImage img = ImageIO.read(file);

                frame.getOriginalPanel().setImage(img);
                frame.getTransformedPanel().setImage(img);
            }

        }catch(Exception e){
            JOptionPane.showMessageDialog(frame,"Erro ao abrir imagem");
        }
    }

    public void saveImage(){

        try{
            BufferedImage img = frame.getTransformedPanel().getImage();

            if(img == null){
                JOptionPane.showMessageDialog(frame,"Nenhuma imagem para salvar");
                return;
            }

            JFileChooser chooser = new JFileChooser();

            if(chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION){

                File file = chooser.getSelectedFile();

                ImageIO.write(img,"png",file);

                JOptionPane.showMessageDialog(frame,"Imagem salva com sucesso!");
            }

        }catch(Exception e){
            JOptionPane.showMessageDialog(frame,"Erro ao salvar imagem");
        }
    }
}