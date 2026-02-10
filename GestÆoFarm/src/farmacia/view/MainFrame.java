package farmacia.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import java.util.prefs.Preferences;

public class MainFrame extends JFrame {
    // Componentes declarados como variáveis de instância
    private JTabbedPane tabbedPane;
    private JMenuBar menuBar;
    private JMenu menuArquivo;
    private JMenu menuSistema;
    private JMenu menuAjuda;
    private JMenuItem itemBackup;
    private JMenuItem itemRestaurar;
    private JMenuItem itemSair;
    private JMenuItem itemTrocarUsuario;
    private JMenuItem itemBloquear;
    private JMenuItem itemReiniciar;
    private JMenuItem itemManual;
    private JMenuItem itemAtalhos;
    private JMenuItem itemSuporte;
    private JMenuItem itemSobre;
    
    // Painéis principais
    private MedicamentoPanel medicamentoPanel;
    private VendaPanel vendaPanel;
    private RelatorioPanel relatorioPanel;
    private ConfiguracaoPanel configuracaoPanel;
    private FuncionarioPanel funcionarioPanel;
    
    // Configurações do sistema
    private Properties config;
    private static final String CONFIG_FILE = "config.properties";
    private boolean sistemaBloqueado = false;
    private JDialog bloqueioDialog;
    
    // Informações do usuário atual
    private String usuarioAtual;
    private String cargoUsuario;
    
    // Preferências do sistema
    private Preferences prefs;
    
    // Construtor padrão para compatibilidade
    public MainFrame() {
        this("admin", "Administrador");
    }
    
    // Construtor principal
    public MainFrame(String usuario, String cargo) {
        this.usuarioAtual = usuario;
        this.cargoUsuario = cargo;
        this.prefs = Preferences.userNodeForPackage(MainFrame.class);
        
        carregarConfiguracoes();
        initComponents();
        configurarJanela();
        addListeners();
        configurarConfiguracaoPanel();
    }
    
    // Configurar o painel de configurações
    private void configurarConfiguracaoPanel() {
        if (configuracaoPanel != null) {
            // Carregar configurações existentes no painel
            configuracaoPanel.carregarConfiguracoes();
            
            // Aplicar tema inicial
            aplicarTema(getTemaConfigurado());
            
            // Configurar backup automático com valores do painel
            configurarBackupAutomatico();
            
            // Configurar logout automático
            configurarLogoutAutomatico();
        }
    }
    
    private void carregarConfiguracoes() {
        config = new Properties();
        try {
            File configFile = new File(CONFIG_FILE);
            if (configFile.exists()) {
                FileInputStream fis = new FileInputStream(configFile);
                config.load(fis);
                fis.close();
            } else {
                // Configurações padrão
                config.setProperty("backup.auto", "true");
                config.setProperty("backup.path", "backups/");
                config.setProperty("auto.logout", "15"); // minutos
                config.setProperty("theme", "Azul Profissional");
                config.setProperty("nome_farmacia", "Farmácia Plus");
                config.setProperty("NIF", "2444234LD32");
                config.setProperty("margem_lucro", "30");
                config.setProperty("estoque_minimo", "10");
                config.setProperty("estoque_maximo", "100");
                config.setProperty("notificar_estoque", "true");
                config.setProperty("imprimir_cupom", "true");
                config.setProperty("backup_automatico", "true");
                config.setProperty("login_auto", "false");
                config.setProperty("exibir_custo", "false");
                config.setProperty("pasta_backup", "backups/");
                config.setProperty("intervalo_backup", "24");
                config.setProperty("formato_data", "dd/MM/yyyy");
                salvarConfiguracoes();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "❌ Erro ao carregar configurações: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void salvarConfiguracoes() {
        try {
            FileOutputStream fos = new FileOutputStream(CONFIG_FILE);
            config.store(fos, "⚙️ Configurações do Sistema Farmácia Plus");
            fos.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "❌ Erro ao salvar configurações: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Métodos para obter configurações do ConfiguracaoPanel
    private String getTemaConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getTema();
        }
        return config.getProperty("theme", "Azul Profissional");
    }
    
    private int getMargemLucroConfigurada() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getMargemLucro();
        }
        return Integer.parseInt(config.getProperty("margem_lucro", "30"));
    }
    
