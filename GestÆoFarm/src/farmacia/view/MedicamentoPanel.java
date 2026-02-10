package farmacia.view;

import farmacia.model.Medicamento;
import farmacia.repository.MedicamentoRepository;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import javax.swing.border.TitledBorder;
import java.util.List;

public class MedicamentoPanel extends JPanel {
    protected MedicamentoRepository repository;
    protected JTable table;
    protected DefaultTableModel tableModel;
    protected JTextField txtBusca;
    protected JComboBox<String> cmbCategoria;
    protected JComboBox<String> cmbOrdenar;
    protected TableRowSorter<DefaultTableModel> sorter;
    protected boolean modoFuncionario;
    
    // Configurações do sistema
    protected ConfiguracaoPanel configuracaoPanel;
    protected int estoqueMinimo;
    protected boolean notificarEstoque;
    protected boolean exibirCusto;
    
    // Botões para modo administrador
    protected JButton btnNovo;
    protected JButton btnEditar;
    protected JButton btnExcluir;
    
    // Estatísticas rápidas
    protected JLabel lblEstoqueBaixo;
    protected JLabel lblEsgotados;
    protected JLabel lblTotalMed;
    
    public MedicamentoPanel() {
        this(false, null);
    }
    
    public MedicamentoPanel(boolean modoFuncionario) {
        this(modoFuncionario, null);
    }
    
    public MedicamentoPanel(boolean modoFuncionario, ConfiguracaoPanel configuracaoPanel) {
        this.modoFuncionario = modoFuncionario;
        this.configuracaoPanel = configuracaoPanel;
        repository = new MedicamentoRepository();
        
        // Carregar configurações
        carregarConfiguracoes();
        
        initComponents();
        aplicarEstilo();
        configurarEventos();
        carregarDados();
        atualizarEstatisticasRapidas();
    }
    
    private void carregarConfiguracoes() {
        if (configuracaoPanel != null) {
            estoqueMinimo = configuracaoPanel.getEstoqueMinimo();
            notificarEstoque = configuracaoPanel.isNotificarEstoque();
            exibirCusto = configuracaoPanel.isExibirCusto();
        } else {
            // Valores padrão
            estoqueMinimo = 10;
            notificarEstoque = true;
            exibirCusto = false;
        }
    }
    
    public void setConfiguracaoPanel(ConfiguracaoPanel configuracaoPanel) {
        this.configuracaoPanel = configuracaoPanel;
        carregarConfiguracoes();
        atualizarTabela();
    }
    
