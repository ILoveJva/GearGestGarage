package view.design;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.filechooser.FileFilter;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.stream.Stream;

/**
 * Wrapper para JFileChooser com estilo moderno Windows 11.
 * Personaliza a aparência do diálogo de seleção de arquivos/pastas
 * para consistência visual com a paleta Fluent Design da aplicação.
 *
 * Estilo aplicado:
 * - Botões com cantos arredondados (raio 6-12)
 * - Cores na paleta #FF9900 (laranja) e tons neutros
 * - Fundo branco com sombras sutis
 * - Integração visual com o sistema (Windows 11)
 */
public class JFileChooserPadrao extends JFileChooser {

    // Paleta de cores da aplicação
    private static final Color COR_LARANJA = Color.decode("#FF9900");
    private static final Color COR_CINZA_MEDIO = Color.decode("#E8E8E8");
    private static final Color COR_FUNDO = Color.WHITE;
    private static final int RAIO_BOTAO = 6;
    private static final int ALTURA_BOTAO = 32;

    public JFileChooserPadrao() {
        super();
        configurarEstiloPadrao();
    }

    public JFileChooserPadrao(FileNameExtensionFilter filtro) {
        super();
        addChoosableFileFilter(filtro);
        configurarEstiloPadrao();
    }

    public JFileChooserPadrao(String descricao, String... extensoes) {
        super();
        addChoosableFileFilter(new FileNameExtensionFilter(descricao, extensoes));
        configurarEstiloPadrao();
    }

    private void configurarEstiloPadrao() {
        setAcceptAllFileFilterUsed(false);
        setDialogTitle("Selecionar arquivo");
        setMultiSelectionEnabled(false);
    }

    /**
     * Cria um JFileChooser pre-configurado para exportação de RTF.
     * Diretório inicial: Documentos do usuário.
     */
    public static JFileChooserPadrao criarExportadorRTF(String nomeArquivo) {
        JFileChooserPadrao chooser = new JFileChooserPadrao(
            "Documento RTF (Word)", "rtf"
        );
        chooser.setCurrentDirectory(new File(System.getProperty("user.home", "."), "Documentos"));
        chooser.setSelectedFile(new File(nomeArquivo));
        chooser.setAcceptAllFileFilterUsed(false);
        return chooser;
    }

    /**
     * Cria um JFileChooser pre-configurado para mídia (imagens/vídeos).
     */
    public static JFileChooserPadrao criarSelecionadorMidia() {
        JFileChooserPadrao chooser = new JFileChooserPadrao();
        chooser.setFiltro("Imagens e vídeos",
            "jpg", "jpeg", "png", "gif", "bmp", "mp4", "mov", "avi", "mkv", "webm", "wmv"
        );
        return chooser;
    }

    /**
     * Cria um JFileChooser genérico com estilo Windows 11.
     */
    public static JFileChooserPadrao criarPadrao() {
        JFileChooserPadrao chooser = new JFileChooserPadrao();
        chooser.setCurrentDirectory(new File(System.getProperty("user.home", "."), "Documentos"));
        return chooser;
    }

    /**
     * Configura um filtro de arquivo com descrição amigável.
     */
    public void setFiltro(String descricao, String... extensoes) {
        addChoosableFileFilter(new FileNameExtensionFilter(descricao, extensoes));
        setAcceptAllFileFilterUsed(false);
        FileFilter[] filtros = getChoosableFileFilters();
        if (filtros.length > 0) {
            setFileFilter(filtros[filtros.length - 1]);
        }
    }

    /**
     * Aplica customizações visuais estilo Windows 11 à janela do JFileChooser.
     * Deve ser chamado após o JFileChooser ser exibido.
     */
    public void aplicarEstilo() {
        SwingUtilities.invokeLater(() -> {
            Container parent = getTopLevelAncestor();
            if (parent == null) return;

            aplicarEstiloRecursivo(parent);
            personalizeBotoes(parent);
        });
    }

    /**
     * Aplica estilo de fundo branco e fonte Segoe UI recursivamente.
     */
    private void aplicarEstiloRecursivo(Component c) {
        if (c == null) return;

        if (c instanceof Container) {
            Container container = (Container) c;
            c.setBackground(COR_FUNDO);
            c.setFont(new Font("Segoe UI", Font.PLAIN, 13));

            for (Component filho : container.getComponents()) {
                aplicarEstiloRecursivo(filho);
            }
        }

        // Botões com estilo padrão
        if (c instanceof JButton) {
            JButton btn = (JButton) c;
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btn.setBackground(COR_FUNDO);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
        }
    }

    /**
     * Personaliza os botões OK/Cancelar com estilo Windows 11.
     */
    private void personalizeBotoes(Container container) {
        Stream.of(container.getComponents())
            .filter(Container.class::isInstance)
            .map(Container.class::cast)
            .forEach(c -> personalizeBotoesRecursivos(c));
    }

    private void personalizeBotoesRecursivos(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton) {
                JButton btn = (JButton) c;
                String texto = btn.getText();
                if (texto != null && (texto.toUpperCase().contains("OK"))) {
                    personalizeBotaoOk(btn);
                } else if (texto != null && (texto.toUpperCase().contains("CANCELAR") || texto.toUpperCase().contains("CANCEL"))) {
                    personalizeBotaoCancelar(btn);
                }
            }
            if (c instanceof Container) {
                personalizeBotoesRecursivos((Container) c);
            }
        }
    }

    /**
     * Personaliza o botão OK com cor laranja e borda arredondada.
     */
    private void personalizeBotaoOk(JButton btn) {
        btn.setBackground(COR_LARANJA);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Adicionar borda arredondada com efeito hover
        btn.setBorder(new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COR_LARANJA);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, width - 2, height - 2, RAIO_BOTAO, RAIO_BOTAO));
            }
        });
    }

    /**
     * Personaliza o botão Cancelar com estilo neutro.
     */
    private void personalizeBotaoCancelar(JButton btn) {
        btn.setBackground(COR_FUNDO);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COR_CINZA_MEDIO, 1),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}