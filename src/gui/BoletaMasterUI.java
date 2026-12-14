package gui;

import Cliente.Administrador;
import Cliente.Cliente;
import Cliente.Organizador;
import eventos.Evento;
import manager.BoletaMasterSystem;
import marketPlace.ContraOferta;
import marketPlace.EstadoContraOferta;
import marketPlace.OfertaMarketPlace;
import tiquetes.DatosImpresion;
import tiquetes.Tiquete;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Entrada principal de la interfaz gráfica Swing para BoletaMaster.
 */
public class BoletaMasterUI extends JPanel {

    private final BoletaMasterSystem sistema;
    private final CardLayout cards;
    private final JPanel cardPanel;

    public BoletaMasterUI(BoletaMasterSystem sistema) {
        super(new BorderLayout());
        this.sistema = Objects.requireNonNull(sistema, "sistema");
        this.cards = new CardLayout();
        this.cardPanel = new JPanel(cards);
        construirUI();
    }

    private void construirUI() {
        LoginPanel loginPanel = new LoginPanel(new java.util.ArrayList<>(sistema.getTodosLosEventos()));
        cardPanel.add(loginPanel, "login");
        loginPanel.setOnLogin(this::manejarLogin);
        add(cardPanel, BorderLayout.CENTER);
    }

    private void manejarLogin(RolSeleccionado rol, String login, String password) {
        switch (rol) {
            case CLIENTE -> sistema.autenticarCliente(login, password).ifPresentOrElse(
                    this::mostrarPanelCliente,
                    () -> mostrarError("Credenciales de cliente inválidas"));
            case ADMIN -> sistema.autenticarAdministrador(login, password).ifPresentOrElse(
                    this::mostrarPanelAdministrador,
                    () -> mostrarError("Credenciales de administrador inválidas"));
            case ORGANIZADOR -> sistema.autenticarOrganizador(login, password).ifPresentOrElse(
                    this::mostrarPanelOrganizador,
                    () -> mostrarError("Credenciales de organizador inválidas"));
            default -> mostrarError("Rol no soportado");
        }
    }

    private void mostrarPanelCliente(Cliente cliente) {
        ClientePanel panel = new ClientePanel(sistema, cliente, this::volverAlLogin);
        cardPanel.add(panel, "cliente");
        cards.show(cardPanel, "cliente");
    }

    private void mostrarPanelAdministrador(Administrador admin) {
        AdministradorPanel panel = new AdministradorPanel(sistema, admin, this::volverAlLogin);
        cardPanel.add(panel, "admin");
        cards.show(cardPanel, "admin");
    }

    private void mostrarPanelOrganizador(Organizador organizador) {
        OrganizadorPanel panel = new OrganizadorPanel(sistema, organizador, this::volverAlLogin);
        cardPanel.add(panel, "organizador");
        cards.show(cardPanel, "organizador");
    }

    private void volverAlLogin() {
        cards.show(cardPanel, "login");
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Path dataDir = Paths.get("data");
            BoletaMasterSystem sistema = BoletaMasterSystem.desdeDirectorio(dataDir.toString());
            sistema.cargarDatos();

            JFrame frame = new JFrame("BoletaMaster · Sistema de Boletería y Marketplace");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            BoletaMasterUI ui = new BoletaMasterUI(sistema);
            frame.setContentPane(ui);
            frame.setSize(new Dimension(1120, 720));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    sistema.guardarDatos();
                }
            });
        });
    }
}

/**
 * Utilidades visuales compartidas para mantener una paleta minimalista y moderna.
 */
class UITheme {
    static final Color DARK_BG = new Color(15, 23, 42);
    static final Color DARK_CARD = new Color(30, 41, 59);
    static final Color DARK_BORDER = new Color(51, 65, 85);
    static final Color LIGHT_BG = new Color(248, 250, 252);
    static final Color CARD_WHITE = Color.WHITE;
    static final Color BORDER_LIGHT = new Color(226, 232, 240);
    static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    static final Color TEXT_MUTED = new Color(100, 116, 139);
    static final Color ACCENT_BLUE = new Color(37, 99, 235);
    static final Color ACCENT_CYAN = new Color(56, 189, 248);
    static final Color SUCCESS_GREEN = new Color(16, 185, 129);
    static final Color DANGER_RED = new Color(220, 38, 38);
    static final Color SELECTION_BG = new Color(239, 246, 255);

