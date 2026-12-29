package view;

import controller.OficinaController;
import model.Oficina;
import view.design.CachePaginas;
import view.paginas.V_PaginaInicial;
import view.paginas.V_VisualizarServicos;

import javax.swing.*;
import java.awt.*;

/**
 * Tela Principal do Sistema (Template Estrutural - JFrame).
 * Controla e faz a ponte de navegação dinâmica entre as telas do sistema.
 * Mantém a V_PaginaInicial pré-carregada (speculative loading / prefetch) como
 * base da árvore de navegação, para que voltar à home seja sempre instantâneo,
 * enquanto as demais telas são carregadas sob demanda.
 */
public class V_Main extends JFrame {

    private JPanel pnl_Main;
    private V_MenuLateral pnl_MenuLateral;
    private JPanel pnl_ConteudoDinamico;

    // Referência do Controller que gerencia as regras e o Model
    private OficinaController controller;

    // --- CACHE V_PAGINA INICIAL (base da árvore de navegação) ---
    // Instância única criada na abertura do sistema e reutilizada em todos os
    // retornos à home; os dados dinâmicos da oficina são atualizados ao voltar.
    private V_PaginaInicial paginaInicialCache = null;

    // --- PRÉ-CARREGAMENTO DAS PÁGINAS ALCANÇÁVEIS (1º nível da árvore) ---
    // Montadas aos poucos em segundo plano, após a home aparecer, para não
    // pesar na abertura nem recriar telas a cada clique.
    private final CachePaginas cachePaginas = new CachePaginas();

    /**
     * Construtor modificado para receber o Controller do sistema.
     */
    public V_Main(OficinaController controller) {
        this.controller = controller;

        setTitle("Sistema de Gerenciamento - Gear Gest Garage");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        layoutComponents();

        // Pré-carrega a Página Inicial como base da árvore de navegação
        usarCachePaginaInicial();

        // Pré-carrega progressivamente as demais páginas alcançáveis pela home e menu
        precarregarPaginasAlcancaveis();
    }

    /**
     * Agenda o pré-carregamento (speculative loading) de todas as páginas do
     * primeiro nível da árvore de navegação da oficina. A execução é escalonada
     * pela EDT para manter a abertura leve e a interface responsiva.
     */
    private void precarregarPaginasAlcancaveis() {
        cachePaginas.agendar(V_Configuracoes.class, () -> new V_Configuracoes(controller));
        cachePaginas.agendar(V_Estoque.class, () -> new V_Estoque(controller));
        cachePaginas.agendar(V_VisualizarServicos.class, () -> new V_VisualizarServicos(controller));
        cachePaginas.agendar(V_AprovarOrcamento.class, () -> new V_AprovarOrcamento(controller));
        cachePaginas.agendar(V_VisualizarClientes.class, () -> new V_VisualizarClientes(controller));
        cachePaginas.agendar(V_VisualizarVeiculos.class, () -> new V_VisualizarVeiculos(controller));
        cachePaginas.agendar(V_VisualizarCatalogoServicos.class, () -> new V_VisualizarCatalogoServicos(controller));
        cachePaginas.agendar(V_VisualizarModelos.class, () -> new V_VisualizarModelos(controller));
        cachePaginas.agendar(V_VisualizarMontadoras.class, () -> new V_VisualizarMontadoras(controller));
        cachePaginas.agendar(V_VisualizarPecas.class, () -> new V_VisualizarPecas(controller));
        cachePaginas.agendar(V_VisualizarOSFiltrado.class.getName() + "|null",
                () -> new V_VisualizarOSFiltrado(controller, null));
        cachePaginas.iniciar();
    }

    private void initComponents() {
        pnl_Main = new JPanel(new BorderLayout());

        // Passa o controller adiante para que o menu possa injetá-lo nas próximas telas
        pnl_MenuLateral = new V_MenuLateral(this.controller);

        pnl_ConteudoDinamico = new JPanel(new BorderLayout());
        pnl_ConteudoDinamico.setBackground(Color.WHITE);
    }

    private void layoutComponents() {
        pnl_Main.add(pnl_MenuLateral, BorderLayout.WEST);
        pnl_Main.add(pnl_ConteudoDinamico, BorderLayout.CENTER);
        add(pnl_Main);
    }

    /**
     * Injeta dinamicamente os JPanels no espaço central da tela.
     * Intercepta se a página que está a entrar é a listagem de veículos para injetar o link de detalhes.
     * Gerencia o cache de V_PaginaInicial para reutilizar a instância pré-carregada.
     */
    public void atualizarConteudo(JPanel pnl_NovaPagina) {
        // --- GERENCIAMENTO DE CACHE V_PAGINA INICIAL ---
        // Qualquer caminho de volta à home reutiliza a instância pré-carregada,
        // evitando recriar o dashboard, calendário e estatísticas a cada navegação.
        if (ehPaginaInicial(pnl_NovaPagina) && paginaInicialCache != null) {
            pnl_ConteudoDinamico.removeAll();
            pnl_ConteudoDinamico.add(paginaInicialCache, BorderLayout.CENTER);
            pnl_ConteudoDinamico.revalidate();
            pnl_ConteudoDinamico.repaint();
            return;
        }

        // Reaproveita a instância pré-carregada quando existir, atualizando seus dados.
        JPanel pagina = cachePaginas.resolver(pnl_NovaPagina);

        // CORREÇÃO CRÍTICA: Se a tela que está a ser aberta for a listagem de veículos,
        // configuramos o evento de "link" para a tela de detalhes avançados antes de exibi-la.
        if (pagina instanceof V_VisualizarVeiculos) {
            V_VisualizarVeiculos telaLista = (V_VisualizarVeiculos) pagina;

            telaLista.setAcaoAbrirDetalhes((Long idVeiculo) -> {
                // Quando disparar o duplo clique na tabela, criamos a tela de detalhes
                // Passamos o controller, o ID selecionado e a ação de "Voltar"
                V_DetalhesVeiculo telaDetalhes = new V_DetalhesVeiculo(this.controller, idVeiculo, () -> {
                    // Ação do botão voltar: reabre a listagem de veículos recarregando os dados atualizados
                    V_VisualizarVeiculos novaLista = new V_VisualizarVeiculos(this.controller);
                    atualizarConteudo(novaLista);
                });

                // Transiciona fisicamente o painel central para a tela de detalhes
                atualizarConteudo(telaDetalhes);
            });
        }

        // Fluxo padrão de substituição de componentes na interface Swing
        pnl_ConteudoDinamico.removeAll();
        pnl_ConteudoDinamico.add(pagina, BorderLayout.CENTER);
        pnl_ConteudoDinamico.revalidate();
        pnl_ConteudoDinamico.repaint();
    }

    private boolean ehPaginaInicial(JPanel painel) {
        return painel instanceof V_PaginaInicial
            || "V_PaginaInicial".equals(painel.getClass().getSimpleName());
    }

    /**
     * Exibe a Página Inicial pré-carregada (cache), atualizando apenas os dados
     * dinâmicos da oficina (nome, CNPJ, especialidade) a partir do controller.
     * Chamado pelo menu lateral e por todos os botões "Voltar" da árvore.
     */
    public void usarCachePaginaInicial() {
        if (paginaInicialCache == null) {
            paginaInicialCache = new V_PaginaInicial(this.controller);
        }
        if (paginaInicialCache != null && controller != null) {
            Oficina oficina = controller.getOficina();
            paginaInicialCache.atualizarDadosDaOficina(oficina);
        }
        atualizarConteudo(paginaInicialCache);
    }
}