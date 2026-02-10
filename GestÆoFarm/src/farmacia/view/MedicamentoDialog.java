package farmacia.view;

import farmacia.model.Medicamento;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import javax.swing.border.TitledBorder;

public class MedicamentoDialog extends JDialog {
    private Medicamento medicamento;
    private boolean confirmed = false;
    private ConfiguracaoPanel configuracaoPanel;
    
    // Componentes
    private JTextField txtNome;
    private JTextField txtFabricante;
    private JTextField txtPrincipioAtivo;
    private JTextField txtPreco;
    private JTextField txtCusto;  // Campo de custo
    private JTextField txtQuantidade;
    private JComboBox<String> cmbCategoria;
    private JCheckBox chkReceita;
    private JTextField txtDataValidade;
    private JTextField txtLote;
    
    // Para controle de margem
    private double margemLucroConfigurada = 0.30; // 30% padrão
    
    public MedicamentoDialog(Frame parent, Medicamento medicamentoExistente) {
        this(parent, medicamentoExistente, null);
    }
    
    public MedicamentoDialog(Frame parent, Medicamento medicamentoExistente, ConfiguracaoPanel configuracaoPanel) {
        super(parent, medicamentoExistente == null ? "Novo Medicamento" : "Editar Medicamento", true);
        this.medicamento = medicamentoExistente;
        this.configuracaoPanel = configuracaoPanel;
        
        if (configuracaoPanel != null) {
            this.margemLucroConfigurada = configuracaoPanel.getMargemLucro() / 100.0;
        }
        
        initComponents();
        aplicarEstilo();
        configurarEventos();
        
        if (medicamentoExistente != null) {
            carregarDados();
        } else {
            txtDataValidade.setText(LocalDate.now().plusYears(2).toString());
        }
        
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);
        
