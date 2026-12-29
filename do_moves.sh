#!/bin/bash
cd src/main/java/view
for f in V_Estoque.java V_OrdemServico.java V_AberturaOficina.java V_AprovarOrcamento.java V_EntradaEstoque.java V_FiltroServico.java V_PesquisarGeral.java V_RelatorioFinanceiro.java V_Configuracoes.java; do
    if [ -f "$f" ]; then
        mv "$f" paginas_oficina/
        echo "Moved $f"
    fi
done