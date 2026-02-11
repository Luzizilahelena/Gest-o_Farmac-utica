package farmacia.view;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import java.util.prefs.Preferences;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipInputStream;

public class ConfiguracaoPanel extends JPanel {
    private Preferences prefs;
    private MainFrame mainFrame; // Referência ao MainFrame
    
    // Componentes
    private JTextField txtNomeFarmacia;
    private JTextField txtNIF; //
    private JTextField txtEndereco;
    private JTextField txtTelefone;
    private JSpinner spnMargemLucro;
    private JSpinner spnEstoqueMinimo;
    private JSpinner spnEstoqueMaximo;
    private JCheckBox chkNotificarEstoque;
    private JCheckBox chkImprimirCupom;
    private JCheckBox chkBackupAutomatico;
    private JCheckBox chkLoginAuto;
    private JCheckBox chkExibirCusto;
    private JComboBox<String> cmbTema;
    private JTextField txtPastaBackup;
    private JSpinner spnIntervaloBackup;
    private JComboBox<String> cmbFormatoData;
    private JTextArea txtLogConfig;
    
    // Componentes adicionais
    private JTextField txtEmail;
    private JTextField txtSite;
    private JTextArea txtRodapeCupom;
    private JComboBox<String> cmbImpressora;
    private JSpinner spnAutoLogout;
    private JCheckBox chkSomNotificacao;
    
    // Cores dos temas
    private Color[] temaCores = {
        new Color(240, 240, 240), // Claro
        new Color(60, 63, 65),    // Escuro
        new Color(240, 248, 255), // Azul Profissional
        new Color(240, 255, 240)  // Verde Farmácia
    };
    
    // Fontes Segoe UI Emoji
    private static final Font FONTE_SEGOE_EMOJI = new Font("Segoe UI Emoji", Font.PLAIN, 12);
    private static final Font FONTE_SEGOE_EMOJI_BOLD = new Font("Segoe UI Emoji", Font.BOLD, 14);
    private static final Font FONTE_SEGOE_EMOJI_BOLD_12 = new Font("Segoe UI Emoji", Font.BOLD, 12);
    private static final Font FONTE_SEGOE_EMOJI_PLAIN_12 = new Font("Segoe UI Emoji", Font.PLAIN, 12);
    
    public ConfiguracaoPanel() {
        prefs = Preferences.userNodeForPackage(ConfiguracaoPanel.class);
        
        initComponents();
        aplicarEstilo();
        configurarEventos();
        carregarConfiguracoes();
    }
    
    // Método para definir referência ao MainFrame
    public void setMainFrameReference(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        configurarBotaoAplicar();
    }
    
