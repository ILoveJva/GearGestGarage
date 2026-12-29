import shutil
import os

# Files to move to paginas_oficina
oficina_files = [
    "V_Estoque.java",
    "V_OrdemServico.java",
    "V_AberturaOficina.java",
    "V_AprovarOrcamento.java",
    "V_EntradaEstoque.java",
    "V_FiltroServico.java",
    "V_PesquisarGeral.java",
    "V_RelatorioFinanceiro.java",
    "V_Configuracoes.java"
]

base_dir = "src/main/java/view"
dest_dir = os.path.join(base_dir, "paginas_oficina")

for f in oficina_files:
    src = os.path.join(base_dir, f)
    if os.path.exists(src):
        shutil.move(src, dest_dir)
        print(f"Moved {f}")
    else:
        print(f"Not found: {f}")

print("Done!")