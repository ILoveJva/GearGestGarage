package view.design;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;

/**
 * Padrão unificado de seleção de arquivos/pastas do GearGestGarage.
 *
 * Mantém a API do JFileChooser (para não quebrar nenhuma tela existente), mas
 * exibe o novo explorador de arquivos estilo Windows 11
 * ({@link ExploradorArquivosDialog}) sempre que um diálogo é aberto — inclusive
 * no "Salvar como" dos exportadores RTF ({@code RtfUtil.salvar}).
 */
public class JFileChooserPadrao extends JFileChooser {

    private static final long serialVersionUID = 1L;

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

    /** Cria o explorador pré-configurado para exportação de RTF (usado por RtfUtil). */
    public static JFileChooserPadrao criarExportadorRTF(String nomeArquivo) {
        JFileChooserPadrao chooser = new JFileChooserPadrao("Documento RTF (Word)", "rtf");
        chooser.setDialogTitle("Salvar documento RTF");
        File documentos = new File(System.getProperty("user.home", "."), "Documentos");
        chooser.setCurrentDirectory(documentos.isDirectory() ? documentos : chooser.getCurrentDirectory());
        chooser.setSelectedFile(new File(nomeArquivo));
        chooser.setAcceptAllFileFilterUsed(false);
        return chooser;
    }

    /** Cria o explorador pré-configurado para seleção de imagens/vídeos. */
    public static JFileChooserPadrao criarSelecionadorMidia() {
        JFileChooserPadrao chooser = new JFileChooserPadrao();
        chooser.setDialogTitle("Selecionar imagem ou vídeo");
        chooser.setFiltro("Imagens e vídeos",
            "jpg", "jpeg", "png", "gif", "bmp", "mp4", "mov", "avi", "mkv", "webm", "wmv");
        return chooser;
    }

    /** Cria o explorador para escolher uma pasta no momento do download. */
    public static JFileChooserPadrao criarSeletorPasta(String titulo, File pastaInicial) {
        JFileChooserPadrao chooser = new JFileChooserPadrao();
        chooser.setDialogTitle(titulo != null ? titulo : "Escolher pasta");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        if (pastaInicial != null && pastaInicial.isDirectory()) {
            chooser.setCurrentDirectory(pastaInicial);
        }
        return chooser;
    }

    /** Cria um explorador genérico com o visual padrão da aplicação. */
    public static JFileChooserPadrao criarPadrao() {
        JFileChooserPadrao chooser = new JFileChooserPadrao();
        chooser.setCurrentDirectory(new File(System.getProperty("user.home", "."), "Documentos"));
        return chooser;
    }

    /** Configura um filtro de arquivo com descrição amigável. */
    public void setFiltro(String descricao, String... extensoes) {
        addChoosableFileFilter(new FileNameExtensionFilter(descricao, extensoes));
        setAcceptAllFileFilterUsed(false);
        FileFilter[] filtros = getChoosableFileFilters();
        if (filtros.length > 0) {
            setFileFilter(filtros[filtros.length - 1]);
        }
    }

    @Override
    public int showOpenDialog(Component parent) {
        return mostrarExplorador(parent, "Abrir", true);
    }

    @Override
    public int showSaveDialog(Component parent) {
        return mostrarExplorador(parent, "Salvar", false);
    }

    @Override
    public int showDialog(Component parent, String approveButtonText) {
        return mostrarExplorador(parent, approveButtonText, false);
    }

    /** Mantido para compatibilidade: o novo explorador já aplica o visual ao abrir. */
    public void aplicarEstilo() {
        // A estilização é feita por ExploradorArquivosDialog no momento da exibição.
    }

    private int mostrarExplorador(Component parent, String textoAprovar, boolean modoAbrir) {
        String titulo = getDialogTitle();
        if (titulo == null || titulo.isBlank() || "Selecionar arquivo".equals(titulo)) {
            if (getFileSelectionMode() == DIRECTORIES_ONLY) {
                titulo = "Escolher pasta";
            } else {
                titulo = modoAbrir ? "Abrir arquivo" : "Salvar como";
            }
        }
        String texto = (textoAprovar == null || textoAprovar.isBlank())
            ? (getFileSelectionMode() == DIRECTORIES_ONLY ? "Escolher pasta" : (modoAbrir ? "Abrir" : "Salvar"))
            : textoAprovar;

        ExploradorArquivosDialog dialog = new ExploradorArquivosDialog(parent, this, titulo, texto, modoAbrir);
        dialog.setVisible(true);
        return dialog.isAprovado() ? APPROVE_OPTION : CANCEL_OPTION;
    }
}
