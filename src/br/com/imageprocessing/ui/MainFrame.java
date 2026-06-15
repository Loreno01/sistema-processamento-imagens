package br.com.imageprocessing.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

import javax.swing.*;

import br.com.imageprocessing.controller.FileController;
import br.com.imageprocessing.service.geometric.GeometricService;
import br.com.imageprocessing.service.filters.FilterService;
import br.com.imageprocessing.service.features.FeatureExtractionService;
import br.com.imageprocessing.service.morphology.MorphologyService;

// Interface principal com menus de operação sobre a imagem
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

        // Cabeçalho e rótulos das duas imagens
        JPanel titleImagePanel = new JPanel(new GridLayout(1, 2, 15, 15));
        titleImagePanel.setBackground(new Color(230, 230, 230));
        titleImagePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel originalTitle = new JLabel("Imagem Original", SwingConstants.CENTER);
        originalTitle.setFont(new Font("Arial", Font.BOLD, 14));
        titleImagePanel.add(originalTitle);

        JLabel transformedTitle = new JLabel("Imagem Transformada", SwingConstants.CENTER);
        transformedTitle.setFont(new Font("Arial", Font.BOLD, 14));
        titleImagePanel.add(transformedTitle);

        JPanel imagePanel = new JPanel(new GridLayout(1, 2, 15, 15));
        imagePanel.setBackground(new Color(230, 230, 230));

        imagePanel.add(originalPanel);
        imagePanel.add(transformedPanel);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        center.setBackground(new Color(230, 230, 230));

        center.add(titleImagePanel, BorderLayout.NORTH);
        center.add(imagePanel, BorderLayout.CENTER);

        JButton limparFiltrosBtn = new JButton("Limpar filtros");
        limparFiltrosBtn.setFocusPainted(false);
        limparFiltrosBtn.addActionListener(e -> fileController.resetTransformedImage());

        JPanel footer = new JPanel();
        footer.setBackground(new Color(230, 230, 230));
        footer.add(limparFiltrosBtn);
        center.add(footer, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuArquivo = new JMenu("Arquivo");

        JMenuItem abrir = new JMenuItem("Abrir imagem");
        abrir.addActionListener(e -> fileController.openImage());

        JMenuItem salvar = new JMenuItem("Salvar imagem");
        salvar.addActionListener(e -> fileController.saveImage());

        JMenuItem limparFiltros = new JMenuItem("Limpar filtros");
        limparFiltros.addActionListener(e -> fileController.resetTransformedImage());

        JMenuItem sobre = new JMenuItem("Sobre");
        sobre.addActionListener(e -> showAbout());

        JMenuItem sair = new JMenuItem("Sair");
        sair.addActionListener(e -> System.exit(0));

        menuArquivo.add(abrir);
        menuArquivo.add(salvar);
        menuArquivo.add(limparFiltros);
        menuArquivo.addSeparator();
        menuArquivo.add(sobre);
        menuArquivo.add(sair);

        JMenu menuGeometricas = new JMenu("Transformações Geométricas");

        JMenuItem transladar = new JMenuItem("Transladar");
        transladar.addActionListener(e -> aplicarTranslacao());

        JMenuItem rotacionar = new JMenuItem("Rotacionar");
        rotacionar.addActionListener(e -> validateImage(img -> GeometricService.rotate(img)));

        JMenu submenuEspelhar = new JMenu("Espelhar");
        JMenuItem espelharHorizontal = new JMenuItem("Horizontal");
        espelharHorizontal.addActionListener(e -> validateImage(img -> GeometricService.mirrorHorizontal(img)));
        JMenuItem espelharVertical = new JMenuItem("Vertical");
        espelharVertical.addActionListener(e -> validateImage(img -> GeometricService.mirrorVertical(img)));

        JMenuItem aumentar = new JMenuItem("Aumentar");
        aumentar.addActionListener(e -> validateImage(img -> GeometricService.scaleUp(img)));

        JMenuItem diminuir = new JMenuItem("Diminuir");
        diminuir.addActionListener(e -> validateImage(img -> GeometricService.scaleDown(img)));

        menuGeometricas.add(transladar);
        menuGeometricas.add(rotacionar);
        menuGeometricas.add(submenuEspelhar);
        menuGeometricas.add(aumentar);
        menuGeometricas.add(diminuir);
        submenuEspelhar.add(espelharHorizontal);
        submenuEspelhar.add(espelharVertical);

        JMenu menuFiltros = new JMenu("Filtros");

        JMenuItem grayscale = new JMenuItem("Grayscale");
        grayscale.addActionListener(e -> validateImage(img -> FilterService.grayscale(img)));

        JMenuItem threshold = new JMenuItem("Threshold");
        threshold.addActionListener(e -> validateImage(img -> FilterService.threshold(img)));

        JMenu submenuPassaBaixa = new JMenu("Passa Baixa");
        JMenuItem media = new JMenuItem("Média");
        media.addActionListener(e -> validateImage(img -> FilterService.lowPassMedia(img)));
        JMenuItem gaussiano = new JMenuItem("Gaussiano");
        gaussiano.addActionListener(e -> validateImage(img -> FilterService.lowPassGaussian(img)));

        JMenu submenuPassaAlta = new JMenu("Passa Alta");
        JMenuItem roberts = new JMenuItem("Roberts");
        roberts.addActionListener(e -> validateImage(img -> FilterService.highPassRoberts(img)));
        JMenuItem sobel = new JMenuItem("Sobel");
        sobel.addActionListener(e -> validateImage(img -> FilterService.highPassSobel(img)));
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

        JMenu menuMorfologia = new JMenu("Morfologia Matemática");

        JMenuItem dilatacao = new JMenuItem("Dilatação");
        dilatacao.addActionListener(e -> validateImage(MorphologyService::dilate));

        JMenuItem erosao = new JMenuItem("Erosão");
        erosao.addActionListener(e -> validateImage(MorphologyService::erode));

        JMenuItem abertura = new JMenuItem("Abertura");
        abertura.addActionListener(e -> validateImage(MorphologyService::opening));

        JMenuItem fechamento = new JMenuItem("Fechamento");
        fechamento.addActionListener(e -> validateImage(MorphologyService::closing));

        JMenu submenuAfinamento = new JMenu("Afinamento");

        JMenuItem stentiford = new JMenuItem("Stentiford");
        stentiford.addActionListener(e -> validateImage(MorphologyService::thinStentiford));

        JMenuItem zhangSuen = new JMenuItem("Zhang-Suen");
        zhangSuen.addActionListener(e -> validateImage(MorphologyService::thinZhangSuen));

        JMenuItem holt = new JMenuItem("Holt");
        holt.addActionListener(e -> validateImage(MorphologyService::thinHolt));

        menuMorfologia.add(dilatacao);
        menuMorfologia.add(erosao);
        menuMorfologia.add(abertura);
        menuMorfologia.add(fechamento);
        menuMorfologia.add(submenuAfinamento);
        submenuAfinamento.add(stentiford);
        submenuAfinamento.add(zhangSuen);
        submenuAfinamento.add(holt);

        JMenu menuExtracao = new JMenu("Extração de Características");

        JMenuItem challenge1 = new JMenuItem("Desafio 1 (Relógios)");
        challenge1.addActionListener(e -> validateFeature(img -> FeatureExtractionService.challenge1(img)));

        JMenuItem challenge2 = new JMenuItem("Desafio 2 (Formas)");
        challenge2.addActionListener(e -> validateFeature(img -> FeatureExtractionService.challenge2(img)));

        JMenuItem challenge3 = new JMenuItem("Desafio 3 (Letras)");
        challenge3.addActionListener(e -> validateFeature(img -> FeatureExtractionService.challenge3(img)));

        JMenuItem challenge4 = new JMenuItem("Desafio 4 (Placas)");
        challenge4.addActionListener(e -> validateFeature(img -> FeatureExtractionService.challenge4(img)));

        JMenuItem challenge5 = new JMenuItem("Desafio 5 (Gráficos)");
        challenge5.addActionListener(e -> validateFeature(img -> FeatureExtractionService.challenge5(img)));

        menuExtracao.add(challenge1);
        menuExtracao.add(challenge2);
        menuExtracao.add(challenge3);
        menuExtracao.add(challenge4);
        menuExtracao.add(challenge5);

        menuBar.add(menuArquivo);
        menuBar.add(menuGeometricas);
        menuBar.add(menuFiltros);
        menuBar.add(menuMorfologia);
        menuBar.add(menuExtracao);
        setJMenuBar(menuBar);
    }

    // Pede deslocamento X/Y e aplica translação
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

    private void validateFeature(FeatureOperation op) {
        BufferedImage img = transformedPanel.getImage();

        if (img == null) {
            img = originalPanel.getImage();
        }

        if (img == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Abra uma imagem primeiro");
            return;
        }

        String resultado = op.apply(img);
        JOptionPane.showMessageDialog(this, resultado, "Resultado", JOptionPane.INFORMATION_MESSAGE);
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

        JLabel link = new JLabel(
                "<html><a href=''>https://github.com/Loreno01/sistema-processamento-imagens</a></html>");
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

    private interface ImageOperation {
        BufferedImage apply(BufferedImage img);
    }

    private interface FeatureOperation {
        String apply(BufferedImage img);
    }

    public ImagePanel getOriginalPanel() {
        return originalPanel;
    }

    public ImagePanel getTransformedPanel() {
        return transformedPanel;
    }
}
