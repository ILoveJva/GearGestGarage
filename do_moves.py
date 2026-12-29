#!/usr/bin/env python3
import os
import shutil

os.chdir(r"C:\Users\Flavia Almeida\Desktop\GearGestGarage\src\main\java\view")

files = [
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

for f in files:
    if os.path.exists(f):
        shutil.move(f, os.path.join("paginas_oficina", f))
        print(f"Moved {f}")

print("Done!")