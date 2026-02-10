package farmacia.view;

import farmacia.model.*;
import farmacia.repository.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.io.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VendaPanelFuncionario extends JPanel {
    private MedicamentoRepository medicamentoRepo;
    private VendaRepository vendaRepo;
    private ConfiguracaoPanel configuracaoPanel;
    private List<ItemVenda> carrinho;
   
    // Componentes
    private JTable tableMedicamentos;
    private JTable tableCarrinho;
    private DefaultTableModel modelMedicamentos;
    private DefaultTableModel modelCarrinho;
    private JTextField txtBuscaMed;
    private JTextField txtCliente;
    private JTextField txtBI;
    private JTextField txtTelefone;
    private JLabel lblTotal;
    private JLabel lblQuantidadeItens;
    private JLabel lblTroco;
    private JLabel lblValorPago;
    private JButton btnAdicionar;
    private JButton btnRemover;
    private JButton btnFinalizar;
    private JButton btnCancelar;
    private JButton btnLimpar;
    private JButton btnHistorico;
    private JComboBox<String> cmbFormaPagamento;
    private JTextField txtValorRecebido;
    private JCheckBox chkClienteRecorrente;
    private JTextArea txtRodapeCupom;
    
    // Dados da farmácia - Agora vêm do ConfiguracaoPanel
    private String nomeFarmacia;
    private String endereco;
    private String telefone;
    private String nif;
    private String rodapeCupom;
    
    // Configurações de margem de lucro
    private int margemLucroPadrao;
    
    public VendaPanelFuncionario() {
        this(null);
    }
    
    public VendaPanelFuncionario(ConfiguracaoPanel configuracaoPanel) {
        this.configuracaoPanel = configuracaoPanel;
        medicamentoRepo = new MedicamentoRepository();
        vendaRepo = new VendaRepository();
        carrinho = new ArrayList<>();
        
        // Carregar configurações iniciais
        carregarConfiguracoes();
       
        initComponents();
        aplicarEstilo();
        configurarEventos();
        carregarMedicamentos();
        atualizarResumo();
    }
    
    private void carregarConfiguracoes() {
        if (configuracaoPanel != null) {
            nomeFarmacia = configuracaoPanel.getNomeFarmacia();
            endereco = configuracaoPanel.getEndereco();
            telefone = configuracaoPanel.getTelefone();
            nif = configuracaoPanel.getNIF();
            margemLucroPadrao = configuracaoPanel.getMargemLucro();
            
            // Rodapé padrão do cupom (pode ser personalizado no futuro)
            rodapeCupom = "Obrigado pela preferência!\nVolte sempre!";
        } else {
            // Valores padrão caso não tenha ConfiguracaoPanel
            nomeFarmacia = "FARMÁCIA PLUS";
            endereco = "Av. 21 de janeiro, - Cassenda";
            telefone = "(+244) 99999999";
            nif = "2444234LD32";
            margemLucroPadrao = 30;
            rodapeCupom = "Obrigado pela preferência!\nVolte sempre!";
        }
    }
    
    public void setConfiguracaoPanel(ConfiguracaoPanel configuracaoPanel) {
        this.configuracaoPanel = configuracaoPanel;
        carregarConfiguracoes();
        // Atualizar interface se necessário
        atualizarInterfaceComConfiguracoes();
    }
    
    private void atualizarInterfaceComConfiguracoes() {
        // Aqui você pode atualizar elementos da interface baseados nas configurações
        // Por exemplo, atualizar cores baseadas no tema
        if (configuracaoPanel != null) {
            String tema = configuracaoPanel.getTema();
            aplicarTema(tema);
        }
    }
    
    private void aplicarTema(String tema) {
        // Implementar lógica de tema se necessário
        // Por enquanto, vamos apenas registrar
        System.out.println("Aplicando tema: " + tema);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        setBackground(new Color(240, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
       
        // ========== PAINEL SUPERIOR - DADOS DO CLIENTE ==========
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
            "📋 DADOS DO CLIENTE"
        ));
        topPanel.setPreferredSize(new Dimension(0, 120));
       
        JPanel dadosPanel = new JPanel(new GridBagLayout());
        dadosPanel.setBackground(Color.WHITE);
        dadosPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
       
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Linha 1: Nome do Cliente
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        JLabel lblCliente = new JLabel("Nome do Cliente:");
        lblCliente.setFont(new Font("Segoe UI", Font.BOLD, 12));
        dadosPanel.add(lblCliente, gbc);
       
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtCliente = criarCampoTexto();
        txtCliente.setToolTipText("Nome completo do cliente");
        dadosPanel.add(txtCliente, gbc);
       
        // Linha 1: Telefone
        gbc.gridx = 2; gbc.weightx = 0;
        JLabel lblTelefone = new JLabel("Telefone:");
        lblTelefone.setFont(new Font("Segoe UI", Font.BOLD, 12));
        dadosPanel.add(lblTelefone, gbc);
       
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtTelefone = criarCampoTexto();
        txtTelefone.setToolTipText("Telefone do cliente");
        dadosPanel.add(txtTelefone, gbc);
       
        // Linha 2: Nº BI
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lblBI = new JLabel("Nº BI (opcional):");
        lblBI.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dadosPanel.add(lblBI, gbc);
       
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtBI = criarCampoTexto();
        txtBI.setToolTipText("Bilhete de Identidade");
        dadosPanel.add(txtBI, gbc);
       
        // Linha 2: Forma de Pagamento
        gbc.gridx = 2; gbc.weightx = 0;
        JLabel lblPagamento = new JLabel("Forma de Pagamento:");
        lblPagamento.setFont(new Font("Segoe UI", Font.BOLD, 12));
        dadosPanel.add(lblPagamento, gbc);
       
        gbc.gridx = 3; gbc.weightx = 1.0;
        String[] formas = {"Dinheiro", "Cartão de Crédito", "Cartão de Débito", "Transferência"};
        cmbFormaPagamento = new JComboBox<>(formas);
        cmbFormaPagamento.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFormaPagamento.addActionListener(e -> atualizarCamposPagamento());
        dadosPanel.add(cmbFormaPagamento, gbc);
       
        // Linha 3: Cliente Recorrente
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4; gbc.weightx = 0;
        chkClienteRecorrente = new JCheckBox("Cliente Recorrente");
        chkClienteRecorrente.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkClienteRecorrente.setBackground(Color.WHITE);
        dadosPanel.add(chkClienteRecorrente, gbc);
       
        topPanel.add(dadosPanel, BorderLayout.CENTER);
       
        // ========== PAINEL CENTRAL ==========
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
       
        // Painel esquerdo - Medicamentos
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            "💊 MEDICAMENTOS DISPONÍVEIS"
        ));
       
        JPanel buscaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buscaPanel.setBackground(Color.WHITE);
       
        JLabel lblBusca = new JLabel("🔍 Buscar:");
        lblBusca.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
       
        txtBuscaMed = new JTextField(25);
        txtBuscaMed.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtBuscaMed.setToolTipText("Digite nome, fabricante ou categoria do medicamento");
       
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
       
        buscaPanel.add(lblBusca);
        buscaPanel.add(txtBuscaMed);
        buscaPanel.add(btnBuscar);
       
        String[] colunasMed = {"ID", "Nome", "Fabricante", "Preço (kz)", "Estoque", "Categoria"};
        modelMedicamentos = new DefaultTableModel(colunasMed, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
       
        tableMedicamentos = new JTable(modelMedicamentos);
        tableMedicamentos.setRowHeight(25);
        tableMedicamentos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableMedicamentos.getTableHeader().setBackground(new Color(52, 152, 219));
        tableMedicamentos.getTableHeader().setForeground(Color.WHITE);
       
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tableMedicamentos.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tableMedicamentos.getColumnModel().getColumn(3).setCellRenderer(new CurrencyRenderer());
        tableMedicamentos.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
       
        JScrollPane scrollMed = new JScrollPane(tableMedicamentos);
       
        leftPanel.add(buscaPanel, BorderLayout.NORTH);
        leftPanel.add(scrollMed, BorderLayout.CENTER);
       
        // Painel direito - Carrinho
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
       
        JPanel carrinhoPanel = new JPanel(new BorderLayout(5, 5));
        carrinhoPanel.setBackground(Color.WHITE);
        carrinhoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(155, 89, 182), 2),
            "🛒 CARRINHO DE COMPRAS"
        ));
       
        String[] colunasCarrinho = {"Produto", "Qtd", "Preço Unit.", "Subtotal"};
        modelCarrinho = new DefaultTableModel(colunasCarrinho, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
       
        tableCarrinho = new JTable(modelCarrinho);
        tableCarrinho.setRowHeight(25);
        tableCarrinho.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        tableCarrinho.getTableHeader().setBackground(new Color(155, 89, 182));
        tableCarrinho.getTableHeader().setForeground(Color.WHITE);
       
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tableCarrinho.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        tableCarrinho.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
       
        JScrollPane scrollCarrinho = new JScrollPane(tableCarrinho);
        carrinhoPanel.add(scrollCarrinho, BorderLayout.CENTER);
       
        // Botões do carrinho
        JPanel botoesCarrinhoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botoesCarrinhoPanel.setBackground(Color.WHITE);
       
        btnAdicionar = criarBotao("➕ Adicionar", new Color(46, 204, 113));
        btnRemover = criarBotao("➖ Remover", new Color(231, 76, 60));
        btnLimpar = criarBotao("🗑️ Limpar", new Color(241, 196, 15));
       
        botoesCarrinhoPanel.add(btnAdicionar);
        botoesCarrinhoPanel.add(btnRemover);
        botoesCarrinhoPanel.add(btnLimpar);
       
        carrinhoPanel.add(botoesCarrinhoPanel, BorderLayout.SOUTH);
       
        // Painel de resumo
        JPanel resumoPanel = new JPanel(new GridBagLayout());
        resumoPanel.setBackground(Color.WHITE);
        resumoPanel.setBorder(BorderFactory.createTitledBorder("💰 RESUMO DA VENDA"));
       
        GridBagConstraints gbcResumo = new GridBagConstraints();
        gbcResumo.insets = new Insets(5, 5, 5, 5);
        gbcResumo.fill = GridBagConstraints.HORIZONTAL;
       
        // Linha 1: Itens e Total
        gbcResumo.gridx = 0; gbcResumo.gridy = 0; gbcResumo.anchor = GridBagConstraints.WEST;
        JLabel lblItens = new JLabel("Itens:");
        lblItens.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        resumoPanel.add(lblItens, gbcResumo);
       
        gbcResumo.gridx = 1; gbcResumo.anchor = GridBagConstraints.EAST;
        lblQuantidadeItens = new JLabel("0");
        lblQuantidadeItens.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblQuantidadeItens.setForeground(new Color(52, 152, 219));
        resumoPanel.add(lblQuantidadeItens, gbcResumo);
       
        gbcResumo.gridx = 2; gbcResumo.anchor = GridBagConstraints.WEST;
        JLabel lblTotalTexto = new JLabel(" Total:");
        lblTotalTexto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        resumoPanel.add(lblTotalTexto, gbcResumo);
       
        gbcResumo.gridx = 3; gbcResumo.anchor = GridBagConstraints.EAST;
        lblTotal = new JLabel("kz 0,00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotal.setForeground(new Color(46, 204, 113));
        resumoPanel.add(lblTotal, gbcResumo);
       
        // Linha 2: Valor Recebido
        gbcResumo.gridx = 0; gbcResumo.gridy = 1; gbcResumo.anchor = GridBagConstraints.WEST;
        JLabel lblValorRecebido = new JLabel("Valor Recebido:");
        lblValorRecebido.setFont(new Font("Segoe UI", Font.BOLD, 12));
        resumoPanel.add(lblValorRecebido, gbcResumo);
       
        gbcResumo.gridx = 1; gbcResumo.anchor = GridBagConstraints.CENTER;
        txtValorRecebido = new JTextField(8);
        txtValorRecebido.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtValorRecebido.setHorizontalAlignment(JTextField.RIGHT);
        txtValorRecebido.addActionListener(e -> calcularTroco());
        resumoPanel.add(txtValorRecebido, gbcResumo);
       
        // Linha 2: Troco
        gbcResumo.gridx = 2; gbcResumo.anchor = GridBagConstraints.WEST;
        lblTroco = new JLabel("Troco:");
        lblTroco.setFont(new Font("Segoe UI", Font.BOLD, 12));
        resumoPanel.add(lblTroco, gbcResumo);
       
        gbcResumo.gridx = 3; gbcResumo.anchor = GridBagConstraints.EAST;
        lblValorPago = new JLabel("kz 0,00");
        lblValorPago.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblValorPago.setForeground(new Color(231, 76, 60));
        resumoPanel.add(lblValorPago, gbcResumo);
       
        // Linha 3: Forma de Pagamento
        gbcResumo.gridx = 0; gbcResumo.gridy = 2; gbcResumo.anchor = GridBagConstraints.WEST;
        JLabel lblFormaResumo = new JLabel("Pagamento:");
        lblFormaResumo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        resumoPanel.add(lblFormaResumo, gbcResumo);
       
        gbcResumo.gridx = 1; gbcResumo.gridwidth = 3; gbcResumo.anchor = GridBagConstraints.EAST;
        JLabel lblFormaPagamentoResumo = new JLabel("Dinheiro");
        lblFormaPagamentoResumo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblFormaPagamentoResumo.setForeground(new Color(155, 89, 182));
        resumoPanel.add(lblFormaPagamentoResumo, gbcResumo);
       
        // Atualizar o label da forma de pagamento quando o combo box mudar
        cmbFormaPagamento.addActionListener(e -> {
            lblFormaPagamentoResumo.setText((String) cmbFormaPagamento.getSelectedItem());
            atualizarCamposPagamento();
        });
       
        rightPanel.add(carrinhoPanel, BorderLayout.CENTER);
        rightPanel.add(resumoPanel, BorderLayout.SOUTH);
       
        centerPanel.add(leftPanel, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);
       
        // ========== PAINEL DE BOTÕES PRINCIPAIS ==========
        JPanel botoesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        botoesPanel.setBackground(new Color(240, 248, 255));
       
        btnFinalizar = criarBotaoGrande("✅ FINALIZAR VENDA", new Color(46, 204, 113));
        btnHistorico = criarBotaoGrande("📋 HISTÓRICO", new Color(52, 152, 219));
        btnCancelar = criarBotaoGrande("❌ CANCELAR", new Color(231, 76, 60));
        
        // Botão para aplicar configurações (visível apenas para admin)
        if (configuracaoPanel != null) {
            JButton btnAtualizarConfig = criarBotaoGrande("🔄 ATUALIZAR CONFIG", new Color(155, 89, 182));
            btnAtualizarConfig.addActionListener(e -> {
                recarregarConfiguracoes();
                JOptionPane.showMessageDialog(this,
                    "Configurações atualizadas com sucesso!",
                    "Configurações Atualizadas",
                    JOptionPane.INFORMATION_MESSAGE);
            });
            botoesPanel.add(btnAtualizarConfig);
        }
       
        botoesPanel.add(btnFinalizar);
        botoesPanel.add(btnHistorico);
        botoesPanel.add(btnCancelar);
       
        // ========== LAYOUT PRINCIPAL ==========
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(botoesPanel, BorderLayout.SOUTH);
    }
    
    private void recarregarConfiguracoes() {
        if (configuracaoPanel != null) {
            // Recarregar configurações do disco
            configuracaoPanel.recarregarConfiguracoes();
            // Recarregar configurações locais
            carregarConfiguracoes();
            // Atualizar interface
            atualizarInterfaceComConfiguracoes();
        }
    }
   
    private JTextField criarCampoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return campo;
    }
   
    private JButton criarBotao(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return botao;
    }
   
    private JButton criarBotaoGrande(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return botao;
    }
   
    private void aplicarEstilo() {
        txtBuscaMed.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }
   
    private void configurarEventos() {
        txtBuscaMed.addActionListener(e -> buscarMedicamentos());
        btnAdicionar.addActionListener(e -> adicionarAoCarrinho());
        btnRemover.addActionListener(e -> removerDoCarrinho());
        btnLimpar.addActionListener(e -> limparCarrinho());
        btnFinalizar.addActionListener(e -> finalizarVenda());
        btnHistorico.addActionListener(e -> mostrarHistorico());
        btnCancelar.addActionListener(e -> cancelarVenda());
       
        tableMedicamentos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    adicionarAoCarrinho();
                }
            }
        });
       
        txtValorRecebido.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                calcularTroco();
            }
        });
       
        for (Component comp : ((JPanel)txtBuscaMed.getParent()).getComponents()) {
            if (comp instanceof JButton && ((JButton)comp).getText().equals("Buscar")) {
                ((JButton)comp).addActionListener(e -> buscarMedicamentos());
                break;
            }
        }
    }
   
    private void carregarMedicamentos() {
        modelMedicamentos.setRowCount(0);
        for (Medicamento med : medicamentoRepo.listarTodos()) {
            if (med.getQuantidade() > 0) {
                modelMedicamentos.addRow(new Object[]{
                    med.getId(),
                    med.getNome(),
                    med.getFabricante(),
                    med.getPreco(),
                    med.getQuantidade(),
                    med.getCategoria()
                });
            }
        }
    }
   
    private void buscarMedicamentos() {
        String busca = txtBuscaMed.getText().trim().toLowerCase();
        if (busca.isEmpty()) {
            carregarMedicamentos();
            return;
        }
       
        modelMedicamentos.setRowCount(0);
        for (Medicamento med : medicamentoRepo.listarTodos()) {
            if (med.getQuantidade() > 0 &&
                (med.getNome().toLowerCase().contains(busca) ||
                 med.getFabricante().toLowerCase().contains(busca) ||
                 med.getCategoria().toLowerCase().contains(busca))) {
                modelMedicamentos.addRow(new Object[]{
                    med.getId(),
                    med.getNome(),
                    med.getFabricante(),
                    med.getPreco(),
                    med.getQuantidade(),
                    med.getCategoria()
                });
            }
        }
    }
   
    private void adicionarAoCarrinho() {
        int selectedRow = tableMedicamentos.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Selecione um medicamento para adicionar ao carrinho!",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
       
        int id = (int) modelMedicamentos.getValueAt(selectedRow, 0);
        Medicamento medicamento = medicamentoRepo.buscarPorId(id);
       
        if (medicamento == null || medicamento.getQuantidade() <= 0) {
            JOptionPane.showMessageDialog(this,
                "Medicamento sem estoque disponível!",
                "Erro",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
       
        String quantidadeStr = JOptionPane.showInputDialog(
            this,
            "Quantidade de " + medicamento.getNome() + ":\n(Estoque disponível: " + medicamento.getQuantidade() + ")",
            "Informe a Quantidade",
            JOptionPane.QUESTION_MESSAGE
        );
       
        if (quantidadeStr == null || quantidadeStr.trim().isEmpty()) {
            return;
        }
       
        try {
            int quantidade = Integer.parseInt(quantidadeStr.trim());
           
            if (quantidade <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Quantidade deve ser maior que zero!",
                    "Quantidade Inválida",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
           
            if (quantidade > medicamento.getQuantidade()) {
                JOptionPane.showMessageDialog(this,
                    "Quantidade solicitada maior que o estoque disponível!\n" +
                    "Disponível: " + medicamento.getQuantidade() + " unidades",
                    "Estoque Insuficiente",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
           
            boolean encontrado = false;
            for (ItemVenda item : carrinho) {
                if (item.getMedicamento().getId() == id) {
                    item.setQuantidade(item.getQuantidade() + quantidade);
                    encontrado = true;
                    break;
                }
            }
           
            if (!encontrado) {
                carrinho.add(new ItemVenda(medicamento, quantidade));
            }
           
            atualizarCarrinho();
            atualizarResumo();
           
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Quantidade inválida! Digite um número inteiro.",
                "Erro de Formato",
                JOptionPane.ERROR_MESSAGE);
        }
    }
   
    private void removerDoCarrinho() {
        int selectedRow = tableCarrinho.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Selecione um item para remover do carrinho!",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
       
        String nomeProduto = (String) modelCarrinho.getValueAt(selectedRow, 0);
       
        int confirm = JOptionPane.showConfirmDialog(this,
            "Remover '" + nomeProduto + "' do carrinho?",
            "Confirmar Remoção",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
       
        if (confirm == JOptionPane.YES_OPTION) {
            carrinho.remove(selectedRow);
            atualizarCarrinho();
            atualizarResumo();
        }
    }
   
    private void limparCarrinho() {
        if (carrinho.isEmpty()) {
            return;
        }
       
        int confirm = JOptionPane.showConfirmDialog(this,
            "Deseja realmente limpar todo o carrinho?",
            "Confirmar Limpeza",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
       
        if (confirm == JOptionPane.YES_OPTION) {
            carrinho.clear();
            atualizarCarrinho();
            atualizarResumo();
        }
    }
   
    private void atualizarCarrinho() {
        modelCarrinho.setRowCount(0);
        DecimalFormat df = new DecimalFormat("#,##0.00");
       
        for (ItemVenda item : carrinho) {
            Medicamento med = item.getMedicamento();
            double subtotal = med.getPreco() * item.getQuantidade();
           
            modelCarrinho.addRow(new Object[]{
                med.getNome(),
                item.getQuantidade(),
                "kz " + df.format(med.getPreco()),
                "kz " + df.format(subtotal)
            });
        }
    }
   
    private void atualizarResumo() {
        int totalItens = carrinho.stream().mapToInt(ItemVenda::getQuantidade).sum();
        double totalValor = carrinho.stream()
            .mapToDouble(item -> item.getMedicamento().getPreco() * item.getQuantidade())
            .sum();
       
        DecimalFormat df = new DecimalFormat("#,##0.00");
        lblQuantidadeItens.setText(String.valueOf(totalItens));
        lblTotal.setText("kz " + df.format(totalValor));
        
        // Recalcular troco sempre que o resumo for atualizado
        calcularTroco();
    }
   
    private void atualizarCamposPagamento() {
        String formaPagamento = (String) cmbFormaPagamento.getSelectedItem();
        boolean isDinheiro = "Dinheiro".equals(formaPagamento);
       
        // Habilitar/desabilitar campos de dinheiro
        txtValorRecebido.setEnabled(isDinheiro);
        txtValorRecebido.setBackground(isDinheiro ? Color.WHITE : new Color(240, 240, 240));
        txtValorRecebido.setEditable(isDinheiro);
        
        // Limpar campos se não for dinheiro
        if (!isDinheiro) {
            txtValorRecebido.setText("");
            lblValorPago.setText("kz 0,00");
        } else {
            txtValorRecebido.requestFocus();
        }
        
        // Atualizar cor dos campos
        txtValorRecebido.setForeground(isDinheiro ? Color.BLACK : Color.GRAY);
        lblValorPago.setForeground(isDinheiro ? new Color(231, 76, 60) : Color.GRAY);
    }
   
    private void calcularTroco() {
        try {
            double total = getValorTotal();
            String valorRecebidoStr = txtValorRecebido.getText().trim().replace(",", ".");
            
            if (valorRecebidoStr.isEmpty()) {
                lblValorPago.setText("kz 0,00");
                return;
            }
            
            double valorRecebido = Double.parseDouble(valorRecebidoStr);
           
            if (valorRecebido < total) {
                DecimalFormat df = new DecimalFormat("#,##0.00");
                lblValorPago.setText("Falta kz " + df.format(total - valorRecebido));
                lblValorPago.setForeground(new Color(231, 76, 60));
            } else {
                double troco = valorRecebido - total;
                DecimalFormat df = new DecimalFormat("#,##0.00");
                lblValorPago.setText("kz " + df.format(troco));
                lblValorPago.setForeground(new Color(46, 204, 113));
            }
        } catch (NumberFormatException e) {
            lblValorPago.setText("kz 0,00");
            lblValorPago.setForeground(new Color(231, 76, 60));
        }
    }
   
    private double getValorTotal() {
        return carrinho.stream()
            .mapToDouble(item -> item.getMedicamento().getPreco() * item.getQuantidade())
            .sum();
    }
   
    private void finalizarVenda() {
        if (carrinho.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "O carrinho está vazio! Adicionão itens antes de finalizar.",
                "Carrinho Vazio",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
       
        String formaPagamento = (String) cmbFormaPagamento.getSelectedItem();
       
        if ("Dinheiro".equals(formaPagamento)) {
            try {
                double total = getValorTotal();
                String valorRecebidoStr = txtValorRecebido.getText().trim().replace(",", ".");
                
                if (valorRecebidoStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                        "Informe o valor recebido para pagamento em dinheiro!",
                        "Valor Inválido",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                double valorRecebido = Double.parseDouble(valorRecebidoStr);
               
                if (valorRecebido < total) {
                    DecimalFormat df = new DecimalFormat("#,##0.00");
                    JOptionPane.showMessageDialog(this,
                        "Valor recebido insuficiente!\nFalta: kz " + df.format(total - valorRecebido),
                        "Erro no Pagamento",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Informe um valor válido para o pagamento em dinheiro!",
                    "Valor Inválido",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
       
        String cliente = txtCliente.getText().trim();
        if (cliente.isEmpty()) {
            cliente = "CONSUMIDOR NÃO IDENTIFICADO";
        }
       
        String bi = txtBI.getText().trim();
        String telefone = txtTelefone.getText().trim();
        boolean clienteRecorrente = chkClienteRecorrente.isSelected();
       
        Venda venda = new Venda();
        venda.setDataHora(LocalDateTime.now());
        venda.setCliente(cliente);
        venda.setCpf(bi);
        venda.setTelefone(telefone);
        venda.setFormaPagamento(formaPagamento);
        venda.setClienteRecorrente(clienteRecorrente);
        venda.setItens(new ArrayList<>(carrinho));
        venda.setValorTotal(getValorTotal());
       
        if ("Dinheiro".equals(formaPagamento)) {
            try {
                double valorRecebido = Double.parseDouble(txtValorRecebido.getText().replace(",", "."));
                venda.setValorRecebido(valorRecebido);
                venda.setTroco(valorRecebido - venda.getValorTotal());
            } catch (NumberFormatException e) {
                venda.setValorRecebido(venda.getValorTotal());
                venda.setTroco(0);
            }
        }
       
        // Verificar estoque
        for (ItemVenda item : carrinho) {
            Medicamento med = item.getMedicamento();
            if (med.getQuantidade() < item.getQuantidade()) {
                JOptionPane.showMessageDialog(this,
                    "Estoque insuficiente para: " + med.getNome() +
                    "\nDisponível: " + med.getQuantidade() +
                    "\nSolicitado: " + item.getQuantidade(),
                    "Erro de Estoque",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
       
        // Atualizar estoque
        for (ItemVenda item : carrinho) {
            Medicamento med = item.getMedicamento();
            med.setQuantidade(med.getQuantidade() - item.getQuantidade());
            medicamentoRepo.atualizar(med);
        }
       
        venda.setNumeroNotaFiscal(gerarNumeroNotaFiscal());
       
        // Salvar venda
        vendaRepo.adicionar(venda);
       
        // MOSTRAR VISUALIZAÇÃO DA FATURA COM OPÇÕES
        mostrarFaturaComOpcoes(venda);
    }
   
    private String gerarNumeroNotaFiscal() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String data = sdf.format(new Date());
        int random = (int)(Math.random() * 10000);
        return data + String.format("%04d", random);
    }
   
    // NOVO MÉTODO: Mostrar fatura com opções de imprimir ou cancelar
    private void mostrarFaturaComOpcoes(Venda venda) {
        String fatura = gerarFaturaTexto(venda);
       
        // Criar diálogo personalizado
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Fatura da Venda - Nº " + venda.getNumeroNotaFiscal(), true);
        dialog.setLayout(new BorderLayout());
       
        // Área de texto com a fatura
        JTextArea textArea = new JTextArea(fatura);
        textArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
       
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(450, 400));
       
        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
       
        JButton btnImprimir = new JButton("🖨️ Imprimir Fatura");
        btnImprimir.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnImprimir.setBackground(new Color(52, 152, 219));
        btnImprimir.setForeground(Color.WHITE);
        btnImprimir.setFocusPainted(false);
        btnImprimir.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
       
        JButton btnFechar = new JButton("✅ Confirmar e Fechar");
        btnFechar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnFechar.setBackground(new Color(46, 204, 113));
        btnFechar.setForeground(Color.WHITE);
        btnFechar.setFocusPainted(false);
        btnFechar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
       
        JButton btnCancelarVenda = new JButton("❌ Cancelar Venda");
        btnCancelarVenda.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnCancelarVenda.setBackground(new Color(231, 76, 60));
        btnCancelarVenda.setForeground(Color.WHITE);
        btnCancelarVenda.setFocusPainted(false);
        btnCancelarVenda.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
       
        // Ações dos botões
        btnImprimir.addActionListener(e -> {
            dialog.dispose();
            // Verificar se deve imprimir automaticamente baseado na configuração
            boolean imprimirAutomatico = configuracaoPanel != null && 
                                        configuracaoPanel.isImprimirCupom();
            
            if (imprimirAutomatico) {
                imprimirComprovante(venda);
            } else {
                // Perguntar se deseja imprimir
                int resposta = JOptionPane.showConfirmDialog(this,
                    "Deseja imprimir o comprovante da venda?",
                    "Imprimir Comprovante",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
                
                if (resposta == JOptionPane.YES_OPTION) {
                    imprimirComprovante(venda);
                }
            }
            
            limparTudo();
            JOptionPane.showMessageDialog(this,
                "Venda finalizada com sucesso!\nNº da Nota: " + venda.getNumeroNotaFiscal(),
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
        });
       
        btnFechar.addActionListener(e -> {
            dialog.dispose();
            limparTudo();
            JOptionPane.showMessageDialog(this,
                "Venda finalizada com sucesso!\nNº da Nota: " + venda.getNumeroNotaFiscal(),
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
        });
       
        btnCancelarVenda.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(dialog,
                "Tem certeza que deseja cancelar esta venda?\nOs itens serão devolvidos ao estoque.",
                "Confirmar Cancelamento",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
           
            if (confirm == JOptionPane.YES_OPTION) {
                // Devolver itens ao estoque
                for (ItemVenda item : venda.getItens()) {
                    Medicamento med = item.getMedicamento();
                    med.setQuantidade(med.getQuantidade() + item.getQuantidade());
                    medicamentoRepo.atualizar(med);
                }
               
                // Remover venda do repositório
                vendaRepo.remover(venda);
               
                dialog.dispose();
                JOptionPane.showMessageDialog(this,
                    "Venda cancelada com sucesso!\nItens devolvidos ao estoque.",
                    "Cancelamento",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
       
        buttonPanel.add(btnImprimir);
        buttonPanel.add(btnFechar);
        buttonPanel.add(btnCancelarVenda);
       
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
       
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
   
    // MÉTODO MODIFICADO: Mostrar histórico de vendas
    private void mostrarHistorico() {
        List<Venda> vendas = vendaRepo.listarTodos();
       
        if (vendas.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Nenhuma venda registrada ainda.",
                "Histórico de Vendas",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
       
        // Criar diálogo para mostrar histórico
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "📋 Histórico de Vendas", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 400);
       
        // Tabela de histórico
        String[] colunas = {"Data/Hora", "Cliente", "Nº Nota", "Itens", "Total (kz)", "Pagamento"};
        DefaultTableModel model = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
       
        DecimalFormat df = new DecimalFormat("#,##0.00");
        for (Venda venda : vendas) {
            model.addRow(new Object[]{
                venda.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yy HH:mm")),
                venda.getCliente(),
                venda.getNumeroNotaFiscal(),
                venda.getTotalItens(),
                df.format(venda.getValorTotal()),
                venda.getFormaPagamento()
            });
        }
       
        JTable tabela = new JTable(model);
        tabela.setRowHeight(25);
        tabela.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(new Color(52, 152, 219));
        tabela.getTableHeader().setForeground(Color.WHITE);
       
        JScrollPane scrollPane = new JScrollPane(tabela);
       
        // Botões
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
       
        JButton btnDetalhes = new JButton("📄 Ver Detalhes");
        btnDetalhes.addActionListener(e -> {
            int selectedRow = tabela.getSelectedRow();
            if (selectedRow != -1) {
                Venda vendaSelecionada = vendas.get(selectedRow);
                mostrarDetalhesVenda(vendaSelecionada);
            } else {
                JOptionPane.showMessageDialog(dialog,
                    "Selecione uma venda para ver os detalhes.",
                    "Seleção Necessária",
                    JOptionPane.WARNING_MESSAGE);
            }
        });
       
        JButton btnImprimir = new JButton("🖨️ Imprimir Selecionada");
        btnImprimir.addActionListener(e -> {
            int selectedRow = tabela.getSelectedRow();
            if (selectedRow != -1) {
                Venda vendaSelecionada = vendas.get(selectedRow);
                imprimirComprovante(vendaSelecionada);
            } else {
                JOptionPane.showMessageDialog(dialog,
                    "Selecione uma venda para imprimir.",
                    "Seleção Necessária",
                    JOptionPane.WARNING_MESSAGE);
            }
        });
       
        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dialog.dispose());
       
        buttonPanel.add(btnDetalhes);
        buttonPanel.add(btnImprimir);
        buttonPanel.add(btnFechar);
       
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
   
    private void mostrarDetalhesVenda(Venda venda) {
        String detalhes = gerarFaturaTexto(venda);
       
        JTextArea textArea = new JTextArea(detalhes);
        textArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
       
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 500));
       
        JOptionPane.showMessageDialog(this,
            scrollPane,
            "Detalhes da Venda - Nº " + venda.getNumeroNotaFiscal(),
            JOptionPane.INFORMATION_MESSAGE);
    }
   
    private String gerarFaturaTexto(Venda venda) {
        StringBuilder fatura = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#,##0.00");
       
        fatura.append(centralizarTexto(nomeFarmacia.toUpperCase(), 48)).append("\n");
        fatura.append(centralizarTexto(endereco, 48)).append("\n");
        fatura.append(centralizarTexto("Tel: " + telefone, 48)).append("\n");
        fatura.append(centralizarTexto("NIF: " + nif, 48)).append("\n");
        fatura.append("=".repeat(48)).append("\n");
       
        fatura.append("NOTA FISCAL Nº: ").append(venda.getNumeroNotaFiscal()).append("\n");
        fatura.append("DATA/HORA: ").append(venda.getDataHora().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
        fatura.append("=".repeat(48)).append("\n");
       
        fatura.append("CLIENTE: ").append(venda.getCliente()).append("\n");
        if (venda.getCpf() != null && !venda.getCpf().isEmpty()) {
            fatura.append("Nº BI: ").append(venda.getCpf()).append("\n");
        }
        if (venda.getTelefone() != null && !venda.getTelefone().isEmpty()) {
            fatura.append("TEL: ").append(venda.getTelefone()).append("\n");
        }
        fatura.append("=".repeat(48)).append("\n");
       
        fatura.append(String.format("%-25s %4s %9s %9s\n",
            "DESCRIÇÃO", "QTD", "VL UNIT", "VL TOTAL"));
        fatura.append("-".repeat(48)).append("\n");
       
        for (ItemVenda item : venda.getItens()) {
            Medicamento med = item.getMedicamento();
            String nome = med.getNome();
            if (nome.length() > 23) {
                nome = nome.substring(0, 20) + "...";
            }
           
            fatura.append(String.format("%-23s %4d %9s %9s\n",
                nome,
                item.getQuantidade(),
                "kz " + df.format(med.getPreco()),
                "kz " + df.format(med.getPreco() * item.getQuantidade())));
        }
       
        fatura.append("-".repeat(48)).append("\n");
        fatura.append(String.format("%35s %11s\n", "TOTAL:", "kz " + df.format(venda.getValorTotal())));
        fatura.append("FORMA PAGAMENTO: ").append(venda.getFormaPagamento()).append("\n");
       
        if ("Dinheiro".equals(venda.getFormaPagamento())) {
            fatura.append(String.format("%35s %11s\n", "VALOR RECEBIDO:", "kz " + df.format(venda.getValorRecebido())));
            fatura.append(String.format("%35s %11s\n", "TROCO:", "kz " + df.format(venda.getTroco())));
        }
       
        if (venda.isClienteRecorrente()) {
            fatura.append("CLIENTE RECORRENTE - Desconto 5% na próxima\n");
        }
       
        fatura.append("=".repeat(48)).append("\n");
        fatura.append(centralizarTexto("OBRIGADO PELA PREFERÊNCIA!", 48)).append("\n");
        fatura.append(centralizarTexto("SAÚDE É O NOSSO COMPROMISSO!", 48)).append("\n");
        fatura.append("=".repeat(48)).append("\n");
       
        // Adicionar rodapé personalizado
        for (String linha : rodapeCupom.split("\n")) {
            fatura.append(centralizarTexto(linha, 48)).append("\n");
        }
       
        fatura.append("=".repeat(48)).append("\n");
        fatura.append(centralizarTexto("*** FATURA SIMPLIFICADA ***", 48)).append("\n");
        fatura.append(centralizarTexto("Via Consumidor", 48)).append("\n");
       
        return fatura.toString();
    }
   
    private void imprimirComprovante(Venda venda) {
        try {
            String fatura = gerarFaturaTexto(venda);
           
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Fatura " + nomeFarmacia + " - " + venda.getNumeroNotaFiscal());
           
            PageFormat pf = job.defaultPage();
            Paper paper = pf.getPaper();
           
            double width = 80 * 72.0 / 25.4;
            double height = paper.getHeight();
           
            paper.setSize(width, height);
            paper.setImageableArea(0, 0, width, height);
            pf.setPaper(paper);
            pf.setOrientation(PageFormat.PORTRAIT);
           
            job.setPrintable(new Printable() {
                @Override
                public int print(Graphics g, PageFormat pf, int page) {
                    if (page > 0) {
                        return Printable.NO_SUCH_PAGE;
                    }
                   
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.translate(pf.getImageableX(), pf.getImageableY());
                   
                    Font fonte = new Font("Monospaced", Font.PLAIN, 9);
                    g2d.setFont(fonte);
                   
                    String[] lines = fatura.split("\n");
                    int y = 20;
                    for (String line : lines) {
                        g2d.drawString(line, 10, y);
                        y += 12;
                        if (y > pf.getImageableHeight() - 20) {
                            break;
                        }
                    }
                   
                    return Printable.PAGE_EXISTS;
                }
            }, pf);
           
            if (job.printDialog()) {
                job.print();
                JOptionPane.showMessageDialog(this,
                    "Fatura enviada para impressão!\nNúmero: " + venda.getNumeroNotaFiscal(),
                    "Impressão Concluída",
                    JOptionPane.INFORMATION_MESSAGE);
            }
           
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this,
                "Erro na impressão: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
    }
   
    private String centralizarTexto(String texto, int largura) {
        if (texto.length() >= largura) {
            return texto.substring(0, largura);
        }
       
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(espacos) + texto;
    }
   
    private void cancelarVenda() {
        if (carrinho.isEmpty() && txtCliente.getText().trim().isEmpty()) {
            limparTudo();
            return;
        }
       
        int confirm = JOptionPane.showConfirmDialog(this,
            "Deseja realmente cancelar esta venda?\nTodos os itens do carrinho serão perdidos.",
            "Confirmar Cancelamento",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
       
        if (confirm == JOptionPane.YES_OPTION) {
            limparTudo();
        }
    }
   
    private void limparTudo() {
        carrinho.clear();
        txtCliente.setText("");
        txtBI.setText("");
        txtTelefone.setText("");
        txtValorRecebido.setText("");
        cmbFormaPagamento.setSelectedIndex(0);
        chkClienteRecorrente.setSelected(false);
        atualizarCarrinho();
        atualizarResumo();
        atualizarCamposPagamento();
        carregarMedicamentos();
    }
   
    // Método para calcular preço com margem de lucro configurada
    public double calcularPrecoComMargem(double custo) {
        double margem = margemLucroPadrao / 100.0;
        return custo * (1 + margem);
    }
    
    // Método para obter a margem de lucro atual
    public int getMargemLucroAtual() {
        return margemLucroPadrao;
    }
    
    // Método para verificar se deve imprimir automaticamente
    public boolean deveImprimirAutomaticamente() {
        return configuracaoPanel != null && configuracaoPanel.isImprimirCupom();
    }
    
    // Método para verificar se deve notificar estoque baixo
    public boolean deveNotificarEstoqueBaixo() {
        return configuracaoPanel != null && configuracaoPanel.isNotificarEstoque();
    }
    
    // Método para obter estoque mínimo configurado
    public int getEstoqueMinimoConfigurado() {
        return configuracaoPanel != null ? configuracaoPanel.getEstoqueMinimo() : 10;
    }
    
    private class CurrencyRenderer extends DefaultTableCellRenderer {
        private DecimalFormat df = new DecimalFormat("#,##0.00");
       
        public CurrencyRenderer() {
            setHorizontalAlignment(JLabel.RIGHT);
        }
       
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof Double) {
                value = "kz " + df.format(value);
            }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }
}