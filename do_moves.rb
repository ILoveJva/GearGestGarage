#!/usr/bin/env ruby
require 'fileutils'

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

base_dir = "src/main/java/view"
dest_dir = File.join(base_dir, "paginas_oficina")

files.each do |f|
  src = File.join(base_dir, f)
  if File.exist?(src)
    FileUtils.move(src, dest_dir)
    puts "Moved #{f}"
  end
end
puts "Done!"