    static JButton crearBoton(String texto, Color fondo, Color textoColor) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(textoColor);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 13f));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return btn;
    }

    static JPanel crearBarraSuperior(String rolEtiqueta, String usuario, Runnable onLogout) {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(DARK_BG);
        barra.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        izquierda.setOpaque(false);

        JLabel marca = new JLabel("BOLETAMASTER");
        marca.setForeground(Color.WHITE);
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 16f));

        JLabel badge = new JLabel("  " + rolEtiqueta + " · " + usuario + "  ");
        badge.setOpaque(true);
        badge.setBackground(DARK_CARD);
        badge.setForeground(ACCENT_CYAN);
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 12f));
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_BORDER, 1, true),
                new EmptyBorder(4, 8, 4, 8)));

        izquierda.add(marca);
        izquierda.add(badge);

        JButton salir = crearBoton("Cerrar sesión", DARK_CARD, new Color(226, 232, 240));
        salir.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_BORDER, 1, true),
                new EmptyBorder(7, 14, 7, 14)));
        salir.addActionListener(e -> onLogout.run());

        barra.add(izquierda, BorderLayout.WEST);
        barra.add(salir, BorderLayout.EAST);
        return barra;
    }

    static JPanel crearFilaTarjeta(String tituloPrincipal, String subtitulo, String etiquetaDerecha, Color colorEtiqueta, boolean isSelected) {
        JPanel card = new JPanel(new BorderLayout(12, 4));
        card.setBackground(isSelected ? SELECTION_BG : CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel textos = new JPanel(new BorderLayout(0, 3));
        textos.setOpaque(false);

        JLabel lblTitulo = new JLabel(tituloPrincipal);
        lblTitulo.setForeground(TEXT_PRIMARY);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 14f));

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setForeground(TEXT_MUTED);
        lblSub.setFont(lblSub.getFont().deriveFont(Font.PLAIN, 12f));

        textos.add(lblTitulo, BorderLayout.NORTH);
        textos.add(lblSub, BorderLayout.SOUTH);

        JLabel badge = new JLabel(etiquetaDerecha);
        badge.setForeground(colorEtiqueta);
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 12f));

        card.add(textos, BorderLayout.CENTER);
        card.add(badge, BorderLayout.EAST);
        return card;
    }
}

class TicketPreviewDialog {
    public static void mostrar(JPanel parent, DatosImpresion datos) {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(parent),
                "Pase Digital · BoletaMaster",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.setMinimumSize(new Dimension(960, 600));
        dialog.getContentPane().setBackground(UITheme.LIGHT_BG);

        // Barra superior del modal
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.DARK_BG);
        top.setBorder(new EmptyBorder(12, 18, 12, 18));
        JLabel tituloModal = new JLabel("VISTA PREVIA DE TIQUETE DIGITAL");
        tituloModal.setForeground(Color.WHITE);
        tituloModal.setFont(tituloModal.getFont().deriveFont(Font.BOLD, 14f));
        JButton cerrar = UITheme.crearBoton("Cerrar", UITheme.DARK_CARD, Color.WHITE);
        cerrar.addActionListener(e -> dialog.dispose());
        top.add(tituloModal, BorderLayout.WEST);
        top.add(cerrar, BorderLayout.EAST);
        dialog.add(top, BorderLayout.NORTH);

        // Cuerpo principal
        JPanel cuerpo = new JPanel(new BorderLayout(16, 16));
        cuerpo.setBackground(UITheme.LIGHT_BG);
        cuerpo.setBorder(new EmptyBorder(16, 16, 16, 16));

        PosterPanel poster = new PosterPanel(datos);
        poster.setPreferredSize(new Dimension(430, 440));
        cuerpo.add(poster, BorderLayout.WEST);

        JPanel derecha = new JPanel(new BorderLayout(0, 14));
        derecha.setOpaque(false);

        JPanel detalle = new JPanel(new GridBagLayout());
        detalle.setBackground(Color.WHITE);
        detalle.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        agregarFilaDetalle(detalle, gbc, "Evento:", datos.nombreEvento + " (" + datos.idEvento + ")");
        agregarFilaDetalle(detalle, gbc, "ID Tiquete:", "#" + datos.idTiquete);
        agregarFilaDetalle(detalle, gbc, "Localidad:", datos.localidad);
        agregarFilaDetalle(detalle, gbc, "Fecha del evento:", datos.fechaEvento);
        agregarFilaDetalle(detalle, gbc, "Fecha de emisión:", datos.fechaImpresion);
        agregarFilaDetalle(detalle, gbc, "Valor total:", String.format("$%,.0f COP", datos.precioTotal));

        BufferedImage qrImg = QRUtils.generarQR(datos.payloadQR, 5, 2);
        JPanel qrCard = new JPanel(new BorderLayout(0, 8));
        qrCard.setBackground(Color.WHITE);
        qrCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel qrTitle = new JLabel("CÓDIGO DE VALIDACIÓN QR", JLabel.CENTER);
        qrTitle.setForeground(UITheme.TEXT_MUTED);
        qrTitle.setFont(qrTitle.getFont().deriveFont(Font.BOLD, 11f));
        JLabel qrLabel = new JLabel(new ImageIcon(qrImg), JLabel.CENTER);
        qrCard.add(qrTitle, BorderLayout.NORTH);
        qrCard.add(qrLabel, BorderLayout.CENTER);

        derecha.add(detalle, BorderLayout.NORTH);
        derecha.add(qrCard, BorderLayout.CENTER);

        cuerpo.add(derecha, BorderLayout.CENTER);
        dialog.add(cuerpo, BorderLayout.CENTER);

