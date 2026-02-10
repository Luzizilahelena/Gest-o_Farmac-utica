package farmacia.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

public class LoginFrame extends JFrame {
    private JPanel mainPanel;
    private JPanel topPanel;
    private JPanel centerPanel;
    private JPanel formPanel;
    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JCheckBox chkMostrarSenha;
    private JButton btnLogin;
    private JButton btnClose;
    private JLabel lblIcon;
    private JLabel lblTitle;
    private JLabel lblSubtitle;
    private JLabel lblUsuario;
    private JLabel lblSenha;
    
    // Referência ao painel de configurações para acessar senhas
    private ConfiguracaoPanel configuracaoPanel;
    
    private Point initialClick;

    public LoginFrame() {
        // Configurações da janela
        setUndecorated(true);
        setSize(800, 600);
        setShape(new RoundRectangle2D.Double(0, 0, 800, 600, 20, 20));
        
        // Inicializar o painel de configurações para acessar as senhas
        configuracaoPanel = new ConfiguracaoPanel();
        
        initComponents();
        configurarJanela();
        addListeners();
        
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        // ==== Componentes Inicializados ====
        mainPanel = new JPanel();
        topPanel = new JPanel();
        centerPanel = new JPanel();
        formPanel = new JPanel();
        txtUsuario = new JTextField();
        txtSenha = new JPasswordField();
        chkMostrarSenha = new JCheckBox();
        btnLogin = new JButton();
        btnClose = new JButton();
        lblIcon = new JLabel();
        lblTitle = new JLabel();
        lblSubtitle = new JLabel();
        lblUsuario = new JLabel();
        lblSenha = new JLabel();

        // ========== Configurações Básicas ==========
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Farmácia Plus - Login");
        
        // ========== MAIN PANEL ==========
        mainPanel.setBackground(new Color(31, 97, 141));
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ========== TOP PANEL ==========
        topPanel.setOpaque(false);
        topPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        
        btnClose.setText("✕");
        btnClose.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        btnClose.setForeground(Color.WHITE);
        btnClose.setBackground(new Color(231, 76, 60));
        btnClose.setFocusPainted(false);
        btnClose.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efeito hover no botão fechar
        btnClose.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnClose.setBackground(new Color(192, 57, 43));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btnClose.setBackground(new Color(231, 76, 60));
            }
        });
        
        topPanel.add(btnClose);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ========== CENTER PANEL ==========
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        
        // Ícone
        lblIcon.setIcon(createMedicalIcon());
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Título
        lblTitle.setText("FARMÁCIA PLUS");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Subtítulo
        lblSubtitle.setText("Sistema de Gestão Farmacêutica");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(200, 220, 255));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(lblIcon);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(lblTitle);
        centerPanel.add(lblSubtitle);
        centerPanel.add(Box.createVerticalStrut(25));
        
        // ========== FORM PANEL ==========
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setMaximumSize(new Dimension(400, 300));
        formPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Usuário label
        lblUsuario.setText("👤 Usuário");
        lblUsuario.setFont(new Font("Segoe UI Black Emoji", Font.PLAIN, 14));
        lblUsuario.setForeground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(lblUsuario, gbc);
        
        // Campo usuário - personalizado
        txtUsuario = createModernTextField(320, 45);
        gbc.gridy = 1;
        formPanel.add(txtUsuario, gbc);
        
        // Senha label
        lblSenha.setText("🔑 Senha");
        lblSenha.setFont(new Font("Segoe UI Black Emoji", Font.PLAIN, 14));
        lblSenha.setForeground(Color.BLACK);
        gbc.gridy = 2;
        formPanel.add(lblSenha, gbc);
        
        // Campo senha - personalizado
        txtSenha = createModernPasswordField(320, 45);
        gbc.gridy = 3;
        formPanel.add(txtSenha, gbc);
        
        // Checkbox
        chkMostrarSenha.setText("Mostrar senha");
        chkMostrarSenha.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkMostrarSenha.setOpaque(false);
        chkMostrarSenha.setForeground(Color.WHITE);
        chkMostrarSenha.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 4;
        formPanel.add(chkMostrarSenha, gbc);
        
        // Botão login
        btnLogin.setText("ENTRAR");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setBackground(new Color(0, 150, 0));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efeito hover no botão
        btnLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnLogin.setBackground(new Color(0, 180, 0));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btnLogin.setBackground(new Color(0, 150, 0));
            }
        });
        
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(btnLogin, gbc);
        
        centerPanel.add(formPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
        pack();
    }

    private void configurarJanela() {
        getRootPane().setDefaultButton(btnLogin);
        
        // Configurar tecla ESC para fechar
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fechar");
        getRootPane().getActionMap().put("fechar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // Configurar Enter no campo senha para login
        txtSenha.addActionListener(e -> realizarLogin());
    }

    private void addListeners() {
        // Mostrar/Ocultar senha
        chkMostrarSenha.addActionListener(e -> 
            txtSenha.setEchoChar(chkMostrarSenha.isSelected() ? (char) 0 : '•')
        );

        // Botão login
        btnLogin.addActionListener(e -> realizarLogin());

        // Botão fechar
        btnClose.addActionListener(e -> System.exit(0));

        // Janela arrastável
        MouseAdapter drag = new MouseAdapter() {
            public void mousePressed(MouseEvent e) { 
                initialClick = e.getPoint(); 
            }
            
            public void mouseDragged(MouseEvent e) {
                int x = getLocation().x + e.getX() - initialClick.x;
                int y = getLocation().y + e.getY() - initialClick.y;
                setLocation(x, y);
            }
        };
        
        // Adiciona listeners de arrasto à janela e painéis
        addMouseListener(drag);
        addMouseMotionListener(drag);
        mainPanel.addMouseListener(drag);
        mainPanel.addMouseMotionListener(drag);
        topPanel.addMouseListener(drag);
        topPanel.addMouseMotionListener(drag);
    }

    private JTextField createModernTextField(int width, int height) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(new Color(30, 30, 30));
        field.setCaretColor(new Color(41, 128, 185));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(width, height));
        
        // Efeito focus
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });
        
        return field;
    }

    private JPasswordField createModernPasswordField(int width, int height) {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(new Color(30, 30, 30));
        field.setCaretColor(new Color(41, 128, 185));
        field.setEchoChar('•');
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(width, height));
        
        // Efeito focus
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });
        
        return field;
    }

    private ImageIcon createMedicalIcon() {
        // Criar uma imagem em buffer
        int size = 80;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        
        // Ativar anti-aliasing
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Fundo circular gradiente
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(52, 152, 219), 
            size, size, new Color(41, 128, 185)
        );
        g2d.setPaint(gradient);
        g2d.fillOval(0, 0, size, size);
        
        // Cruz médica branca
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        // Linha vertical da cruz
        g2d.drawLine(size/2, size/4, size/2, 3*size/4);
        
        // Linha horizontal da cruz
        g2d.drawLine(size/4, size/2, 3*size/4, size/2);
        
        // Brilho interno sutil
        g2d.setColor(new Color(255, 255, 255, 100));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(size/2, size/4 + 5, size/2, 3*size/4 - 5);
        g2d.drawLine(size/4 + 5, size/2, 3*size/4 - 5, size/2);
        
        // Contorno externo
        g2d.setColor(new Color(255, 255, 255, 50));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(2, 2, size-4, size-4);
        
        g2d.dispose();
        
        return new ImageIcon(image);
    }

    private void realizarLogin() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtSenha.getPassword());
        
        // Desabilita botão durante processamento
        btnLogin.setEnabled(false);
        btnLogin.setText("VERIFICANDO...");
        
        // Simula um pequeno delay para processamento
        Timer delayTimer = new Timer(500, e -> {
            processarLogin(user, pass);
            ((Timer) e.getSource()).stop();
        });
        delayTimer.setRepeats(false);
        delayTimer.start();
    }
    
    private void processarLogin(String user, String pass) {
        boolean loginValido = false;
        String tipoUsuario = "";
        String cargo = "";
        String nome = "";
        
        // VERIFICA CREDENCIAIS USANDO CONFIGURACAOPANEL
        if (user.equals("admin") || user.equals("ultimoBom")) {
            // Tenta validar senha do admin
            if (configuracaoPanel.validarSenhaAdmin(pass)) {
                loginValido = true;
                tipoUsuario = "admin";
                cargo = "Administrador";
                nome = "Administrador";
            }
        } 
        else if (user.equals("vendedor")) {
            // Tenta validar senha do vendedor
            if (configuracaoPanel.validarSenhaVendedor(pass)) {
                loginValido = true;
                tipoUsuario = "vendedor";
                cargo = "Vendedor";
                nome = "Vendedor";
            }
        }
        
        if (loginValido) {
            abrirTelaPrincipal(tipoUsuario, cargo, nome);
        } else {
            exibirErroLogin();
        }
    }
    
    private void abrirTelaPrincipal(String tipoUsuario, String cargo, String nome) {
        btnLogin.setEnabled(false);
        btnLogin.setText("ENTRANDO...");
        
        Timer timer = new Timer(300, e -> {
            SwingUtilities.invokeLater(() -> {
                // Fecha a tela de login
                dispose();
                
                // Decide qual tela abrir baseado no tipo de usuário
                if (tipoUsuario.equals("admin")) {
                    // Administrador - abre MainFrame
                    MainFrame mainFrame = new MainFrame(tipoUsuario, cargo);
                    mainFrame.setVisible(true);
                    mainFrame.setLocationRelativeTo(null);
                } else if (tipoUsuario.equals("vendedor")) {
                    // Vendedor - abre MainFrameFuncionario
                    MainFrameFuncionario mainFrameFuncionario = new MainFrameFuncionario(nome, cargo);
                    mainFrameFuncionario.setVisible(true);
                    mainFrameFuncionario.setLocationRelativeTo(null);
                }
            });
            ((Timer) e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    private void exibirErroLogin() {
        // Restaura botão
        btnLogin.setEnabled(true);
        btnLogin.setText("ENTRAR");
        
        // Efeito visual de erro
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(231, 76, 60), 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        txtSenha.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(231, 76, 60), 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        Timer timer = new Timer(800, e -> {
            txtUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));
            txtSenha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));
        });
        timer.setRepeats(false);
        timer.start();
        
        // Obter senhas atuais para exibir na mensagem
        String senhaAdminPadrao = "admin123";
        String senhaVendedorPadrao = "vendedor123";
        
        // Mensagem de erro atualizada com informações das senhas
        String mensagemErro = "<html><div style='text-align: center; width: 300px;'>" +
            "<h3 style='color: #e74c3c;'>USUÁRIO OU SENHA INCORRETOS!</h3>" +
            "<p>Verifique se os dados inseridos estão corretos.</p>";
           
        JOptionPane.showMessageDialog(
            this,
            mensagemErro,
            "Erro de Login",
            JOptionPane.ERROR_MESSAGE
        );
        
        txtSenha.setText("");
        txtSenha.requestFocus();
    }

    // Método main para iniciar a aplicação
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Configurar Look and Feel do sistema
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                
                // Personalizar cores dos componentes
                UIManager.put("Button.foreground", Color.WHITE);
                UIManager.put("Button.background", new Color(41, 128, 185));
                UIManager.put("Panel.background", new Color(240, 240, 240));
                UIManager.put("OptionPane.background", new Color(240, 240, 240));
                
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}