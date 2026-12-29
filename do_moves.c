#include <stdio.h>
#include <stdlib.h>
#include <string.h>

int main() {
    const char *files[] = {
        "V_Estoque.java",
        "V_OrdemServico.java",
        "V_AberturaOficina.java",
        "V_AprovarOrcamento.java",
        "V_EntradaEstoque.java",
        "V_FiltroServico.java",
        "V_PesquisarGeral.java",
        "V_RelatorioFinanceiro.java",
        "V_Configuracoes.java"
    };
    int n = 9;

    for (int i = 0; i < n; i++) {
        char cmd[512];
        snprintf(cmd, sizeof(cmd),
            "cmd /c \"move /Y \"src\\main\\java\\view\\%s\" \"src\\main\\java\\view\\paginas_oficina\\\"\"",
            files[i]);
        int ret = system(cmd);
        if (ret == 0) {
            printf("Moved %s\n", files[i]);
        }
    }
    printf("Done!\n");
    return 0;
}