        JTextArea textoPlano = new JTextArea(datos.comoTexto());
        textoPlano.setEditable(false);
        textoPlano.setRows(4);
        textoPlano.setBackground(new Color(241, 245, 249));
        textoPlano.setForeground(UITheme.TEXT_MUTED);
        textoPlano.setBorder(new EmptyBorder(8, 12, 8, 12));
        dialog.add(new JScrollPane(textoPlano), BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static void agregarFilaDetalle(JPanel panel, GridBagConstraints gbc, String clave, String valor) {
        gbc.gridx = 0;
        JLabel k = new JLabel(clave);
        k.setForeground(UITheme.TEXT_MUTED);
        k.setFont(k.getFont().deriveFont(Font.BOLD, 12f));
        panel.add(k, gbc);

        gbc.gridx = 1;
        JLabel v = new JLabel(valor);
        v.setForeground(UITheme.TEXT_PRIMARY);
        v.setFont(v.getFont().deriveFont(Font.PLAIN, 13f));
        panel.add(v, gbc);
        gbc.gridy++;
    }
}

class BannerPanel extends JPanel {

    private final List<Evento> eventos;
    private final JList<Evento> listaEventos;
    private final JLabel lblNombreEvento;
    private final JLabel lblFechaHora;
    private final JLabel lblMetricas;
    private final JLabel lblRecaudo;

    BannerPanel(List<Evento> eventosDisponibles) {
        this.eventos = (eventosDisponibles == null) ? List.of() : eventosDisponibles;
        setOpaque(false);
        setPreferredSize(new Dimension(620, 620));
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // 1. Encabezado minimalista
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        JLabel titulo = new JLabel("BOLETAMASTER");
        titulo.setForeground(new Color(248, 250, 252));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));

        JLabel subtitulo = new JLabel("Plataforma Oficial de Boletería y Mercado Secundario");
        subtitulo.setForeground(new Color(148, 163, 184));
        subtitulo.setFont(subtitulo.getFont().deriveFont(Font.PLAIN, 13f));

        header.add(titulo, BorderLayout.NORTH);
        header.add(subtitulo, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // 2. Cartelera estática de eventos reales
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        JLabel lblCartelera = new JLabel("CARTELERA DISPONIBLE (Selecciona un evento)");
        lblCartelera.setForeground(UITheme.ACCENT_CYAN);
        lblCartelera.setFont(lblCartelera.getFont().deriveFont(Font.BOLD, 11f));
        centro.add(lblCartelera, BorderLayout.NORTH);

        listaEventos = new JList<>(eventos.toArray(Evento[]::new));
        listaEventos.setOpaque(false);
        listaEventos.setBackground(UITheme.DARK_CARD);
        listaEventos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaEventos.setCellRenderer((list, ev, index, isSelected, cellHasFocus) -> {
            JPanel card = new JPanel(new BorderLayout(10, 4));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.DARK_BORDER),
                    new EmptyBorder(12, 14, 12, 14)));
            card.setBackground(isSelected ? UITheme.ACCENT_BLUE : UITheme.DARK_CARD);

            JLabel nombre = new JLabel(ev.getNombre());
            nombre.setForeground(Color.WHITE);
            nombre.setFont(nombre.getFont().deriveFont(Font.BOLD, 14f));

            JLabel fecha = new JLabel(ev.getFecha() + " · " + ev.getHora());
            fecha.setForeground(isSelected ? new Color(219, 234, 254) : new Color(148, 163, 184));
            fecha.setFont(fecha.getFont().deriveFont(Font.PLAIN, 12f));

            card.add(nombre, BorderLayout.WEST);
            card.add(fecha, BorderLayout.EAST);
            return card;
        });

        JScrollPane scroll = new JScrollPane(listaEventos);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.DARK_BORDER, 1, true));
        scroll.getViewport().setBackground(UITheme.DARK_CARD);
        centro.add(scroll, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        // 3. Tarjeta inferior de métricas en vivo
        JPanel detalleCard = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.DARK_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(56, 189, 248, 120));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        detalleCard.setOpaque(false);
        detalleCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 0, 2, 0);

        lblNombreEvento = new JLabel("Selecciona un evento de la cartelera");
        lblNombreEvento.setForeground(new Color(248, 250, 252));
        lblNombreEvento.setFont(lblNombreEvento.getFont().deriveFont(Font.BOLD, 15f));
        detalleCard.add(lblNombreEvento, gbc);

        gbc.gridy++;
        lblFechaHora = new JLabel("Consulta disponibilidad y estado de ventas en tiempo real");
        lblFechaHora.setForeground(new Color(148, 163, 184));
        lblFechaHora.setFont(lblFechaHora.getFont().deriveFont(Font.PLAIN, 12f));
        detalleCard.add(lblFechaHora, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(8, 0, 2, 0);
        lblMetricas = new JLabel("Aforo: -- / --");
        lblMetricas.setForeground(UITheme.ACCENT_CYAN);
        lblMetricas.setFont(lblMetricas.getFont().deriveFont(Font.BOLD, 13f));
        detalleCard.add(lblMetricas, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(2, 0, 0, 0);
        lblRecaudo = new JLabel("Recaudo acumulado: $0");
        lblRecaudo.setForeground(new Color(52, 211, 153));
        lblRecaudo.setFont(lblRecaudo.getFont().deriveFont(Font.BOLD, 13f));
        detalleCard.add(lblRecaudo, gbc);

        add(detalleCard, BorderLayout.SOUTH);

        listaEventos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarDetalle(listaEventos.getSelectedValue());
            }
        });

        if (!eventos.isEmpty()) {
            listaEventos.setSelectedIndex(0);
        }
    }

    private void actualizarDetalle(Evento ev) {
        if (ev == null) return;
        lblNombreEvento.setText(ev.getNombre() + " (" + ev.getIdEvento() + ")");
        lblFechaHora.setText("Fecha programada: " + ev.getFecha() + " a las " + ev.getHora());
        String cap = ev.getCapacidadMaxima() > 0 ? String.valueOf(ev.getCapacidadMaxima()) : "N/A";
        lblMetricas.setText(String.format("Ocupación: %d / %s tiquetes (%.1f%%)",
                ev.getVendidos(), cap, ev.getPorcentajeVenta()));
        double recaudo = ev.getTiquetes().stream().mapToDouble(Tiquete::calcularValorTotal).sum();
        lblRecaudo.setText(String.format("Recaudo acumulado: $%,.0f COP", recaudo));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, UITheme.DARK_BG, getWidth(), getHeight(), UITheme.DARK_CARD));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}

