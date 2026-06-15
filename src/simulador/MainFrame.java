package simulador;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class MainFrame extends JFrame {

    private GrafoPanel grafoPanel;

    // Campos del panel lateral
    private JTextField txtOrigen;
    private JTextField txtDestino;
    private JTextField txtPeso;
    private JTextField txtEliminar;
    private JComboBox<String> comboNodoInicial;
    private JTextArea areaResultados;
    private JLabel lblEstado;

    // Colores
    private static final Color COLOR_BG = new Color(245, 247, 251);
    private static final Color COLOR_SURFACE = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(226, 232, 240);
    private static final Color COLOR_PRIMARY = new Color(91, 75, 219);
    private static final Color COLOR_DANGER = new Color(178, 59, 59);
    private static final Color COLOR_SUCCESS = new Color(31, 157, 85);
    private static final Color COLOR_TEXT = new Color(15, 23, 42);
    private static final Color COLOR_MUTED = new Color(100, 116, 139);

    public MainFrame() {
        setTitle("Simulador Dijkstra — Matemática Discreta");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);

        initUI();
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));

        // Barra superior
        add(crearTopBar(), BorderLayout.NORTH);

        // Panel principal (canvas + sidebar)
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, crearCanvasPanel(), crearSidebar());
        split.setDividerSize(1);
        split.setDividerLocation(900);
        split.setResizeWeight(1.0);
        split.setBorder(null);
        split.setBackground(COLOR_BG);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(COLOR_BG);
        center.setBorder(new EmptyBorder(16, 16, 16, 16));
        center.add(split, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // Barra de estado
        add(crearStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel crearTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(COLOR_SURFACE);
        top.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, COLOR_BORDER),
            new EmptyBorder(16, 24, 16, 24)
        ));

        JLabel titulo = new JLabel("Simulador Dijkstra");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(COLOR_TEXT);

        JLabel subtitulo = new JLabel("Programación IV · Guía No. 10 — Ruta más corta en un grafo");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(COLOR_MUTED);

        JPanel textos = new JPanel();
        textos.setBackground(COLOR_SURFACE);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(4));
        textos.add(subtitulo);

        top.add(textos, BorderLayout.WEST);
        return top;
    }

    private JPanel crearCanvasPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(COLOR_SURFACE);
        wrapper.setBorder(new CompoundBorder(
            new LineBorder(COLOR_BORDER, 1, true),
            new EmptyBorder(0, 0, 0, 0)
        ));

        grafoPanel = new GrafoPanel();
        grafoPanel.setNodoListener(() -> actualizarComboNodos());
        wrapper.add(grafoPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private JScrollPane crearSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(COLOR_BG);
        sidebar.setBorder(new EmptyBorder(0, 16, 0, 0));

        // --- Modo ---
        sidebar.add(crearCard("Modo selección", crearPanelModo()));
        sidebar.add(Box.createVerticalStrut(12));

        // --- Nodo ---
        sidebar.add(crearCard("Nodo", crearPanelNodo()));
        sidebar.add(Box.createVerticalStrut(12));

        // --- Arco ---
        sidebar.add(crearCard("Agregar arco", crearPanelArco()));
        sidebar.add(Box.createVerticalStrut(12));

        // --- Dijkstra ---
        sidebar.add(crearCard("Dijkstra", crearPanelDijkstra()));
        sidebar.add(Box.createVerticalStrut(12));

        // --- Resultados ---
        sidebar.add(crearCard("Resultados", crearPanelResultados()));
        sidebar.add(Box.createVerticalStrut(12));

        // --- Limpiar ---
        JButton btnLimpiar = crearBoton("Limpiar todo el grafo", new Color(100, 116, 139));
        btnLimpiar.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de que deseas borrar todo el grafo?",
                "Confirmar limpieza", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                grafoPanel.limpiar();
                comboNodoInicial.removeAllItems();
                areaResultados.setText("Grafo limpiado. Agrega nuevos nodos y arcos.");
                setEstado("Grafo borrado.");
            }
        });
        btnLimpiar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        sidebar.add(btnLimpiar);
        sidebar.add(Box.createVerticalStrut(16));

        JScrollPane scroll = new JScrollPane(sidebar);
        scroll.setPreferredSize(new Dimension(340, 0));
        scroll.setBorder(null);
        scroll.setBackground(COLOR_BG);
        scroll.getViewport().setBackground(COLOR_BG);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private JPanel crearPanelModo() {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.setOpaque(false);

        JButton btnNodo = crearBoton("Modo Nodo", COLOR_PRIMARY);
        JButton btnArco = new JButton("Modo Arco");
        btnArco.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnArco.setForeground(COLOR_PRIMARY);
        btnArco.setBackground(new Color(238, 242, 255));
        btnArco.setBorder(new CompoundBorder(
            new LineBorder(new Color(219, 227, 255), 1, true),
            new EmptyBorder(10, 0, 10, 0)
        ));
        btnArco.setFocusPainted(false);
        btnArco.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnNodo.addActionListener(e -> {
            grafoPanel.setModoAgregarNodo(true);
            setEstado("Modo: agregar nodo. Haz clic en el lienzo.");
        });
        btnArco.addActionListener(e -> {
            grafoPanel.setModoAgregarNodo(false);
            setEstado("Modo: agregar arco. Usa el formulario de abajo.");
        });

        p.add(btnNodo);
        p.add(btnArco);

        JLabel hint = new JLabel("<html><font color='#64748b' size='2'>En modo Nodo, haz clic en el lienzo para crear vértices.</font></html>");
        hint.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(p, BorderLayout.NORTH);
        wrapper.add(hint, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel crearPanelNodo() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);

        JPanel fields = new JPanel(new BorderLayout(0, 6));
        fields.setOpaque(false);
        fields.add(new JLabel("ID del nodo a eliminar:"), BorderLayout.NORTH);
        txtEliminar = crearTextField("Ej: 3");
        fields.add(txtEliminar, BorderLayout.CENTER);

        JButton btnEliminar = crearBoton("Eliminar Nodo", COLOR_DANGER);
        btnEliminar.addActionListener(e -> accionEliminarNodo());
        btnEliminar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        p.add(fields, BorderLayout.CENTER);
        p.add(btnEliminar, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearPanelArco() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0;

        txtOrigen = crearTextField("1");
        txtDestino = crearTextField("2");
        txtPeso = crearTextField("6");

        gbc.gridy = 0; p.add(etiqueta("Nodo origen"), gbc);
        gbc.gridy = 1; p.add(txtOrigen, gbc);
        gbc.gridy = 2; p.add(etiqueta("Nodo destino"), gbc);
        gbc.gridy = 3; p.add(txtDestino, gbc);
        gbc.gridy = 4; p.add(etiqueta("Peso (≥ 0)"), gbc);
        gbc.gridy = 5; p.add(txtPeso, gbc);

        JButton btnAgregar = crearBoton("Agregar Arco", COLOR_PRIMARY);
        btnAgregar.addActionListener(e -> accionAgregarArco());
        gbc.gridy = 6;
        gbc.insets = new Insets(10, 0, 0, 0);
        p.add(btnAgregar, gbc);

        return p;
    }

    private JPanel crearPanelDijkstra() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0;

        comboNodoInicial = new JComboBox<>();
        comboNodoInicial.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboNodoInicial.setBackground(Color.WHITE);

        gbc.gridy = 0; p.add(etiqueta("Nodo inicial"), gbc);
        gbc.gridy = 1; p.add(comboNodoInicial, gbc);

        JButton btnCalcular = crearBoton("Calcular Dijkstra", COLOR_SUCCESS);
        btnCalcular.addActionListener(e -> accionCalcularDijkstra());
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 0, 0, 0);
        p.add(btnCalcular, gbc);

        return p;
    }

    private JPanel crearPanelResultados() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        areaResultados = new JTextArea("Aún no se ha ejecutado el algoritmo.\n\nAgrega nodos y arcos, luego presiona «Calcular Dijkstra».");
        areaResultados.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        areaResultados.setEditable(false);
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);
        areaResultados.setBackground(new Color(248, 250, 252));
        areaResultados.setForeground(COLOR_TEXT);
        areaResultados.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(areaResultados);
        scroll.setPreferredSize(new Dimension(0, 200));
        scroll.setBorder(new LineBorder(COLOR_BORDER, 1, true));

        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(COLOR_SURFACE);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, COLOR_BORDER),
            new EmptyBorder(8, 24, 8, 24)
        ));

        lblEstado = new JLabel("Modo actual: agregar nodo. Haz clic en el lienzo para crear vértices.");
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEstado.setForeground(COLOR_MUTED);
        bar.add(lblEstado, BorderLayout.WEST);

        JLabel leyenda = new JLabel("● Nodo normal   ● Nodo inicial   ● Camino mínimo");
        leyenda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        leyenda.setForeground(COLOR_MUTED);
        bar.add(leyenda, BorderLayout.EAST);

        return bar;
    }

    // -------------------------------------------------------
    // Acciones
    // -------------------------------------------------------

    private void accionEliminarNodo() {
        String texto = txtEliminar.getText().trim();
        if (texto.isEmpty()) {
            mostrarError("Ingresa el ID del nodo a eliminar.");
            return;
        }
        int id;
        try {
            id = Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            mostrarError("El ID debe ser un número entero.");
            return;
        }
        boolean ok = grafoPanel.eliminarNodo(id);
        if (ok) {
            actualizarComboNodos();
            areaResultados.setText("Nodo " + id + " eliminado. Ejecuta Dijkstra nuevamente si es necesario.");
            setEstado("Nodo " + id + " eliminado correctamente.");
            txtEliminar.setText("");
        } else {
            mostrarError("El nodo " + id + " no existe en el grafo.");
        }
    }

    private void accionAgregarArco() {
        int origen, destino, peso;
        try {
            origen = Integer.parseInt(txtOrigen.getText().trim());
            destino = Integer.parseInt(txtDestino.getText().trim());
            peso = Integer.parseInt(txtPeso.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarError("Origen, destino y peso deben ser números enteros válidos.");
            return;
        }

        if (peso < 0) {
            mostrarError("El peso no puede ser negativo. Dijkstra requiere pesos ≥ 0.");
            return;
        }

        if (origen == destino) {
            mostrarError("El origen y el destino no pueden ser el mismo nodo.");
            return;
        }

        boolean ok = grafoPanel.agregarArco(origen, destino, peso);
        if (ok) {
            setEstado("Arco " + origen + " → " + destino + " agregado con peso " + peso + ".");
        } else {
            mostrarError("Uno o ambos nodos no existen. Primero crea los nodos en el lienzo.");
        }
    }

    private void accionCalcularDijkstra() {
        Object sel = comboNodoInicial.getSelectedItem();
        if (sel == null || sel.toString().isEmpty()) {
            mostrarError("Selecciona el nodo inicial.");
            return;
        }

        int inicioId = Integer.parseInt(sel.toString());
        List<Nodo> nodos = grafoPanel.getNodos();
        List<Arco> arcos = grafoPanel.getArcos();

        if (nodos.size() < 2) {
            mostrarError("Necesitas al menos 2 nodos en el grafo.");
            return;
        }

        Map<Integer, Integer> distancias = DijkstraService.calcular(nodos, arcos, inicioId);
        Map<Integer, Integer> previos = DijkstraService.calcularPrevios(nodos, arcos, inicioId);

        // Construir resultado visual
        Set<String> arcosRuta = new HashSet<>();
        Set<Integer> nodosRuta = new HashSet<>();
        nodosRuta.add(inicioId);

        StringBuilder sb = new StringBuilder();
        sb.append("Resultados desde el nodo ").append(inicioId).append(":\n");
        sb.append("─".repeat(34)).append("\n");

        List<Nodo> ordenados = new ArrayList<>(nodos);
        ordenados.sort(Comparator.comparingInt(n -> n.id));

        for (Nodo n : ordenados) {
            int dist = distancias.getOrDefault(n.id, Integer.MAX_VALUE);
            if (n.id == inicioId) {
                sb.append("Nodo ").append(n.id).append(" (inicio): distancia = 0\n");
                continue;
            }
            if (dist == Integer.MAX_VALUE) {
                sb.append("Nodo ").append(n.id).append(": sin camino alcanzable\n");
            } else {
                List<Integer> ruta = DijkstraService.reconstruirRuta(previos, n.id);
                sb.append("Nodo ").append(n.id)
                  .append(": distancia = ").append(dist)
                  .append(" | ruta: ").append(formatearRuta(ruta)).append("\n");

                for (int i = 0; i < ruta.size() - 1; i++) {
                    arcosRuta.add(ruta.get(i) + "-" + ruta.get(i + 1));
                    nodosRuta.add(ruta.get(i + 1));
                }
            }
        }

        areaResultados.setText(sb.toString());
        areaResultados.setCaretPosition(0);
        grafoPanel.marcarResultado(inicioId, arcosRuta, nodosRuta);
        setEstado("Dijkstra ejecutado desde el nodo " + inicioId + ". Rutas mínimas calculadas.");
    }

    // -------------------------------------------------------
    // Utilitarios
    // -------------------------------------------------------

    public void actualizarComboNodos() {
        Object seleccionado = comboNodoInicial.getSelectedItem();
        comboNodoInicial.removeAllItems();
        List<Nodo> nodos = grafoPanel.getNodos();
        nodos.stream()
            .sorted(Comparator.comparingInt(n -> n.id))
            .forEach(n -> comboNodoInicial.addItem(String.valueOf(n.id)));
        if (seleccionado != null) {
            comboNodoInicial.setSelectedItem(seleccionado);
        }
    }

    private String formatearRuta(List<Integer> ruta) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ruta.size(); i++) {
            if (i > 0) sb.append(" → ");
            sb.append(ruta.get(i));
        }
        return sb.toString();
    }

    private void setEstado(String msg) {
        lblEstado.setText(msg);
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JLabel etiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    private JTextField crearTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(new CompoundBorder(
            new LineBorder(COLOR_BORDER, 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));
        tf.setForeground(COLOR_TEXT);
        tf.setBackground(Color.WHITE);
        tf.setPreferredSize(new Dimension(0, 40));
        return tf;
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 14, 12, 14));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.darker());
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });
        return btn;
    }

    private JPanel crearCard(String titulo, JPanel contenido) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(COLOR_SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(COLOR_BORDER, 1, true),
            new EmptyBorder(14, 14, 14, 14)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitulo.setForeground(COLOR_TEXT);
        lblTitulo.setBorder(new EmptyBorder(0, 0, 10, 0));

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(contenido, BorderLayout.CENTER);
        return card;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Usar Look and Feel por defecto si falla
        }
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
        });
    }
}
