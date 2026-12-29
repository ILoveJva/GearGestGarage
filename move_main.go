package main

import (
	"fmt"
	"os"
	"path/filepath"
)

func main() {
	files := []string{
		"V_Estoque.java",
		"V_OrdemServico.java",
		"V_AberturaOficina.java",
		"V_AprovarOrcamento.java",
		"V_EntradaEstoque.java",
		"V_FiltroServico.java",
		"V_PesquisarGeral.java",
		"V_RelatorioFinanceiro.java",
		"V_Configuracoes.java",
	}

	src := "src/main/java/view"
	dest := filepath.Join(src, "paginas_oficina")

	for _, f := range files {
		srcPath := filepath.Join(src, f)
		destPath := filepath.Join(dest, f)
		if _, err := os.Stat(srcPath); err == nil {
			if err := os.Rename(srcPath, destPath); err != nil {
				fmt.Printf("Error moving %s: %v\n", f, err)
			} else {
				fmt.Printf("Moved %s\n", f)
			}
		}
	}
	fmt.Println("Done!")
}