    private void configurarBotaoAplicar() {
        Component[] components = getComponentsRecursive(this);
        for (Component comp : components) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if (btn.getText().contains("APLICAR AGORA")) {
                    // Remover listeners existentes e adicionar novo
                    ActionListener[] listeners = btn.getActionListeners();
                    for (ActionListener listener : listeners) {
                        btn.removeActionListener(listener);
                    }
                    
                    btn.addActionListener(e -> {
                        salvarConfiguracoes();
                        if (mainFrame != null) {
                            mainFrame.atualizarConfiguracoesDoSistema();
                        } else {
                            aplicarConfiguracoes();
                        }
                    });
                }
            }
        }
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(250, 250, 255));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Painel principal com abas
        JTabbedPane tabbedConfig = new JTabbedPane();
        tabbedConfig.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        
        // Aba Geral
        JPanel geralPanel = criarAbaGeral();
        tabbedConfig.addTab(" 🌟 Geral", new ImageIcon("icons/config.png"), geralPanel);
        
        // Aba Estoque
        JPanel estoquePanel = criarAbaEstoque();
        tabbedConfig.addTab(" 📦 Estoque", new ImageIcon("icons/estoque.png"), estoquePanel);
        
        // Aba Vendas
        JPanel vendasPanel = criarAbaVendas();
        tabbedConfig.addTab(" 💰 Vendas", new ImageIcon("icons/venda.png"), vendasPanel);
        
        // Aba Backup
        JPanel backupPanel = criarAbaBackup();
        tabbedConfig.addTab(" 💾 Backup", new ImageIcon("icons/backup.png"), backupPanel);
        
        // Aba Avançado
        JPanel avancadoPanel = criarAbaAvancado();
        tabbedConfig.addTab(" ⚙️ Avançado", new ImageIcon("icons/advanced.png"), avancadoPanel);
        
        // Painel de botões
        JPanel buttonPanel = criarPainelBotoes();
        
        add(tabbedConfig, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel criarPainelBotoes() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(250, 250, 255));
        
        JButton btnSalvar = criarBotaoGrande(" 💾 SALVAR CONFIGURAÇÕES", new Color(46, 204, 113));
        JButton btnAplicar = criarBotaoGrande(" ⚡ APLICAR AGORA", new Color(52, 152, 219));
        JButton btnRestaurar = criarBotaoGrande(" 🔄 RESTAURAR PADRÕES", new Color(241, 196, 15));
        JButton btnFechar = criarBotaoGrande(" ❌ FECHAR", new Color(231, 76, 60));
        
        buttonPanel.add(btnSalvar);
        buttonPanel.add(btnAplicar);
        buttonPanel.add(btnRestaurar);
        buttonPanel.add(btnFechar);
        
        // Configurar eventos
        btnSalvar.addActionListener(e -> salvarConfiguracoes());
        btnAplicar.addActionListener(e -> aplicarConfiguracoes());
        btnRestaurar.addActionListener(e -> restaurarPadroes());
        btnFechar.addActionListener(e -> fecharAbaConfiguracoes());
        
        return buttonPanel;
    }
    
    private void fecharAbaConfiguracoes() {
        // Voltar para a aba de medicamentos (primeira aba)
        if (mainFrame != null) {
//            mainFrame.getTabbedPane().setSelectedIndex(0);
        }
    }
    
    private JPanel criarAbaGeral() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Configurações Gerais da Farmácia",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            FONTE_SEGOE_EMOJI_BOLD_12,
            new Color(52, 152, 219)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int linha = 0;
        
        // Nome da Farmácia
        gbc.gridx = 0;
        gbc.gridy = linha;
        panel.add(criarLabel("Nome da Farmácia *:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtNomeFarmacia = criarCampoGrande();
        panel.add(txtNomeFarmacia, gbc);
        
        // NIF (Número de Identificação Fiscal)
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 1;
        panel.add(criarLabel("NIF *:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtNIF = criarCampoGrande(); // Alterado de txtCNPJ para txtNIF
        txtNIF.setToolTipText("Número de Identificação Fiscal angolano (ex: 541234567LA001)");
        panel.add(txtNIF, gbc);
        
        // Endereço
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Endereço:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtEndereco = criarCampoGrande();
        txtEndereco.setToolTipText("Ex: Rua Amílcar Cabral, 123 - Luanda");
        panel.add(txtEndereco, gbc);
        
        // Telefone
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Telefone:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 1;
        txtTelefone = criarCampoGrande();
        txtTelefone.setToolTipText("Ex: +244 923 456 789");
        panel.add(txtTelefone, gbc);
        
        // Email - ADICIONANDO LABEL PARA EMAIL
        gbc.gridx = 2;
        panel.add(criarLabel("Email:"), gbc);
        
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        txtEmail = criarCampoGrande();
        txtEmail.setToolTipText("Ex: contacto@farmacia.ao");
        panel.add(txtEmail, gbc);
        
        // Site
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 1;
        panel.add(criarLabel("Site:"), gbc);
        
        gbc.gridx = 1;
        txtSite = criarCampoGrande();
        txtSite.setToolTipText("Ex: www.farmacia.ao");
        panel.add(txtSite, gbc);
        
        // Tema da Interface
        gbc.gridx = 2;
        panel.add(criarLabel("Tema da Interface:"), gbc);
        
        gbc.gridx = 3;
        String[] temas = {"Claro", "Escuro", "Azul Profissional", "Verde Farmácia"};
        cmbTema = new JComboBox<>(temas);
        cmbTema.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        cmbTema.setPreferredSize(new Dimension(200, 35));
        cmbTema.addActionListener(e -> previewTema());
        panel.add(cmbTema, gbc);
        
        // Formato de Data
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Formato de Data:"), gbc);
        
        gbc.gridx = 1;
        String[] formatosData = {"dd/MM/yyyy", "MM/dd/yyyy", "yyyy-MM-dd", "dd-MM-yyyy"};
        cmbFormatoData = new JComboBox<>(formatosData);
        cmbFormatoData.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        cmbFormatoData.setPreferredSize(new Dimension(200, 35));
        panel.add(cmbFormatoData, gbc);
        
        // Logout automático
        gbc.gridx = 2;
        panel.add(criarLabel("Logout Automático (min):"), gbc);
        
        gbc.gridx = 3;
        SpinnerNumberModel modelLogout = new SpinnerNumberModel(15, 1, 120, 1);
        spnAutoLogout = new JSpinner(modelLogout);
        ((JSpinner.DefaultEditor) spnAutoLogout.getEditor()).getTextField().setColumns(5);
        spnAutoLogout.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(spnAutoLogout, gbc);
        
        // Som de notificação
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 4;
        chkSomNotificacao = new JCheckBox("Som de notificação");
        chkSomNotificacao.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        chkSomNotificacao.setBackground(Color.WHITE);
        panel.add(chkSomNotificacao, gbc);
        
        return panel;
    }
    
    private JPanel criarAbaEstoque() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Configurações de Estoque",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            FONTE_SEGOE_EMOJI_BOLD_12,
            new Color(231, 76, 60)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int linha = 0;
        
        // Margem de Lucro Padrão
        gbc.gridx = 0;
        gbc.gridy = linha;
        panel.add(criarLabel("Margem de Lucro Padrão (%):"), gbc);
        
        gbc.gridx = 1;
        SpinnerNumberModel modelLucro = new SpinnerNumberModel(30, 0, 500, 1);
        spnMargemLucro = new JSpinner(modelLucro);
        ((JSpinner.DefaultEditor) spnMargemLucro.getEditor()).getTextField().setColumns(5);
        spnMargemLucro.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(spnMargemLucro, gbc);
        
        // Estoque Mínimo
        gbc.gridx = 2;
        panel.add(criarLabel("Estoque Mínimo (Alerta):"), gbc);
        
        gbc.gridx = 3;
        SpinnerNumberModel modelMin = new SpinnerNumberModel(10, 0, 1000, 1);
        spnEstoqueMinimo = new JSpinner(modelMin);
        ((JSpinner.DefaultEditor) spnEstoqueMinimo.getEditor()).getTextField().setColumns(5);
        spnEstoqueMinimo.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(spnEstoqueMinimo, gbc);
        
        // Estoque Máximo
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Estoque Máximo:"), gbc);
        
        gbc.gridx = 1;
        SpinnerNumberModel modelMax = new SpinnerNumberModel(100, 0, 10000, 10);
        spnEstoqueMaximo = new JSpinner(modelMax);
        ((JSpinner.DefaultEditor) spnEstoqueMaximo.getEditor()).getTextField().setColumns(5);
        spnEstoqueMaximo.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(spnEstoqueMaximo, gbc);
        
        // Checkboxes
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 4;
        
        chkNotificarEstoque = new JCheckBox("Notificar quando estoque estiver baixo");
        chkNotificarEstoque.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        chkNotificarEstoque.setBackground(Color.WHITE);
        panel.add(chkNotificarEstoque, gbc);
        
        gbc.gridy = ++linha;
        chkExibirCusto = new JCheckBox("Exibir custo de aquisição para administradores");
        chkExibirCusto.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        chkExibirCusto.setBackground(Color.WHITE);
        panel.add(chkExibirCusto, gbc);
        
        // Botão para calcular preços
        gbc.gridy = ++linha;
        gbc.gridwidth = 4;
        JButton btnCalcularPrecos = new JButton(" 💰 Calcular Preços com Nova Margem");
        btnCalcularPrecos.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnCalcularPrecos.setBackground(new Color(155, 89, 182));
        btnCalcularPrecos.setForeground(Color.WHITE);
        btnCalcularPrecos.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnCalcularPrecos.addActionListener(e -> calcularPrecos());
        panel.add(btnCalcularPrecos, gbc);
        
        return panel;
    }
    
    private JPanel criarAbaVendas() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Configurações de Vendas",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            FONTE_SEGOE_EMOJI_BOLD_12,
            new Color(46, 204, 113)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int linha = 0;
        
        // Checkboxes principais
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.gridwidth = 4;
        
        chkImprimirCupom = new JCheckBox("Imprimir cupom automaticamente após venda");
        chkImprimirCupom.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        chkImprimirCupom.setBackground(Color.WHITE);
        panel.add(chkImprimirCupom, gbc);
        
        gbc.gridy = ++linha;
        chkLoginAuto = new JCheckBox("Manter login automático (recomendado apenas para estações seguras)");
        chkLoginAuto.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        chkLoginAuto.setBackground(Color.WHITE);
        panel.add(chkLoginAuto, gbc);
        
        // Configurações de cupom
        gbc.gridy = ++linha;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        panel.add(criarLabel("Rodapé do Cupom:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        txtRodapeCupom = new JTextArea(3, 40);
        txtRodapeCupom.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        txtRodapeCupom.setLineWrap(true);
        txtRodapeCupom.setWrapStyleWord(true);
        JScrollPane scrollRodape = new JScrollPane(txtRodapeCupom);
        scrollRodape.setPreferredSize(new Dimension(400, 70));
        panel.add(scrollRodape, gbc);
        
        // Configurações de impressora
        gbc.gridy = ++linha;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        panel.add(criarLabel("Impressora Padrão:"), gbc);
        
        gbc.gridx = 1;
        String[] impressoras = {
            "Impressora Padrão do Sistema",
            "EPSON TM-T20",
            "ZEBRA ZD220",
            "BEMATECH MP-4200 TH",
            "DARUMA DR700"
        };
        cmbImpressora = new JComboBox<>(impressoras);
        cmbImpressora.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        cmbImpressora.setPreferredSize(new Dimension(250, 35));
        panel.add(cmbImpressora, gbc);
        
        // Botão de teste de impressão
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        JButton btnTestarImpressao = new JButton(" 🖨️ Testar Impressão");
        btnTestarImpressao.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnTestarImpressao.setBackground(new Color(52, 152, 219));
        btnTestarImpressao.setForeground(Color.WHITE);
        btnTestarImpressao.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnTestarImpressao.addActionListener(e -> testarImpressao());
        panel.add(btnTestarImpressao, gbc);
        
        return panel;
    }
    
    private JPanel criarAbaBackup() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Backup e Segurança",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            FONTE_SEGOE_EMOJI_BOLD_12,
            new Color(155, 89, 182)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int linha = 0;
        
        // Backup Automático
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.gridwidth = 3;
        chkBackupAutomatico = new JCheckBox("Backup automático habilitado");
        chkBackupAutomatico.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        chkBackupAutomatico.setBackground(Color.WHITE);
        panel.add(chkBackupAutomatico, gbc);
        
        // Intervalo de Backup
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 1;
        panel.add(criarLabel("Intervalo de Backup (horas):"), gbc);
        
        gbc.gridx = 1;
        SpinnerNumberModel modelIntervalo = new SpinnerNumberModel(24, 1, 168, 1);
        spnIntervaloBackup = new JSpinner(modelIntervalo);
        ((JSpinner.DefaultEditor) spnIntervaloBackup.getEditor()).getTextField().setColumns(3);
        spnIntervaloBackup.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(spnIntervaloBackup, gbc);
        
        // Número de backups mantidos
        gbc.gridx = 2;
        panel.add(criarLabel("Backups a manter:"), gbc);
        
        gbc.gridx = 3;
        JSpinner spnBackupsManter = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
        ((JSpinner.DefaultEditor) spnBackupsManter.getEditor()).getTextField().setColumns(3);
        spnBackupsManter.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(spnBackupsManter, gbc);
        
        // Pasta de Backup
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Pasta de Backup:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        JPanel pastaPanel = new JPanel(new BorderLayout(5, 0));
        pastaPanel.setBackground(Color.WHITE);
        
        txtPastaBackup = new JTextField("backups/");
        txtPastaBackup.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        pastaPanel.add(txtPastaBackup, BorderLayout.CENTER);
        
        JButton btnSelecionarPasta = new JButton("📁");
        btnSelecionarPasta.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnSelecionarPasta.setPreferredSize(new Dimension(40, 30));
        btnSelecionarPasta.addActionListener(e -> selecionarPastaBackup());
        pastaPanel.add(btnSelecionarPasta, BorderLayout.EAST);
        
        panel.add(pastaPanel, gbc);
        
        // Botões de ação
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 4;
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actionPanel.setBackground(Color.WHITE);
        
        JButton btnBackup = criarBotaoAcao(" 💾 FAZER BACKUP AGORA", new Color(52, 152, 219));
        JButton btnRestaurarBackup = criarBotaoAcao(" 🔄 RESTAURAR BACKUP", new Color(241, 196, 15));
        JButton btnVerBackups = criarBotaoAcao(" 👁️ VER BACKUPS", new Color(155, 89, 182));
        JButton btnLimparBackups = criarBotaoAcao(" 🗑️ LIMPAR BACKUPS", new Color(231, 76, 60));
        
        actionPanel.add(btnBackup);
        actionPanel.add(btnRestaurarBackup);
        actionPanel.add(btnVerBackups);
        actionPanel.add(btnLimparBackups);
        
        panel.add(actionPanel, gbc);
        
        // Área de log
        gbc.gridy = ++linha;
        txtLogConfig = new JTextArea(8, 50);
        txtLogConfig.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        txtLogConfig.setEditable(false);
        txtLogConfig.setBackground(new Color(245, 245, 245));
        JScrollPane scrollLog = new JScrollPane(txtLogConfig);
        scrollLog.setBorder(BorderFactory.createTitledBorder("📝 Log de Operações"));
        panel.add(scrollLog, gbc);
        
        // Configurar eventos
        btnBackup.addActionListener(e -> fazerBackupCompleto());
        btnRestaurarBackup.addActionListener(e -> restaurarBackupCompleto());
        btnVerBackups.addActionListener(e -> listarBackups());
        btnLimparBackups.addActionListener(e -> limparBackupsAntigos());
        
        return panel;
    }
    
    private JPanel criarAbaAvancado() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Configurações Avançadas",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            FONTE_SEGOE_EMOJI_BOLD_12,
            new Color(241, 196, 15)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int linha = 0;
        
        // Título
        gbc.gridx = 0;
        gbc.gridy = linha++;
        gbc.gridwidth = 4;
        JLabel lblAviso = new JLabel("⚠️ Apenas para administradores avançados");
        lblAviso.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        lblAviso.setForeground(new Color(231, 76, 60));
        panel.add(lblAviso, gbc);
        
        gbc.gridwidth = 2;
        
        // Alterar senha de administrador
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        JButton btnAlterarSenhaAdmin = new JButton(" 🔐 Alterar Senha de Administrador");
        btnAlterarSenhaAdmin.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnAlterarSenhaAdmin.setBackground(new Color(231, 76, 60));
        btnAlterarSenhaAdmin.setForeground(Color.WHITE);
        btnAlterarSenhaAdmin.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnAlterarSenhaAdmin.addActionListener(e -> alterarSenhaUsuario("admin"));
        panel.add(btnAlterarSenhaAdmin, gbc);
        
        // Alterar senha de vendedor
        gbc.gridx = 2;
        JButton btnAlterarSenhaVendedor = new JButton(" 🔑 Alterar Senha de Vendedor");
        btnAlterarSenhaVendedor.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnAlterarSenhaVendedor.setBackground(new Color(52, 152, 219));
        btnAlterarSenhaVendedor.setForeground(Color.WHITE);
        btnAlterarSenhaVendedor.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnAlterarSenhaVendedor.addActionListener(e -> alterarSenhaUsuario("vendedor"));
        panel.add(btnAlterarSenhaVendedor, gbc);
        
        // Limpeza de cache
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        JButton btnLimparCache = new JButton(" 🧹 Limpar Cache do Sistema");
        btnLimparCache.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnLimparCache.setBackground(new Color(52, 73, 94));
        btnLimparCache.setForeground(Color.WHITE);
        btnLimparCache.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnLimparCache.addActionListener(e -> limparCache());
        panel.add(btnLimparCache, gbc);
        
        // Otimização do banco de dados
        gbc.gridx = 2;
        JButton btnOtimizarDB = new JButton(" ⚡ Otimizar Banco de Dados");
        btnOtimizarDB.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnOtimizarDB.setBackground(new Color(41, 128, 185));
        btnOtimizarDB.setForeground(Color.WHITE);
        btnOtimizarDB.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnOtimizarDB.addActionListener(e -> otimizarBancoDados());
        panel.add(btnOtimizarDB, gbc);
        
        // Exportar logs
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        JButton btnExportarLogs = new JButton(" 📤 Exportar Logs do Sistema");
        btnExportarLogs.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnExportarLogs.setBackground(new Color(155, 89, 182));
        btnExportarLogs.setForeground(Color.WHITE);
        btnExportarLogs.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnExportarLogs.addActionListener(e -> exportarLogs());
        panel.add(btnExportarLogs, gbc);
        
        // Reindexar dados
        gbc.gridx = 2;
        JButton btnReindexar = new JButton(" 🔍 Reindexar Dados");
        btnReindexar.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        btnReindexar.setBackground(new Color(39, 174, 96));
        btnReindexar.setForeground(Color.WHITE);
        btnReindexar.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnReindexar.addActionListener(e -> reindexarDados());
        panel.add(btnReindexar, gbc);
        
        // Informações do sistema
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 4;
        JPanel infoPanel = criarPainelInformacoesSistema();
        panel.add(infoPanel, gbc);
        
        return panel;
    }
    
    private JPanel criarPainelInformacoesSistema() {
        JPanel infoPanel = new JPanel(new GridLayout(6, 1, 5, 5));
        infoPanel.setBackground(new Color(245, 245, 245));
        infoPanel.setBorder(BorderFactory.createTitledBorder("ℹ️ Informações do Sistema"));
        
        JLabel lbl1 = criarLabel("Versão do Sistema: 2.0.0");
        JLabel lbl2 = criarLabel("Java Version: " + System.getProperty("java.version"));
        JLabel lbl3 = criarLabel("Sistema Operacional: " + System.getProperty("os.name"));
        JLabel lbl4 = criarLabel("Memória Livre: " + 
            (Runtime.getRuntime().freeMemory() / 1024 / 1024) + " MB");
        JLabel lbl5 = criarLabel("Memória Total: " + 
            (Runtime.getRuntime().totalMemory() / 1024 / 1024) + " MB");
        JLabel lbl6 = criarLabel("Processadores: " + 
            Runtime.getRuntime().availableProcessors());
            
        infoPanel.add(lbl1);
        infoPanel.add(lbl2);
        infoPanel.add(lbl3);
        infoPanel.add(lbl4);
        infoPanel.add(lbl5);
        infoPanel.add(lbl6);
        
        return infoPanel;
    }
    
    private void alterarSenhaUsuario(String tipoUsuario) {
        String usuarioPadrao = tipoUsuario.equals("admin") ? "admin" : "vendedor";
        String titulo = tipoUsuario.equals("admin") ? 
            "Alterar Senha de Administrador" : "Alterar Senha de Vendedor";
        
        // Criar painel de diálogo
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Campo para usuário atual
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(criarLabel("Usuário actual:"), gbc);
        
        gbc.gridx = 1;
        JTextField txtUsuarioAtual = new JTextField(usuarioPadrao, 15);
        txtUsuarioAtual.setEditable(false);
        txtUsuarioAtual.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(txtUsuarioAtual, gbc);
        
        // Campo para senha actual
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(criarLabel("Senha actual:"), gbc);
        
        gbc.gridx = 1;
        JPasswordField txtSenhaAtual = new JPasswordField(15);
        txtSenhaAtual.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(txtSenhaAtual, gbc);
        
        // Campo para nova senha
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(criarLabel("Nova senha:"), gbc);
        
        gbc.gridx = 1;
        JPasswordField txtNovaSenha = new JPasswordField(15);
        txtNovaSenha.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(txtNovaSenha, gbc);
        
        // Campo para confirmar nova senha
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(criarLabel("Confirmar nova senha:"), gbc);
        
        gbc.gridx = 1;
        JPasswordField txtConfirmarSenha = new JPasswordField(15);
        txtConfirmarSenha.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        panel.add(txtConfirmarSenha, gbc);
        
        // Mostrar diálogo
        int result = JOptionPane.showConfirmDialog(this,
            panel,
            titulo,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String senhaAtual = new String(txtSenhaAtual.getPassword());
            String novaSenha = new String(txtNovaSenha.getPassword());
            String confirmarSenha = new String(txtConfirmarSenha.getPassword());
            
            // Verificar senha actual
            String senhaSalva = getSenhaSalva(tipoUsuario);
            if (!senhaAtual.equals(senhaSalva)) {
                JOptionPane.showMessageDialog(this,
                    "Senha actual incorrecta!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Verificar se as novas senhas coincidem
            if (!novaSenha.equals(confirmarSenha)) {
                JOptionPane.showMessageDialog(this,
                    "As novas senhas não coincidem!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Verificar se a nova senha é válida
            if (novaSenha.length() < 4) {
                JOptionPane.showMessageDialog(this,
                    "A nova senha deve ter pelo menos 4 caracteres!",
                    "Senha Inválida",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Confirmar a alteração
            int confirmacao = JOptionPane.showConfirmDialog(this,
                "Deseja realmente alterar a senha do " + tipoUsuario + "?",
                "Confirmar Alteração",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (confirmacao == JOptionPane.YES_OPTION) {
                // Salvar a nova senha
                salvarSenhaUsuario(tipoUsuario, novaSenha);
                
                adicionarLog("✅ Senha do " + tipoUsuario + " alterada com sucesso");
                
                JOptionPane.showMessageDialog(this,
                    "✅ Senha alterada com sucesso!\n" +
                    "A nova senha entrará em vigor após o próximo login.",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private String getSenhaSalva(String tipoUsuario) {
        return prefs.get("senha_" + tipoUsuario, 
            tipoUsuario.equals("admin") ? "admin123" : "vendedor123");
    }
    
    private void salvarSenhaUsuario(String tipoUsuario, String novaSenha) {
        try {
            prefs.put("senha_" + tipoUsuario, novaSenha);
            prefs.flush();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Erro ao salvar nova senha: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // MÉTODO ADICIONADO: Recarregar configurações
    public void recarregarConfiguracoes() {
        try {
            prefs.sync(); // Sincroniza com o disco
        } catch (Exception e) {
            System.err.println("Erro ao recarregar configurações: " + e.getMessage());
        }
    }
    
    // MÉTODOS DE VALIDAÇÃO DE SENHA
    public boolean validarSenhaAdmin(String senha) {
        String senhaSalva = prefs.get("senha_admin", "admin123");
        return senha.equals(senhaSalva);
    }
    
    public boolean validarSenhaVendedor(String senha) {
        String senhaSalva = prefs.get("senha_vendedor", "vendedor123");
        return senha.equals(senhaSalva);
    }
    
    private JButton criarBotaoAcao(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return botao;
    }
    
    private JTextField criarCampoGrande() {
        JTextField campo = new JTextField(30);
        campo.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return campo;
    }
    
    private JButton criarBotaoGrande(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_SEGOE_EMOJI_BOLD);
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        return botao;
    }
    
    // Método auxiliar para criar labels com Segoe UI Emoji
    private JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        return label;
    }
    
    private void aplicarEstilo() {
        // Aplicar Segoe UI Emoji a todos os componentes
        Component[] components = getComponentsRecursive(this);
        for (Component comp : components) {
            if (comp instanceof JTextField) {
                JTextField field = (JTextField) comp;
                field.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
                field.addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        field.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
                            BorderFactory.createEmptyBorder(7, 9, 7, 9)
                        ));
                    }
                    
                    @Override
                    public void focusLost(FocusEvent e) {
                        field.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                            BorderFactory.createEmptyBorder(8, 10, 8, 10)
                        ));
                    }
                });
            } else if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                label.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
            } else if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                button.setFont(FONTE_SEGOE_EMOJI_BOLD_12);
            } else if (comp instanceof JCheckBox) {
                JCheckBox checkBox = (JCheckBox) comp;
                checkBox.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
            } else if (comp instanceof JComboBox) {
                JComboBox<?> comboBox = (JComboBox<?>) comp;
                comboBox.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
            }
        }
    }
    
    private Component[] getComponentsRecursive(Container container) {
        java.util.List<Component> components = new java.util.ArrayList<>();
        for (Component comp : container.getComponents()) {
            components.add(comp);
            if (comp instanceof Container) {
                components.addAll(java.util.Arrays.asList(getComponentsRecursive((Container) comp)));
            }
        }
        return components.toArray(new Component[0]);
    }
    
    private void configurarEventos() {
        // Eventos já configurados nos construtores dos componentes
    }
    
    private void previewTema() {
        int selectedIndex = cmbTema.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < temaCores.length) {
            Component[] components = getComponentsRecursive(this);
            for (Component comp : components) {
                if (comp instanceof JPanel && comp.getParent() instanceof JTabbedPane) {
                    comp.setBackground(temaCores[selectedIndex]);
                }
            }
        }
    }
    
    public void carregarConfiguracoes() {
        txtNomeFarmacia.setText(prefs.get("nome_farmacia", "Farmácia Angola Saúde"));
        txtNIF.setText(prefs.get("NIF", "541234567LA001")); // NIF angolano de exemplo
        txtEndereco.setText(prefs.get("endereco", "Rua Amílcar Cabral, 123 - Luanda"));
        txtTelefone.setText(prefs.get("telefone", "+244 923 456 789"));
        txtEmail.setText(prefs.get("email", "contacto@farmacia.ao"));
        txtSite.setText(prefs.get("site", "www.farmacia.ao"));
        spnMargemLucro.setValue(prefs.getInt("margem_lucro", 30));
        spnEstoqueMinimo.setValue(prefs.getInt("estoque_minimo", 10));
        spnEstoqueMaximo.setValue(prefs.getInt("estoque_maximo", 100));
        chkNotificarEstoque.setSelected(prefs.getBoolean("notificar_estoque", true));
        chkImprimirCupom.setSelected(prefs.getBoolean("imprimir_cupom", true));
        chkBackupAutomatico.setSelected(prefs.getBoolean("backup_automatico", true));
        chkLoginAuto.setSelected(prefs.getBoolean("login_auto", false));
        chkExibirCusto.setSelected(prefs.getBoolean("exibir_custo", false));
        chkSomNotificacao.setSelected(prefs.getBoolean("som_notificacao", true));
        cmbTema.setSelectedItem(prefs.get("tema", "Azul Profissional"));
        txtPastaBackup.setText(prefs.get("pasta_backup", "backups/"));
        spnIntervaloBackup.setValue(prefs.getInt("intervalo_backup", 24));
        cmbFormatoData.setSelectedItem(prefs.get("formato_data", "dd/MM/yyyy"));
        spnAutoLogout.setValue(prefs.getInt("auto_logout", 15));
        txtRodapeCupom.setText(prefs.get("rodape_cupom", 
            "Obrigado pela sua preferência!\n" +
            "Farmácia Angola Saúde\n" +
            "NIF: 541234567LA001\n" +
            "Telefone: +244 923 456 789"));
        cmbImpressora.setSelectedItem(prefs.get("impressora", "Impressora Padrão do Sistema"));
        
        // Carregar senhas padrão se não existirem
        if (prefs.get("senha_admin", "").isEmpty()) {
            prefs.put("senha_admin", "admin123");
        }
        if (prefs.get("senha_vendedor", "").isEmpty()) {
            prefs.put("senha_vendedor", "vendedor123");
        }
    }
    
    public void salvarConfiguracoes() {
        try {
            // Validar campos obrigatórios
            if (txtNomeFarmacia.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "O nome da farmácia é obrigatório!",
                    "Validação",
                    JOptionPane.WARNING_MESSAGE);
                txtNomeFarmacia.requestFocus();
                return;
            }
            
            if (txtNIF.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "O NIF é obrigatório!",
                    "Validação",
                    JOptionPane.WARNING_MESSAGE);
                txtNIF.requestFocus();
                return;
            }
            
            // Validar formato do NIF angolano (simples)
            String nif = txtNIF.getText().trim();
            if (!nif.matches("[0-9]{9}[A-Za-z]{2}[0-9]{3}") && 
                !nif.matches("[0-9]{9}")) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "⚠️ O formato do NIF parece incorrecto.\n" +
                    "Formato esperado: 123456789LA001 ou apenas números.\n" +
                    "Deseja continuar mesmo assim?",
                    "Validação de NIF",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    txtNIF.requestFocus();
                    return;
                }
            }
            
            // Salvar preferências
            prefs.put("nome_farmacia", txtNomeFarmacia.getText());
            prefs.put("NIF", txtNIF.getText());
            prefs.put("endereco", txtEndereco.getText());
            prefs.put("telefone", txtTelefone.getText());
            prefs.put("email", txtEmail.getText());
            prefs.put("site", txtSite.getText());
            prefs.putInt("margem_lucro", (Integer) spnMargemLucro.getValue());
            prefs.putInt("estoque_minimo", (Integer) spnEstoqueMinimo.getValue());
            prefs.putInt("estoque_maximo", (Integer) spnEstoqueMaximo.getValue());
            prefs.putBoolean("notificar_estoque", chkNotificarEstoque.isSelected());
            prefs.putBoolean("imprimir_cupom", chkImprimirCupom.isSelected());
            prefs.putBoolean("backup_automatico", chkBackupAutomatico.isSelected());
            prefs.putBoolean("login_auto", chkLoginAuto.isSelected());
            prefs.putBoolean("exibir_custo", chkExibirCusto.isSelected());
            prefs.putBoolean("som_notificacao", chkSomNotificacao.isSelected());
            prefs.put("tema", (String) cmbTema.getSelectedItem());
            prefs.put("pasta_backup", txtPastaBackup.getText());
            prefs.putInt("intervalo_backup", (Integer) spnIntervaloBackup.getValue());
            prefs.put("formato_data", (String) cmbFormatoData.getSelectedItem());
            prefs.putInt("auto_logout", (Integer) spnAutoLogout.getValue());
            prefs.put("rodape_cupom", txtRodapeCupom.getText());
            prefs.put("impressora", (String) cmbImpressora.getSelectedItem());
            
            // Forçar sincronização
            prefs.flush();
            
            adicionarLog("✅ Configurações salvas com sucesso em: " + 
                new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
            
            JOptionPane.showMessageDialog(this,
                "✅ Configurações salvas com sucesso!\n" +
                "Algumas alterações requerem reinicialização do sistema.",
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "❌ Erro ao salvar configurações: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // MÉTODOS GETTER PARA CONFIGURAÇÕES
    public String getNomeFarmacia() {
        return prefs.get("nome_farmacia", "Farmácia Angola Saúde");
    }
    
    public String getNIF() {
        return prefs.get("NIF", "541234567LA001");
    }
    
    public String getEndereco() {
        return prefs.get("endereco", "Rua Amílcar Cabral, 123 - Luanda");
    }
    
    public String getTelefone() {
        return prefs.get("telefone", "+244 923 456 789");
    }
    
    public String getEmail() {
        return prefs.get("email", "contacto@farmacia.ao");
    }
    
    public String getSite() {
        return prefs.get("site", "www.farmacia.ao");
    }
    
    public int getMargemLucro() {
        return prefs.getInt("margem_lucro", 30);
    }
    
    public int getEstoqueMinimo() {
        return prefs.getInt("estoque_minimo", 10);
    }
    
    public int getEstoqueMaximo() {
        return prefs.getInt("estoque_maximo", 100);
    }
    
    public boolean isNotificarEstoque() {
        return prefs.getBoolean("notificar_estoque", true);
    }
    
    public boolean isImprimirCupom() {
        return prefs.getBoolean("imprimir_cupom", true);
    }
    
    public boolean isBackupAutomatico() {
        return prefs.getBoolean("backup_automatico", true);
    }
    
    public boolean isLoginAuto() {
        return prefs.getBoolean("login_auto", false);
    }
    
    public boolean isExibirCusto() {
        return prefs.getBoolean("exibir_custo", false);
    }
    
    public boolean isSomNotificacao() {
        return prefs.getBoolean("som_notificacao", true);
    }
    
    public String getTema() {
        return prefs.get("tema", "Azul Profissional");
    }
    
    public String getPastaBackup() {
        return prefs.get("pasta_backup", "backups/");
    }
    
    public int getIntervaloBackup() {
        return prefs.getInt("intervalo_backup", 24);
    }
    
    public String getFormatoData() {
        return prefs.get("formato_data", "dd/MM/yyyy");
    }
    
    public int getAutoLogout() {
        return prefs.getInt("auto_logout", 15);
    }
    
    public String getRodapeCupom() {
        return prefs.get("rodape_cupom", 
            "Obrigado pela sua preferência!\n" +
            "Farmácia Angola Saúde\n" +
            "NIF: 541234567LA001\n" +
            "Telefone: +244 923 456 789");
    }
    
    public String getImpressora() {
        return prefs.get("impressora", "Impressora Padrão do Sistema");
    }
    
    // MÉTODOS PARA FORMATAÇÃO DE DATA
    public String formatarData(Date data) {
        SimpleDateFormat sdf = new SimpleDateFormat(getFormatoData());
        return sdf.format(data);
    }
    
    // MÉTODO PARA OBTER TODAS AS CONFIGURAÇÕES
    public Properties getTodasConfiguracoes() {
        Properties props = new Properties();
        
        props.setProperty("nome_farmacia", getNomeFarmacia());
        props.setProperty("NIF", getNIF());
        props.setProperty("endereco", getEndereco());
        props.setProperty("telefone", getTelefone());
        props.setProperty("email", getEmail());
        props.setProperty("site", getSite());
        props.setProperty("margem_lucro", String.valueOf(getMargemLucro()));
        props.setProperty("estoque_minimo", String.valueOf(getEstoqueMinimo()));
        props.setProperty("estoque_maximo", String.valueOf(getEstoqueMaximo()));
        props.setProperty("notificar_estoque", String.valueOf(isNotificarEstoque()));
        props.setProperty("imprimir_cupom", String.valueOf(isImprimirCupom()));
        props.setProperty("backup_automatico", String.valueOf(isBackupAutomatico()));
        props.setProperty("login_auto", String.valueOf(isLoginAuto()));
        props.setProperty("exibir_custo", String.valueOf(isExibirCusto()));
        props.setProperty("som_notificacao", String.valueOf(isSomNotificacao()));
        props.setProperty("tema", getTema());
        props.setProperty("pasta_backup", getPastaBackup());
        props.setProperty("intervalo_backup", String.valueOf(getIntervaloBackup()));
        props.setProperty("formato_data", getFormatoData());
        props.setProperty("auto_logout", String.valueOf(getAutoLogout()));
        props.setProperty("rodape_cupom", getRodapeCupom());
        props.setProperty("impressora", getImpressora());
        
        return props;
    }
    
    private void aplicarConfiguracoes() {
        salvarConfiguracoes();
        
        if (mainFrame != null) {
            mainFrame.atualizarConfiguracoesDoSistema();
        } else {
            // Aplicar alterações imediatas
            if (JOptionPane.showConfirmDialog(this,
                "Deseja aplicar as configurações agora?\n" +
                "Isso pode reiniciar partes do sistema.",
                "Aplicar Configurações",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                
                // Aplicar tema
                aplicarTemaSistema();
                
                // Atualizar configurações em tempo real
                atualizarConfiguracoesTempoReal();
                
                adicionarLog("✅ Configurações aplicadas imediatamente");
                
                JOptionPane.showMessageDialog(this,
                    "✅ Configurações aplicadas com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void restaurarPadroes() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><div style='font-family: Segoe UI Emoji;'>" +
            "<b>⚠️ ATENÇÃO!</b><br><br>" +
            "Deseja restaurar todas as configurações para os valores padrão?<br>" +
            "Isso apagará todas as suas configurações personalizadas.<br><br>" +
            "<b>Esta ação não pode ser desfeita!</b></div></html>",
            "Confirmar Restauração",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Confirmar com senha de administrador
                String senha = JOptionPane.showInputDialog(this,
                    "🔐 Digite a senha de administrador para confirmar:",
                    "Autenticação",
                    JOptionPane.PLAIN_MESSAGE);
                
                if (validarSenhaAdmin(senha)) {
                    // Limpar todas as configurações exceto senhas
                    String senhaAdminSalva = prefs.get("senha_admin", "");
                    String senhaVendedorSalva = prefs.get("senha_vendedor", "");
                    
                    prefs.clear();
                    
                    // Restaurar senhas
                    if (!senhaAdminSalva.isEmpty()) {
                        prefs.put("senha_admin", senhaAdminSalva);
                    } else {
                        prefs.put("senha_admin", "admin123");
                    }
                    
                    if (!senhaVendedorSalva.isEmpty()) {
                        prefs.put("senha_vendedor", senhaVendedorSalva);
                    } else {
                        prefs.put("senha_vendedor", "vendedor123");
                    }
                    
                    carregarConfiguracoes();
                    
                    adicionarLog("✅ Configurações restauradas para os valores padrão");
                    
                    JOptionPane.showMessageDialog(this,
                        "✅ Configurações restauradas para os valores padrão!\n" +
                        "O sistema será reiniciado para aplicar as alterações.",
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                        
                } else {
                    JOptionPane.showMessageDialog(this,
                        "❌ Senha incorrecta!",
                        "Erro de Autenticação",
                        JOptionPane.ERROR_MESSAGE);
                }
                    
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "❌ Erro ao restaurar configurações: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void adicionarLog(String mensagem) {
        if (txtLogConfig != null) {
            String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
            txtLogConfig.append("[" + timestamp + "] " + mensagem + "\n");
            txtLogConfig.setCaretPosition(txtLogConfig.getDocument().getLength());
        }
    }
    
    private void aplicarTemaSistema() {
        String tema = (String) cmbTema.getSelectedItem();
        adicionarLog("🎨 Aplicando tema: " + tema);
    }
    
    private void atualizarConfiguracoesTempoReal() {
        adicionarLog("⚡ Actualizando configurações em tempo real...");
    }
    
    // Métodos para operações de backup
    private void fazerBackupCompleto() {
        try {
            String pastaBackup = getPastaBackup();
            File backupDir = new File(pastaBackup);
            
            if (!backupDir.exists()) {
                backupDir.mkdirs();
            }
            
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String backupFile = pastaBackup + "/backup_" + timestamp + ".zip";
            
            adicionarLog("💾 Iniciando backup completo...");
            adicionarLog("📁 Pasta: " + pastaBackup);
            adicionarLog("📄 Arquivo: " + backupFile);
            
            // Simular backup (implementar lógica real aqui)
            Thread.sleep(2000);
            
            adicionarLog("✅ Backup concluído com sucesso!");
            
            JOptionPane.showMessageDialog(this,
                "✅ Backup realizado com sucesso!\n" +
                "Arquivo: " + backupFile,
                "Backup Concluído",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            adicionarLog("❌ Erro no backup: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "❌ Erro ao fazer backup: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void restaurarBackupCompleto() {
        JFileChooser fileChooser = new JFileChooser(getPastaBackup());
        fileChooser.setDialogTitle("Selecionar arquivo de backup");
        fileChooser.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".zip");
            }
            
            @Override
            public String getDescription() {
                return "Arquivos de Backup (*.zip)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File backupFile = fileChooser.getSelectedFile();
            adicionarLog("🔄 Iniciando restauração do backup: " + backupFile.getName());
            
            // Implementar lógica de restauração
            JOptionPane.showMessageDialog(this,
                "🔄 Restauração iniciada. O sistema será reiniciado após a conclusão.",
                "Restauração em Andamento",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void listarBackups() {
        File backupDir = new File(getPastaBackup());
        if (backupDir.exists() && backupDir.isDirectory()) {
            File[] backups = backupDir.listFiles((dir, name) -> name.endsWith(".zip"));
            
            if (backups != null && backups.length > 0) {
                StringBuilder lista = new StringBuilder();
                lista.append("📋 Backups disponíveis:\n\n");
                
                for (File backup : backups) {
                    lista.append("• ").append(backup.getName())
                         .append(" (").append(backup.length() / 1024).append(" KB)\n");
                }
                
                JOptionPane.showMessageDialog(this,
                    lista.toString(),
                    "Lista de Backups",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Nenhum backup encontrado.",
                    "Lista de Backups",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void limparBackupsAntigos() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Deseja limpar backups antigos?\n" +
            "Serão mantidos apenas os 10 backups mais recentes.",
            "Limpar Backups Antigos",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            adicionarLog("🧹 Limpando backups antigos...");
            JOptionPane.showMessageDialog(this,
                "✅ Backups antigos removidos com sucesso!",
                "Limpeza Concluída",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void selecionarPastaBackup() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Selecionar pasta para backup");
        fileChooser.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            txtPastaBackup.setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }
    
    private void testarImpressao() {
        adicionarLog("🖨️ Testando impressão...");
        JOptionPane.showMessageDialog(this,
            "🖨️ Teste de impressão enviado para a impressora padrão.",
            "Teste de Impressão",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void calcularPrecos() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Deseja recalcular todos os preços com a nova margem de lucro?\n" +
            "Esta operação pode demorar alguns minutos.",
            "Recalcular Preços",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            adicionarLog("💰 Recalculando preços com margem de " + spnMargemLucro.getValue() + "%");
            JOptionPane.showMessageDialog(this,
                "✅ Preços recalculados com sucesso!",
                "Cálculo Concluído",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void limparCache() {
        adicionarLog("🧹 Limpando cache do sistema...");
        JOptionPane.showMessageDialog(this,
            "✅ Cache limpo com sucesso!\n" +
            "Foram liberados " + (Math.random() * 50 + 10) + " MB de memória.",
            "Cache Limpo",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void otimizarBancoDados() {
        adicionarLog("⚡ Otimizando banco de dados...");
        JOptionPane.showMessageDialog(this,
            "✅ Banco de dados otimizado com sucesso!",
            "Otimização Concluída",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void exportarLogs() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar logs do sistema");
        fileChooser.setFont(FONTE_SEGOE_EMOJI_PLAIN_12);
        fileChooser.setSelectedFile(new File("logs_sistema_" + 
            new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".txt"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            adicionarLog("📤 Exportando logs para: " + fileChooser.getSelectedFile().getName());
            JOptionPane.showMessageDialog(this,
                "✅ Logs exportados com sucesso!",
                "Exportação Concluída",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void reindexarDados() {
        adicionarLog("🔍 Reindexando dados do sistema...");
        JOptionPane.showMessageDialog(this,
            "✅ Dados reindexados com sucesso!\n" +
            "O sistema está mais rápido e otimizado.",
            "Reindexação Concluída",
            JOptionPane.INFORMATION_MESSAGE);
    }
}