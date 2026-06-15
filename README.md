# Sistema de Processamento de Imagens

Aplicação desktop em Java com interface Swing para **Processamento Digital de Imagens (PDI)**. Permite aplicar transformações, filtros, operações morfológicas e executar cinco desafios de extração de características sobre imagens.

**Autor:** Loreno Enrique Ribeiro  

---

## Sobre o projeto

Projeto desenvolvido para a disciplina de Processamento Digital de Imagens. A interface exibe a **imagem original** e a **imagem transformada** lado a lado, com operações acessíveis pela barra de menus.

Principais recursos:

- Abrir, salvar e restaurar imagens
- Transformações geométricas (translação, rotação, espelhamento, escala)
- Filtros espaciais (grayscale, threshold, passa-baixa, passa-alta)
- Morfologia matemática (dilatação, erosão, abertura, fechamento, afinamento)
- Cinco desafios de extração de características

---

## Estrutura do projeto

```
sistema-processamento-imagens/
├── src/
│   └── br/com/imageprocessing/
│       ├── Main.java
│       ├── ChallengeTestRunner.java
│       ├── controller/
│       │   └── FileController.java
│       ├── ui/
│       │   ├── MainFrame.java
│       │   └── ImagePanel.java
│       ├── service/
│       │   ├── filters/FilterService.java
│       │   ├── geometric/GeometricService.java
│       │   ├── morphology/MorphologyService.java
│       │   └── features/
│       │       ├── FeatureExtractionService.java
│       │       └── LetterRecognizer.java
│       └── util/
│           └── ImageUtils.java
├── test-images/
│   └── Ultra Hard Testes/
└── out/
```

> A pasta `out/` é gerada na compilação e não precisa ser versionada.

---

## Como executar

- Abra o VS Code
- Abra o projeto na pasta `src/`
- Clique no fonte `main.jqva`
- Execute o projeto clicando no botão `run`

---

### Testes automáticos

Foi realizado a criação de um fonte para a realização de testes automáticos doa desafios, validando o retorno que gerou com o que esperávamos.

Para a execução dos testes, basta executar o fonte `ChallengeTestRunner`, ele processa as imagens em `test-images/` e `Ultra Hard Testes/`.

Como resultado final, é exibido `TODOS OS TESTES OK` ou a quantidade de falhas.

---

## Menus da aplicação

| Menu | Conteúdo |
|------|----------|
| Arquivo | Abrir, salvar, limpar filtros, sobre, sair |
| Transformações Geométricas | Transladar, rotacionar, espelhar, aumentar, diminuir |
| Filtros | Grayscale, threshold, passa-baixa, passa-alta |
| Morfologia Matemática | Dilatação, erosão, abertura, fechamento, afinamento |
| Extração de Características | Cinco desafios (tabela abaixo com descrições) |

---

## Funcionalidades

### Transformações geométricas

| Operação | Descrição |
|----------|-----------|
| Transladar | Desloca a imagem nos eixos X e Y |
| Rotacionar | Rotação de 90° |
| Espelhar | Espelhamento horizontal ou vertical |
| Aumentar / Diminuir | Escala 2x ou 0,5x |

### Filtros

| Categoria | Métodos |
|-----------|---------|
| Básicos | Grayscale, Threshold |
| Passa-baixa | Média, Gaussiano |
| Passa-alta | Roberts, Sobel, Canny |

### Morfologia matemática

| Operação | Descrição |
|----------|-----------|
| Dilatação / Erosão | Expansão ou redução de regiões brancas |
| Abertura / Fechamento | Erosão + dilatação (ou inverso) |
| Afinamento | Stentiford, Zhang-Suen, Holt |

### Desafios de extração de características

| Desafio | Tipo de imagem | Saída esperada |
|---------|----------------|----------------|
| Desafio 1 (Relógio) | Relógio analógico | Hora no formato `HH:MM` |
| Desafio 2 (Formas) | Formas coloridas | Contagem por cor |
| Desafio 3 (Letras) | Letras | Lista de letras reconhecidas |
| Desafio 4 (Placa) | Placa de trânsito | Tipo da placa |
| Desafio 5 (Gráfico) | Gráfico de barras | Maior e menor valor |

---

## Imagens de teste

As imagens ficam em `test-images/` e devem conter no nome o tipo do desafio:

- `Relogio`
- `Formas`
- `Letras`
- `Placa`
- `Grafico`

A subpasta `Ultra Hard Testes/` contém casos adicionais criados por mim, visando um teste ainda mais profundo nas soluções dos desafios, as outras imagens foram disponibilizadas pela professora.

Para testar as seções de transformações geométricas e filtros, use a imagem `Imagem PDI - Lena.png` em `test-images/`.

Para testar a seção de morfologia matemática, use a imagem `Afinamento.png` em `test-images/`.

---