enum RolSeleccionado { CLIENTE, ADMIN, ORGANIZADOR }

interface LoginHandler {
    void onLogin(RolSeleccionado rol, String login, String password);
}

class LoginPanel extends JPanel {

    private LoginHandler handler;
    private final List<Evento> eventos;

    public LoginPanel(List<Evento> eventos) {
        super(new BorderLayout());
        this.eventos = eventos == null ? List.of() : eventos;
        construir();
    }

    private void construir() {
        setBackground(UITheme.LIGHT_BG);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        formulario.setBorder(new EmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel badge = new JLabel("ACCESO AL SISTEMA");
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 11f));
        badge.setForeground(UITheme.ACCENT_BLUE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        formulario.add(badge, gbc);

        JLabel titulo = new JLabel("Iniciar Sesión");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));
        titulo.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridy++;
        gbc.insets = new Insets(2, 4, 18, 4);
        formulario.add(titulo, gbc);

        gbc.insets = new Insets(6, 4, 4, 4);
        gbc.gridy++;
        JLabel lblRol = new JLabel("Tipo de cuenta");
        lblRol.setFont(lblRol.getFont().deriveFont(Font.BOLD, 12f));
        lblRol.setForeground(new Color(51, 65, 85));
        formulario.add(lblRol, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 4, 12, 4);
        JComboBox<RolSeleccionado> roles = new JComboBox<>(RolSeleccionado.values());
        roles.setPreferredSize(new Dimension(280, 36));
        formulario.add(roles, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 4, 4, 4);
        JLabel lblUser = new JLabel("Usuario");
        lblUser.setFont(lblUser.getFont().deriveFont(Font.BOLD, 12f));
        lblUser.setForeground(new Color(51, 65, 85));
        formulario.add(lblUser, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 4, 12, 4);
        JTextField loginField = new JTextField(20);
        loginField.setPreferredSize(new Dimension(280, 36));
        formulario.add(loginField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 4, 4, 4);
        JLabel lblPass = new JLabel("Contraseña");
        lblPass.setFont(lblPass.getFont().deriveFont(Font.BOLD, 12f));
        lblPass.setForeground(new Color(51, 65, 85));
        formulario.add(lblPass, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 4, 20, 4);
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setPreferredSize(new Dimension(280, 36));
        formulario.add(passwordField, gbc);

        JButton ingresar = UITheme.crearBoton("Ingresar a la plataforma", UITheme.ACCENT_BLUE, Color.WHITE);
        ingresar.setFont(ingresar.getFont().deriveFont(Font.BOLD, 14f));
        gbc.gridy++;
        gbc.insets = new Insets(4, 4, 4, 4);
        formulario.add(ingresar, gbc);

        ingresar.addActionListener(e -> {
            if (handler != null) {
                handler.onLogin((RolSeleccionado) roles.getSelectedItem(),
                        loginField.getText().trim(),
                        new String(passwordField.getPassword()));
            }
        });

        BannerPanel banner = new BannerPanel(eventos);
        add(banner, BorderLayout.WEST);
        add(formulario, BorderLayout.CENTER);
    }

    public void setOnLogin(LoginHandler handler) {
        this.handler = handler;
    }
}

class PosterPanel extends JPanel {

    private final DatosImpresion datos;

