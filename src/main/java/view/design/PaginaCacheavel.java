package view.design;

/**
 * Contrato para páginas mantidas em cache pela árvore de navegação.
 * Antes de reexibir uma instância pré-carregada, o cache chama
 * {@link #atualizarDados()} para evitar dados antigos na tela.
 */
public interface PaginaCacheavel {

    /** Recarrega os dados (ou reconstrói o conteúdo) do painel antes de mostrá-lo. */
    void atualizarDados();

    /**
     * Chave que identifica a variante da página no cache.
     * Por padrão usa a própria classe; páginas com modos ou filtros distintos devem sobrescrever.
     */
    default Object chaveCache() {
        return getClass();
    }
}
