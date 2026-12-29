const fs = require('fs');
const path = require('path');

const files = [
    'V_Estoque.java',
    'V_OrdemServico.java',
    'V_AberturaOficina.java',
    'V_AprovarOrcamento.java',
    'V_EntradaEstoque.java',
    'V_FiltroServico.java',
    'V_PesquisarGeral.java',
    'V_RelatorioFinanceiro.java',
    'V_Configuracoes.java'
];

const src = 'src/main/java/view';
const dest = path.join(src, 'paginas_oficina');

files.forEach(f => {
    const srcPath = path.join(src, f);
    const destPath = path.join(dest, f);
    if (fs.existsSync(srcPath)) {
        fs.renameSync(srcPath, destPath);
        console.log(`Moved ${f}`);
    }
});
console.log('Done!');