# Padronização de Componentes Visuais - GearGestGarage

## Visão Geral

Este documento lista todos os componentes visuais em todo o aplicativo que podem ser padronizados/optimizados, separados por tipo. O objetivo é substituir padrões `DefaultTableModel` + `JTable` pelo componente padrão `view.design.Tabela` e simplificar o `Botao.java` Vidro class.

---

## 1. Tabelas - Componentes Padrão `Tabela`

### Concluídos (já usam `view.design.Tabela`):

| Arquivo | Tipo Visual | Status |
|---------|-------------|--------|
| `V_CadastrarDespesa.java` | `Tabela.TipoVisual.SIMPLES` | Convertido ✓ |
| `V_CadastrarOrcamento.java` | `Tabela.TipoVisual.EDICAO` | Convertido ✓ |
| `V_EditarOrcamento.java` | `Tabela.TipoVisual.EDICAO` | Convertido ✓ |
| `V_VisualizarOrcamento.java` | `Tabela.TipoVisual.VISUALIZACAO` | Convertido ✓ (2 erros removidos) |
| `V_Estoque.java` | - | Pendente |
| `V_VisualizarVeiculos.java` (paginas) | - | Pendente |
| `V_VisualizarServicos.java` (paginas) | - | Pendente |
| `V_VisualizarClientes.java` | - | Pendente |
| `V_VisualizarMontadoras.java` | - | Pendente |
| `V_VisualizarPecas.java` | - | Pendente |
| `V_PerfilCliente.java` | - | Pendente |
| `V_Configuracoes.java` | - | Pendente |
| `V_RelatorioFinanceiro.java` | `Tabela.TipoVisual.FINANCEIRA` | Pendente |
| `V_VisualizarOSFiltrado.java` | - | Pendente |

### Pendentes - Necessitam Conversão:

| Arquivo | Tipo Visual Recomendado | Comentário |
|---------|------------------------|------------|
| `V_VisualizarModelos.java` | `Tabela.TipoVisual.VISUALIZACAO` | Usa `DefaultTableModel` em `construir()` |
| `V_VisualizarCatalogoServicos.java` | `Tabela.TipoVisual.VISUALIZACAO` | Usa `DefaultTableModel` em `criarTabelaServicos()` |
| `V_OrdemServico.java` | `Tabela.TipoVisual.EDICAO/VISUALIZACAO` | Múltiplos padrões de tabela |
| `V_CadastrarItemServico.java` | `Tabela.TipoVisual.EDICAO` | Possivelmente tabela de itens |
| `V_AprovarOrcamento.java` | `Tabela.TipoVisual.EDICAO` | Tabela de aprovação |
| `V_VisualizarOSFiltrado.java` | `Tabela.TipoVisual.VISUALIZACAO` | Tabela filtrada |
| `Pnl_SelecaoCliente.java` | `Tabela.TipoVisual.SIMPLES` | Painel de seleção |

---

## 2. Botões - Componente `view.design.Botao`

### Status Atual:

| Arquivo | Classe | Status |
|---------|--------|--------|
| `src/main/java/view/design/Botao.java` | `Vidro` | ✓ Simplificado - efeito vidro de linha única |

### Detalhes do `Botao.java` Vidro:

- **Antes**: Múltiplas camadas de gradiente (fundo, meio, reflexo, destaque)
- **Depois**: Apenas um `RoundRectangle2D` com gradient de vidro simples
- **Cor cores**: `COR_AERO_TOPO_A` → `COR_AERO_TOPO_B` (gradiente simples)
- **Borda**: `BasicStroke(1f)` em `COR_AERO_BORDA`

### Pendentes - Outros Componentes Botão:

Outros componentes de botão espalhados pelas views que poderiam usar o padronizado `Botao.acao()` e `Botao.link()`:

| Tipo | Arquivos Potenciais |
|------|---------------------|
| `GlassButton` / botões vidro | Vários views |
| `Botao` instanciado manualmente | V_Login.java, V_Main.java |
| Links de navegação | V_MenuLateral.java |

---

## 3. Outros Componentes Vidro/Mórfico

### Componentes que já usam o padrão vidro:

| Componente | Classe/Tipo | Arquivos |
|------------|-------------|----------|
| `PainelGradiente` | Gradiente suave com borda | V_VisualizarOrcamento.java, V_CadastrarDespesa.java |
| `PainelStatusVidro` | Banner de status gradient | V_VisualizarOrcamento.java ✓ |
| `CabecalhoTopoVidro` | Cabeçalho Aero no topo | V_VisualizarOrcamento.java ✓ |
| `ScrollBar` | Barra de rolagem estilizada | Aplicada via `ScrollBar.aplicar(scroll)` |

