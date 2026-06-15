package simulador;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class GrafoPanel extends JPanel {

    private List<Nodo> nodos = new ArrayList<>();
    private List<Arco> arcos = new ArrayList<>();
    private boolean modoAgregarNodo = true;
    private NodoListener nodoListener;
    private int contadorNodos = 1;
    private int nodoInicialId = -1;

    private Set<String> arcosResaltados = new HashSet<>();
    private Set<Integer> nodosResaltados = new HashSet<>();

    private static final int RADIO = 22;
    private static final Color COLOR_NODO = new Color(37, 99, 235);
    private static final Color COLOR_INICIAL = new Color(22, 163, 74);
    private static final Color COLOR_RUTA = new Color(220, 38, 38);
    private static final Color COLOR_ARCO = new Color(71, 85, 105);
    private static final Color COLOR_GRID = new Color(237, 242, 247);

    public GrafoPanel() {
        setBackground(new Color(252, 253, 255));
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (modoAgregarNodo) {
                    boolean sobreNodo = false;
                    for (Nodo n : nodos) {
                        double dist = Math.hypot(e.getX() - n.x, e.getY() - n.y);
                        if (dist <= RADIO) {
                            sobreNodo = true;
                            break;
                        }
                    }
                    if (!sobreNodo) {
                        nodos.add(new Nodo(contadorNodos++, e.getX(), e.getY()));
                        if (nodoListener != null) nodoListener.onNodosModificados();
                        arcosResaltados.clear();
                        nodosResaltados.clear();
                        repaint();
                    }
                }
            }
        });
    }


    public void setNodoListener(NodoListener listener) {
        this.nodoListener = listener;
    }

    public void setModoAgregarNodo(boolean modo) {
        this.modoAgregarNodo = modo;
        if (modo) {
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        } else {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    public boolean agregarArco(int origen, int destino, int peso) {
        if (origen == destino) return false;
        if (buscarNodo(origen) == null || buscarNodo(destino) == null) return false;
        if (peso < 0) return false;

        for (Arco a : arcos) {
            if (a.origen == origen && a.destino == destino) {
                a.peso = peso;
                arcosResaltados.clear();
                nodosResaltados.clear();
                repaint();
                return true;
            }
        }

        arcos.add(new Arco(origen, destino, peso));
        arcosResaltados.clear();
        nodosResaltados.clear();
        repaint();
        return true;
    }

    public boolean eliminarNodo(int id) {
        boolean removido = nodos.removeIf(n -> n.id == id);
        if (removido) {
            arcos.removeIf(a -> a.origen == id || a.destino == id);
            if (nodoInicialId == id) nodoInicialId = -1;
            arcosResaltados.clear();
            nodosResaltados.clear();
            if (nodoListener != null) nodoListener.onNodosModificados();
            repaint();
        }
        return removido;
    }

    public void limpiar() {
        nodos.clear();
        arcos.clear();
        contadorNodos = 1;
        nodoInicialId = -1;
        arcosResaltados.clear();
        nodosResaltados.clear();
        repaint();
    }

    public Nodo buscarNodo(int id) {
        for (Nodo n : nodos) {
            if (n.id == id) return n;
        }
        return null;
    }

    public List<Nodo> getNodos() {
        return nodos;
    }

    public List<Arco> getArcos() {
        return arcos;
    }

    public void marcarResultado(int nodoInicio, Set<String> arcosRuta, Set<Integer> nodosRuta) {
        this.nodoInicialId = nodoInicio;
        this.arcosResaltados = arcosRuta;
        this.nodosResaltados = nodosRuta;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Dibuja la cuadrícula
        g2.setColor(COLOR_GRID);
        g2.setStroke(new BasicStroke(1));
        int espacioGrid = 28;
        for (int x = 0; x < getWidth(); x += espacioGrid) {
            g2.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += espacioGrid) {
            g2.drawLine(0, y, getWidth(), y);
        }

        // Dibuja arcos
        for (Arco arco : arcos) {
            Nodo n1 = buscarNodo(arco.origen);
            Nodo n2 = buscarNodo(arco.destino);
            if (n1 == null || n2 == null) continue;

            String key = arco.origen + "-" + arco.destino;
            boolean resaltado = arcosResaltados.contains(key);

            dibujarArco(g2, n1, n2, arco.peso, resaltado);
        }

        // Dibuja nodos
        for (Nodo nodo : nodos) {
            boolean esInicio = nodo.id == nodoInicialId;
            boolean esRuta = nodosResaltados.contains(nodo.id);
            dibujarNodo(g2, nodo, esInicio, esRuta);
        }

        // Mensaje inicial
        if (nodos.isEmpty()) {
            g2.setColor(new Color(148, 163, 184));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            FontMetrics fm = g2.getFontMetrics();
            String msg = "Haz clic aquí para agregar nodos";
            int msgX = (getWidth() - fm.stringWidth(msg)) / 2;
            int msgY = getHeight() / 2;
            g2.drawString(msg, msgX, msgY);
        }
    }

    private void dibujarNodo(Graphics2D g2, Nodo nodo, boolean esInicio, boolean esRuta) {
        Color color;
        if (esInicio) {
            color = COLOR_INICIAL;
        } else if (esRuta) {
            color = COLOR_RUTA;
        } else {
            color = COLOR_NODO;
        }

        // Sombra
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillOval(nodo.x - RADIO + 2, nodo.y - RADIO + 4, RADIO * 2, RADIO * 2);

        // Círculo
        g2.setColor(color);
        g2.fillOval(nodo.x - RADIO, nodo.y - RADIO, RADIO * 2, RADIO * 2);

        // Borde blanco
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(nodo.x - RADIO, nodo.y - RADIO, RADIO * 2, RADIO * 2);

        // Texto del ID
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        String label = String.valueOf(nodo.id);
        int tx = nodo.x - fm.stringWidth(label) / 2;
        int ty = nodo.y + fm.getAscent() / 2 - 1;
        g2.drawString(label, tx, ty);
    }

    private void dibujarArco(Graphics2D g2, Nodo n1, Nodo n2, int peso, boolean resaltado) {
        double dx = n2.x - n1.x;
        double dy = n2.y - n1.y;
        double len = Math.hypot(dx, dy);
        if (len == 0) return;

        double ux = dx / len;
        double uy = dy / len;

        double startX = n1.x + ux * RADIO;
        double startY = n1.y + uy * RADIO;
        double endX = n2.x - ux * (RADIO + 10);
        double endY = n2.y - uy * (RADIO + 10);

        Color color = resaltado ? COLOR_RUTA : COLOR_ARCO;
        float grosor = resaltado ? 3.0f : 2.0f;

        g2.setColor(color);
        g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(startX, startY, endX, endY));

        // Flecha
        double arrowLen = 12;
        double arrowAngle = Math.toRadians(25);
        double angle = Math.atan2(endY - startY, endX - startX);

        int[] xFlecha = {
            (int) endX,
            (int) (endX - arrowLen * Math.cos(angle - arrowAngle)),
            (int) (endX - arrowLen * Math.cos(angle + arrowAngle))
        };
        int[] yFlecha = {
            (int) endY,
            (int) (endY - arrowLen * Math.sin(angle - arrowAngle)),
            (int) (endY - arrowLen * Math.sin(angle + arrowAngle))
        };
        g2.fillPolygon(xFlecha, yFlecha, 3);

        // Etiqueta del peso
        double midX = (startX + endX) / 2;
        double midY = (startY + endY) / 2;
        String label = String.valueOf(peso);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int lw = fm.stringWidth(label) + 10;
        int lh = fm.getHeight() + 4;

        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRoundRect((int) midX - lw / 2, (int) midY - lh / 2, lw, lh, 8, 8);
        g2.setColor(new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(1));
        g2.drawRoundRect((int) midX - lw / 2, (int) midY - lh / 2, lw, lh, 8, 8);
        g2.setColor(new Color(15, 23, 42));
        g2.drawString(label, (int) midX - fm.stringWidth(label) / 2, (int) midY + fm.getAscent() / 2 - 1);
    }
}
