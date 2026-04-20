package br.com.imageprocessing.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

import br.com.imageprocessing.controller.FileController;
import br.com.imageprocessing.service.geometric.GeometricService;
import br.com.imageprocessing.service.filters.FilterService;

public class MainFrame extends JFrame {

    private ImagePanel originalPanel;
    private ImagePanel transformedPanel;

    private FileController fileController;

    public MainFrame() {

        setTitle("Sistema de Processamento de Imagens");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        fileController = new FileController(this);

        createLayout();
        createMenu();

        setVisible(true);
    }

    private void createLayout() {

        setLayout(new BorderLayout());

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(new Color(45, 45, 45));
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("Sistema de Processamento de Imagens");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel authors = new JLabel("Autor: Loreno Enrique Ribeiro");
        authors.setForeground(Color.LIGHT_GRAY);

        header.add(title);
        header.add(authors);

        add(header, BorderLayout.NORTH);

        originalPanel = new ImagePanel();
        transformedPanel = new ImagePanel();

        // Cria os títulos das imagens
        JPanel titleImagePanel = new JPanel(new GridLayout(1, 2, 15, 15));
        titleImagePanel.setBackground(new Color(230, 230, 230));
        titleImagePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0)); // Espaço abaixo

        JLabel originalTitle = new JLabel("Imagem Original", SwingConstants.CENTER);
        originalTitle.setFont(new Font("Arial", Font.BOLD, 14));
        titleImagePanel.add(originalTitle);

        JLabel transformedTitle = new JLabel("Imagem Transformada", SwingConstants.CENTER);
        transformedTitle.setFont(new Font("Arial", Font.BOLD, 14));
        titleImagePanel.add(transformedTitle);

        // Cria os painéis das imagens
        JPanel imagePanel = new JPanel(new GridLayout(1, 2, 15, 15));
        imagePanel.setBackground(new Color(230, 230, 230));

        imagePanel.add(originalPanel);
        imagePanel.add(transformedPanel);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        center.setBackground(new Color(230, 230, 230));

        // Define o posicionamento dos títulos e dos painéis das imagens
        center.add(titleImagePanel, BorderLayout.NORTH);
        center.add(imagePanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private void createMenu() {

        JMenuBar menuBar = new JMenuBar();

        // Cria o menu - Arquivo
        JMenu menuArquivo = new JMenu("Arquivo");

        JMenuItem abrir = new JMenuItem("Abrir imagem");
        abrir.addActionListener(e -> fileController.openImage());

        JMenuItem salvar = new JMenuItem("Salvar imagem");
        salvar.addActionListener(e -> fileController.saveImage());

        JMenuItem sobre = new JMenuItem("Sobre");
        sobre.addActionListener(e -> showAbout());

        JMenuItem sair = new JMenuItem("Sair");
        sair.addActionListener(e -> System.exit(0));

        menuArquivo.add(abrir);
        menuArquivo.add(salvar);
        menuArquivo.addSeparator();
        menuArquivo.add(sobre);
        menuArquivo.add(sair);

        // Cria o menu - Transformações Geométricas
        JMenu menuGeometricas = new JMenu("Transformações Geométricas");

        // Transladar
        JMenuItem transladar = new JMenuItem("Transladar");
        transladar.addActionListener(e -> aplicarTranslacao());

        // Rotacionar
        JMenuItem rotacionar = new JMenuItem("Rotacionar");
        rotacionar.addActionListener(e -> validateImage(img -> GeometricService.rotate(img)));

        // Espelhar
        JMenu submenuEspelhar = new JMenu("Espelhar");
        // Espelhar - Horizontal
        JMenuItem espelharHorizontal = new JMenuItem("Horizontal");
        espelharHorizontal.addActionListener(e -> validateImage(img -> GeometricService.mirrorHorizontal(img)));
        // Espelhar - Vertical
        JMenuItem espelharVertical = new JMenuItem("Vertical");
        espelharVertical.addActionListener(e -> validateImage(img -> GeometricService.mirrorVertical(img)));

        // Aumentar
        JMenuItem aumentar = new JMenuItem("Aumentar");
        aumentar.addActionListener(e -> validateImage(img -> GeometricService.scaleUp(img)));

        // Diminuir
        JMenuItem diminuir = new JMenuItem("Diminuir");
        diminuir.addActionListener(e -> validateImage(img -> GeometricService.scaleDown(img)));

        menuGeometricas.add(transladar);
        menuGeometricas.add(rotacionar);
        menuGeometricas.add(submenuEspelhar);
        menuGeometricas.add(aumentar);
        menuGeometricas.add(diminuir);
        submenuEspelhar.add(espelharHorizontal);
        submenuEspelhar.add(espelharVertical);

        // Cria o menu - Filtros
        JMenu menuFiltros = new JMenu("Filtros");

        // Grayscale
        JMenuItem grayscale = new JMenuItem("Grayscale");
        grayscale.addActionListener(e -> validateImage(img -> FilterService.grayscale(img)));

        // Threshold
        JMenuItem threshold = new JMenuItem("Threshold");
        threshold.addActionListener(e -> validateImage(img -> FilterService.threshold(img)));

        // Passa Baixa
        JMenu submenuPassaBaixa = new JMenu("Passa Baixa");
        // Passa Baixa - Média
        JMenuItem media = new JMenuItem("Média");
        media.addActionListener(e -> validateImage(img -> FilterService.lowPassMedia(img)));
        // Passa Baixa - Gaussiano
        JMenuItem gaussiano = new JMenuItem("Gaussiano");
        gaussiano.addActionListener(e -> validateImage(img -> FilterService.lowPassGaussian(img)));

        // Passa Alta
        JMenu submenuPassaAlta = new JMenu("Passa Alta");
        // Passa Alta - Roberts
        JMenuItem roberts = new JMenuItem("Roberts");
        roberts.addActionListener(e -> validateImage(img -> FilterService.highPassRoberts(img)));
        // Passa Alta - Sobel
        JMenuItem sobel = new JMenuItem("Sobel");
        sobel.addActionListener(e -> validateImage(img -> FilterService.highPassSobel(img)));
        // Passa Alta - Canny
        JMenuItem canny = new JMenuItem("Canny");
        canny.addActionListener(e -> validateImage(img -> FilterService.highPassCanny(img)));

        menuFiltros.add(grayscale);
        menuFiltros.add(threshold);
        menuFiltros.add(submenuPassaBaixa);
        menuFiltros.add(submenuPassaAlta);
        submenuPassaBaixa.add(media);
        submenuPassaBaixa.add(gaussiano);
        submenuPassaAlta.add(roberts);
        submenuPassaAlta.add(sobel);
        submenuPassaAlta.add(canny);

        // Cria o menu - Morfologia Matemática
        JMenu menuMorfologia = new JMenu("Morfologia Matemática");
        addPlaceholder(menuMorfologia, "Dilatação");
        addPlaceholder(menuMorfologia, "Erosão");
        addPlaceholder(menuMorfologia, "Abertura");
        addPlaceholder(menuMorfologia, "Fechamento");
        addPlaceholder(menuMorfologia, "Afinamento");

        // Cria o menu - Extração de Características
        JMenu menuExtracao = new JMenu("Extração de Características");
        addPlaceholder(menuExtracao, "Desafio");

        // Barra de menus
        menuBar.add(menuArquivo);
        menuBar.add(menuGeometricas);
        menuBar.add(menuFiltros);
        menuBar.add(menuMorfologia);
        menuBar.add(menuExtracao);
        setJMenuBar(menuBar);
    }

    private void aplicarTranslacao() {

        BufferedImage img = transformedPanel.getImage();

        if (img == null) {
            JOptionPane.showMessageDialog(this, "Abra uma imagem primeiro");
            return;
        }

        try {
            int dx = Integer.parseInt(JOptionPane.showInputDialog("Deslocamento X:"));
            int dy = Integer.parseInt(JOptionPane.showInputDialog("Deslocamento Y:"));

            transformedPanel.setImage(GeometricService.translate(img, dx, dy));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Valor inválido");
        }
    }

    private void validateImage(ImageOperation op) {

        BufferedImage img = transformedPanel.getImage();

        if (img == null) {
            JOptionPane.showMessageDialog(this, "Abra uma imagem primeiro");
            return;
        }
        transformedPanel.setImage(op.apply(img));
    }

    private void addPlaceholder(JMenu menu, String name) {

        JMenuItem item = new JMenuItem(name);

        item.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Aqui será implementado: " + name));

        menu.add(item);
    }

    private void showAbout() {

        JDialog dialog = new JDialog(this, "Sobre", true);
        dialog.setSize(500, 200);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Sistema de Processamento de Imagens");
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel info = new JLabel("<html>" +
                                 "<p>Projeto desenvolvido para a disciplina de Processamento Digital de Imagens</p>" +
                                 "<p>Autor: Loreno Enrique Ribeiro<br><br></p>" +
                                 "<p>Clique no link abaixo para acessar o projeto no Github: </p>" +
                                 "</html>");

        JLabel link = new JLabel("<html><a href=''>https://github.com/Loreno01/sistema-processamento-imagens</a></html>");
        link.setForeground(Color.BLUE);
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));

        link.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                try {
                    java.awt.Desktop.getDesktop().browse(
                            new java.net.URI("https://github.com/Loreno01/sistema-processamento-imagens"));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Não foi possível abrir o link");
                }
            }
        });

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(title);
        content.add(Box.createVerticalStrut(10));
        content.add(info);
        content.add(Box.createVerticalStrut(10));
        content.add(link);

        panel.add(content, BorderLayout.CENTER);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    // Interface
    private interface ImageOperation {
        BufferedImage apply(BufferedImage img);
    }

    public ImagePanel getOriginalPanel() {
        return originalPanel;
    }

    public ImagePanel getTransformedPanel() {
        return transformedPanel;
    }
}