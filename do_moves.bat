@echo off
cd /d "C:\Users\Flavia Almeida\Desktop\GearGestGarage\src\main\java\view"

for %%f in (
    V_Estoque.java
    V_OrdemServico.java
    V_AberturaOficina.java
    V_AprovarOrcamento.java
    V_EntradaEstoque.java
    V_FiltroServico.java
    V_PesquisarGeral.java
    V_RelatorioFinanceiro.java
    V_Configuracoes.java
) do (
    if exist "%%f" (
        move "%%f" "paginas_oficina\"
        echo Moved %%f
    )
)
echo Done!