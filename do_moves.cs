using System;
using System.IO;

class Program {
    static void Main() {
        var files = new[] {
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

        var baseDir = "src/main/java/view";
        var destDir = Path.Combine(baseDir, "paginas_oficina");

        foreach (var f in files) {
            var src = Path.Combine(baseDir, f);
            if (File.Exists(src)) {
                File.Move(src, Path.Combine(destDir, f));
                Console.WriteLine($"Moved {f}");
            }
        }
        Console.WriteLine("Done!");
    }
}