### Componentes ainda não padronizados:

| Componente | Descrição | Arquivos |
|------------|-----------|----------|
| `GlassTextField` | Campo de texto vidro | Não identificado ainda |
| `GlassComboBox` | Combo box vidro | Não identificado ainda |
| `GlassTextArea` | Área de texto vidro | Não identificado ainda |
| `RoundedBorder` | Borda arredondada (radius 6) | view.design.RoundedBorder ✓ |

---

## 4. Resumo por Tipo de Componente

### Tabelas (`Tabela` tipo)

| Tipo Visual | Quantidade | Arquivos Alvo |
|-------------|------------|---------------|
| `SIMPLES` | 1 | V_CadastrarDespesa.java |
| `VISUALIZACAO` | ~8 | V_VisualizarModelos.java, V_VisualizarCatalogoServicos.java, V_VisualizarPecas.java, V_VisualizarMontadoras.java, V_VisualizarClientes.java, V_Estoque.java, V_OrdemServico.java (parcial), V_VisualizarOSFiltrado.java |
| `EDICAO` | ~4 | V_CadastrarOrcamento.java, V_EditarOrcamento.java, V_AprovarOrcamento.java, V_CadastrarItemServico.java |
| `FINANCEIRA` | 1 | V_RelatorioFinanceiro.java |

### Botões (`Botao` tipo)

| Estilo | Status |
|--------|--------|
| `Vidro` (linha única) | ✓ Concluído em Botao.java |
| Personalizados variados | Pendente de padronização |

### Painéis e Labels

| Componente | Status |
|------------|--------|
| `PainelGradiente` | ✓ Usado em múltiplas telas |
| `PainelStatusVidro` | ✓ Concluído |
| `CabecalhoTopoVidro` | ✓ Concluído |
| `CabecalhoVidroClaro` | Legacy - removido de V_VisualizarOrcamento.java |

---

## 5. Padrão de Migração Recomendado

### De (padrão antigo):
```java
DefaultTableModel mdl = new DefaultTableModel(colunas, 0) {
    @Override
    public boolean isCellEditable(int r, int c) { return false; }
};
JTable tbl = new JTable(mdl);
// Manual: setColumnModel, getColumnModel().getColumn(...).setMaxWidth(...)
// Manual renderers: CabecalhoVidroClaro, CelulaBrancaRenderer, etc.
```

### Para (padrão novo):
```java
Tabela tbl = new Tabela(colunas, Tabela.TipoVisual.VISUALIZACAO, 28);
// Adicionar linhas: tbl.adicionarLinha(new Object[]{...})
// Largura de coluna: tbl.setMaxWidthColuna(indice, largura)
// Renderer: já incluso (CabeçalhoVidro internamente)
// Referência JTable: tbl.tabela
// Remover linhas: tbl.removerLinha(linha)
// Limpar: tbl.limpar()
```

---

## 6. Próximos Passos Concretos

### Arquivos para converter (ordem sugerida):

1. **V_VisualizarModelos.java** - Substituir `construir()` por `new Tabela(cols, Tabela.TipoVisual.VISUALIZACAO, 28)`
2. **V_VisualizarCatalogoServicos.java** - Substituir `criarTabelaServicos()` por `new Tabela(cols, Tabela.TipoVisual.VISUALIZACAO, 28)`
3. **V_OrdemServico.java** - Verificar e converter tabelas existentes
4. **V_CadastrarItemServico.java** - Converter tabela de itens para `Tabela.TipoVisual.EDICAO`
5. **V_AprovarOrcamento.java** - Converter tabela de aprovação para `Tabela.TipoVisual.EDICAO`
6. **V_VisualizarPecas.java** - Converter para `Tabela.TipoVisual.VISUALIZACAO`
7. **V_RelatorioFinanceiro.java** - Converter para `Tabela.TipoVisual.FINANCEIRA`

### Verificação pós-conversão:

Após todas as conversões, executar:
```bash
bash build.sh
java -cp "dist/GearGestGarage.jar;dist/libs/mysql-connector-j-9.7.0.jar" view.Main
```

Confirmar:
- Todas as tabelas renderizam com estilo consistente (branco + acento laranja `#FF9900`)
- Tabelas editáveis usam `Tabela.TipoVisual.EDICAO` (`isCellEditable` = true)
- Tabelas de visualização usam `Tabela.TipoVisual.VISUALIZACAO` ou `SIMPLES`
- `Botao.java` Vidro tem efeito de linha única sem arredondamento do meio
- Não há erros de compilação relacionados a `clarear()`/`escurecer()` em classes estáticas internas