    PosterPanel(DatosImpresion datos) {
        this.datos = datos;
        setPreferredSize(new Dimension(430, 440));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tarjeta estilo boarding pass minimalista
        GradientPaint fondo = new GradientPaint(0, 0, UITheme.DARK_BG,
                getWidth(), getHeight(), new Color(30, 58, 138));
        g2.setPaint(fondo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

        g2.setColor(new Color(255, 255, 255, 30));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 22, 22);

        // Banda superior dorada
        g2.setColor(new Color(245, 158, 11));
        g2.fillRoundRect(24, 24, 150, 26, 12, 12);
        g2.setColor(UITheme.DARK_BG);
        g2.setFont(getFont().deriveFont(Font.BOLD, 11f));
        g2.drawString("BOLETAMASTER VIP", 36, 41);

        // Nombre del evento
        g2.setColor(Color.WHITE);
        g2.setFont(getFont().deriveFont(Font.BOLD, 22f));
        drawWrapped(g2, datos.nombreEvento, 24, 82, getWidth() - 48, 26);

        g2.setColor(new Color(148, 163, 184));
        g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
        g2.drawString("Acceso oficial · " + datos.fechaEvento, 24, 132);

        // Línea divisoria punteada tipo tiquete
        g2.setColor(new Color(255, 255, 255, 50));
        g2.drawLine(24, 156, getWidth() - 24, 156);

        // Chips de información limpia
        drawChipList(g2, 24, 178, getWidth() - 48, new String[]{
                "Tiquete #" + datos.idTiquete,
                "Evento " + datos.idEvento,
                "Localidad: " + datos.localidad,
                String.format("Total: $%,.0f", datos.precioTotal)
        });

        // Pie de validez
        g2.setColor(UITheme.ACCENT_CYAN);
        g2.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g2.drawString("Presenta el código QR en la entrada del recinto", 24, getHeight() - 28);

        g2.dispose();
    }

    private void drawWrapped(Graphics2D g2, String texto, int x, int y, int width, int lineHeight) {
        FontMetrics fm = g2.getFontMetrics();
        String[] palabras = texto.split(" ");
        StringBuilder linea = new StringBuilder();
        int cursorY = y;
        for (String palabra : palabras) {
            String candidata = linea.length() == 0 ? palabra : linea + " " + palabra;
            if (fm.stringWidth(candidata) > width) {
                g2.drawString(linea.toString(), x, cursorY);
                linea = new StringBuilder(palabra);
                cursorY += lineHeight;
            } else {
                linea = new StringBuilder(candidata);
            }
        }
        if (!linea.isEmpty()) {
            g2.drawString(linea.toString(), x, cursorY);
        }
    }

    private void drawChipList(Graphics2D g2, int startX, int startY, int maxWidth, String[] chips) {
        int x = startX;
        int y = startY;
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        for (String chip : chips) {
            int chipW = g2.getFontMetrics().stringWidth(chip) + 26;
            if (x + chipW > startX + maxWidth) {
                x = startX;
                y += 40;
            }
            g2.setColor(new Color(255, 255, 255, 25));
            g2.fillRoundRect(x, y, chipW, 30, 12, 12);
            g2.setColor(Color.WHITE);
            g2.drawString(chip, x + 13, y + 20);
            x += chipW + 10;
        }
    }
}

class ClientePanel extends JPanel {

    private final BoletaMasterSystem sistema;
    private final Cliente cliente;
    private final Runnable onLogout;
    private final JLabel lblSaldo;
    private final JList<Tiquete> listaTiquetes;
    private final JList<OfertaMarketPlace> listaOfertasActivas;
    private final JList<OfertaMarketPlace> listaOfertasPropias;
    private final JList<ContraOferta> listaContraPendientes;

    ClientePanel(BoletaMasterSystem sistema, Cliente cliente, Runnable onLogout) {
        super(new BorderLayout());
        this.sistema = sistema;
        this.cliente = cliente;
        this.onLogout = onLogout;
        this.lblSaldo = new JLabel();
        this.listaTiquetes = new JList<>();
        this.listaOfertasActivas = new JList<>();
        this.listaOfertasPropias = new JList<>();
        this.listaContraPendientes = new JList<>();
        construir();
        refrescarTodo();
    }

