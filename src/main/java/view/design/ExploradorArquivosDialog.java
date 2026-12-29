package view.design;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileSystemView;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Explorador de arquivos do GearGestGarage — janela própria para escolher a pasta
 * e o nome do arquivo no momento do download/exportação (.rtf), inspirada no
 * Explorador de Arquivos do Windows 11 e na paleta da aplicação
 * (fundo branco, acento laranja #FF9900, Segoe UI e bordas arredondadas).
 *
 * Substitui o JFileChooser padrão usado anteriormente pelos exportadores,
 * unificando todas as telas de download em um único diálogo.
 */
final class ExploradorArquivosDialog extends JDialog {

    private static final Color COR_DESTAQUE = Color.decode("#FF9900");
    private static final Color COR_DESTAQUE_SUAVE = Color.decode("#FFF3E0");
    private static final Color COR_BORDA = Color.decode("#D8D8D8");
    private static final Color COR_FUNDO = Color.WHITE;
    private static final Color COR_FUNDO_SUAVE = Color.decode("#F7F7F7");
    private static final Color COR_HOVER = Color.decode("#F0F0F0");
    private static final Color COR_TEXTO = Color.decode("#1F1F1F");
    private static final Color COR_TEXTO_SUAVE = Color.decode("#6B6B6B");
    private static final Font FONTE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONTE_NEGRITO = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 15);
    private static final SimpleDateFormat DATA_FORMATO = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    private final JFileChooserPadrao chooser;
    private final FileSystemView fsv = FileSystemView.getFileSystemView();
    private final Map<String, Icon> cacheIcones = new HashMap<>();
    private final List<File> itensVisiveis = new ArrayList<>();
    private final Deque<File> passado = new ArrayDeque<>();
    private final Deque<File> futuro = new ArrayDeque<>();
    private final List<JButton> botoesNavegacao = new ArrayList<>();
    private final FileFilter[] filtros;

    private final boolean modoPasta;
    private final boolean modoAbrir;
    private final String textoAprovar;

    private File diretorioAtual;
    private File arquivoSelecionado;
    private boolean aprovado;
    private FileFilter filtroAtivo;
    private String extensaoPadrao;
    private boolean visaoGrade = false;

    private JPanel painelBreadcrumb;
    private JButton btnVoltar;
    private JButton btnAvancar;
    private JButton btnSubir;
    private JTextField campoPesquisa;
    private JTextField campoNome;
    private JComboBox<String> comboTipos;
    private JLabel lblContador;
    private JTable tabela;
    private JList<File> listaGrade;
    private JPanel painelLista;
    private CardLayout cartoesLista;
    private JButton btnAprovar;

    ExploradorArquivosDialog(Component pai, JFileChooserPadrao chooser,
                             String titulo, String textoAprovar, boolean modoAbrir) {
        super(janelaDe(pai), titulo, ModalityType.APPLICATION_MODAL);
        this.chooser = chooser;
        this.modoPasta = chooser.getFileSelectionMode() == JFileChooser.DIRECTORIES_ONLY;
        this.modoAbrir = modoAbrir;
        this.textoAprovar = textoAprovar;
        this.filtros = chooser.getChoosableFileFilters();

        File inicial = chooser.getCurrentDirectory();
        if (inicial == null || !inicial.isDirectory()) {
            inicial = new File(System.getProperty("user.home", "."));
        }
        this.diretorioAtual = inicial;
        this.arquivoSelecionado = chooser.getSelectedFile();
        this.filtroAtivo = chooser.getFileFilter();
        this.extensaoPadrao = descobrirExtensao(filtroAtivo);

        montarInterface(titulo);
        String nomeInicial = arquivoSelecionado != null ? arquivoSelecionado.getName() : "";
        if (modoPasta && arquivoSelecionado != null && arquivoSelecionado.isDirectory()) {
            diretorioAtual = arquivoSelecionado;
            nomeInicial = arquivoSelecionado.getName();
        }
        atualizarNavegacao();
        atualizarLista();
        campoNome.setText(nomeInicial);

        setSize(980, 620);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(janelaDe(pai));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        instalarAtalhos();
    }

    private static Window janelaDe(Component c) {
        return c == null ? null : SwingUtilities.getWindowAncestor(c);
    }

    boolean isAprovado() {
        return aprovado;
    }

    // -------------------------------------------------------------------------
    // Interface
    // -------------------------------------------------------------------------

    private void montarInterface(String titulo) {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COR_FUNDO);
        raiz.setBorder(new BordaArredondada(0));

        raiz.add(montarCabecalho(titulo), BorderLayout.NORTH);

        JSplitPane divisao = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, montarBarraLateral(), montarAreaArquivos());
        divisao.setDividerLocation(205);
        divisao.setDividerSize(1);
        divisao.setBorder(null);
        divisao.setBackground(COR_FUNDO);
        divisao.setResizeWeight(0);
        raiz.add(divisao, BorderLayout.CENTER);

        raiz.add(montarRodape(), BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JPanel montarCabecalho(String titulo) {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(COR_FUNDO);
        cabecalho.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COR_BORDA));

        JPanel faixaTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        faixaTitulo.setBackground(COR_FUNDO);
        JLabel iconeApp = new JLabel(iconePasta(24), SwingConstants.CENTER);
        iconeApp.setPreferredSize(new Dimension(28, 28));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FONTE_TITULO);
        lblTitulo.setForeground(COR_TEXTO);
        faixaTitulo.add(iconeApp);
        faixaTitulo.add(lblTitulo);
        cabecalho.add(faixaTitulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setBackground(COR_FUNDO);
        barra.setBorder(BorderFactory.createEmptyBorder(2, 12, 10, 12));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        botoes.setBackground(COR_FUNDO);
        btnVoltar = botaoFerramenta(setaIcone(true), "Voltar", this::voltar);
        btnAvancar = botaoFerramenta(setaIcone(false), "Avançar", this::avancar);
        btnSubir = botaoFerramenta(setaCimaIcone(), "Pasta acima", this::subir);
        BotaoPlano btnNovaPasta = botaoFerramenta(maisIcone(), "Nova pasta", this::criarNovaPasta);
        botoes.add(btnVoltar);
        botoes.add(btnAvancar);
        botoes.add(btnSubir);
        botoes.add(btnNovaPasta);
        barra.add(botoes, BorderLayout.WEST);

        painelBreadcrumb = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        painelBreadcrumb.setBackground(COR_FUNDO);
        JScrollPane scrollEndereco = new JScrollPane(painelBreadcrumb);
        scrollEndereco.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollEndereco.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollEndereco.setBorder(new BordaArredondada(6));
        scrollEndereco.setBackground(COR_FUNDO);
        scrollEndereco.setPreferredSize(new Dimension(250, 34));
        barra.add(scrollEndereco, BorderLayout.CENTER);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        direita.setBackground(COR_FUNDO);
        campoPesquisa = new JTextField(16) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    g.setColor(COR_TEXTO_SUAVE);
                    g.setFont(FONTE);
                    g.drawString("Pesquisar nesta pasta", 8, getHeight() / 2 + 4);
                }
            }
        };
        campoPesquisa.setFont(FONTE);
        campoPesquisa.setForeground(COR_TEXTO);
        campoPesquisa.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        campoPesquisa.setPreferredSize(new Dimension(160, 26));
        campoPesquisa.setOpaque(false);
        campoPesquisa.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { atualizarLista(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { atualizarLista(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { atualizarLista(); }
        });
        JPanel caixaBusca = new JPanel(new BorderLayout(4, 0));
        caixaBusca.setBackground(COR_FUNDO);
        caixaBusca.setBorder(new BordaArredondada(6));
        caixaBusca.setPreferredSize(new Dimension(190, 34));
        caixaBusca.add(new JLabel(lupaIcone()), BorderLayout.WEST);
        caixaBusca.add(campoPesquisa, BorderLayout.CENTER);
        direita.add(caixaBusca);
        botaoFerramentaAlternavel(direita, listaIcone(), "Detalhes", false, () -> alternarVisao(false));
        botaoFerramentaAlternavel(direita, gradeIcone(), "Ícones", true, () -> alternarVisao(true));
        barra.add(direita, BorderLayout.EAST);

        cabecalho.add(barra, BorderLayout.SOUTH);
        return cabecalho;
    }

    private JPanel montarBarraLateral() {
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(COR_FUNDO_SUAVE);
        lateral.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COR_BORDA));

        JPanel conteudo = new JPanel();
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setBackground(COR_FUNDO_SUAVE);
        conteudo.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        adicionarRotulo(conteudo, "ACESSO RÁPIDO");
        String home = System.getProperty("user.home", ".");
        adicionarLocal(conteudo, "Downloads", new File(home, "Downloads"));
        adicionarLocal(conteudo, "Documentos", fsv.getDefaultDirectory());
        adicionarLocal(conteudo, "Área de Trabalho", new File(home, "Desktop"));
        adicionarLocal(conteudo, "Imagens", new File(home, "Pictures"));
        adicionarLocal(conteudo, "Músicas", new File(home, "Music"));
        adicionarLocal(conteudo, "Vídeos", new File(home, "Videos"));

        adicionarRotulo(conteudo, "ESTE COMPUTADOR");
        for (File raiz : File.listRoots()) {
            String nome = fsv.getSystemDisplayName(raiz);
            if (nome == null || nome.isBlank()) nome = raiz.getAbsolutePath();
            adicionarLocal(conteudo, nome, raiz);
        }

        lateral.add(conteudo, BorderLayout.CENTER);
        return lateral;
    }

    private void adicionarRotulo(JPanel painel, String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(new Font("Segoe UI", Font.BOLD, 10));
        rotulo.setForeground(COR_TEXTO_SUAVE);
        rotulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        rotulo.setBorder(BorderFactory.createEmptyBorder(10, 8, 6, 8));
        painel.add(rotulo);
    }

    private void adicionarLocal(JPanel painel, String nome, File pasta) {
        if (pasta == null || !pasta.exists()) return;
        ItemNavegacao item = new ItemNavegacao(nome, iconePara(pasta, 20), pasta);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        painel.add(item);
        botoesNavegacao.add(item);
    }

    private JPanel montarAreaArquivos() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(COR_FUNDO);
        area.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        cartoesLista = new CardLayout();
        painelLista = new JPanel(cartoesLista);
        painelLista.setBackground(COR_FUNDO);

        DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Nome", "Data de modificação", "Tipo", "Tamanho"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setRowHeight(34);
        tabela.setShowGrid(false);
        tabela.setFillsViewportHeight(true);
        tabela.setIntercellSpacing(new Dimension(0, 0));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFont(FONTE);
        tabela.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(COR_FUNDO_SUAVE);
        tabela.getTableHeader().setForeground(COR_TEXTO_SUAVE);
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabela.getColumnModel().getColumn(0).setPreferredWidth(330);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(90);
        for (int i = 0; i < 4; i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(new CelulaRenderer());
        }
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selecionarLinha(tabela.getSelectedRow());
        });
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) abrirItemSelecionado();
            }
        });

        listaGrade = new JList<>();
        listaGrade.setCellRenderer(new GradeRenderer());
        listaGrade.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaGrade.setBackground(COR_FUNDO);
        listaGrade.setFont(FONTE);
        listaGrade.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selecionarLinha(listaGrade.getSelectedIndex());
        });
        listaGrade.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) abrirItemSelecionado();
            }
        });

        painelLista.add(new JScrollPane(tabela), "detalhes");
        painelLista.add(new JScrollPane(listaGrade), "grade");
        area.add(painelLista, BorderLayout.CENTER);
        return area;
    }

    private JPanel montarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(COR_FUNDO_SUAVE);
        rodape.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COR_BORDA),
            BorderFactory.createEmptyBorder(12, 16, 14, 16)));

        GridBagLayout gbl = new GridBagLayout();
        JPanel campos = new JPanel(gbl);
        campos.setBackground(COR_FUNDO_SUAVE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(0, 0, 8, 8);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0; g.fill = GridBagConstraints.NONE;
        campos.add(rotulo(!modoPasta ? "Nome do arquivo:" : "Pasta selecionada:"), g);

        campoNome = new JTextField();
        campoNome.setFont(FONTE);
        campoNome.setBorder(new BordaArredondada(6));
        campoNome.setBackground(COR_FUNDO);
        campoNome.setPreferredSize(new Dimension(0, 34));
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        campos.add(campoNome, g);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setBackground(COR_FUNDO_SUAVE);
        btnAprovar = botaoDestaque(textoAprovar != null ? textoAprovar : (modoPasta ? "Escolher pasta" : "Salvar"));
        BotaoPlano btnCancelar = botaoSecundario("Cancelar");
        btnCancelar.addActionListener(e -> cancelar());
        acoes.add(btnAprovar);
        acoes.add(btnCancelar);
        g.gridx = 2; g.weightx = 0; g.fill = GridBagConstraints.NONE;
        campos.add(acoes, g);

        g.gridx = 0; g.gridy = 1; g.fill = GridBagConstraints.NONE; g.insets = new Insets(0, 0, 0, 8);
        if (!modoPasta && !modoAbrir) {
            campos.add(rotulo("Salvar como tipo:"), g);
            comboTipos = new JComboBox<>();
            comboTipos.setFont(FONTE);
            comboTipos.setBackground(COR_FUNDO);
            comboTipos.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    setFont(FONTE);
                    setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                    return this;
                }
            });
            montarComboTipos();
            g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL;
            campos.add(comboTipos, g);
            lblContador = new JLabel();
            lblContador.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblContador.setForeground(COR_TEXTO_SUAVE);
            lblContador.setHorizontalAlignment(SwingConstants.RIGHT);
            g.gridx = 2; g.fill = GridBagConstraints.NONE;
            campos.add(lblContador, g);
        } else if (modoAbrir && filtros.length > 0) {
            campos.add(rotulo("Arquivos do tipo:"), g);
            comboTipos = new JComboBox<>();
            comboTipos.setFont(FONTE);
            for (FileFilter f : filtros) comboTipos.addItem(f.getDescription());
            comboTipos.setSelectedItem(filtroAtivo != null ? filtroAtivo.getDescription() : filtros[0].getDescription());
            comboTipos.addActionListener(e -> selecionarFiltroPorDescricao((String) comboTipos.getSelectedItem()));
            g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL;
            campos.add(comboTipos, g);
        }

        rodape.add(campos, BorderLayout.CENTER);
        return rodape;
    }

    private JLabel rotulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONTE_NEGRITO);
        lbl.setForeground(COR_TEXTO);
        return lbl;
    }

    private void montarComboTipos() {
        Set<String> descricoes = new java.util.LinkedHashSet<>();
        for (FileFilter filtro : filtros) {
            descricoes.add(filtro.getDescription());
        }
        String todos = "Todos os arquivos (*.*)";
        if (!modoAbrir) descricoes.add(todos);
        for (String d : descricoes) comboTipos.addItem(d);
        String atual = filtroAtivo != null ? filtroAtivo.getDescription() : todos;
        if (!descricoes.contains(atual)) atual = descricoes.isEmpty() ? todos : descricoes.iterator().next();
        comboTipos.setSelectedItem(atual);
        comboTipos.addActionListener(e -> selecionarFiltroPorDescricao((String) comboTipos.getSelectedItem()));
    }

    private void selecionarFiltroPorDescricao(String descricao) {
        if (descricao == null) return;
        if (descricao.startsWith("Todos os arquivos")) {
            filtroAtivo = null;
            extensaoPadrao = null;
        } else {
            for (FileFilter f : filtros) {
                if (descricao.equals(f.getDescription())) {
                    filtroAtivo = f;
                    extensaoPadrao = descobrirExtensao(f);
                    break;
                }
            }
        }
        atualizarLista();
    }

    // -------------------------------------------------------------------------
    // Navegação e listagem
    // -------------------------------------------------------------------------

    private void atualizarNavegacao() {
        btnVoltar.setEnabled(!passado.isEmpty());
        btnAvancar.setEnabled(!futuro.isEmpty());
        btnSubir.setEnabled(diretorioAtual.getParentFile() != null);

        painelBreadcrumb.removeAll();
        List<File> caminho = new ArrayList<>();
        for (File atual = diretorioAtual; atual != null; atual = atual.getParentFile()) {
            caminho.add(0, atual);
        }
        for (int i = 0; i < caminho.size(); i++) {
            final File destino = caminho.get(i);
            String nome = i == 0 && destino.getParentFile() == null
                ? rotuloRaiz(destino)
                : destino.getName();
            BotaoPlano btn = new BotaoPlano(nome);
            btn.setFont(i == caminho.size() - 1 ? FONTE_NEGRITO : FONTE);
            btn.setForeground(i == caminho.size() - 1 ? COR_TEXTO : COR_TEXTO_SUAVE);
            btn.addActionListener(e -> abrirPasta(destino));
            painelBreadcrumb.add(btn);
            if (i < caminho.size() - 1) {
                JLabel sep = new JLabel("›");
                sep.setForeground(COR_TEXTO_SUAVE);
                sep.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
                painelBreadcrumb.add(sep);
            }
        }
        painelBreadcrumb.revalidate();
        painelBreadcrumb.repaint();

        for (JButton b : botoesNavegacao) {
            if (b instanceof ItemNavegacao item) {
                item.setSelecionado(item.getPasta().equals(diretorioAtual));
            }
        }
    }

    private String rotuloRaiz(File raiz) {
        String nome = fsv.getSystemDisplayName(raiz);
        return (nome == null || nome.isBlank()) ? raiz.getAbsolutePath() : nome;
    }

    private void abrirPasta(File pasta) {
        if (pasta == null || !pasta.isDirectory()) return;
        if (pasta.equals(diretorioAtual)) return;
        passado.addLast(diretorioAtual);
        futuro.clear();
        diretorioAtual = pasta;
        campoPesquisa.setText("");
        campoNome.setText("");
        arquivoSelecionado = null;
        atualizarNavegacao();
        atualizarLista();
    }

    private void voltar() {
        if (passado.isEmpty()) return;
        futuro.addLast(diretorioAtual);
        diretorioAtual = passado.removeLast();
        campoNome.setText("");
        arquivoSelecionado = null;
        atualizarNavegacao();
        atualizarLista();
    }

    private void avancar() {
        if (futuro.isEmpty()) return;
        passado.addLast(diretorioAtual);
        diretorioAtual = futuro.removeLast();
        campoNome.setText("");
        arquivoSelecionado = null;
        atualizarNavegacao();
        atualizarLista();
    }

    private void subir() {
        File pai = diretorioAtual.getParentFile();
        if (pai != null) abrirPasta(pai);
    }

    private void alternarVisao(boolean grade) {
        this.visaoGrade = grade;
        cartoesLista.show(painelLista, grade ? "grade" : "detalhes");
    }

    private void criarNovaPasta() {
        String nome = JOptionPane.showInputDialog(this, "Nome da nova pasta:", "Nova pasta", JOptionPane.PLAIN_MESSAGE);
        if (nome == null || nome.isBlank()) return;
        File nova = new File(diretorioAtual, nome.trim().replaceAll("[\\\\/:*?\"<>|]", "_"));
        if (nova.exists() || !nova.mkdirs()) {
            JOptionPane.showMessageDialog(this, "Não foi possível criar a pasta \"" + nova.getName() + "\".",
                "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        abrirPasta(nova);
    }

    private void atualizarLista() {
        itensVisiveis.clear();
        File[] filhos = diretorioAtual.listFiles();
        String busca = campoPesquisa != null ? campoPesquisa.getText().trim().toLowerCase(Locale.ROOT) : "";

        if (filhos != null) {
            for (File f : filhos) {
                if (f.isHidden() && f.getName().startsWith(".")) continue;
                if (!busca.isEmpty() && !f.getName().toLowerCase(Locale.ROOT).contains(busca)) continue;
                if (f.isDirectory()) {
                    itensVisiveis.add(f);
                } else if (!modoPasta && (filtroAtivo == null || filtroAtivo.accept(f))) {
                    itensVisiveis.add(f);
                }
            }
        }
        itensVisiveis.sort(Comparator
            .comparing((File f) -> !f.isDirectory())
            .thenComparing(f -> f.getName().toLowerCase(Locale.ROOT)));

        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        modelo.setRowCount(0);
        for (File f : itensVisiveis) {
            modelo.addRow(new Object[]{f,
                DATA_FORMATO.format(new Date(f.lastModified())),
                tipoArquivo(f),
                f.isDirectory() ? "" : tamanhoArquivo(f)});
        }
        listaGrade.setListData(itensVisiveis.toArray(new File[0]));
        if (lblContador != null) {
            lblContador.setText(itensVisiveis.size() + (itensVisiveis.size() == 1 ? " item" : " itens"));
        }
    }

    private void selecionarLinha(int linha) {
        if (linha < 0 || linha >= itensVisiveis.size()) return;
        arquivoSelecionado = itensVisiveis.get(linha);
        if (!modoPasta && !modoAbrir) {
            campoNome.setText(arquivoSelecionado.getName());
        }
    }

    private void abrirItemSelecionado() {
        File f = arquivoSelecionado;
        if (f == null) return;
        if (f.isDirectory()) {
            abrirPasta(f);
        } else if (!modoPasta) {
            campoNome.setText(f.getName());
            if (modoAbrir) confirmar();
        }
    }

    private String tipoArquivo(File f) {
        if (f.isDirectory()) return "Pasta de arquivos";
        String nome = f.getName().toLowerCase(Locale.ROOT);
        int ponto = nome.lastIndexOf('.');
        if (ponto < 0) return "Arquivo";
        String ext = nome.substring(ponto + 1);
        if ("rtf".equals(ext)) return "Documento RTF (Word)";
        if ("jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "gif".equals(ext) || "bmp".equals(ext))
            return "Imagem " + ext.toUpperCase(Locale.ROOT);
        return ext.toUpperCase(Locale.ROOT) + " (arquivo)";
    }

    private String tamanhoArquivo(File f) {
        long bytes = f.length();
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    // -------------------------------------------------------------------------
    // Confirmação
    // -------------------------------------------------------------------------

    private void confirmar() {
        if (aprovado || !isShowing()) return;
        String digitado = campoNome.getText().trim();
        if (modoPasta) {
            File pasta;
            if (!digitado.isEmpty()) {
                pasta = resolver(digitado);
                if (!pasta.isDirectory()) {
                    aviso("Selecione uma pasta válida: " + pasta.getName());
                    return;
                }
            } else {
                pasta = (arquivoSelecionado != null && arquivoSelecionado.isDirectory())
                    ? arquivoSelecionado : diretorioAtual;
            }
            chooser.setCurrentDirectory(pasta.getParentFile() != null ? pasta.getParentFile() : pasta);
            chooser.setSelectedFile(pasta);
            aprovado = true;
            dispose();
            return;
        }

        if (digitado.isEmpty()) {
            campoNome.requestFocusInWindow();
            return;
        }
        File destino = resolver(digitado);
        if (destino.isDirectory()) {
            abrirPasta(destino);
            return;
        }
        if (extensaoPadrao != null && !destino.getName().toLowerCase(Locale.ROOT).endsWith("." + extensaoPadrao)) {
            destino = new File(destino.getParentFile(), destino.getName() + "." + extensaoPadrao);
        }
        if (destino.exists()) {
            int resp = JOptionPane.showConfirmDialog(this,
                "O arquivo \"" + destino.getName() + "\" já existe. Deseja substituí-lo?",
                "Confirmar substituição", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (resp != JOptionPane.YES_OPTION) return;
        }
        File pai = destino.getParentFile();
        chooser.setCurrentDirectory(pai != null && pai.isDirectory() ? pai : diretorioAtual);
        chooser.setSelectedFile(destino);
        aprovado = true;
        dispose();
    }

    private void cancelar() {
        if (!isShowing()) return;
        aprovado = false;
        dispose();
    }

    private File resolver(String texto) {
        File f = new File(texto);
        return f.isAbsolute() ? f : new File(diretorioAtual, texto);
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private static String descobrirExtensao(FileFilter filtro) {
        if (filtro instanceof javax.swing.filechooser.FileNameExtensionFilter ext) {
            String[] extensoes = ext.getExtensions();
            return extensoes.length > 0 ? extensoes[0].toLowerCase(Locale.ROOT) : null;
        }
        return null;
    }

    private void instalarAtalhos() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelarExplorador");
        getRootPane().getActionMap().put("cancelarExplorador", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelar();
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "confirmarExplorador");
        getRootPane().getActionMap().put("confirmarExplorador", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Component foco = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (foco == campoPesquisa) {
                    atualizarLista();
                    campoNome.requestFocusInWindow();
                    return;
                }
                confirmar();
            }
        });
        btnAprovar.addActionListener(e -> confirmar());
    }

    // -------------------------------------------------------------------------
    // Ícones e renderizadores
    // -------------------------------------------------------------------------

    private Icon iconePara(File f, int tamanho) {
        String chave = f.getAbsolutePath() + "_" + tamanho + "_" + f.isDirectory();
        if (cacheIcones.containsKey(chave)) return cacheIcones.get(chave);
        Icon base = fsv.getSystemIcon(f);
        Icon resultado = base;
        if (base instanceof ImageIcon imagem) {
            resultado = new ImageIcon(imagem.getImage().getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH));
        }
        cacheIcones.put(chave, resultado);
        return resultado;
    }

    private Icon iconePasta(int tamanho) {
        return iconePara(fsv.getDefaultDirectory() != null
            ? fsv.getDefaultDirectory() : new File(System.getProperty("user.home", ".")), tamanho);
    }

    private final class CelulaRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setFont(FONTE);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 6));
            if (value instanceof File f) {
                if (column == 0) {
                    setText(f.getName());
                    setIcon(iconePara(f, 20));
                } else {
                    setIcon(null);
                }
            }
            setForeground(isSelected ? COR_TEXTO : COR_TEXTO);
            setBackground(isSelected ? COR_DESTAQUE_SUAVE
                : (row % 2 == 0 ? COR_FUNDO : COR_FUNDO_SUAVE));
            return this;
        }
    }

    private final class GradeRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, false);
            setFont(FONTE);
            if (value instanceof File f) {
                setText("<html><body style='width: 96px; text-align: center;'>" + f.getName() + "</body></html>");
                setIcon(iconePara(f, 34));
                setHorizontalAlignment(SwingConstants.CENTER);
                setVerticalTextPosition(SwingConstants.BOTTOM);
                setHorizontalTextPosition(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 6));
            }
            setBackground(isSelected ? COR_DESTAQUE_SUAVE : COR_FUNDO);
            setForeground(COR_TEXTO);
            return this;
        }
    }

    // -------------------------------------------------------------------------
    // Componentes auxiliares
    // -------------------------------------------------------------------------

    private static final class BordaArredondada extends AbstractBorder {
        private final int raio;

        BordaArredondada(int raio) {
            this.raio = raio;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COR_BORDA);
                g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, width - 1, height - 1, raio, raio));
            } finally {
                g2.dispose();
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 8, 4, 8);
        }
    }

    private static class BotaoPlano extends JButton {
        BotaoPlano(String texto) {
            super(texto);
            setFont(FONTE);
            setForeground(COR_TEXTO);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        }
    }

    private final class BotaoFerramenta extends BotaoPlano {
        private boolean sobre = false;

        BotaoFerramenta(Icon icone, String dica, Runnable acao) {
            super("");
            setIcon(icone);
            setToolTipText(dica);
            setPreferredSize(new Dimension(34, 34));
            setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            addActionListener(e -> acao.run());
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sobre = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sobre = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (sobre && isEnabled()) {
                    g2.setColor(COR_HOVER);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private final class ItemNavegacao extends BotaoPlano {
        private final File pasta;
        private boolean selecionado;
        private boolean sobre;

        ItemNavegacao(String texto, Icon icone, File pasta) {
            super(texto);
            this.pasta = pasta;
            setIcon(icone);
            setHorizontalAlignment(SwingConstants.LEFT);
            setToolTipText(pasta.getAbsolutePath());
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 8));
            addActionListener(e -> abrirPasta(pasta));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sobre = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sobre = false; repaint(); }
            });
        }

        File getPasta() {
            return pasta;
        }

        void setSelecionado(boolean selecionado) {
            this.selecionado = selecionado;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (selecionado) {
                    g2.setColor(COR_DESTAQUE_SUAVE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(COR_DESTAQUE);
                    g2.fillRoundRect(0, 4, 4, getHeight() - 8, 2, 2);
                } else if (sobre) {
                    g2.setColor(COR_HOVER);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private BotaoPlano botaoFerramenta(Icon icone, String dica, Runnable acao) {
        return new BotaoFerramenta(icone, dica, acao);
    }

    private void botaoFerramentaAlternavel(JPanel painel, Icon icone, String dica,
                                           boolean ativo, Runnable acao) {
        JButton btn = botaoFerramenta(icone, dica, acao);
        if (ativo) {
            btn.setOpaque(true);
            btn.setBackground(COR_DESTAQUE_SUAVE);
        }
        painel.add(btn);
    }

    private JButton botaoDestaque(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FONTE_NEGRITO);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(118, 34));
        btn.setBorder(new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(COR_DESTAQUE);
                    g2.fillRoundRect(x, y, width, height, 8, 8);
                } finally {
                    g2.dispose();
                }
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(0, 12, 0, 12);
            }
        });
        return btn;
    }

    private BotaoPlano botaoSecundario(String texto) {
        BotaoPlano btn = new BotaoPlano(texto);
        btn.setPreferredSize(new Dimension(96, 34));
        btn.setOpaque(true);
        btn.setBackground(COR_FUNDO);
        btn.setBorder(new BordaArredondada(6));
        return btn;
    }

    // Ícones vetoriais leves para a barra de ferramentas (sem dependências externas)
    private static Icon setaIcone(boolean esquerda) {
        return desenho((g, s) -> {
            g.setColor(COR_TEXTO);
            int meio = s / 2;
            int ponta = esquerda ? 6 : s - 6;
            int cauda = esquerda ? s - 7 : 7;
            g.drawLine(ponta, meio, cauda, meio);
            g.drawLine(ponta, meio, ponta + (esquerda ? 5 : -5), meio - 5);
            g.drawLine(ponta, meio, ponta + (esquerda ? 5 : -5), meio + 5);
        });
    }

    private static Icon setaCimaIcone() {
        return desenho((g, s) -> {
            g.setColor(COR_TEXTO);
            g.drawLine(s / 2, 5, s / 2, s - 5);
            g.drawLine(s / 2, 5, s / 2 - 5, 10);
            g.drawLine(s / 2, 5, s / 2 + 5, 10);
        });
    }

    private static Icon maisIcone() {
        return desenho((g, s) -> {
            g.setColor(COR_TEXTO);
            g.drawRect(3, 6, s - 6, s - 9);
            g.drawLine(3, 9, s - 3, 9);
            g.drawLine(s / 2, 12, s / 2, s - 5);
            g.drawLine(6, (12 + s - 5) / 2, s - 6, (12 + s - 5) / 2);
        });
    }

    private static Icon lupaIcone() {
        return desenho((g, s) -> {
            g.setColor(COR_TEXTO);
            int d = s - 9;
            g.drawOval(3, 3, d, d);
            g.drawLine(3 + d - 2, 3 + d - 2, s - 3, s - 3);
        });
    }

    private static Icon listaIcone() {
        return desenho((g, s) -> {
            g.setColor(COR_TEXTO);
            for (int y = 5; y < s - 4; y += 5) {
                g.fillRoundRect(3, y, s - 6, 3, 1, 1);
            }
        });
    }

    private static Icon gradeIcone() {
        return desenho((g, s) -> {
            g.setColor(COR_TEXTO);
            int m = (s - 9) / 2;
            for (int x : new int[]{3, s - 3 - m}) {
                for (int y : new int[]{4, s - 4 - m}) {
                    g.fillRoundRect(x, y, m, m, 1, 1);
                }
            }
        });
    }

    @FunctionalInterface
    private interface Pintor {
        void pintar(Graphics2D g, int s);
    }

    private static Icon desenho(Pintor pintor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.translate(x, y);
                    pintor.pintar(g2, getIconWidth());
                } finally {
                    g2.dispose();
                }
            }

            @Override public int getIconWidth() { return 18; }
            @Override public int getIconHeight() { return 18; }
        };
    }
}
