package farmacia.view;

import farmacia.model.*;
import farmacia.repository.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.border.TitledBorder;

public class MedicamentoPanelFuncionario extends JPanel {
    private MedicamentoRepository medicamentoRepo;
    private ConfiguracaoPanel configuracaoPanel;
    
    // Componentes
    private JTable tableMedicamentos;
    private DefaultTableModel modelMedicamentos;
    private JTextField txtBusca;
    private JComboBox<String> cmbCategoria;
    private JComboBox<String> cmbOrdenar;
    private JLabel lblTotalMedicamentos;
    private JLabel lblEstoqueBaixo;
    private JLabel lblEsgotados;
    
    // Configurações
    private int estoqueMinimo;
    private boolean notificarEstoque;
    private boolean exibirCusto;
    
    public MedicamentoPanelFuncionario() {
        this(null);
    }
    
    public MedicamentoPanelFuncionario(ConfiguracaoPanel configuracaoPanel) {
        this.configuracaoPanel = configuracaoPanel;
        medicamentoRepo = new MedicamentoRepository();
        
        // Carregar configurações
        carregarConfiguracoes();
        
        initComponents();
        aplicarEstilo();
        configurarEventos();
        carregarMedicamentos();
        atualizarEstatisticas();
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
    
    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        setBackground(new Color(240, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ========== PAINEL SUPERIOR - FILTROS E BUSCA ==========
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            "🔍 CONSULTA DE MEDICAMENTOS",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI Emoji", Font.BOLD, 13),
            new Color(52, 152, 219)
        ));
        
        JPanel filtrosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtrosPanel.setBackground(Color.WHITE);
        
        // Busca
        JLabel lblBusca = new JLabel("Buscar:");
        lblBusca.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        txtBusca = new JTextField(20);
        txtBusca.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtBusca.setToolTipText("Digite nome, fabricante ou princípio ativo");
        
        // Categoria
        JLabel lblCategoria = new JLabel("Categoria:");
        lblCategoria.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        cmbCategoria = new JComboBox<>(new String[]{"Todas", "Analgésico", "Antibiótico", "Antiviral", "Anti-inflamatório", "Antialérgico", "Outros"});
        cmbCategoria.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Ordenar
        JLabel lblOrdenar = new JLabel("Ordenar por:");
        lblOrdenar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        cmbOrdenar = new JComboBox<>(new String[]{"Nome", "Estoque (maior)", "Estoque (menor)", "Preço (maior)", "Preço (menor)"});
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
        if (configuracaoPanel != null) {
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
        
        // ========== PAINEL DE ESTATÍSTICAS ==========
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        statsPanel.setBackground(new Color(245, 245, 245));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        lblTotalMedicamentos = new JLabel("📊 Total: 0");
        lblTotalMedicamentos.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblTotalMedicamentos.setForeground(new Color(52, 152, 219));
        
        lblEstoqueBaixo = new JLabel("⚠️ Baixo Estoque: 0");
        lblEstoqueBaixo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblEstoqueBaixo.setForeground(new Color(241, 196, 15));
        
        lblEsgotados = new JLabel("⛔ Esgotados: 0");
        lblEsgotados.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblEsgotados.setForeground(new Color(231, 76, 60));
        
        statsPanel.add(lblTotalMedicamentos);
        statsPanel.add(lblEstoqueBaixo);
        statsPanel.add(lblEsgotados);
        
        topPanel.add(statsPanel, BorderLayout.SOUTH);
        
        // ========== TABELA DE MEDICAMENTOS ==========
        // Definir colunas baseado na configuração de exibir custo
        String[] colunas = exibirCusto 
            ? new String[]{"ID", "Nome", "Fabricante", "Preço (kz)", "Custo (kz)", "Estoque", "Categoria", "Status"}
            : new String[]{"ID", "Nome", "Fabricante", "Preço (kz)", "Estoque", "Categoria", "Status"};
        
        modelMedicamentos = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Somente leitura para funcionários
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
        
        tableMedicamentos = new JTable(modelMedicamentos);
        tableMedicamentos.setRowHeight(30);
        tableMedicamentos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableMedicamentos.getTableHeader().setBackground(new Color(52, 152, 219));
        tableMedicamentos.getTableHeader().setForeground(Color.WHITE);
        tableMedicamentos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableMedicamentos.setAutoCreateRowSorter(true);
        
        // Configurar renderizadores para cores baseadas no estoque
        tableMedicamentos.setDefaultRenderer(Object.class, new StatusRenderer());
        
        // Configurar largura das colunas
        tableMedicamentos.getColumnModel().getColumn(0).setPreferredWidth(50); // ID
        tableMedicamentos.getColumnModel().getColumn(1).setPreferredWidth(200); // Nome
        tableMedicamentos.getColumnModel().getColumn(2).setPreferredWidth(150); // Fabricante
        tableMedicamentos.getColumnModel().getColumn(3).setPreferredWidth(80); // Preço
        
        if (exibirCusto) {
            tableMedicamentos.getColumnModel().getColumn(4).setPreferredWidth(80); // Custo
            tableMedicamentos.getColumnModel().getColumn(5).setPreferredWidth(70); // Estoque
            tableMedicamentos.getColumnModel().getColumn(6).setPreferredWidth(100); // Categoria
            tableMedicamentos.getColumnModel().getColumn(7).setPreferredWidth(100); // Status
        } else {
            tableMedicamentos.getColumnModel().getColumn(4).setPreferredWidth(70); // Estoque
            tableMedicamentos.getColumnModel().getColumn(5).setPreferredWidth(100); // Categoria
            tableMedicamentos.getColumnModel().getColumn(6).setPreferredWidth(100); // Status
        }
        
        JScrollPane scrollPane = new JScrollPane(tableMedicamentos);
        scrollPane.setBorder(BorderFactory.createTitledBorder("💊 LISTA DE MEDICAMENTOS"));
        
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
        
        // ========== PAINEL INFERIOR ==========
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(legendPanel, BorderLayout.NORTH);
        
        // Painel de informações
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        infoPanel.setBackground(new Color(240, 248, 255));
        
        JLabel lblInfo = new JLabel("ℹ️ Somente consulta - Para cadastrar/editar, entre como administrador");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInfo.setForeground(new Color(100, 100, 100));
        infoPanel.add(lblInfo);
        
        bottomPanel.add(infoPanel, BorderLayout.CENTER);
        
        // ========== LAYOUT PRINCIPAL ==========
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void recarregarConfiguracoes() {
        if (configuracaoPanel != null) {
            // Recarregar configurações do disco
            configuracaoPanel.recarregarConfiguracoes();
            // Recarregar configurações locais
            carregarConfiguracoes();
            // Atualizar tabela com novas configurações
            atualizarTabela();
            // Atualizar legenda
            atualizarLegenda();
        }
    }
    
    private void atualizarLegenda() {
        // Atualizar texto da legenda de estoque baixo
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                if (panel.getBorder() instanceof TitledBorder) {
                    TitledBorder border = (TitledBorder) panel.getBorder();
                    if (border.getTitle().equals("📊 LEGENDA")) {
                        // Encontrar e atualizar o label de estoque baixo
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
    
    private JButton criarBotaoPequeno(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return botao;
    }
    
    private void aplicarEstilo() {
        // Aplicar borda nos campos de busca
        txtBusca.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        
        // Aplicar estilo nos combobox
        cmbCategoria.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(3, 5, 3, 5)
        ));
        
        cmbOrdenar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(3, 5, 3, 5)
        ));
    }
    
    private void configurarEventos() {
        // Busca ao pressionar Enter
        txtBusca.addActionListener(e -> filtrarMedicamentos());
        
        // Filtrar ao mudar categoria ou ordenação
        cmbCategoria.addActionListener(e -> filtrarMedicamentos());
        cmbOrdenar.addActionListener(e -> ordenarMedicamentos());
        
        // Configurar evento no botão de filtro
        for (Component comp : ((JPanel)txtBusca.getParent()).getComponents()) {
            if (comp instanceof JButton && ((JButton)comp).getText().contains("Filtrar")) {
                ((JButton)comp).addActionListener(e -> filtrarMedicamentos());
                break;
            }
        }
        
        // Duplo clique para ver detalhes
        tableMedicamentos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    mostrarDetalhesMedicamento();
                }
            }
        });
        
        // Atalhos de teclado
        tableMedicamentos.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "verDetalhes");
        tableMedicamentos.getActionMap().put("verDetalhes", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarDetalhesMedicamento();
            }
        });
    }
    
    public void carregarMedicamentos() {
        List<Medicamento> medicamentos = medicamentoRepo.listarTodos();
        modelMedicamentos.setRowCount(0);
        
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        for (Medicamento med : medicamentos) {
            adicionarLinhaTabela(med, df);
        }
        
        atualizarEstatisticas();
    }
    
    private void adicionarLinhaTabela(Medicamento med, DecimalFormat df) {
        String status = getStatusEstoque(med.getQuantidade());
        
        if (exibirCusto) {
            modelMedicamentos.addRow(new Object[]{
                med.getId(),
                med.getNome(),
                med.getFabricante(),
                med.getPreco(),
                med.getCusto(),
                med.getQuantidade(),
                med.getCategoria(),
                status
            });
        } else {
            modelMedicamentos.addRow(new Object[]{
                med.getId(),
                med.getNome(),
                med.getFabricante(),
                med.getPreco(),
                med.getQuantidade(),
                med.getCategoria(),
                status
            });
        }
    }
    
    private String getStatusEstoque(int quantidade) {
        if (quantidade == 0) {
            return "ESGOTADO";
        } else if (quantidade <= estoqueMinimo) {
            return "ESTOQUE BAIXO";
        } else {
            return "DISPONÍVEL";
        }
    }
    
    private void filtrarMedicamentos() {
        String busca = txtBusca.getText().trim().toLowerCase();
        String categoria = (String) cmbCategoria.getSelectedItem();
        
        List<Medicamento> medicamentos = medicamentoRepo.listarTodos();
        modelMedicamentos.setRowCount(0);
        
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        for (Medicamento med : medicamentos) {
            boolean passaBusca = busca.isEmpty() ||
                med.getNome().toLowerCase().contains(busca) ||
                med.getFabricante().toLowerCase().contains(busca) ||
                med.getCategoria().toLowerCase().contains(busca);
            
            boolean passaCategoria = "Todas".equals(categoria) ||
                med.getCategoria().equals(categoria);
            
            if (passaBusca && passaCategoria) {
                adicionarLinhaTabela(med, df);
            }
        }
        
        ordenarMedicamentos();
        atualizarEstatisticas();
    }
    
    private void ordenarMedicamentos() {
        String ordenacao = (String) cmbOrdenar.getSelectedItem();
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) tableMedicamentos.getRowSorter();
        
        if (sorter == null) {
            sorter = new TableRowSorter<>(modelMedicamentos);
            tableMedicamentos.setRowSorter(sorter);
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
        }
        
        if (columnIndex != -1) {
            sorter.setSortKeys(java.util.List.of(new RowSorter.SortKey(columnIndex, order)));
        }
    }
    
    private void atualizarEstatisticas() {
        int total = modelMedicamentos.getRowCount();
        int estoqueBaixo = 0;
        int esgotados = 0;
        
        for (int i = 0; i < total; i++) {
            int estoque;
            if (exibirCusto) {
                estoque = (int) modelMedicamentos.getValueAt(i, 5);
            } else {
                estoque = (int) modelMedicamentos.getValueAt(i, 4);
            }
            
            if (estoque == 0) {
                esgotados++;
            } else if (estoque <= estoqueMinimo) {
                estoqueBaixo++;
            }
        }
        
        lblTotalMedicamentos.setText("📊 Total: " + total);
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
    
    private void mostrarDetalhesMedicamento() {
        int selectedRow = tableMedicamentos.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Selecione um medicamento para ver os detalhes!",
                "Seleção Necessária",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = tableMedicamentos.convertRowIndexToModel(selectedRow);
        int id = (int) modelMedicamentos.getValueAt(modelRow, 0);
        
        Medicamento medicamento = medicamentoRepo.buscarPorId(id);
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
            
            // Calcular dias restantes para validade
            long diasRestantes = med.getDiasParaValidade();
            if (diasRestantes > 0) {
                detalhes.append("Dias restantes: ").append(diasRestantes).append("\n");
            } else if (diasRestantes == 0) {
                detalhes.append("⚠️ Vence hoje!\n");
            } else {
                detalhes.append("⛔ Vencido há ").append(-diasRestantes).append(" dias!\n");
            }
        }
        
        detalhes.append("\n═".repeat(25)).append("\n");
        detalhes.append("📋 Informação somente para consulta").append("\n");
        detalhes.append("Para editar, contate o administrador").append("\n");
        
        return detalhes.toString();
    }
    
    // Método público para atualizar a tabela (chamado pelo MainFrameFuncionario)
    public void atualizarTabela() {
        filtrarMedicamentos();
    }
    
    // Método para obter o estoque mínimo configurado
    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }
    
    // Método para verificar se deve notificar estoque baixo
    public boolean deveNotificarEstoqueBaixo() {
        return notificarEstoque;
    }
    
    // Método para verificar se deve exibir custo
    public boolean deveExibirCusto() {
        return exibirCusto;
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
            
            // Obter o índice da coluna de estoque
            int estoqueColumn = exibirCusto ? 5 : 4;
            int estoque;
            
            try {
                estoque = (int) table.getModel().getValueAt(
                    table.convertRowIndexToModel(row), estoqueColumn);
            } catch (Exception e) {
                return c;
            }
            
            // Aplicar cores baseadas no estoque
            if (estoque == 0) {
                c.setBackground(new Color(255, 230, 230)); // Vermelho claro
                c.setForeground(new Color(100, 0, 0));
            } else if (estoque <= estoqueMinimo) {
                c.setBackground(new Color(255, 255, 200)); // Amarelo claro
                c.setForeground(new Color(100, 80, 0));
            } else {
                c.setBackground(Color.WHITE);
                c.setForeground(Color.BLACK);
            }
            
            return c;
        }
    }
}