package farmacia.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public class MainFrameFuncionario extends JFrame {
    private JTabbedPane tabbedPane;
    private JMenuBar menuBar;
    private JMenu menuSistema;
    private JMenu menuAjuda;
    private JMenuItem itemTrocarUsuario;
    private JMenuItem itemBloquear;
    private JMenuItem itemManual;
    private JMenuItem itemSuporte;
    private JMenuItem itemSobre;
    
    // Painéis para funcionário
    private VendaPanelFuncionario vendaPanel;
    private MedicamentoPanelFuncionario medicamentoPanel;
    
    // Referência ao ConfiguracaoPanel
    private ConfiguracaoPanel configuracaoPanel;
    
    // Informações do funcionário
    private String nomeFuncionario;
    private String cargo;
    
    // Configurações
    private Properties config;
    private static final String CONFIG_FILE = "config.properties";
    
    public MainFrameFuncionario(String nomeFuncionario, String cargo) {
        this.nomeFuncionario = nomeFuncionario;
        this.cargo = cargo;
        this.configuracaoPanel = new ConfiguracaoPanel();
        
        carregarConfiguracoes();
        initComponents();
        configurarJanela();
        addListeners();
        aplicarConfiguracoesDoSistema();
    }
    
    private void carregarConfiguracoes() {
        config = new Properties();
        try {
            File configFile = new File(CONFIG_FILE);
            if (configFile.exists()) {
                FileInputStream fis = new FileInputStream(configFile);
                config.load(fis);
                fis.close();
            }
        } catch (IOException e) {
            System.err.println("Erro ao carregar configurações: " + e.getMessage());
        }
    }
    
    private void initComponents() {
        // ========== INICIALIZAÇÃO DOS COMPONENTES ==========
        tabbedPane = new JTabbedPane();
        menuBar = new JMenuBar();
        menuSistema = new JMenu();
        menuAjuda = new JMenu();
        itemTrocarUsuario = new JMenuItem();
        itemBloquear = new JMenuItem();
        itemManual = new JMenuItem();
        itemSuporte = new JMenuItem();
        itemSobre = new JMenuItem();
        
        // ========== CONFIGURAÇÃO DA JANELA ==========
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        
        // Usar fonte com suporte a emojis
        String nomeFarmacia = configuracaoPanel.getNomeFarmacia();
        setTitle("🏥 Farmácia Plus - Módulo Vendedor - " + nomeFarmacia);
        setMinimumSize(new Dimension(1024, 768));
        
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
        
        // Menu Sistema (limitado para funcionário) - COM EMOJI
        menuSistema.setText("⚙️ Sistema");
        menuSistema.setForeground(new Color(46, 204, 113));
        menuSistema.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        
        itemTrocarUsuario.setText("🔄 Trocar Usuário");
        itemTrocarUsuario.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemBloquear.setText("🔒 Bloquear Sistema");
        itemBloquear.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        menuSistema.add(itemTrocarUsuario);
        menuSistema.add(itemBloquear);
        
        // Menu Ajuda - COM EMOJI
        menuAjuda.setText("❓ Ajuda");
        menuAjuda.setForeground(new Color(46, 204, 113));
        menuAjuda.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        
        itemManual.setText("📖 Manual do Usuário");
        itemManual.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemSuporte.setText("📞 Suporte Técnico");
        itemSuporte.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        itemSobre.setText("ℹ️ Sobre");
        itemSobre.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        menuAjuda.add(itemManual);
        menuAjuda.add(itemSuporte);
        menuAjuda.addSeparator();
        menuAjuda.add(itemSobre);
        
        // Adiciona menus ao menuBar (menu Arquivo removido para funcionários)
        menuBar.add(menuSistema);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(menuAjuda);
        
        setJMenuBar(menuBar);
        
        // ========== TABBED PANE - COM EMOJI ==========
        tabbedPane.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        
        // Inicializar os painéis (APENAS VENDAS E CONSULTA)
        // PASSAR AS CONFIGURAÇÕES DIRETAMENTE NOS CONSTRUTORES
        vendaPanel = new VendaPanelFuncionario(configuracaoPanel);
        medicamentoPanel = new MedicamentoPanelFuncionario(configuracaoPanel);
        
        // Adicionar painéis com ícones - MESMAS ABAS DA MAINFRAME
        tabbedPane.addTab("💊 Medicamentos", medicamentoPanel);
        tabbedPane.addTab("💰 Vendas", vendaPanel);
        
        // Personalizar as abas - MESMAS CORES DA MAINFRAME
        customizeTab(0, new Color(52, 152, 219)); // Azul
        customizeTab(1, new Color(46, 204, 113)); // Verde
        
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
        
        // Obter informações do ConfiguracaoPanel
        String nomeFarmacia = configuracaoPanel.getNomeFarmacia();
        String endereco = configuracaoPanel.getEndereco();
        String telefone = configuracaoPanel.getTelefone();
        
        JLabel statusLabel = new JLabel("👤 " + nomeFuncionario + " | 🎯 " + cargo + 
            " | 🏥 " + nomeFarmacia + " | 📍 " + endereco + " | 📞 " + telefone + " | ");
        statusLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        statusLabel.setForeground(Color.WHITE);
        
        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        timeLabel.setForeground(Color.WHITE);
        
        // Usar formato de data do ConfiguracaoPanel
        String formatoData = configuracaoPanel.getFormatoData();
        
        // Atualizar hora em tempo real
        Timer timer = new Timer(1000, e -> {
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
        
        // Aplicar tema do ConfiguracaoPanel
        aplicarTema(configuracaoPanel.getTema());
        
        // Configurar atalhos de teclado
        configurarAtalhosTeclado();
    }
    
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
                }
                
                // Forçar repaint
                repaint();
                
            } catch (Exception e) {
                System.err.println("Erro ao aplicar tema: " + e.getMessage());
            }
        });
    }
    
    private void addListeners() {
        // Menu Sistema
        itemTrocarUsuario.addActionListener(e -> trocarUsuario());
        itemBloquear.addActionListener(e -> bloquearSistema());
        
        // Menu Ajuda
        itemManual.addActionListener(e -> mostrarManualUsuario());
        itemSuporte.addActionListener(e -> mostrarSuporteTecnico());
        itemSobre.addActionListener(e -> mostrarSobre());
    }
    
    private void customizeTab(int index, Color color) {
        String[] emojis = {"💊", "💰"};
        String[] titles = {"Medicamentos", "Vendas"};
        
        JLabel tabLabel = new JLabel(emojis[index] + " " + titles[index], JLabel.LEFT);
        tabLabel.setForeground(Color.WHITE);
        tabLabel.setOpaque(true);
        tabLabel.setBackground(color);
        tabLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        tabLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        
        tabbedPane.setTabComponentAt(index, tabLabel);
        
        String[] tooltips = {
            "💊 Consultar informações de medicamentos (somente leitura)",
            "💰 Realizar vendas e gerenciar clientes"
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
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "ajuda");
        actionMap.put("ajuda", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarManualUsuario();
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "novaVenda");
        actionMap.put("novaVenda", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (tabbedPane.getSelectedIndex() == 1) {
  //                  vendaPanel.novaVenda();
                }
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "atualizar");
        actionMap.put("atualizar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (tabbedPane.getSelectedIndex() == 0) {
                    medicamentoPanel.atualizarTabela();
                } else if (tabbedPane.getSelectedIndex() == 1) {
//                    vendaPanel.atualizarListaMedicamentos();
                }
            }
        });
    }
    
    // Aplicar configurações do ConfiguracaoPanel
    private void aplicarConfiguracoesDoSistema() {
        // As configurações já foram passadas nos construtores dos painéis
        
        // Aplicar configurações de impressão
        String impressora = configuracaoPanel.getImpressora();
        boolean imprimirCupom = configuracaoPanel.isImprimirCupom();
        
        System.out.println("⚙️ Configurações aplicadas para funcionário:");
        System.out.println("  - Impressora: " + impressora);
        System.out.println("  - Imprimir cupom: " + imprimirCupom);
        System.out.println("  - Tema: " + configuracaoPanel.getTema());
    }
    
    private void confirmarSaida() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "<html><div style='font-family: Segoe UI Emoji;'>" +
            "🚪 <b>Deseja realmente sair do sistema?</b><br>" +
            "📋 Certifique-se de que todas as vendas foram finalizadas.</div></html>",
            "❓ Confirmar Saída",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
    
    private void trocarUsuario() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><div style='font-family: Segoe UI Emoji;'>" +
            "🔄 <b>Trocar de Usuário</b><br>" +
            "⚠️ Deseja sair e trocar de usuário?<br>" +
            "📝 Certifique-se de que todas as vendas foram finalizadas.</div></html>",
            "🔄 Trocar Usuário",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            // Retornar à tela de login
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                loginFrame.setLocationRelativeTo(null);
            });
        }
    }
    
    private void bloquearSistema() {
        String senha = JOptionPane.showInputDialog(this,
            "🔐 Digite sua senha para bloquear:",
            "🔒 Bloquear Sistema",
            JOptionPane.PLAIN_MESSAGE);
        
        if (senha != null) {
            // Validar senha do vendedor usando ConfiguracaoPanel
            if (configuracaoPanel.validarSenhaVendedor(senha)) {
                JOptionPane.showMessageDialog(this,
                    "🔒 Sistema bloqueado com sucesso!\n" +
                    "🔄 Para desbloquear, faça login novamente.",
                    "🔒 Sistema Bloqueado",
                    JOptionPane.INFORMATION_MESSAGE);
                
                this.dispose();
                SwingUtilities.invokeLater(() -> {
                    LoginFrame loginFrame = new LoginFrame();
                    loginFrame.setVisible(true);
                    loginFrame.setLocationRelativeTo(null);
                });
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Senha incorreta!",
                    "⛔ Erro de Autenticação",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void mostrarManualUsuario() {
        String tema = configuracaoPanel.getTema();
        String impressora = configuracaoPanel.getImpressora();
        String imprimirCupom = configuracaoPanel.isImprimirCupom() ? "Sim" : "Não";
        String formatoData = configuracaoPanel.getFormatoData();
        
        String manual = "<html>" +
            "<div style='font-family: Segoe UI Emoji; padding: 15px;'>" +
            "<h2 style='color: #3498db;'>📖 Manual do Vendedor</h2>" +
            
            "<h3> 💰 Como Realizar uma Venda:</h3>" +
            "<ol>" +
            "<li>Na aba <b>💰 Vendas</b>, digite o nome do medicamento no campo de busca</li>" +
            "<li>Selecione o medicamento na lista</li>" +
            "<li>Digite a quantidade desejada</li>" +
            "<li>Clique em <b>Adicionar ao Carrinho</b></li>" +
            "<li>Repita para outros medicamentos</li>" +
            "<li>Clique em <b>Finalizar Venda</b> para concluir</li>" +
            "</ol>" +
            
            "<h3> 💊 Como Consultar Medicamentos:</h3>" +
            "<ul>" +
            "<li>Na aba <b>💊 Medicamentos</b>, você pode ver todos os produtos</li>" +
            "<li>Use o campo de busca para filtrar por nome</li>" +
            "<li>Clique nas colunas para ordenar</li>" +
            "<li>Estoque baixo aparece em <span style='color:red;'><b>vermelho</b></span></li>" +
            "<li>Produtos esgotados aparecem em <span style='color:orange;'><b>laranja</b></span></li>" +
            "</ul>" +
            
            "<h3> ⌨️ Atalhos de Teclado:</h3>" +
            "<ul>" +
            "<li><b>Ctrl + Q</b> - 🚪 Sair do sistema</li>" +
            "<li><b>Ctrl + 1</b> - 💊 Aba Medicamentos (consulta)</li>" +
            "<li><b>Ctrl + 2</b> - 💰 Aba Vendas</li>" +
            "<li><b>F1</b> - 📖 Este manual</li>" +
            "<li><b>F2</b> - 🆕 Nova venda</li>" +
            "<li><b>F5</b> - 🔄 Atualizar lista de medicamentos</li>" +
            "</ul>" +
            
            "<p><b>⚠️ IMPORTANTE:</b> Você não tem permissão para cadastrar, editar ou excluir medicamentos.</p>" +
            
            "<h3> ⚙️ Configurações Ativas:</h3>" +
            "<ul>" +
            "<li>🎨 Tema: <b>" + tema + "</b></li>" +
            "<li>🖨️ Impressora: <b>" + impressora + "</b></li>" +
            "<li>🧾 Imprimir cupom: <b>" + imprimirCupom + "</b></li>" +
            "<li>📅 Formato data: <b>" + formatoData + "</b></li>" +
            "</ul>" +
            "</div>" +
            "</html>";
        
        JOptionPane.showMessageDialog(this,
            manual,
            "📖 Manual do Vendedor",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void mostrarSuporteTecnico() {
        String suporte = "<html>" +
            "<div style='font-family: Segoe UI Emoji; padding: 15px;'>" +
            "<h2 style='color: #e74c3c;'> 📞 Suporte Técnico</h2>" +
            
            "<h3> 📱 Para Vendedores:</h3>" +
            "<ul>" +
            "<li>📞 <b>Telefone:</b> (+244) 958384225</li>" +
            "<li>📧 <b>Email:</b> samuelcaloji74@gmail.com</li>" +
            "<li>💬 <b>WhatsApp:</b> (+244) 958384225</li>" +
            "<li>⏰ <b>Horário:</b> Segunda a Sexta, 8h às 18h</li>" +
            "</ul>" +
            
            "<h3> 🚨 Problemas Comuns:</h3>" +
            "<ol>" +
            "<li><b>❌ Não consigo finalizar venda:</b> Verifique se há medicamentos no carrinho</li>" +
            "<li><b>🔍 Medicamento não aparece:</b> Pode estar com estoque zero</li>" +
            "<li><b>🐌 Sistema lento:</b> Feche e abra o sistema</li>" +
            "</ol>" +
            
            "<h3>⚠️ Emergências:</h3>" +
            "<p>Em caso de falha crítica:</p>" +
            "<ol>" +
            "<li>📝 Anote as vendas manualmente</li>" +
            "<li>📞 Entre em contato com o administrador</li>" +
            "<li>💻 Não desligue o computador</li>" +
            "</ol>" +
            
            "<p style='margin-top: 20px; color: #666;'>" +
            "<b>© 2026 Farmácia Plus - Suporte para Vendedores</b><br>" +
            "📊 Versão do Sistema: 2.0.0" +
            "</p>" +
            "</div>" +
            "</html>";
        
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
    
    // Método para atualizar quando as configurações mudarem
    public void atualizarConfiguracoesDoSistema() {
        // Recarregar configurações
        configuracaoPanel.carregarConfiguracoes();
        
        // Aplicar novo tema
        aplicarTema(configuracaoPanel.getTema());
        
        // Atualizar status bar
        atualizarStatusBar();
        
        // Atualizar título da janela
        String nomeFarmacia = configuracaoPanel.getNomeFarmacia();
        setTitle("🏥 Farmácia Plus - Módulo Vendedor - " + nomeFarmacia);
        
        System.out.println("⚙️ Configurações atualizadas para funcionário");
    }
    
    private void atualizarStatusBar() {
        Container contentPane = getContentPane();
        Component[] components = contentPane.getComponents();
        
        for (Component comp : components) {
            if (comp instanceof JPanel && comp.getBounds().y > contentPane.getHeight() - 100) {
                JPanel statusBar = (JPanel) comp;
                statusBar.removeAll();
                
                String nomeFarmacia = configuracaoPanel.getNomeFarmacia();
                String endereco = configuracaoPanel.getEndereco();
                String telefone = configuracaoPanel.getTelefone();
                
                JLabel statusLabel = new JLabel("👤 " + nomeFuncionario + " | 🎯 " + cargo + 
                    " | 🏥 " + nomeFarmacia + " | 📍 " + endereco + " | 📞 " + telefone + " | ");
                statusLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
                statusLabel.setForeground(Color.WHITE);
                
                JLabel timeLabel = new JLabel();
                timeLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
                timeLabel.setForeground(Color.WHITE);
                
                String formatoData = configuracaoPanel.getFormatoData();
                Timer timer = new Timer(1000, e -> {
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
}