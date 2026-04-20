package br.com.imageprocessing.model;

import java.awt.image.BufferedImage;

public class ImageModel {

    private BufferedImage originalImage;
    private BufferedImage transformedImage;

    public BufferedImage getOriginalImage() {
        return originalImage;
    }

    public void setOriginalImage(BufferedImage originalImage) {
        this.originalImage = originalImage;
    }

    public BufferedImage getTransformedImage() {
        return transformedImage;
    }

    public void setTransformedImage(BufferedImage transformedImage) {
        this.transformedImage = transformedImage;
    }
}