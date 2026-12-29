package view;

import view.design.JFileChooserPadrao;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;

/**
 * Recuperação do helper original de seleção de pastas/arquivos de download
 * (estilo Windows Explorer), agora unificado no novo explorador de arquivos
 * {@link view.design.ExploradorArquivosDialog} através de
 * {@link JFileChooserPadrao}.
 *
 * Mantém os métodos públicos usados anteriormente pelos exportadores para que
 * qualquer chamada antiga continue abrindo a janela nova e padronizada.
 */
public final class ChooserEstilizado {

    private ChooserEstilizado() {}

    /** Cria o explorador para seleção de arquivos. */
    public static JFileChooser criarSelecaoArquivos(String titulo, FileNameExtensionFilter filtro) {
        JFileChooserPadrao chooser = new JFileChooserPadrao();
        chooser.setDialogTitle(titulo != null ? titulo : "Selecionar arquivo");
        if (filtro != null) chooser.setFileFilter(filtro);
        return chooser;
    }

    /** Cria o explorador para seleção de pasta (visual de download do Windows). */
    public static JFileChooser criarSelecaoPasta(String titulo) {
        return JFileChooserPadrao.criarSeletorPasta(titulo, null);
    }

    /** Cria o explorador "Salvar como" com nome sugerido e filtro de extensão. */
    public static JFileChooser criarSalvarComo(String titulo, String nomeSugerido, FileNameExtensionFilter filtro) {
        JFileChooserPadrao chooser = new JFileChooserPadrao();
        chooser.setDialogTitle(titulo != null ? titulo : "Salvar como");
        if (nomeSugerido != null) chooser.setSelectedFile(new File(nomeSugerido));
        if (filtro != null) chooser.setFileFilter(filtro);
        return chooser;
    }

    /** Exibe o diálogo de download (arquivo ou pasta) usando o explorador novo. */
    public static int mostrarDialogoDownload(JFileChooser chooser, Component pai, boolean ehPasta) {
        if (ehPasta) {
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            chooser.setAcceptAllFileFilterUsed(false);
        }
        return chooser.showDialog(pai, ehPasta ? "Escolher Pasta" : "Escolher Arquivo");
    }
}