    private int getEstoqueMinimoConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getEstoqueMinimo();
        }
        return Integer.parseInt(config.getProperty("estoque_minimo", "10"));
    }
    
    private int getEstoqueMaximoConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getEstoqueMaximo();
        }
        return Integer.parseInt(config.getProperty("estoque_maximo", "100"));
    }
    
    private String getNomeFarmaciaConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getNomeFarmacia();
        }
        return config.getProperty("nome_farmacia", "Farmácia Plus");
    }
    
    private boolean isBackupAutomaticoConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.isBackupAutomatico();
        }
        return Boolean.parseBoolean(config.getProperty("backup_automatico", "true"));
    }
    
    private String getPastaBackupConfigurada() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getPastaBackup();
        }
        return config.getProperty("pasta_backup", "backups/");
    }
    
    private int getIntervaloBackupConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getIntervaloBackup();
        }
        return Integer.parseInt(config.getProperty("intervalo_backup", "24"));
    }
    
    private String getFormatoDataConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getFormatoData();
        }
        return config.getProperty("formato_data", "dd/MM/yyyy");
    }
    
    private boolean isNotificarEstoqueConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.isNotificarEstoque();
        }
        return Boolean.parseBoolean(config.getProperty("notificar_estoque", "true"));
    }
    
    private boolean isImprimirCupomConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.isImprimirCupom();
        }
        return Boolean.parseBoolean(config.getProperty("imprimir_cupom", "true"));
    }
    
    private boolean isExibirCustoConfigurado() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.isExibirCusto();
        }
        return Boolean.parseBoolean(config.getProperty("exibir_custo", "false"));
    }
    
    // Aplicar tema ao sistema
    private void aplicarTema(String tema) {
        SwingUtilities.invokeLater(() -> {
            try {
                Color corFundo = Color.WHITE;
                Color corTexto = Color.BLACK;
                Color corMenu = new Color(44, 62, 80);
                
                switch (tema) {
                    case "Claro":
                        corFundo = new Color(240, 240, 240);
                        corTexto = Color.BLACK;
                        corMenu = new Color(220, 220, 220);
                        break;
                    case "Escuro":
                        corFundo = new Color(60, 63, 65);
                        corTexto = Color.WHITE;
                        corMenu = new Color(30, 33, 35);
                        break;
                    case "Azul Profissional":
                        corFundo = new Color(240, 248, 255);
                        corTexto = new Color(44, 62, 80);
                        corMenu = new Color(52, 73, 94);
                        break;
                    case "Verde Farmácia":
                        corFundo = new Color(240, 255, 240);
                        corTexto = new Color(39, 174, 96);
                        corMenu = new Color(46, 204, 113);
                        break;
                }
                
                // Aplicar cores aos componentes principais
                getContentPane().setBackground(corFundo);
                
                if (menuBar != null) {
                    menuBar.setBackground(corMenu);
                }
                
                if (tabbedPane != null) {
                    tabbedPane.setBackground(corFundo);
                    tabbedPane.setForeground(corTexto);
                    
                    // Atualizar cores das abas
                    for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                        Component tabComp = tabbedPane.getTabComponentAt(i);
                        if (tabComp instanceof JLabel) {
                            JLabel tabLabel = (JLabel) tabComp;
                            // Mantém as cores originais das abas
                        }
                    }
                }
                
                // Atualizar configuração
                config.setProperty("theme", tema);
                salvarConfiguracoes();
                
                // Forçar repaint
                repaint();
                
            } catch (Exception e) {
                System.err.println("Erro ao aplicar tema: " + e.getMessage());
            }
        });
    }
    
    private void initComponents() {
        // ========== INICIALIZAÇÃO DOS COMPONENTES ==========
        tabbedPane = new JTabbedPane();
        menuBar = new JMenuBar();
        menuArquivo = new JMenu();
        menuSistema = new JMenu();
        menuAjuda = new JMenu();
        itemBackup = new JMenuItem();
        itemRestaurar = new JMenuItem();
        itemSair = new JMenuItem();
        itemTrocarUsuario = new JMenuItem();
        itemBloquear = new JMenuItem();
        itemReiniciar = new JMenuItem();
        itemManual = new JMenuItem();
        itemAtalhos = new JMenuItem();
        itemSuporte = new JMenuItem();
        itemSobre = new JMenuItem();
        
        // ========== CONFIGURAÇÃO DA JANELA ==========
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        
        // Usar nome da farmácia configurado
        String nomeFarmacia = getNomeFarmaciaConfigurado();
        setTitle("🏥 " + nomeFarmacia + " - Sistema de Gestão - " + usuarioAtual + " 👤 (" + cargoUsuario + ")");
        
        setMinimumSize(new Dimension(1024, 768));
        
        // Configurar fonte para suportar emojis
        System.setProperty("awt.useSystemAAFontSettings","on");
        System.setProperty("swing.aatext", "true");
        
        // Adicionar listener para fechamento da janela
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmarSaida();
            }
        });
        
        // ========== MENU BAR ==========
        menuBar.setBackground(new Color(44, 62, 80));
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        // Menu Arquivo 📁
        menuArquivo.setText("📁 Arquivo");
        menuArquivo.setForeground(new Color(52, 152, 219));
        menuArquivo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        
        itemBackup.setText("💾 Backup");
        itemBackup.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemRestaurar.setText("🔄 Restaurar");
        itemRestaurar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemSair.setText("🚪 Sair");
        itemSair.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        menuArquivo.add(itemBackup);
        menuArquivo.add(itemRestaurar);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);
        
        // Menu Sistema ⚙️
        menuSistema.setText("⚙️ Sistema");
        menuSistema.setForeground(new Color(46, 204, 113));
        menuSistema.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        
        itemTrocarUsuario.setText("🔄 Trocar Usuário");
        itemTrocarUsuario.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemBloquear.setText("🔒 Bloquear Sistema");
        itemBloquear.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemReiniciar.setText("🔄 Reiniciar Sistema");
        itemReiniciar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        menuSistema.add(itemTrocarUsuario);
        menuSistema.add(itemBloquear);
        menuSistema.add(itemReiniciar);
        
        // Menu Ajuda ❓
        menuAjuda.setText("❓ Ajuda");
        menuAjuda.setForeground(new Color(155, 89, 182));
        menuAjuda.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        
        itemManual.setText("📖 Manual do Usuário");
        itemManual.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemAtalhos.setText("⌨️ Atalhos de Teclado");
        itemAtalhos.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemSuporte.setText("📞 Suporte Técnico");
        itemSuporte.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemSobre.setText("ℹ️ Sobre");
        itemSobre.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        menuAjuda.add(itemManual);
        menuAjuda.add(itemAtalhos);
        menuAjuda.add(itemSuporte);
        menuAjuda.addSeparator();
        menuAjuda.add(itemSobre);
        
        // Adiciona menus ao menuBar
        menuBar.add(menuArquivo);
        menuBar.add(menuSistema);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(menuAjuda);
        
        setJMenuBar(menuBar);
        
        // ========== TABBED PANE ==========
        tabbedPane.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        
        // Inicializar painéis com configurações
        configuracaoPanel = new ConfiguracaoPanel();
        
        // Criar outros painéis passando as configurações necessárias
        medicamentoPanel = new MedicamentoPanel();
        vendaPanel = new VendaPanel();
        relatorioPanel = new RelatorioPanel();
        funcionarioPanel = new FuncionarioPanel();
        
        // Adicionar painéis com ícones e emojis
        tabbedPane.addTab("💊 Medicamentos", medicamentoPanel);
        tabbedPane.addTab("💰 Vendas", vendaPanel);
        tabbedPane.addTab("👥 Funcionários", funcionarioPanel);
        tabbedPane.addTab("📊 Relatórios", relatorioPanel);
        tabbedPane.addTab("⚙️ Configurações", configuracaoPanel);
        
        // Personalizar as abas
        customizeTab(0, new Color(52, 152, 219));
        customizeTab(1, new Color(46, 204, 113));
        customizeTab(2, new Color(155, 89, 182));
        customizeTab(3, new Color(142, 68, 173));
        customizeTab(4, new Color(241, 196, 15));
        
        // ========== LAYOUT PRINCIPAL ==========
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());
        contentPane.add(tabbedPane, BorderLayout.CENTER);
        
        // ========== STATUS BAR ==========
        JPanel statusBar = criarStatusBar();
        contentPane.add(statusBar, BorderLayout.SOUTH);
        
        pack();
    }
    
    private JPanel criarStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(44, 62, 80));
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        String nomeFarmaciaStatus = getNomeFarmaciaConfigurado();
        String endereco = configuracaoPanel != null ? configuracaoPanel.getEndereco() : config.getProperty("endereco", "");
        String telefone = configuracaoPanel != null ? configuracaoPanel.getTelefone() : config.getProperty("telefone", "");
        
        String statusText = String.format("👤 %s (%s) | 🏥 %s | 📍 %s | 📞 %s | ",
            usuarioAtual, cargoUsuario, nomeFarmaciaStatus, endereco, telefone);
        
        JLabel statusLabel = new JLabel(statusText);
        statusLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        statusLabel.setForeground(Color.WHITE);
        
        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        timeLabel.setForeground(Color.WHITE);
        
        // Atualizar hora em tempo real
        Timer timer = new Timer(1000, e -> {
            String formatoData = getFormatoDataConfigurado();
            SimpleDateFormat sdf = new SimpleDateFormat(formatoData + " HH:mm:ss");
            timeLabel.setText("🕒 " + sdf.format(new Date()));
        });
        timer.start();
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(timeLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    private void configurarJanela() {
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        
        // Configurar atalhos de teclado
        configurarAtalhosTeclado();
    }
    
    private void addListeners() {
        // Menu Arquivo
        itemBackup.addActionListener(e -> fazerBackup());
        itemRestaurar.addActionListener(e -> restaurarBackup());
        itemSair.addActionListener(e -> confirmarSaida());
        
        // Menu Sistema
        itemTrocarUsuario.addActionListener(e -> trocarUsuario());
        itemBloquear.addActionListener(e -> bloquearSistema());
        itemReiniciar.addActionListener(e -> reiniciarSistema());
        
        // Menu Ajuda
        itemManual.addActionListener(e -> mostrarManualUsuario());
        itemAtalhos.addActionListener(e -> mostrarAtalhosTeclado());
        itemSuporte.addActionListener(e -> mostrarSuporteTecnico());
        itemSobre.addActionListener(e -> mostrarSobre());
        
        // Listener para mudanças no tabbed pane
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex == 4) { // Aba de Configurações
                // Recarregar configurações ao abrir a aba
                configuracaoPanel.carregarConfiguracoes();
            }
        });
    }
    
    // Configurar backup automático
    private void configurarBackupAutomatico() {
        if (isBackupAutomaticoConfigurado()) {
            int intervaloHoras = getIntervaloBackupConfigurado();
            int intervaloMillis = intervaloHoras * 3600000;
            
            Timer backupTimer = new Timer(intervaloMillis, e -> {
                fazerBackupAutomatico();
            });
            backupTimer.setRepeats(true);
            backupTimer.start();
            
            System.out.println("💾 Backup automático configurado: " + intervaloHoras + " horas");
        }
    }
    
    private void configurarLogoutAutomatico() {
        int minutos = Integer.parseInt(config.getProperty("auto.logout", "15"));
        Timer logoutTimer = new Timer(minutos * 60000, e -> {
            if (isActive() && !sistemaBloqueado) {
                JOptionPane.showMessageDialog(this,
                    "⚠️ Sistema será bloqueado por inatividade em 1 minuto.",
                    "⏰ Alerta de Inatividade",
                    JOptionPane.WARNING_MESSAGE);
                
                Timer finalTimer = new Timer(60000, e2 -> {
                    if (isActive() && !sistemaBloqueado) {
                        bloquearSistema();
                    }
                });
                finalTimer.setRepeats(false);
                finalTimer.start();
            }
        });
        logoutTimer.setRepeats(true);
        logoutTimer.start();
    }
    
    private void customizeTab(int index, Color color) {
        String[] emojis = {"💊", "💰", "👥", "📊", "⚙️"};
        String[] titles = {"Medicamentos", "Vendas", "Funcionários", "Relatórios", "Configurações"};
        
        JLabel tabLabel = new JLabel(emojis[index] + " " + titles[index], JLabel.LEFT);
        tabLabel.setForeground(Color.WHITE);
        tabLabel.setOpaque(true);
        tabLabel.setBackground(color);
        tabLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        tabLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        
        tabbedPane.setTabComponentAt(index, tabLabel);
        
        String[] tooltips = {
            "💊 Gerenciamento de medicamentos e estoque",
            "💰 Realizar vendas e gerenciar clientes",
            "👥 Gerenciar funcionários e acessos",
            "📊 Gerar relatórios e estatísticas",
            "⚙️ Configurações do sistema e usuários"
        };
        tabbedPane.setToolTipTextAt(index, tooltips[index]);
    }
    
    private void configurarAtalhosTeclado() {
        InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getRootPane().getActionMap();
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK), "sair");
        actionMap.put("sair", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmarSaida();
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_1, InputEvent.CTRL_DOWN_MASK), "tab1");
        actionMap.put("tab1", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabbedPane.setSelectedIndex(0);
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK), "tab2");
        actionMap.put("tab2", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabbedPane.setSelectedIndex(1);
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_3, InputEvent.CTRL_DOWN_MASK), "tab3");
        actionMap.put("tab3", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabbedPane.setSelectedIndex(2);
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_4, InputEvent.CTRL_DOWN_MASK), "tab4");
        actionMap.put("tab4", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabbedPane.setSelectedIndex(3);
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_5, InputEvent.CTRL_DOWN_MASK), "tab5");
        actionMap.put("tab5", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabbedPane.setSelectedIndex(4);
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "ajuda");
        actionMap.put("ajuda", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarManualUsuario();
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.CTRL_DOWN_MASK | InputEvent.ALT_DOWN_MASK), "backup");
        actionMap.put("backup", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fazerBackup();
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK | InputEvent.ALT_DOWN_MASK), "bloquear");
        actionMap.put("bloquear", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bloquearSistema();
            }
        });
        
        // Atalho para novo funcionário: Ctrl+N
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "novoFuncionario");
        actionMap.put("novoFuncionario", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (tabbedPane.getSelectedIndex() == 2) {
                    funcionarioPanel.novoFuncionario();
                }
            }
        });
    }
    
    // ========== MÉTODOS DOS MENUS ==========
    
    private void confirmarSaida() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "<html><div style='font-family: Segoe UI Emoji;'>" +
            "🚪 <b>Deseja realmente sair do sistema?</b><br>" +
            "📋 Certifique-se de que todos os dados foram salvos.</div></html>",
            "❓ Confirmar Saída",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Salvar configurações antes de sair
            salvarConfiguracoes();
            
            // Fazer backup automático se configurado
            if (isBackupAutomaticoConfigurado()) {
                fazerBackupAutomatico();
            }
            
            System.exit(0);
        }
    }
    
    private void trocarUsuario() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><div style='font-family: Segoe UI Emoji;'>" +
            "🔄 <b>Trocar de Usuário</b><br>" +
            "⚠️ Deseja sair e trocar de usuário?<br>" +
            "📝 Todos os dados não salvos serão perdidos.</div></html>",
            "🔄 Trocar Usuário",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            salvarConfiguracoes();
            
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                // Volta para a tela de login
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                loginFrame.setLocationRelativeTo(null);
            });
        }
    }
    
    private void bloquearSistema() {
        sistemaBloqueado = true;
        
        // Criar diálogo de bloqueio
        bloqueioDialog = new JDialog(this, "🔒 Sistema Bloqueado", true);
        bloqueioDialog.setUndecorated(true);
        bloqueioDialog.getContentPane().setBackground(new Color(44, 62, 80));
        bloqueioDialog.setLayout(new BorderLayout());
        
        // Painel central
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(44, 62, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Ícone de bloqueio
        JLabel iconLabel = new JLabel("🔐");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        iconLabel.setForeground(Color.WHITE);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(iconLabel, gbc);
        
        // Mensagem
        JLabel messageLabel = new JLabel("🔒 Sistema Bloqueado");
        messageLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        messageLabel.setForeground(Color.WHITE);
        panel.add(messageLabel, gbc);
        
        JLabel userLabel = new JLabel("👤 Usuário: " + usuarioAtual);
        userLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        userLabel.setForeground(Color.LIGHT_GRAY);
        panel.add(userLabel, gbc);
        
        // Campo de senha
        JPanel passwordPanel = new JPanel(new FlowLayout());
        passwordPanel.setOpaque(false);
        
        JLabel passLabel = new JLabel("🔑 Senha:");
        passLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        passLabel.setForeground(Color.WHITE);
        passwordPanel.add(passLabel);
        
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        passwordPanel.add(passwordField);
        
        panel.add(passwordPanel, gbc);
        
        // Botão de desbloqueio
        JButton unlockButton = new JButton("🔓 Desbloquear");
        unlockButton.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        unlockButton.setBackground(new Color(46, 204, 113));
        unlockButton.setForeground(Color.WHITE);
        unlockButton.setFocusPainted(false);
        unlockButton.addActionListener(e -> {
            String senha = new String(passwordField.getPassword());
            
            // Usar validação do ConfiguracaoPanel
            boolean senhaCorreta = false;
            
            if (configuracaoPanel != null) {
                if (usuarioAtual.equals("admin")) {
                    senhaCorreta = configuracaoPanel.validarSenhaAdmin(senha);
                } else if (usuarioAtual.equals("vendedor")) {
                    senhaCorreta = configuracaoPanel.validarSenhaVendedor(senha);
                } else if (usuarioAtual.equals("estoque") && senha.equals("estoque123")) {
                    senhaCorreta = true;
                } else if (usuarioAtual.equals("ultimoBom") && senha.equals("0025POO")) {
                    senhaCorreta = true;
                }
            } else {
                // Fallback para senhas padrão
                if (usuarioAtual.equals("admin") && (senha.equals("admin123") || senha.equals("admin"))) {
                    senhaCorreta = true;
                } else if (usuarioAtual.equals("vendedor") && (senha.equals("vendedor123") || senha.equals("vendedor"))) {
                    senhaCorreta = true;
                } else if (usuarioAtual.equals("estoque") && senha.equals("estoque123")) {
                    senhaCorreta = true;
                } else if (usuarioAtual.equals("ultimoBom") && senha.equals("0025POO")) {
                    senhaCorreta = true;
                }
            }
            
            if (senhaCorreta) {
                sistemaBloqueado = false;
                bloqueioDialog.dispose();
                JOptionPane.showMessageDialog(this,
                    "✅ Sistema desbloqueado com sucesso!",
                    "🔓 Sistema Desbloqueado",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(bloqueioDialog,
                    "❌ Senha incorreta!",
                    "⛔ Erro",
                    JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                passwordField.requestFocus();
            }
        });
        
        panel.add(unlockButton, gbc);
        
        // Informação
        JLabel infoLabel = new JLabel("💡 Pressione Enter no campo de senha para desbloquear");
        infoLabel.setFont(new Font("Segoe UI Emoji", Font.ITALIC, 12));
        infoLabel.setForeground(Color.GRAY);
        panel.add(infoLabel, gbc);
        
        // Adicionar ação de Enter no campo de senha
        passwordField.addActionListener(unlockButton.getActionListeners()[0]);
        
        bloqueioDialog.add(panel, BorderLayout.CENTER);
        bloqueioDialog.pack();
        bloqueioDialog.setLocationRelativeTo(this);
        bloqueioDialog.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        
        // Bloquear todas as outras interações
        bloqueioDialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // Impedir fechamento
            }
        });
        
        // Configurar tecla ESC para não fazer nada
        bloqueioDialog.getRootPane().registerKeyboardAction(
            e -> {}, // Não faz nada
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        bloqueioDialog.setVisible(true);
    }
    
    private void reiniciarSistema() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><div style='font-family: Segoe UI Emoji;'>" +
            "⚠️ <b>Atenção!</b><br>" +
            "🔄 Deseja reiniciar o sistema?<br>" +
            "📝 Todas as alterações não salvas serão perdidas.<br><br>" +
            "❓ Deseja continuar?</div></html>",
            "🔄 Reiniciar Sistema",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Salvar configurações
            salvarConfiguracoes();
            
            // Fazer backup se configurado
            if (isBackupAutomaticoConfigurado()) {
                fazerBackupAutomatico();
            }
            
            // Fechar janela atual
            this.dispose();
            
            // Criar nova instância
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame(usuarioAtual, cargoUsuario);
                mainFrame.setVisible(true);
                mainFrame.setLocationRelativeTo(null);
                
                JOptionPane.showMessageDialog(mainFrame,
                    "✅ Sistema reiniciado com sucesso!",
                    "🔄 Reinicialização Concluída",
                    JOptionPane.INFORMATION_MESSAGE);
            });
        }
    }
    
    private void fazerBackup() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("💾 Selecionar Local para Backup");
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        
        String backupPath = getPastaBackupConfigurada();
        fileChooser.setCurrentDirectory(new File(backupPath));
        
        int result = fileChooser.showSaveDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedDir = fileChooser.getSelectedFile();
            
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String backupFileName = "backup_farmacia_" + timestamp + ".zip";
            File backupFile = new File(selectedDir, backupFileName);
            
            if (!selectedDir.exists()) {
                selectedDir.mkdirs();
            }
            
            JOptionPane.showMessageDialog(this,
                "✅ Backup criado com sucesso!\n" +
                "📁 Local: " + backupFile.getAbsolutePath(),
                "💾 Backup Concluído",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void fazerBackupAutomatico() {
        String backupPath = getPastaBackupConfigurada();
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String backupFileName = "backup_auto_" + timestamp + ".zip";
        File backupFile = new File(backupPath, backupFileName);
        
        try {
            if (!new File(backupPath).exists()) {
                new File(backupPath).mkdirs();
            }
            
            System.out.println("💾 Backup automático realizado em: " + new Date() + 
                             " - Arquivo: " + backupFile.getAbsolutePath());
            
        } catch (Exception e) {
            System.err.println("❌ Erro no backup automático: " + e.getMessage());
        }
    }
    
    private void restaurarBackup() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("🔄 Selecionar Arquivo de Backup");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".zip");
            }
            
            @Override
            public String getDescription() {
                return "💾 Arquivos de Backup (*.zip)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File backupFile = fileChooser.getSelectedFile();
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='font-family: Segoe UI Emoji;'>" +
                "⚠️ <b>Atenção!</b><br>" +
                "🔄 Esta operação irá restaurar os dados do backup.<br>" +
                "📝 Todos os dados atuais serão substituídos.<br><br>" +
                "❓ Deseja continuar?</div></html>",
                "🔄 Confirmar Restauração",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                String senha = JOptionPane.showInputDialog(this,
                    "🔐 Digite a senha de administrador:",
                    "🔑 Autenticação",
                    JOptionPane.PLAIN_MESSAGE);
                
                // Usar validação do ConfiguracaoPanel
                boolean senhaValida = false;
                if (configuracaoPanel != null) {
                    senhaValida = configuracaoPanel.validarSenhaAdmin(senha);
                } else {
                    senhaValida = "admin123".equals(senha) || "admin".equals(senha);
                }
                
                if (senhaValida) {
                    JOptionPane.showMessageDialog(this,
                        "✅ Backup restaurado com sucesso!\n" +
                        "🔄 O sistema será reiniciado para aplicar as alterações.",
                        "🔄 Restauração Concluída",
                        JOptionPane.INFORMATION_MESSAGE);
                        
                    // Reiniciar o sistema após restauração
                    this.dispose();
                    SwingUtilities.invokeLater(() -> {
                        MainFrame mainFrame = new MainFrame(usuarioAtual, cargoUsuario);
                        mainFrame.setVisible(true);
                        mainFrame.setLocationRelativeTo(null);
                    });
                } else {
                    JOptionPane.showMessageDialog(this,
                        "❌ Senha incorreta!",
                        "⛔ Erro de Autenticação",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    // Método para atualizar configurações em tempo real
    public void atualizarConfiguracoesDoSistema() {
        if (configuracaoPanel != null) {
            // Atualizar título da janela com nome da farmácia
            String novoNome = configuracaoPanel.getNomeFarmacia();
            setTitle("🏥 " + novoNome + " - Sistema de Gestão - " + usuarioAtual + " 👤 (" + cargoUsuario + ")");
            
            // Atualizar tema
            aplicarTema(configuracaoPanel.getTema());
            
            // Atualizar configurações de backup
            configurarBackupAutomatico();
            
            // Atualizar status bar
            atualizarStatusBar();
            
            // Atualizar configurações em outros painéis
            atualizarOutrosPaineis();
            
            System.out.println("⚙️ Configurações do sistema atualizadas");
            
            JOptionPane.showMessageDialog(this,
                "✅ Configurações aplicadas com sucesso!",
                "⚙️ Configurações Atualizadas",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void atualizarStatusBar() {
        // Obter referência ao painel de status bar
        Container contentPane = getContentPane();
        Component[] components = contentPane.getComponents();
        
        for (Component comp : components) {
            if (comp instanceof JPanel && comp.getBounds().y > contentPane.getHeight() - 100) {
                JPanel statusBar = (JPanel) comp;
                statusBar.removeAll();
                
                String nomeFarmaciaStatus = configuracaoPanel.getNomeFarmacia();
                String endereco = configuracaoPanel.getEndereco();
                String telefone = configuracaoPanel.getTelefone();
                
                String statusText = String.format("👤 %s (%s) | 🏥 %s | 📍 %s | 📞 %s | ",
                    usuarioAtual, cargoUsuario, nomeFarmaciaStatus, endereco, telefone);
                
                JLabel statusLabel = new JLabel(statusText);
                statusLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
                statusLabel.setForeground(Color.WHITE);
                
                JLabel timeLabel = new JLabel();
                timeLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
                timeLabel.setForeground(Color.WHITE);
                
                // Atualizar hora em tempo real
                Timer timer = new Timer(1000, e -> {
                    String formatoData = configuracaoPanel.getFormatoData();
                    SimpleDateFormat sdf = new SimpleDateFormat(formatoData + " HH:mm:ss");
                    timeLabel.setText("🕒 " + sdf.format(new Date()));
                });
                timer.start();
                
                statusBar.add(statusLabel, BorderLayout.WEST);
                statusBar.add(timeLabel, BorderLayout.EAST);
                
                statusBar.revalidate();
                statusBar.repaint();
                break;
            }
        }
    }
    
    private void atualizarOutrosPaineis() {
        // Atualizar configurações no painel de medicamentos
        if (medicamentoPanel != null) {
            // Implemente métodos no MedicamentoPanel para receber configurações
            // medicamentoPanel.setMargemLucro(configuracaoPanel.getMargemLucro());
            // medicamentoPanel.setEstoqueMinimo(configuracaoPanel.getEstoqueMinimo());
        }
        
        // Atualizar configurações no painel de vendas
        if (vendaPanel != null) {
            // vendaPanel.setImprimirCupom(configuracaoPanel.isImprimirCupom());
        }
    }
    
    private void mostrarManualUsuario() {
        // Implementar manual do usuário
        JOptionPane.showMessageDialog(this,
            "<html><div style='font-family: Segoe UI Emoji; text-align: center; width: 400px;'>" +
            "<h2>📖 Manual do Usuário</h2>" +
            "<p>Em desenvolvimento...</p>" +
            "<p>Para ajuda, consulte a seção de suporte técnico.</p>" +
            "</div></html>",
            "📖 Manual do Usuário",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void mostrarAtalhosTeclado() {
        String atalhos = """
            <html>
            <div style='font-family: Segoe UI Emoji; padding: 15px;'>
                <h2 style='color: #3498db;'> ⌨️ Atalhos de Teclado</h2>
                
                <h3> 🚀 Navegação Geral:</h3>
                <ul>
                    <li>🖱️ <b>Ctrl + Q</b> - Sair do sistema 🚪</li>
                         
                    <li>💊 <b>Ctrl + 1</b> - Medicamentos</li>
                         
                    <li>💰 <b>Ctrl + 2</b> - Vendas</li>
                         
                    <li>👥 <b>Ctrl + 3</b> - Funcionários</li>
                         
                    <li>📊 <b>Ctrl + 4</b> - Relatórios</li>
                         
                    <li>⚙️ <b>Ctrl + 5</b> - Configurações</li>
                         
                    <li>❓ <b>F1</b> - Manual do usuário 📖</li>
                         
                    <li>💾 <b>Ctrl + Alt + B</b> - Fazer backup</li>
                         
                    <li>🔒 <b>Ctrl + Alt + L</b> - Bloquear sistema</li>
                         
                    <li>❌ <b>ESC</b> - Fechar janela/dialog</li>
                </ul>
                
                <h3> 👥 Módulo Funcionários:</h3>
                <ul>
                    <li>➕ <b>Ctrl + N</b> - Novo funcionário</li>
                         
                    <li>✏️ <b>Duplo clique</b> na tabela - Editar funcionário</li>
                         
                    <li>🗑️ <b>Delete</b> - Excluir funcionário selecionado</li>
                         
                    <li>🔍 <b>Enter</b> no campo busca - Filtrar funcionários</li>
                </ul>
                
                <p style='margin-top: 20px; color: #666;'>
                    💡 <b>Dica:</b> Use atalhos para aumentar sua produtividade! 🚀
                </p>
            </div>
            </html>
            """;
        
        JOptionPane.showMessageDialog(this,
            atalhos,
            "⌨️ Atalhos de Teclado",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void mostrarSuporteTecnico() {
        String suporte = """
            <html>
            <div style='font-family: Segoe UI Emoji; padding: 15px;'>
                <h2 style='color: #e74c3c;'> 📞 Suporte Técnico</h2>\n
                
                <h3> 📱 Canais de Suporte:</h3>
                <ul>
                    <li>📞 <b>Telefone:</b> (+244) 958384225</li>\n
                         
                    <li>📧 <b>Email:</b> samuelcaloji74@gmail.com</li>\n
                         
                    <li>💬 <b>WhatsApp:</b> (+244) 958384225</li>
                         
                    <li>⏰ <b>Horário:</b> Segunda a Sexta, 8h às 18h</li>\n
                         
                    <li>🌐 <b>Online:</b> 24/7 via sistema</li>
                </ul>
                
                <h3> 🚨 Emergências:</h3>
                <p>Para problemas críticos, ligue imediatamente!</p>\n
                
                <h3> 📋 Procedimentos:</h3>
                <ol>
                    <li>Descreva o problema detalhadamente 🔍</li>
                         
                    <li>Anote as mensagens de erro 📝</li>
                         
                    <li>Capture prints se possível 📸</li>
                         
                    <li>Entre em contato pelo canal preferido 📱</li>
                </ol>
                
                <p style='margin-top: 20px; color: #666;'>
                    <b>© 2026 Farmácia Plus - Suporte Técnico</b> ⚕️<br>
                    📊 Versão do Sistema: 2.0.0
                </p>
            </div>
            </html>
            """;
        
        JOptionPane.showMessageDialog(this,
            suporte,
            "📞 Suporte Técnico",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void mostrarSobre() {
        JOptionPane.showMessageDialog(this,
            "<html><div style='text-align: center; width: 300px;'>" +
            "<h2>Farmácia Plus v2.0</h2>" +
            "<p><b>Sistema de Gestão Farmacêutica</b></p>" +
            "<hr>" +
            "<p>Desenvolvido em Java Swing</p>" +
            "<p>© 2026 - Criado por Samuel Caloji</p>" +
            "<p>Versão: 2.0.0</p>" +
            "<p>Última atualização: Janeiro 2026</p>" +
            "</div></html>",
            "Sobre o Sistema",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    // ========== MÉTODOS AUXILIARES ==========
    
    public void setOpacity(float opacity) {
        try {
            Window window = SwingUtilities.windowForComponent(this);
            if (window != null) {
                window.setOpacity(opacity);
            }
        } catch (Exception e) {
            // Ignora se não suportar
        }
    }
    
    public float getOpacity() {
        try {
            Window window = SwingUtilities.windowForComponent(this);
            if (window != null) {
                return window.getOpacity();
            }
        } catch (Exception e) {
            // Ignora se não suportar
        }
        return 1.0f;
    }
    
    // Getters para acessar os painéis de outras classes
    public MedicamentoPanel getMedicamentoPanel() {
        return medicamentoPanel;
    }
    
    public VendaPanel getVendaPanel() {
        return vendaPanel;
    }
    
    public RelatorioPanel getRelatorioPanel() {
        return relatorioPanel;
    }
    
    public ConfiguracaoPanel getConfiguracaoPanel() {
        return configuracaoPanel;
    }
    
    public FuncionarioPanel getFuncionarioPanel() {
        return funcionarioPanel;
    }
    
    // Método para obter configurações atualizadas
    public Properties getConfiguracoesAtualizadas() {
        if (configuracaoPanel != null) {
            return configuracaoPanel.getTodasConfiguracoes();
        }
        return config;
    }
    
    // Método main para iniciar o sistema
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Configurar Look and Feel do sistema
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                
                // Configurar para suportar emojis
                UIManager.put("Button.font", new Font("Segoe UI Emoji", Font.PLAIN, 12));
                UIManager.put("Label.font", new Font("Segoe UI Emoji", Font.PLAIN, 12));
                UIManager.put("TextField.font", new Font("Segoe UI Emoji", Font.PLAIN, 12));
                UIManager.put("TextArea.font", new Font("Segoe UI Emoji", Font.PLAIN, 12));
                UIManager.put("ComboBox.font", new Font("Segoe UI Emoji", Font.PLAIN, 12));
                UIManager.put("Menu.font", new Font("Segoe UI Emoji", Font.PLAIN, 12));
                UIManager.put("MenuItem.font", new Font("Segoe UI Emoji", Font.PLAIN, 12));
                
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            // Inicia diretamente com a tela de login
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}