        String titulo = medicamento == null ? "CADASTRAR NOVO MEDICAMENTO" : "EDITAR MEDICAMENTO";
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(52, 152, 219));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Painel de informações gerais
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 1),
            "📋 Informações Básicas",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI Emoji", Font.BOLD, 12),
            new Color(52, 152, 219)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int linha = 0;
        
        // Nome
        gbc.gridx = 0; gbc.gridy = linha; gbc.weightx = 0;
        infoPanel.add(new JLabel("Nome*:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        txtNome = criarCampoTexto();
        txtNome.setToolTipText("Nome comercial do medicamento");
        infoPanel.add(txtNome, gbc);
        gbc.gridwidth = 1;
        
        // Fabricante
        gbc.gridx = 0; gbc.gridy = ++linha;
        infoPanel.add(new JLabel("Fabricante*:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 3;
        txtFabricante = criarCampoTexto();
        txtFabricante.setToolTipText("Laboratório fabricante");
        infoPanel.add(txtFabricante, gbc);
        gbc.gridwidth = 1;
        
        // Princípio Ativo
        gbc.gridx = 0; gbc.gridy = ++linha; gbc.weightx = 0;
        infoPanel.add(new JLabel("Princípio Ativo:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 3;
        txtPrincipioAtivo = criarCampoTexto();
        txtPrincipioAtivo.setToolTipText("Substância ativa do medicamento");
        infoPanel.add(txtPrincipioAtivo, gbc);
        
        // Painel de preços e custos
        JPanel precoPanel = new JPanel(new GridBagLayout());
        precoPanel.setBackground(Color.WHITE);
        precoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(46, 204, 113), 1),
            "💰 Preços e Custos",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI Emoji", Font.BOLD, 12),
            new Color(46, 204, 113)
        ));
        
        GridBagConstraints gbcPreco = new GridBagConstraints();
        gbcPreco.insets = new Insets(5, 8, 5, 8);
        gbcPreco.fill = GridBagConstraints.HORIZONTAL;
        
        linha = 0;
        
        // Custo
        gbcPreco.gridx = 0; gbcPreco.gridy = linha; gbcPreco.weightx = 0;
        precoPanel.add(new JLabel("Custo (kz)*:"), gbcPreco);
        
        gbcPreco.gridx = 1; gbcPreco.gridwidth = 2; gbcPreco.weightx = 1;
        txtCusto = criarCampoTexto();
        txtCusto.setToolTipText("Custo de aquisição por unidade");
        txtCusto.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { calcularPreco(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calcularPreco(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calcularPreco(); }
        });
        precoPanel.add(txtCusto, gbcPreco);
        
        // Botão para calcular preço
        gbcPreco.gridx = 3; gbcPreco.gridwidth = 1; gbcPreco.weightx = 0;
        JButton btnCalcularPreco = new JButton("💰 Calcular");
        btnCalcularPreco.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnCalcularPreco.setBackground(new Color(241, 196, 15));
        btnCalcularPreco.setForeground(Color.WHITE);
        btnCalcularPreco.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        btnCalcularPreco.addActionListener(e -> calcularPreco());
        precoPanel.add(btnCalcularPreco, gbcPreco);
        
        // Margem de lucro
        gbcPreco.gridx = 4; gbcPreco.weightx = 0;
        JLabel lblMargem = new JLabel("Margem:");
        lblMargem.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMargem.setForeground(new Color(100, 100, 100));
        precoPanel.add(lblMargem, gbcPreco);
        
        gbcPreco.gridx = 5; gbcPreco.weightx = 0.3;
        JLabel lblMargemValor = new JLabel(String.format("%.1f%%", margemLucroConfigurada * 100));
        lblMargemValor.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMargemValor.setForeground(new Color(46, 204, 113));
        precoPanel.add(lblMargemValor, gbcPreco);
        
        // Preço
        gbcPreco.gridx = 0; gbcPreco.gridy = ++linha; gbcPreco.weightx = 0;
        precoPanel.add(new JLabel("Preço Venda (kz)*:"), gbcPreco);
        
        gbcPreco.gridx = 1; gbcPreco.gridwidth = 2; gbcPreco.weightx = 1;
        txtPreco = criarCampoTexto();
        txtPreco.setToolTipText("Preço de venda ao cliente");
        txtPreco.setForeground(new Color(39, 174, 96));
        txtPreco.setFont(new Font("Segoe UI", Font.BOLD, 12));
        precoPanel.add(txtPreco, gbcPreco);
        
        // Lucro
        gbcPreco.gridx = 3; gbcPreco.gridwidth = 1; gbcPreco.weightx = 0;
        JLabel lblLucro = new JLabel("Lucro:");
        lblLucro.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblLucro.setForeground(new Color(100, 100, 100));
        precoPanel.add(lblLucro, gbcPreco);
        
        gbcPreco.gridx = 4; gbcPreco.gridwidth = 2; gbcPreco.weightx = 0.3;
        JLabel lblLucroValor = new JLabel("kz 0,00");
        lblLucroValor.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblLucroValor.setForeground(new Color(46, 204, 113));
        lblLucroValor.setName("lblLucro");
        precoPanel.add(lblLucroValor, gbcPreco);
        
        // Painel de estoque e controle
        JPanel estoquePanel = new JPanel(new GridBagLayout());
        estoquePanel.setBackground(Color.WHITE);
        estoquePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(155, 89, 182), 1),
            "📦 Controle de Estoque",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI Emoji", Font.BOLD, 12),
            new Color(155, 89, 182)
        ));
        
        GridBagConstraints gbcEstoque = new GridBagConstraints();
        gbcEstoque.insets = new Insets(5, 8, 5, 8);
        gbcEstoque.fill = GridBagConstraints.HORIZONTAL;
        
        linha = 0;
        
        // Quantidade
        gbcEstoque.gridx = 0; gbcEstoque.gridy = linha; gbcEstoque.weightx = 0;
        estoquePanel.add(new JLabel("Quantidade*:"), gbcEstoque);
        
        gbcEstoque.gridx = 1; gbcEstoque.gridwidth = 2; gbcEstoque.weightx = 0.5;
        txtQuantidade = criarCampoTexto();
        txtQuantidade.setToolTipText("Quantidade em estoque");
        estoquePanel.add(txtQuantidade, gbcEstoque);
        gbcEstoque.gridwidth = 1;
        
        // Categoria
        gbcEstoque.gridx = 3; gbcEstoque.weightx = 0;
        estoquePanel.add(new JLabel("Categoria:"), gbcEstoque);
        
        gbcEstoque.gridx = 4; gbcEstoque.gridwidth = 2; gbcEstoque.weightx = 1;
        String[] categorias = {
            "Analgésico", "Antibiótico", "Anti-inflamatório", 
            "Antiviral", "Antialérgico", "Hipertensão", 
            "Diabetes", "Gástrico", "Dermatológico", 
            "Cardiológico", "Oftalmológico", "Outros"
        };
        cmbCategoria = new JComboBox<>(categorias);
        cmbCategoria.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbCategoria.setToolTipText("Categoria do medicamento");
        estoquePanel.add(cmbCategoria, gbcEstoque);
        gbcEstoque.gridwidth = 1;
        
        // Lote
        gbcEstoque.gridx = 0; gbcEstoque.gridy = ++linha; gbcEstoque.weightx = 0;
        estoquePanel.add(new JLabel("Lote:"), gbcEstoque);
        
        gbcEstoque.gridx = 1; gbcEstoque.gridwidth = 2; gbcEstoque.weightx = 0.5;
        txtLote = criarCampoTexto();
        txtLote.setToolTipText("Número do lote");
        estoquePanel.add(txtLote, gbcEstoque);
        gbcEstoque.gridwidth = 1;
        
        // Data de Validade
        gbcEstoque.gridx = 3; gbcEstoque.weightx = 0;
        estoquePanel.add(new JLabel("Validade*:"), gbcEstoque);
        
        gbcEstoque.gridx = 4; gbcEstoque.gridwidth = 2; gbcEstoque.weightx = 0.5;
        txtDataValidade = criarCampoTexto();
        txtDataValidade.setToolTipText("Formato: AAAA-MM-DD (ex: 2024-12-31)");
        estoquePanel.add(txtDataValidade, gbcEstoque);
        
        // Checkboxes
        gbcEstoque.gridx = 0; gbcEstoque.gridy = ++linha; gbcEstoque.gridwidth = 6;
        JPanel checksPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        checksPanel.setBackground(Color.WHITE);
        
        chkReceita = new JCheckBox("📋 Receita Obrigatória");
        chkReceita.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        chkReceita.setBackground(Color.WHITE);
        chkReceita.setToolTipText("Marcar se o medicamento requer receita médica");
        
        checksPanel.add(chkReceita);
        estoquePanel.add(checksPanel, gbcEstoque);
        
        // Botões
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JButton btnSalvar = criarBotao("💾 SALVAR", new Color(46, 204, 113));
        JButton btnCancelar = criarBotao("❌ CANCELAR", new Color(231, 76, 60));
        
        // Ajustar tamanho dos botões
        Dimension btnSize = new Dimension(120, 35);
        btnSalvar.setPreferredSize(btnSize);
        btnCancelar.setPreferredSize(btnSize);
        
        buttonPanel.add(btnSalvar);
        buttonPanel.add(btnCancelar);
        
        // Layout principal
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBackground(Color.WHITE);
        formContainer.add(infoPanel);
        formContainer.add(Box.createVerticalStrut(10));
        formContainer.add(precoPanel);
        formContainer.add(Box.createVerticalStrut(10));
        formContainer.add(estoquePanel);
        
        mainPanel.add(lblTitulo, BorderLayout.NORTH);
        mainPanel.add(formContainer, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Eventos
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> cancelar());
        
        // Se for edição, calcular lucro inicial
        if (medicamento != null) {
            SwingUtilities.invokeLater(() -> calcularLucro());
        }
    }
    
    private void calcularPreco() {
        try {
            if (txtCusto.getText().trim().isEmpty()) {
                return;
            }
            
            double custo = Double.parseDouble(txtCusto.getText().replace(",", "."));
            if (custo <= 0) return;
            
            double preco = custo * (1 + margemLucroConfigurada);
            txtPreco.setText(String.format("%.2f", preco));
            
            calcularLucro();
            
        } catch (NumberFormatException e) {
            // Ignorar se não for número válido
        }
    }
    
    private void calcularLucro() {
        try {
            if (txtCusto.getText().trim().isEmpty() || txtPreco.getText().trim().isEmpty()) {
                return;
            }
            
            double custo = Double.parseDouble(txtCusto.getText().replace(",", "."));
            double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
            double lucro = preco - custo;
            
            // Atualizar label de lucro
            Component[] components = getComponentsRecursive(this);
            for (Component comp : components) {
                if (comp instanceof JLabel && "lblLucro".equals(comp.getName())) {
                    ((JLabel) comp).setText(String.format("kz %.2f", lucro));
                    
                    // Colorir baseado no lucro
                    if (lucro < 0) {
                        comp.setForeground(new Color(231, 76, 60)); // Vermelho se prejuízo
                    } else if (lucro > 0) {
                        comp.setForeground(new Color(46, 204, 113)); // Verde se lucro
                    } else {
                        comp.setForeground(Color.GRAY); // Cinza se zero
                    }
                    break;
                }
            }
        } catch (NumberFormatException e) {
            // Ignorar erro
        }
    }
    
    private JButton criarBotao(String texto, Color cor) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efeito hover
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(cor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(cor);
            }
        });
        
        return btn;
    }
    
    private JTextField criarCampoTexto() {
        JTextField campo = new JTextField(15);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return campo;
    }
    
    private void aplicarEstilo() {
        Component[] components = getComponentsRecursive(this);
        for (Component comp : components) {
            if (comp instanceof JTextField) {
                JTextField field = (JTextField) comp;
                field.addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        field.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
                            BorderFactory.createEmptyBorder(5, 9, 5, 9)
                        ));
                    }
                    
                    @Override
                    public void focusLost(FocusEvent e) {
                        field.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                            BorderFactory.createEmptyBorder(6, 10, 6, 10)
                        ));
                    }
                });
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
        // Salvar ao pressionar Enter no último campo
        txtLote.addActionListener(e -> salvar());
        
        // Calcular preço ao mudar margem
        if (configuracaoPanel != null) {
            // Atualizar margem se configuracaoPanel mudar
            txtCusto.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    margemLucroConfigurada = configuracaoPanel.getMargemLucro() / 100.0;
                    calcularPreco();
                }
            });
        }
    }
    
    private void carregarDados() {
        txtNome.setText(medicamento.getNome());
        txtFabricante.setText(medicamento.getFabricante());
        txtPrincipioAtivo.setText(medicamento.getPrincipioAtivo());
        txtCusto.setText(String.format("%.2f", medicamento.getCusto()));
        txtPreco.setText(String.format("%.2f", medicamento.getPreco()));
        txtQuantidade.setText(String.valueOf(medicamento.getQuantidade()));
        
        // Selecionar categoria
        boolean categoriaEncontrada = false;
        for (int i = 0; i < cmbCategoria.getItemCount(); i++) {
            if (cmbCategoria.getItemAt(i).equals(medicamento.getCategoria())) {
                cmbCategoria.setSelectedIndex(i);
                categoriaEncontrada = true;
                break;
            }
        }
        if (!categoriaEncontrada && medicamento.getCategoria() != null && !medicamento.getCategoria().isEmpty()) {
            cmbCategoria.setSelectedItem("Outros");
        }
        
        chkReceita.setSelected(medicamento.isReceitaObrigatoria());
        
        if (medicamento.getDataValidade() != null) {
            txtDataValidade.setText(medicamento.getDataValidade().toString());
        } else {
            txtDataValidade.setText(LocalDate.now().plusYears(2).toString());
        }
        
        txtLote.setText(medicamento.getLote());
        
        // Calcular lucro após carregar dados
        SwingUtilities.invokeLater(() -> calcularLucro());
    }
    
    private void salvar() {
        if (!validarCampos()) {
            return;
        }
        
        try {
            // Converter valores
            double custo = Double.parseDouble(txtCusto.getText().replace(",", "."));
            double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
            int quantidade = Integer.parseInt(txtQuantidade.getText());
            LocalDate dataValidade = LocalDate.parse(txtDataValidade.getText());
            
            // Validar negócio
            if (custo < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Custo não pode ser negativo!", 
                    "Validação", 
                    JOptionPane.WARNING_MESSAGE);
                txtCusto.requestFocus();
                return;
            }
            
            if (preco < custo) {
                int resposta = JOptionPane.showConfirmDialog(this,
                    "⚠️ O preço de venda está abaixo do custo!\n" +
                    "Custo: kz " + String.format("%.2f", custo) + "\n" +
                    "Preço: kz " + String.format("%.2f", preco) + "\n\n" +
                    "Deseja continuar mesmo assim?",
                    "Confirmação de Prejuízo",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (resposta != JOptionPane.YES_OPTION) {
                    txtPreco.requestFocus();
                    return;
                }
            }
            
            if (quantidade < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Quantidade não pode ser negativa!", 
                    "Validação", 
                    JOptionPane.WARNING_MESSAGE);
                txtQuantidade.requestFocus();
                return;
            }
            
            if (dataValidade.isBefore(LocalDate.now())) {
                int resposta = JOptionPane.showConfirmDialog(this,
                    "⚠️ A data de validade está no passado!\n" +
                    "Data: " + dataValidade + "\n\n" +
                    "Deseja continuar mesmo assim?",
                    "Validade Vencida",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (resposta != JOptionPane.YES_OPTION) {
                    txtDataValidade.requestFocus();
                    return;
                }
            }
            
            // Criar ou atualizar medicamento
            if (medicamento == null) {
                medicamento = new Medicamento();
            }
            
            medicamento.setNome(txtNome.getText().trim());
            medicamento.setFabricante(txtFabricante.getText().trim());
            medicamento.setPrincipioAtivo(txtPrincipioAtivo.getText().trim());
            medicamento.setCusto(custo);
            medicamento.setPreco(preco);
            medicamento.setQuantidade(quantidade);
            medicamento.setCategoria((String) cmbCategoria.getSelectedItem());
            medicamento.setReceitaObrigatoria(chkReceita.isSelected());
            medicamento.setDataValidade(dataValidade);
            medicamento.setLote(txtLote.getText().trim());
            
            confirmed = true;
            dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao salvar: " + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validarCampos() {
        // Nome
        if (txtNome.getText().trim().isEmpty()) {
            mostrarErro("Nome é obrigatório!", txtNome);
            return false;
        }
        
        // Fabricante
        if (txtFabricante.getText().trim().isEmpty()) {
            mostrarErro("Fabricante é obrigatório!", txtFabricante);
            return false;
        }
        
        // Custo
        if (txtCusto.getText().trim().isEmpty()) {
            mostrarErro("Custo é obrigatório!", txtCusto);
            return false;
        }
        try {
            double custo = Double.parseDouble(txtCusto.getText().replace(",", "."));
            if (custo < 0) {
                mostrarErro("Custo não pode ser negativo!", txtCusto);
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarErro("Custo deve ser um número válido!", txtCusto);
            return false;
        }
        
        // Preço
        if (txtPreco.getText().trim().isEmpty()) {
            mostrarErro("Preço é obrigatório!", txtPreco);
            return false;
        }
        try {
            double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
            if (preco <= 0) {
                mostrarErro("Preço deve ser maior que zero!", txtPreco);
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarErro("Preço deve ser um número válido!", txtPreco);
            return false;
        }
        
        // Quantidade
        if (txtQuantidade.getText().trim().isEmpty()) {
            mostrarErro("Quantidade é obrigatória!", txtQuantidade);
            return false;
        }
        try {
            int quantidade = Integer.parseInt(txtQuantidade.getText());
            if (quantidade < 0) {
                mostrarErro("Quantidade não pode ser negativa!", txtQuantidade);
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarErro("Quantidade deve ser um número inteiro válido!", txtQuantidade);
            return false;
        }
        
        // Data de validade
        if (txtDataValidade.getText().trim().isEmpty()) {
            mostrarErro("Data de validade é obrigatória!", txtDataValidade);
            return false;
        }
        try {
            LocalDate.parse(txtDataValidade.getText());
        } catch (Exception e) {
            mostrarErro("Data de validade inválida! Use o formato AAAA-MM-DD", txtDataValidade);
            return false;
        }
        
        return true;
    }
    
    private void mostrarErro(String mensagem, JTextField campo) {
        JOptionPane.showMessageDialog(this, mensagem, "Validação", JOptionPane.WARNING_MESSAGE);
        campo.requestFocus();
        campo.selectAll();
    }
    
    private void cancelar() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Todas as alterações serão perdidas.\nDeseja realmente cancelar?",
            "Confirmar Cancelamento",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            confirmed = false;
            dispose();
        }
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Medicamento getMedicamento() {
        return medicamento;
    }
}