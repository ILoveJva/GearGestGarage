package view.design;

import javax.swing.*;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.function.Supplier;

/**
 * Cache de páginas pré-carregadas (speculative loading / prefetch) da árvore de navegação.
 *
 * <p>As páginas do primeiro nível são construídas aos poucos, uma por tick de um
 * {@link javax.swing.Timer}, somente depois de a tela inicial já estar visível.
 * Assim a abertura do programa não fica pesada e a navegação para essas telas
 * passa a ser instantânea. Ao reutilizar uma instância em cache, seus dados são
 * atualizados via {@link PaginaCacheavel#atualizarDados()}.</p>
 */
public class CachePaginas {

    private final Map<Object, JPanel> instancias = new HashMap<>();
    private final Queue<Runnable> fila = new ArrayDeque<>();
    private Timer timer;

    /** Agenda a pré-construção de uma página sob a chave informada. */
    public synchronized void agendar(Object chave, Supplier<? extends JPanel> fabrica) {
        if (instancias.containsKey(chave)) return;
        // Evita agendar a mesma chave duas vezes.
        for (Runnable r : fila) {
            if (r instanceof Tarefa && ((Tarefa) r).chave.equals(chave)) return;
        }
        fila.add(new Tarefa(chave, fabrica));
    }

    /** Inicia o pré-carregamento em segundo plano (uma página a cada 40 ms na EDT). */
    public synchronized void iniciar() {
        if (timer != null) return;
        timer = new Timer(40, e -> processarUm());
        timer.setInitialDelay(120);
        timer.start();
    }

    private void processarUm() {
        Tarefa tarefa;
        synchronized (this) {
            tarefa = (Tarefa) fila.poll();
            if (tarefa == null) {
                timer.stop();
                timer = null;
                return;
            }
        }
        try {
            JPanel pagina = tarefa.fabrica.get();
            synchronized (this) {
                instancias.put(tarefa.chave, pagina);
            }
        } catch (Exception ignorado) {
            // Se uma página não puder ser pré-carregada, ela será criada sob demanda.
        }
    }

    /**
     * Substitui um painel recém-instanciado pela versão em cache (atualizando os dados),
     * se já estiver pré-carregada. Sempre chamado na EDT.
     */
    public JPanel resolver(JPanel painel) {
        if (painel == null) return null;
        Object chave = painel instanceof PaginaCacheavel
                ? ((PaginaCacheavel) painel).chaveCache()
                : painel.getClass();
        JPanel cached;
        synchronized (this) {
            cached = instancias.get(chave);
        }
        if (cached == null || cached == painel) return painel;
        if (cached instanceof PaginaCacheavel) {
            ((PaginaCacheavel) cached).atualizarDados();
        }
        return cached;
    }

    /** Libera todas as páginas em cache e cancela o pré-carregamento pendente. */
    public synchronized void limpar() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        fila.clear();
        instancias.clear();
    }

    private static final class Tarefa implements Runnable {
        final Object chave;
        final Supplier<? extends JPanel> fabrica;

        Tarefa(Object chave, Supplier<? extends JPanel> fabrica) {
            this.chave = chave;
            this.fabrica = fabrica;
        }

        @Override public void run() {
            fabrica.get();
        }
    }
}
