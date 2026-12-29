package view.design;

import javax.swing.*;
import java.awt.*;

/**
 * Botão de exportação (relatório/download). Encapsula um JButton com estilo padrão.
 * Usado nas páginas de oficina para acionar exportadores de arquivos RTF.
 */
public class BotaoExportar extends JButton {

    public BotaoExportar(String texto, Icon icone) {
        super(texto, icone);
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        setForeground(Color.WHITE);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        setBackground(Color.decode("#FF9900"));
    }
}