    private void construir() {
        setBackground(UITheme.LIGHT_BG);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 13f));
        tabs.addTab("Mis tiquetes", crearPanelTiquetes());
        tabs.addTab("Marketplace", crearPanelMarketplace());

        JPanel barra = UITheme.crearBarraSuperior("CLIENTE", cliente.getLogin(), onLogout);
        lblSaldo.setForeground(new Color(52, 211, 153));
        lblSaldo.setFont(lblSaldo.getFont().deriveFont(Font.BOLD, 14f));
        lblSaldo.setBorder(new EmptyBorder(0, 0, 0, 16));

        JPanel derechaBarra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derechaBarra.setOpaque(false);
        derechaBarra.add(lblSaldo);
        derechaBarra.add(barra.getComponent(1)); // botón Cerrar sesión
        barra.add(derechaBarra, BorderLayout.EAST);

        add(barra, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel crearPanelTiquetes() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.LIGHT_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        listaTiquetes.setBackground(UITheme.CARD_WHITE);
        listaTiquetes.setCellRenderer((list, t, index, isSelected, cellHasFocus) -> {
            String evento = t.getEvento() == null ? "Sin evento" : t.getEvento().getNombre();
            String estado = t.estaImpreso() ? "IMPRESO" : "DISPONIBLE";
            Color colorEstado = t.estaImpreso() ? UITheme.TEXT_MUTED : UITheme.SUCCESS_GREEN;
            return UITheme.crearFilaTarjeta(
                    evento + " · Tiquete #" + t.getIdTiquete(),
                    String.format("Valor total: $%,.0f COP", t.calcularValorTotal()),
                    estado,
                    colorEstado,
                    isSelected);
        });

        JScrollPane scroll = new JScrollPane(listaTiquetes);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        JButton imprimir = UITheme.crearBoton("Generar pase y código QR", UITheme.ACCENT_BLUE, Color.WHITE);
        imprimir.addActionListener(e -> imprimirSeleccionado());

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.setOpaque(false);
        acciones.add(imprimir);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelMarketplace() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Ofertas activas", crearPanelOfertasActivas());
        tabs.addTab("Mis publicaciones", crearPanelOfertasPropias());
        tabs.addTab("Contraofertas recibidas", crearPanelContraofertas());

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelOfertasActivas() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.LIGHT_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        listaOfertasActivas.setCellRenderer((list, o, index, isSelected, cellHasFocus) ->
                renderizarOferta(o, isSelected));

        JScrollPane scroll = new JScrollPane(listaOfertasActivas);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        JButton actualizar = UITheme.crearBoton("Actualizar", Color.WHITE, UITheme.TEXT_PRIMARY);
        actualizar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true),
                new EmptyBorder(8, 14, 8, 14)));
        JButton contraofertar = UITheme.crearBoton("Contraofertar", UITheme.DARK_CARD, Color.WHITE);
        JButton comprar = UITheme.crearBoton("Comprar directo", UITheme.SUCCESS_GREEN, Color.WHITE);

        acciones.add(actualizar);
        acciones.add(contraofertar);
        acciones.add(comprar);

        actualizar.addActionListener(e -> refrescarOfertas());
        comprar.addActionListener(e -> comprarSeleccionada());
        contraofertar.addActionListener(e -> contraofertarSeleccionada());

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelOfertasPropias() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.LIGHT_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        listaOfertasPropias.setCellRenderer((list, o, index, isSelected, cellHasFocus) ->
                renderizarOferta(o, isSelected));

        JScrollPane scroll = new JScrollPane(listaOfertasPropias);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        JButton cancelar = UITheme.crearBoton("Cancelar publicación", UITheme.DANGER_RED, Color.WHITE);
        JButton publicar = UITheme.crearBoton("+ Publicar nueva oferta", UITheme.ACCENT_BLUE, Color.WHITE);
        acciones.add(cancelar);
        acciones.add(publicar);

        publicar.addActionListener(e -> publicarNuevaOferta());
        cancelar.addActionListener(e -> cancelarOfertaSeleccionada());

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelContraofertas() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.LIGHT_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        listaContraPendientes.setCellRenderer((list, c, index, isSelected, cellHasFocus) -> {
            String estado = c.getEstado() == EstadoContraOferta.PENDIENTE ? "PENDIENTE" : c.getEstado().name();
            return UITheme.crearFilaTarjeta(
                    String.format("Oferta de %s · $%,.0f COP", c.getComprador().getLogin(), c.getMonto()),
                    "ID Contraoferta: " + c.getId(),
                    estado,
                    UITheme.ACCENT_BLUE,
                    isSelected);
        });

        JScrollPane scroll = new JScrollPane(listaContraPendientes);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        JButton refrescar = UITheme.crearBoton("Actualizar", Color.WHITE, UITheme.TEXT_PRIMARY);
        JButton rechazar = UITheme.crearBoton("Rechazar", UITheme.DANGER_RED, Color.WHITE);
        JButton aceptar = UITheme.crearBoton("Aceptar contraoferta", UITheme.SUCCESS_GREEN, Color.WHITE);
        acciones.add(refrescar);
        acciones.add(rechazar);
        acciones.add(aceptar);

        aceptar.addActionListener(e -> responderContraoferta(true));
        rechazar.addActionListener(e -> responderContraoferta(false));
        refrescar.addActionListener(e -> refrescarContraofertas());

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel renderizarOferta(OfertaMarketPlace o, boolean isSelected) {
        String eventos = o.getTiquetes().stream()
                .map(t -> t.getEvento() == null ? "Sin evento" : t.getEvento().getNombre())
                .distinct()
                .collect(Collectors.joining(", "));
        Color colorEstado = switch (o.getEstado()) {
            case ACTIVA -> UITheme.SUCCESS_GREEN;
            case VENDIDA -> UITheme.ACCENT_BLUE;
            default -> UITheme.DANGER_RED;
        };
        return UITheme.crearFilaTarjeta(
                String.format("%s · $%,.0f COP", eventos, o.getPrecioInicial()),
                "Vendedor: " + o.getVendedor().getLogin() + " · Ref: " + o.getId(),
                o.getEstado().name(),
                colorEstado,
                isSelected);
    }

    private void refrescarTodo() {
        lblSaldo.setText(String.format("Saldo: $%,.0f COP", cliente.getSaldo()));
        refrescarTiquetes();
        refrescarOfertas();
        refrescarOfertasPropias();
        refrescarContraofertas();
    }

    private void refrescarTiquetes() {
        List<Tiquete> tiquetes = sistema.obtenerTiquetesCliente(cliente);
        listaTiquetes.setListData(tiquetes.toArray(Tiquete[]::new));
    }

    private void refrescarOfertas() {
        List<OfertaMarketPlace> ofertas = sistema.obtenerOfertasActivas().stream()
                .filter(o -> !o.getVendedor().equals(cliente))
                .collect(Collectors.toList());
        listaOfertasActivas.setListData(ofertas.toArray(OfertaMarketPlace[]::new));
    }

    private void refrescarOfertasPropias() {
        List<OfertaMarketPlace> ofertas = sistema.obtenerOfertasPorVendedor(cliente);
        listaOfertasPropias.setListData(ofertas.toArray(OfertaMarketPlace[]::new));
    }

    private void refrescarContraofertas() {
        Map<OfertaMarketPlace, List<ContraOferta>> pendientes = sistema.contraofertasPendientes(cliente);
        List<ContraOferta> todas = pendientes.values().stream().flatMap(List::stream).toList();
        listaContraPendientes.setListData(todas.toArray(ContraOferta[]::new));
    }

    private void imprimirSeleccionado() {
        Tiquete tiquete = listaTiquetes.getSelectedValue();
        if (tiquete == null) {
            mostrarInfo("Seleccione un tiquete para imprimir");
            return;
        }
        try {
            DatosImpresion datos = tiquete.imprimirConDatos();
            TicketPreviewDialog.mostrar(this, datos);
            sistema.guardarDatos();
            refrescarTiquetes();
        } catch (Exception e) {
            mostrarError("No se pudo imprimir: " + e.getMessage());
        }
    }

    private void publicarNuevaOferta() {
        String ids = JOptionPane.showInputDialog(this, "IDs de tiquetes (separados por coma)");
        if (ids == null || ids.isBlank()) return;
        String precioStr = JOptionPane.showInputDialog(this, "Precio inicial de la oferta");
        if (precioStr == null || precioStr.isBlank()) return;
        try {
            double precio = Double.parseDouble(precioStr.trim());
            List<Integer> tiquetesIds = parsearEnteros(ids);
            OfertaMarketPlace oferta = sistema.publicarOferta(cliente, tiquetesIds, precio);
            sistema.guardarDatos();
            mostrarInfo("Oferta creada: " + oferta.getId());
            refrescarOfertasPropias();
            refrescarOfertas();
        } catch (Exception e) {
            mostrarError("No se pudo publicar la oferta: " + e.getMessage());
        }
    }

    private void cancelarOfertaSeleccionada() {
        OfertaMarketPlace oferta = listaOfertasPropias.getSelectedValue();
        if (oferta == null) {
            mostrarInfo("Seleccione una oferta");
            return;
        }
        try {
            sistema.cancelarOfertaPorVendedor(cliente, oferta.getId());
            sistema.guardarDatos();
            refrescarOfertasPropias();
            refrescarOfertas();
        } catch (Exception e) {
            mostrarError("No se pudo cancelar: " + e.getMessage());
        }
    }

    private void comprarSeleccionada() {
        OfertaMarketPlace oferta = listaOfertasActivas.getSelectedValue();
        if (oferta == null) {
            mostrarInfo("Seleccione una oferta a comprar");
            return;
        }
        try {
            sistema.comprarOferta(cliente, oferta.getId());
            sistema.guardarDatos();
            mostrarInfo("Compra realizada con éxito");
            refrescarTodo();
        } catch (Exception e) {
            mostrarError("No se pudo comprar: " + e.getMessage());
        }
    }

    private void contraofertarSeleccionada() {
        OfertaMarketPlace oferta = listaOfertasActivas.getSelectedValue();
        if (oferta == null) {
            mostrarInfo("Seleccione una oferta para contraofertar");
            return;
        }
        String montoStr = JOptionPane.showInputDialog(this, "Valor de la contraoferta");
        if (montoStr == null || montoStr.isBlank()) return;
        try {
            double monto = Double.parseDouble(montoStr.trim());
            sistema.crearContraoferta(cliente, oferta.getId(), monto);
            sistema.guardarDatos();
            mostrarInfo("Contraoferta enviada");
            refrescarContraofertas();
        } catch (Exception e) {
            mostrarError("No se pudo enviar: " + e.getMessage());
        }
    }

    private void responderContraoferta(boolean aceptar) {
        ContraOferta seleccion = listaContraPendientes.getSelectedValue();
        if (seleccion == null) {
            mostrarInfo("Seleccione una contraoferta");
            return;
        }
        Optional<OfertaMarketPlace> ofertaOrigen = sistema.obtenerTodasLasOfertas().stream()
                .filter(o -> o.getContraofertas().contains(seleccion)).findFirst();
        if (ofertaOrigen.isEmpty()) {
            mostrarError("No se encontró la oferta asociada");
            return;
        }
        try {
            if (aceptar) {
                sistema.aceptarContraoferta(cliente, ofertaOrigen.get().getId(), seleccion.getId());
            } else {
                sistema.rechazarContraoferta(cliente, ofertaOrigen.get().getId(), seleccion.getId());
            }
            sistema.guardarDatos();
            refrescarTodo();
        } catch (Exception e) {
            mostrarError("Operación no completada: " + e.getMessage());
        }
    }

    private List<Integer> parsearEnteros(String linea) {
        return List.of(linea.split(","))
                .stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .toList();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
}