    protected void initComponents() {
        setLayout(new BorderLayout(5, 5));
        setBackground(new Color(240, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ========== PAINEL SUPERIOR - TÍTULO E FILTROS ==========
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(Color.WHITE);
        
        String tituloTexto = modoFuncionario ? 
            "🔍 CONSULTA DE MEDICAMENTOS" : "💼 GESTÃO DE MEDICAMENTOS";
        
        topPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            tituloTexto,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI Emoji", Font.BOLD, 13),
            new Color(52, 152, 219)
        ));
        
        // Painel de filtros
        JPanel filtrosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtrosPanel.setBackground(Color.WHITE);
        
        // Busca
        JLabel lblBusca = new JLabel("Buscar:");
        lblBusca.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        txtBusca = new JTextField(20);
        txtBusca.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtBusca.setToolTipText("Digite nome, fabricante ou categoria");
        
        // Categoria
        JLabel lblCategoria = new JLabel("Categoria:");
        lblCategoria.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        cmbCategoria = new JComboBox<>(new String[]{"Todas", "Analgésico", "Antibiótico", "Antiviral", "Anti-inflamatório", "Antialérgico", "Outros"});
        cmbCategoria.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Ordenar
        JLabel lblOrdenar = new JLabel("Ordenar por:");
        lblOrdenar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        cmbOrdenar = new JComboBox<>(new String[]{"Nome", "Estoque (maior)", "Estoque (menor)", "Preço (maior)", "Preço (menor)", "ID"});
        cmbOrdenar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Botão de filtro
        JButton btnFiltrar = criarBotaoPequeno("🔍 Filtrar", new Color(52, 152, 219));
        
        filtrosPanel.add(lblBusca);
        filtrosPanel.add(txtBusca);
        filtrosPanel.add(Box.createHorizontalStrut(20));
        filtrosPanel.add(lblCategoria);
        filtrosPanel.add(cmbCategoria);
        filtrosPanel.add(Box.createHorizontalStrut(20));
        filtrosPanel.add(lblOrdenar);
        filtrosPanel.add(cmbOrdenar);
        filtrosPanel.add(Box.createHorizontalStrut(20));
        filtrosPanel.add(btnFiltrar);
        
        // Botão para atualizar configurações (visível apenas para admin)
        if (!modoFuncionario && configuracaoPanel != null) {
            JButton btnAtualizarConfig = criarBotaoPequeno("⚙️ Atualizar Config", new Color(155, 89, 182));
            btnAtualizarConfig.addActionListener(e -> {
                recarregarConfiguracoes();
                JOptionPane.showMessageDialog(this,
                    "Configurações atualizadas com sucesso!\nEstoque mínimo: " + estoqueMinimo,
                    "Configurações Atualizadas",
                    JOptionPane.INFORMATION_MESSAGE);
            });
            filtrosPanel.add(btnAtualizarConfig);
        }
        
        topPanel.add(filtrosPanel, BorderLayout.CENTER);
        
        // ========== PAINEL DE ESTATÍSTICAS RÁPIDAS ==========
        JPanel statsQuickPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        statsQuickPanel.setBackground(new Color(245, 245, 245));
        statsQuickPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        lblTotalMed = new JLabel("📊 Total: 0");
        lblTotalMed.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblTotalMed.setForeground(new Color(52, 152, 219));
        
        lblEstoqueBaixo = new JLabel("⚠️ Baixo Estoque: 0");
        lblEstoqueBaixo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblEstoqueBaixo.setForeground(new Color(241, 196, 15));
        
        lblEsgotados = new JLabel("⛔ Esgotados: 0");
        lblEsgotados.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblEsgotados.setForeground(new Color(231, 76, 60));
        
        statsQuickPanel.add(lblTotalMed);
        statsQuickPanel.add(lblEstoqueBaixo);
        statsQuickPanel.add(lblEsgotados);
        
        topPanel.add(statsQuickPanel, BorderLayout.SOUTH);
        
        // ========== TABELA DE MEDICAMENTOS ==========
        // Definir colunas baseado na configuração de exibir custo
        String[] colunas = exibirCusto 
            ? new String[]{"ID", "Nome", "Fabricante", "Preço (kz)", "Custo (kz)", "Estoque", "Categoria", "Validade", "Status"}
            : new String[]{"ID", "Nome", "Fabricante", "Preço (kz)", "Estoque", "Categoria", "Validade", "Status"};
        
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3 || (exibirCusto && columnIndex == 4)) {
                    return Double.class;
                } else if (columnIndex == (exibirCusto ? 5 : 4)) {
                    return Integer.class;
                }
                return String.class;
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(52, 152, 219, 100));
        table.setSelectionForeground(Color.BLACK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Configurar sorter
        sorter = new TableRowSorter<>(tableModel);
        
        // Definir comparadores
        sorter.setComparator(0, Comparator.nullsFirst(Comparator.naturalOrder())); // ID
        sorter.setComparator(3, Comparator.nullsFirst(Comparator.naturalOrder())); // Preço
        if (exibirCusto) {
            sorter.setComparator(4, Comparator.nullsFirst(Comparator.naturalOrder())); // Custo
        }
        sorter.setComparator(exibirCusto ? 5 : 4, Comparator.nullsFirst(Comparator.naturalOrder())); // Estoque
        
        table.setRowSorter(sorter);
        
        // Configurar renderizadores
        DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
            private DecimalFormat format = new DecimalFormat("kz #,##0.00");
            
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                    isSelected, hasFocus, row, column);
                
                if (value instanceof Double) {
                    setText(format.format(value));
                    setHorizontalAlignment(JLabel.RIGHT);
                } else {
                    setHorizontalAlignment(JLabel.CENTER);
                }
                
                return c;
            }
        };
        
        // Aplicar renderizadores
        if (exibirCusto) {
            table.getColumnModel().getColumn(3).setCellRenderer(currencyRenderer); // Preço
            table.getColumnModel().getColumn(4).setCellRenderer(currencyRenderer); // Custo
        } else {
            table.getColumnModel().getColumn(3).setCellRenderer(currencyRenderer); // Preço
        }
        
        // Renderizador para status de estoque
        table.setDefaultRenderer(Object.class, new StatusRenderer());
        
        // Configurar largura das colunas
        table.getColumnModel().getColumn(0).setPreferredWidth(50); // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(200); // Nome
        table.getColumnModel().getColumn(2).setPreferredWidth(150); // Fabricante
        table.getColumnModel().getColumn(3).setPreferredWidth(80); // Preço
        
        if (exibirCusto) {
            table.getColumnModel().getColumn(4).setPreferredWidth(80); // Custo
            table.getColumnModel().getColumn(5).setPreferredWidth(70); // Estoque
            table.getColumnModel().getColumn(6).setPreferredWidth(100); // Categoria
            table.getColumnModel().getColumn(7).setPreferredWidth(80); // Validade
            table.getColumnModel().getColumn(8).setPreferredWidth(100); // Status
        } else {
            table.getColumnModel().getColumn(4).setPreferredWidth(70); // Estoque
            table.getColumnModel().getColumn(5).setPreferredWidth(100); // Categoria
            table.getColumnModel().getColumn(6).setPreferredWidth(80); // Validade
            table.getColumnModel().getColumn(7).setPreferredWidth(100); // Status
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("💊 LISTA DE MEDICAMENTOS"));
        
        // ========== PAINEL DE AÇÕES CRUD (APENAS PARA ADMIN) ==========
        JPanel crudPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        crudPanel.setBackground(new Color(240, 248, 255));
        
        if (!modoFuncionario) {
            crudPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                "AÇÕES CRUD - ADMINISTRADOR",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(52, 73, 94)
            ));
            
            btnNovo = criarBotaoGrande("➕ NOVO MEDICAMENTO", new Color(46, 204, 113));
            btnEditar = criarBotaoGrande("✏️ EDITAR", new Color(52, 152, 219));
            btnExcluir = criarBotaoGrande("🗑️ EXCLUIR", new Color(231, 76, 60));
            
            crudPanel.add(btnNovo);
            crudPanel.add(btnEditar);
            crudPanel.add(btnExcluir);
        }
        
        // ========== PAINEL DE LEGENDA ==========
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        legendPanel.setBackground(Color.WHITE);
        legendPanel.setBorder(BorderFactory.createTitledBorder("📊 LEGENDA"));
        
        JLabel lblNormal = new JLabel("🟢 Estoque Normal");
        lblNormal.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        lblNormal.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JLabel lblBaixo = new JLabel("🟡 Estoque Baixo (< " + estoqueMinimo + ")");
        lblBaixo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        lblBaixo.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblBaixo.setForeground(new Color(241, 196, 15));
        
        JLabel lblEsgotado = new JLabel("🔴 Esgotado");
        lblEsgotado.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        lblEsgotado.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblEsgotado.setForeground(new Color(231, 76, 60));
        
        legendPanel.add(lblNormal);
        legendPanel.add(lblBaixo);
        legendPanel.add(lblEsgotado);
        
        // ========== LAYOUT PRINCIPAL ==========
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Painel inferior combinando todos os elementos
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(new Color(240, 248, 255));
        
        if (!modoFuncionario) {
            bottomPanel.add(crudPanel, BorderLayout.NORTH);
        }
        
        // Adicionar apenas a legenda
        bottomPanel.add(legendPanel, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Configurar eventos dos botões
        btnFiltrar.addActionListener(e -> filtrarMedicamentos());
        
        // Configurar eventos CRUD (apenas para admin)
        if (!modoFuncionario) {
            btnNovo.addActionListener(e -> novoMedicamento());
            btnEditar.addActionListener(e -> editarMedicamento());
            btnExcluir.addActionListener(e -> excluirMedicamento());
            
            // Duplo clique na tabela para editar
            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        editarMedicamento();
                    }
                }
            });
        }
        
        // Configurar atalhos de teclado
        setupKeyboardShortcuts();
    }
    
    private void recarregarConfiguracoes() {
        if (configuracaoPanel != null) {
            configuracaoPanel.recarregarConfiguracoes();
            carregarConfiguracoes();
            atualizarTabela();
            atualizarLegenda();
        }
    }
    
    private void atualizarLegenda() {
        // Buscar o painel de legenda e atualizar
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                if (panel.getBorder() instanceof TitledBorder) {
                    TitledBorder border = (TitledBorder) panel.getBorder();
                    if (border.getTitle().contains("LEGENDA")) {
                        for (Component child : panel.getComponents()) {
                            if (child instanceof JLabel) {
                                JLabel label = (JLabel) child;
                                if (label.getText().contains("Estoque Baixo")) {
                                    label.setText("🟡 Estoque Baixo (< " + estoqueMinimo + ")");
                                    break;
                                }
                            }
                        }
                        break;
                    }
                }
            }
        }
    }
    
    protected JButton criarBotaoPequeno(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return botao;
    }
    
    protected JButton criarBotaoGrande(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Efeito hover
        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                botao.setBackground(cor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                botao.setBackground(cor);
            }
        });
        
        return botao;
    }
    
    protected void aplicarEstilo() {
        txtBusca.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        
        cmbCategoria.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(3, 5, 3, 5)
        ));
        
        cmbOrdenar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(3, 5, 3, 5)
        ));
        
        // Efeito de foco no campo de busca
        txtBusca.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                txtBusca.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
                    BorderFactory.createEmptyBorder(7, 9, 7, 9)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                txtBusca.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
            }
        });
    }
    
    protected void setupKeyboardShortcuts() {
        // Atalho F5 para recarregar dados
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "recarregar");
        getActionMap().put("recarregar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarDados();
                atualizarEstatisticasRapidas();
            }
        });
        
        // Atalhos CRUD (apenas para admin)
        if (!modoFuncionario) {
            // Ctrl+N para novo
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "novo");
            getActionMap().put("novo", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    novoMedicamento();
                }
            });
            
            // Delete para excluir
            table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "excluir");
            table.getActionMap().put("excluir", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    excluirMedicamento();
                }
            });
            
            // Enter para editar
            table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "editar");
            table.getActionMap().put("editar", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    editarMedicamento();
                }
            });
        }
    }
    
    protected void configurarEventos() {
        txtBusca.addActionListener(e -> filtrarMedicamentos());
        cmbCategoria.addActionListener(e -> filtrarMedicamentos());
        cmbOrdenar.addActionListener(e -> ordenarMedicamentos());
    }
    
    protected void carregarDados() {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Medicamento med : repository.listarTodos()) {
            String status = getStatusEstoque(med.getQuantidade());
            
            if (exibirCusto) {
                tableModel.addRow(new Object[]{
                    med.getId(),
                    med.getNome(),
                    med.getFabricante(),
                    med.getPreco(),
                    med.getCusto(),
                    med.getQuantidade(),
                    med.getCategoria(),
                    med.getDataValidade().format(formatter),
                    status
                });
            } else {
                tableModel.addRow(new Object[]{
                    med.getId(),
                    med.getNome(),
                    med.getFabricante(),
                    med.getPreco(),
                    med.getQuantidade(),
                    med.getCategoria(),
                    med.getDataValidade().format(formatter),
                    status
                });
            }
        }
        
        // Ordenar por ID por padrão
        if (sorter != null) {
            sorter.setSortKeys(java.util.Arrays.asList(
                new RowSorter.SortKey(0, SortOrder.ASCENDING)
            ));
        }
    }
    
    protected String getStatusEstoque(int quantidade) {
        if (quantidade == 0) {
            return "ESGOTADO";
        } else if (quantidade <= estoqueMinimo) {
            return "ESTOQUE BAIXO";
        } else {
            return "DISPONÍVEL";
        }
    }
    
    protected void atualizarEstatisticasRapidas() {
        int total = tableModel.getRowCount();
        int estoqueBaixo = 0;
        int esgotados = 0;
        
        for (int i = 0; i < total; i++) {
            int estoque;
            
            if (exibirCusto) {
                estoque = (int) tableModel.getValueAt(i, 5);
            } else {
                estoque = (int) tableModel.getValueAt(i, 4);
            }
            
            if (estoque == 0) {
                esgotados++;
            } else if (estoque <= estoqueMinimo) {
                estoqueBaixo++;
            }
        }
        
        // Atualizar estatísticas rápidas
        lblTotalMed.setText("📊 Total: " + total);
        lblEstoqueBaixo.setText("⚠️ Baixo Estoque: " + estoqueBaixo);
        lblEsgotados.setText("⛔ Esgotados: " + esgotados);
        
        // Notificar se houver estoque baixo e a configuração estiver ativa
        if (notificarEstoque && (estoqueBaixo > 0 || esgotados > 0)) {
            mostrarAlertaEstoque(estoqueBaixo, esgotados);
        }
    }
    
    private void mostrarAlertaEstoque(int estoqueBaixo, int esgotados) {
        StringBuilder mensagem = new StringBuilder();
        
        if (esgotados > 0) {
            mensagem.append("⛔ ").append(esgotados).append(" produto(s) esgotado(s)!\n");
        }
        
        if (estoqueBaixo > 0) {
            mensagem.append("⚠️ ").append(estoqueBaixo).append(" produto(s) com estoque baixo!\n");
            mensagem.append("(Estoque mínimo: ").append(estoqueMinimo).append(" unidades)");
        }
        
        // Apenas mostrar se houver alertas
        if (!mensagem.toString().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                mensagem.toString(),
                "📊 Alerta de Estoque",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    protected void filtrarMedicamentos() {
        String busca = txtBusca.getText().trim().toLowerCase();
        String categoria = (String) cmbCategoria.getSelectedItem();
        
        List<Medicamento> medicamentos = repository.listarTodos();
        tableModel.setRowCount(0);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Medicamento med : medicamentos) {
            boolean passaBusca = busca.isEmpty() ||
                med.getNome().toLowerCase().contains(busca) ||
                med.getFabricante().toLowerCase().contains(busca) ||
                med.getCategoria().toLowerCase().contains(busca);
            
            boolean passaCategoria = "Todas".equals(categoria) ||
                med.getCategoria().equals(categoria);
            
            if (passaBusca && passaCategoria) {
                String status = getStatusEstoque(med.getQuantidade());
                
                if (exibirCusto) {
                    tableModel.addRow(new Object[]{
                        med.getId(),
                        med.getNome(),
                        med.getFabricante(),
                        med.getPreco(),
                        med.getCusto(),
                        med.getQuantidade(),
                        med.getCategoria(),
                        med.getDataValidade().format(formatter),
                        status
                    });
                } else {
                    tableModel.addRow(new Object[]{
                        med.getId(),
                        med.getNome(),
                        med.getFabricante(),
                        med.getPreco(),
                        med.getQuantidade(),
                        med.getCategoria(),
                        med.getDataValidade().format(formatter),
                        status
                    });
                }
            }
        }
        
        ordenarMedicamentos();
        atualizarEstatisticasRapidas();
    }
    
    protected void ordenarMedicamentos() {
        String ordenacao = (String) cmbOrdenar.getSelectedItem();
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) table.getRowSorter();
        
        if (sorter == null) {
            sorter = new TableRowSorter<>(tableModel);
            table.setRowSorter(sorter);
        }
        
        sorter.setSortKeys(null);
        
        int columnIndex = -1;
        SortOrder order = SortOrder.ASCENDING;
        
        switch (ordenacao) {
            case "Nome":
                columnIndex = 1;
                order = SortOrder.ASCENDING;
                break;
            case "Estoque (maior)":
                columnIndex = exibirCusto ? 5 : 4;
                order = SortOrder.DESCENDING;
                break;
            case "Estoque (menor)":
                columnIndex = exibirCusto ? 5 : 4;
                order = SortOrder.ASCENDING;
                break;
            case "Preço (maior)":
                columnIndex = 3;
                order = SortOrder.DESCENDING;
                break;
            case "Preço (menor)":
                columnIndex = 3;
                order = SortOrder.ASCENDING;
                break;
            case "ID":
                columnIndex = 0;
                order = SortOrder.ASCENDING;
                break;
        }
        
        if (columnIndex != -1) {
            sorter.setSortKeys(java.util.List.of(new RowSorter.SortKey(columnIndex, order)));
        }
    }
    
    // ========== MÉTODOS CRUD (APENAS PARA ADMIN) ==========
    
    public void novoMedicamento() {
        if (modoFuncionario) {
            JOptionPane.showMessageDialog(this,
                "Você não tem permissão para criar novos medicamentos!",
                "Permissão Negada",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        MedicamentoDialog dialog = new MedicamentoDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Medicamento novo = dialog.getMedicamento();
            if (novo != null) {
                repository.adicionar(novo);
                carregarDados();
                atualizarEstatisticasRapidas();
                
                JOptionPane.showMessageDialog(this,
                    "Medicamento cadastrado com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    protected void editarMedicamento() {
        if (modoFuncionario) {
            JOptionPane.showMessageDialog(this,
                "Você não tem permissão para editar medicamentos!",
                "Permissão Negada",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Selecione um medicamento para editar!",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        Medicamento medicamento = repository.buscarPorId(id);
        
        if (medicamento != null) {
            MedicamentoDialog dialog = new MedicamentoDialog((Frame) SwingUtilities.getWindowAncestor(this), medicamento);
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                Medicamento atualizado = dialog.getMedicamento();
                if (atualizado != null && repository.atualizar(atualizado)) {
                    carregarDados();
                    atualizarEstatisticasRapidas();
                    
                    JOptionPane.showMessageDialog(this,
                        "Medicamento atualizado com sucesso!",
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
    }
    
    protected void excluirMedicamento() {
        if (modoFuncionario) {
            JOptionPane.showMessageDialog(this,
                "Você não tem permissão para excluir medicamentos!",
                "Permissão Negada",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Selecione um medicamento para excluir!",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        String nome = (String) tableModel.getValueAt(modelRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Confirmar Exclusão</b><br><br>" +
            "Deseja realmente excluir o medicamento:<br>" +
            "<b>\"" + nome + "\"</b>?<br><br>" +
            "Esta ação não pode ser desfeita!</html>",
            "Confirmar Exclusão",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (repository.remover(id)) {
                carregarDados();
                atualizarEstatisticasRapidas();
                
                JOptionPane.showMessageDialog(this,
                    "Medicamento excluído com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Erro ao excluir medicamento!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Método público para atualizar a tabela (chamado pelo MainFrame)
    public void atualizarTabela() {
        filtrarMedicamentos();
    }
    
    // Métodos públicos para acesso
    public JTable getTable() {
        return table;
    }
    
    public java.util.List<Medicamento> getMedicamentos() {
        return repository.listarTodos();
    }
    
    public Medicamento getMedicamentoSelecionado() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }
        
        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return repository.buscarPorId(id);
    }
    
    // Método para ver detalhes do medicamento (modo funcionário)
    public void mostrarDetalhesMedicamento() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Selecione um medicamento para ver os detalhes!",
                "Seleção Necessária",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        
        Medicamento medicamento = repository.buscarPorId(id);
        if (medicamento == null) {
            JOptionPane.showMessageDialog(this,
                "Medicamento não encontrado!",
                "Erro",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String detalhes = gerarDetalhesMedicamento(medicamento);
        
        JTextArea textArea = new JTextArea(detalhes);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this,
            scrollPane,
            "Detalhes do Medicamento - " + medicamento.getNome(),
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private String gerarDetalhesMedicamento(Medicamento med) {
        StringBuilder detalhes = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        detalhes.append("═".repeat(50)).append("\n");
        detalhes.append("💊 DETALHES DO MEDICAMENTO").append("\n");
        detalhes.append("═".repeat(50)).append("\n\n");
        
        detalhes.append("Nome: ").append(med.getNome()).append("\n");
        detalhes.append("Fabricante: ").append(med.getFabricante()).append("\n");
        detalhes.append("Categoria: ").append(med.getCategoria()).append("\n\n");
        
        detalhes.append("📊 ESTOQUE E PREÇOS").append("\n");
        detalhes.append("-".repeat(30)).append("\n");
        detalhes.append("Estoque Atual: ").append(med.getQuantidade()).append(" unidades\n");
        
        // Mostrar custo apenas se a configuração permitir
        if (exibirCusto) {
            double custo = med.getCusto();
            double precoVenda = med.getPreco();
            double lucro = precoVenda - custo;
            double margem = (lucro / custo) * 100;
            
            detalhes.append("Custo de Aquisição: kz ").append(df.format(custo)).append("\n");
            detalhes.append("Preço de Venda: kz ").append(df.format(precoVenda)).append("\n");
            detalhes.append("Lucro por Unidade: kz ").append(df.format(lucro)).append("\n");
            detalhes.append("Margem de Lucro: ").append(df.format(margem)).append("%\n");
        } else {
            detalhes.append("Preço de Venda: kz ").append(df.format(med.getPreco())).append("\n");
        }
        
        // Informações de status
        detalhes.append("\n📈 STATUS DO ESTOQUE").append("\n");
        detalhes.append("-".repeat(30)).append("\n");
        detalhes.append("Status: ").append(getStatusEstoque(med.getQuantidade())).append("\n");
        
        if (med.getQuantidade() <= estoqueMinimo && med.getQuantidade() > 0) {
            detalhes.append("⚠️ ALERTA: Estoque abaixo do mínimo (").append(estoqueMinimo).append(")\n");
        } else if (med.getQuantidade() == 0) {
            detalhes.append("🚨 URGENTE: Produto esgotado!\n");
        }
        
        // Informações adicionais
        if (med.getDescricao() != null && !med.getDescricao().isEmpty()) {
            detalhes.append("\n📝 DESCRIÇÃO").append("\n");
            detalhes.append("-".repeat(30)).append("\n");
            detalhes.append(med.getDescricao()).append("\n");
        }
        
        if (med.getDataValidade() != null) {
            detalhes.append("\n📅 VALIDADE").append("\n");
            detalhes.append("-".repeat(30)).append("\n");
            detalhes.append("Data de Validade: ").append(med.getDataValidade()).append("\n");
        }
        
        return detalhes.toString();
    }
    
    // Renderizador personalizado para colorir linhas baseadas no estoque
    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            // Não aplicar cores se a linha estiver selecionada
            if (isSelected) {
                return c;
            }
            
            try {
                int modelRow = table.convertRowIndexToModel(row);
                int estoqueColumn = exibirCusto ? 5 : 4;
                int estoque = (int) table.getModel().getValueAt(modelRow, estoqueColumn);
                
                // Aplicar cores baseadas no estoque
                if (estoque == 0) {
                    c.setBackground(new Color(255, 230, 230)); // Vermelho claro
                    c.setForeground(new Color(100, 0, 0));
                } else if (estoque <= estoqueMinimo) {
                    c.setBackground(new Color(255, 255, 200)); // Amarelo claro
                    c.setForeground(new Color(100, 80, 0));
                } else {
                    // Alternar cores das linhas
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(240, 240, 240));
                    }
                    c.setForeground(Color.BLACK);
                }
            } catch (Exception e) {
                // Em caso de erro, usar cores padrão
            }
            
            return c;
        }
    }
}