class OrganizadorPanel extends JPanel {

    OrganizadorPanel(BoletaMasterSystem sistema, Organizador organizador, Runnable onLogout) {
        super(new BorderLayout());
        setBackground(UITheme.LIGHT_BG);
        add(UITheme.crearBarraSuperior("ORGANIZADOR", organizador.getLogin(), onLogout), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setBackground(UITheme.LIGHT_BG);
        cuerpo.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel header = new JLabel("MIS EVENTOS ASIGNADOS");
        header.setForeground(UITheme.TEXT_MUTED);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 12f));
        cuerpo.add(header, BorderLayout.NORTH);

        List<Evento> eventos = sistema.getEventosOrganizador(organizador).stream().toList();
        JList<Evento> lista = new JList<>(eventos.toArray(Evento[]::new));
        lista.setCellRenderer((list, ev, index, isSelected, cellHasFocus) ->
                UITheme.crearFilaTarjeta(
                        ev.getNombre() + " (" + ev.getIdEvento() + ")",
                        "Programado: " + ev.getFecha() + " · " + ev.getHora(),
                        String.format("%.1f%% Vendido", ev.getPorcentajeVenta()),
                        UITheme.ACCENT_BLUE,
                        isSelected));

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        cuerpo.add(scroll, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);
    }
}

class AdministradorPanel extends JPanel {

    private final BoletaMasterSystem sistema;
    private final Administrador admin;
    private final JList<OfertaMarketPlace> listaOfertas;

    AdministradorPanel(BoletaMasterSystem sistema, Administrador admin, Runnable onLogout) {
        super(new BorderLayout());
        this.sistema = sistema;
        this.admin = admin;
        this.listaOfertas = new JList<>();
        construir(onLogout);
        refrescar();
    }

    private void construir(Runnable onLogout) {
        setBackground(UITheme.LIGHT_BG);
        add(UITheme.crearBarraSuperior("ADMINISTRADOR", admin.getLogin(), onLogout), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setBackground(UITheme.LIGHT_BG);
        cuerpo.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("AUDITORÍA GLOBAL DEL MARKETPLACE");
        titulo.setForeground(UITheme.TEXT_MUTED);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 12f));
        cuerpo.add(titulo, BorderLayout.NORTH);

        listaOfertas.setCellRenderer((list, o, index, isSelected, cellHasFocus) -> {
            String eventos = o.getTiquetes().stream()
                    .map(t -> t.getEvento() == null ? "Sin evento" : t.getEvento().getNombre())
                    .distinct()
                    .collect(Collectors.joining(", "));
            Color colorEstado = switch (o.getEstado()) {
                case ACTIVA -> UITheme.SUCCESS_GREEN;
                case VENDIDA -> UITheme.ACCENT_BLUE;
                default -> UITheme.DANGER_RED;
            };
            return UITheme.crearFilaTarjeta(
                    String.format("%s · $%,.0f COP", eventos, o.getPrecioInicial()),
                    "Vendedor: " + o.getVendedor().getLogin() + " · ID: " + o.getId(),
                    o.getEstado().name(),
                    colorEstado,
                    isSelected);
        });

        JScrollPane scroll = new JScrollPane(listaOfertas);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        cuerpo.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        JButton refrescar = UITheme.crearBoton("Actualizar listado", Color.WHITE, UITheme.TEXT_PRIMARY);
        JButton cancelar = UITheme.crearBoton("Cancelar oferta seleccionada", UITheme.DANGER_RED, Color.WHITE);
        acciones.add(refrescar);
        acciones.add(cancelar);

        cancelar.addActionListener(e -> cancelarSeleccionada());
        refrescar.addActionListener(e -> refrescar());

        cuerpo.add(acciones, BorderLayout.SOUTH);
        add(cuerpo, BorderLayout.CENTER);
    }

    private void refrescar() {
        List<OfertaMarketPlace> ofertas = sistema.obtenerTodasLasOfertas();
        listaOfertas.setListData(ofertas.toArray(OfertaMarketPlace[]::new));
    }

    private void cancelarSeleccionada() {
        OfertaMarketPlace oferta = listaOfertas.getSelectedValue();
        if (oferta == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una oferta", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            sistema.cancelarOfertaPorAdministrador(admin, oferta.getId());
            sistema.guardarDatos();
            refrescar();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "No se pudo cancelar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}