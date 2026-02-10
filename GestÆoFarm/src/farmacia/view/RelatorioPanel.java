package farmacia.view;

import farmacia.model.*;
import farmacia.repository.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RelatorioPanel extends JPanel {
    private MedicamentoRepository medicamentoRepo;
    private VendaRepository vendaRepo;
    
    // Componentes
    private JTable tableRelatorios;
    private DefaultTableModel modelRelatorios;
    private JComboBox<String> cmbTipoRelatorio;
    private JTextField txtDataInicio;
    private JTextField txtDataFim;
    private JLabel lblEstatisticas;
    
    public RelatorioPanel() {
        medicamentoRepo = new MedicamentoRepository();
        vendaRepo = new VendaRepository();
        
        initComponents();
        aplicarEstilo();
        configurarEventos();
        carregarEstatisticas();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Painel superior - Filtros
        JPanel filtroPanel = new JPanel(new GridBagLayout());
        filtroPanel.setBackground(Color.WHITE);
        filtroPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(" FILTROS DO RELATÓRIO"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Tipo de relatório
        gbc.gridx = 0;
        gbc.gridy = 0;
        filtroPanel.add(new JLabel("Tipo de Relatório:"), gbc);
        
        gbc.gridx = 1;
        String[] relatorios = {
            "Vendas por Período",
            "Medicamentos Mais Vendidos",
            "Estoque Baixo",
            "Vendas por Forma de Pagamento",
            "Lucro Mensal"
        };
        cmbTipoRelatorio = new JComboBox<>(relatorios);
        cmbTipoRelatorio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filtroPanel.add(cmbTipoRelatorio, gbc);
        
        // Data início
        gbc.gridx = 2;
        filtroPanel.add(new JLabel("Data Início (dd/mm/aaaa):"), gbc);
        
        gbc.gridx = 3;
        txtDataInicio = criarCampoData();
        txtDataInicio.setText(LocalDate.now().withDayOfMonth(1).format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        filtroPanel.add(txtDataInicio, gbc);
        
        // Data fim
        gbc.gridx = 4;
        filtroPanel.add(new JLabel("Data Fim (dd/mm/aaaa):"), gbc);
        
        gbc.gridx = 5;
        txtDataFim = criarCampoData();
        txtDataFim.setText(LocalDate.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        filtroPanel.add(txtDataFim, gbc);
        
        // Botão gerar
        gbc.gridx = 6;
        JButton btnGerar = criarBotao("Gerar Relatório", new Color(52, 152, 219));
        filtroPanel.add(btnGerar, gbc);
        
        // Painel central - Tabela
        JPanel tabelaPanel = new JPanel(new BorderLayout());
        tabelaPanel.setBackground(Color.WHITE);
        tabelaPanel.setBorder(BorderFactory.createTitledBorder(" RESULTADOS"));
        
        String[] colunas = {"Item", "Quantidade", "Valor", "Percentual", "Detalhes"};
        modelRelatorios = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableRelatorios = new JTable(modelRelatorios);
        tableRelatorios.setRowHeight(25);
        tableRelatorios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableRelatorios.getTableHeader().setBackground(new Color(155, 89, 182));
        tableRelatorios.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(tableRelatorios);
        tabelaPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Painel de botões da tabela
        JPanel botoesTabelaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        botoesTabelaPanel.setBackground(Color.WHITE);
        
        JButton btnExportar = criarBotao("Exportar CSV", new Color(46, 204, 113));
        JButton btnImprimir = criarBotao(" Imprimir", new Color(241, 196, 15));
        
        botoesTabelaPanel.add(btnExportar);
        botoesTabelaPanel.add(btnImprimir);
        
        tabelaPanel.add(botoesTabelaPanel, BorderLayout.SOUTH);
        
        // Painel inferior - Estatísticas
        JPanel statsPanel = new JPanel(new BorderLayout());
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(" ESTATÍSTICAS GERAIS"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        lblEstatisticas = new JLabel();
        lblEstatisticas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statsPanel.add(lblEstatisticas, BorderLayout.CENTER);
        
        // Painel de cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        cardsPanel.setBackground(Color.WHITE);
        
        cardsPanel.add(criarCard("Total Vendas", "kz " + String.format("%.2f", vendaRepo.getTotalVendas()), 
            new Color(52, 152, 219)));
        cardsPanel.add(criarCard("Vendas Hoje", String.valueOf(vendaRepo.getVendasHoje()), 
            new Color(46, 204, 113)));
        cardsPanel.add(criarCard("Med. Estoque Baixo", String.valueOf(medicamentoRepo.getMedicamentosEstoqueBaixo().size()), 
            new Color(231, 76, 60)));
        cardsPanel.add(criarCard("Clientes Atendidos", String.valueOf(vendaRepo.getTotalClientes()), 
            new Color(155, 89, 182)));
        
        statsPanel.add(cardsPanel, BorderLayout.SOUTH);
        
        // Layout principal
        add(filtroPanel, BorderLayout.NORTH);
        add(tabelaPanel, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.SOUTH);
        
        // Configurar eventos
        btnGerar.addActionListener(e -> gerarRelatorio());
        btnExportar.addActionListener(e -> exportarCSV());
        btnImprimir.addActionListener(e -> imprimirRelatorio());
    }
    
    private JTextField criarCampoData() {
        JTextField campo = new JTextField(10);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return campo;
    }
    
    private JButton criarBotao(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 12));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return botao;
    }
    
    private JPanel criarCard(String titulo, String valor, Color cor) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(cor, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTitulo.setForeground(new Color(100, 100, 100));
        
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblValor.setForeground(cor);
        lblValor.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        
        return card;
    }
    
    private void aplicarEstilo() {
        // Estilo dos botões
    }
    
    private void configurarEventos() {
        cmbTipoRelatorio.addActionListener(e -> gerarRelatorio());
    }
    
    private void carregarEstatisticas() {
        StringBuilder stats = new StringBuilder();
        stats.append("<html><div style='font-family: Segoe UI;'>");
        stats.append("<h3> Estatísticas do Sistema</h3>");
        stats.append("<p><b>Total de Medicamentos:</b> ").append(medicamentoRepo.listarTodos().size()).append("</p>");
        stats.append("<p><b>Valor Total em Estoque:</b> kz ").append(String.format("%.2f", medicamentoRepo.getValorTotalEstoque())).append("</p>");
        stats.append("<p><b>Total de Vendas Realizadas:</b> ").append(vendaRepo.getQuantidadeVendas()).append("</p>");
        stats.append("<p><b>Faturamento Total:</b> kz ").append(String.format("%.2f", vendaRepo.getTotalVendas())).append("</p>");
        stats.append("</div></html>");
        
        lblEstatisticas.setText(stats.toString());
    }
    
    private void gerarRelatorio() {
        String tipo = (String) cmbTipoRelatorio.getSelectedItem();
        
        modelRelatorios.setRowCount(0);
        
        try {
            switch (tipo) {
                case "Vendas por Período":
                    gerarRelatorioVendasPeriodo();
                    break;
                case "Medicamentos Mais Vendidos":
                    gerarRelatorioMedicamentosVendidos();
                    break;
                case "Estoque Baixo":
                    gerarRelatorioEstoqueBaixo();
                    break;
                case "Vendas por Forma de Pagamento":
                    gerarRelatorioFormaPagamento();
                    break;
                case "Lucro Mensal":
                    gerarRelatorioLucroMensal();
                    break;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Erro ao gerar relatório: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void gerarRelatorioVendasPeriodo() {
        try {
            LocalDate inicio = LocalDate.parse(txtDataInicio.getText(), 
                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            LocalDate fim = LocalDate.parse(txtDataFim.getText(), 
                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            
            List<Venda> vendas = vendaRepo.getVendasPorPeriodo(inicio, fim);
            
            if (vendas.isEmpty()) {
                modelRelatorios.addRow(new Object[]{
                    "Nenhuma venda encontrada no período",
                    "",
                    "",
                    "",
                    ""
                });
            } else {
                for (Venda venda : vendas) {
                    modelRelatorios.addRow(new Object[]{
                        "Venda #" + venda.getId(),
                        venda.getTotalItens() + " itens",
                        "kz " + String.format("%.2f", venda.getValorTotal()),
                        venda.getFormaPagamento(),
                        venda.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))
                    });
                }
            }
            
        } catch (Exception e) {
            modelRelatorios.addRow(new Object[]{
                "Erro ao processar datas. Verifique o formato!",
                "",
                "",
                "",
                ""
            });
        }
    }
    
    private void gerarRelatorioMedicamentosVendidos() {
        List<Medicamento> medicamentos = medicamentoRepo.listarTodos();
        
        if (medicamentos.isEmpty()) {
            modelRelatorios.addRow(new Object[]{
                "Nenhum medicamento cadastrado",
                "",
                "",
                "",
                ""
            });
        } else {
            // Ordenar por quantidade em estoque (simulação de mais vendidos)
            medicamentos.sort((m1, m2) -> Integer.compare(m2.getQuantidade(), m1.getQuantidade()));
            
            for (Medicamento med : medicamentos) {
                modelRelatorios.addRow(new Object[]{
                    med.getNome(),
                    "Estoque: " + med.getQuantidade(),
                    "kz " + String.format("%.2f", med.getPreco()),
                    med.getCategoria(),
                    "Fornecedor: " + med.getFabricante()
                });
            }
        }
    }
    
    private void gerarRelatorioEstoqueBaixo() {
        List<Medicamento> medicamentos = medicamentoRepo.getMedicamentosEstoqueBaixo();
        
        if (medicamentos.isEmpty()) {
            modelRelatorios.addRow(new Object[]{
                "Nenhum medicamento com estoque baixo",
                "",
                "",
                "Estoque em dia",
                ""
            });
        } else {
            for (Medicamento med : medicamentos) {
                modelRelatorios.addRow(new Object[]{
                    med.getNome(),
                    "Apenas " + med.getQuantidade() + " unidades",
                    "kz " + String.format("%.2f", med.getPreco()),
                    "️ REPOSIÇÃO URGENTE",
                    med.getFabricante()
                });
            }
        }
    }
    
    private void gerarRelatorioFormaPagamento() {
        // Dados de exemplo para demonstração
        String[][] formas = {
            {"Dinheiro", "45 vendas", "kz 2.450,00", "30%"},
            {"Cartão de Crédito", "30 vendas", "kz 3.200,00", "40%"},
            {"Cartão de Débito", "15 vendas", "kz 1.100,00", "15%"},
            {"Transferência express", "10 vendas", "kz 950,00", "12%"}
        };
        
        for (String[] forma : formas) {
            modelRelatorios.addRow(new Object[]{
                forma[0],
                forma[1],
                forma[2],
                forma[3],
                ""
            });
        }
    }
    
    private void gerarRelatorioLucroMensal() {
        // Dados de exemplo para demonstração
        String[][] meses = {
            {"Janeiro", "45 vendas", "kz 8.450,00", "+12%"},
            {"Fevereiro", "38 vendas", "kz 9.200,00", "+9%"},
            {"Março", "52 vendas", "kz 10.150,00", "+10%"},
            {"Abril", "41 vendas", "kz 9.800,00", "-3%"},
            {"Maio", "57 vendas", "kz 11.300,00", "+15%"},
            {"Junho", "49 vendas", "kz 12.500,00", "+11%"}
        };
        
        for (String[] mes : meses) {
            modelRelatorios.addRow(new Object[]{
                mes[0],
                mes[1],
                mes[2],
                mes[3],
                " Crescimento"
            });
        }
    }
    
    private void exportarCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar Relatório CSV");
        fileChooser.setSelectedFile(new java.io.File("relatorio.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(fileChooser.getSelectedFile())) {
                // Escrever cabeçalho
                for (int i = 0; i < modelRelatorios.getColumnCount(); i++) {
                    writer.print(modelRelatorios.getColumnName(i));
                    if (i < modelRelatorios.getColumnCount() - 1) {
                        writer.print(";");
                    }
                }
                writer.println();
                
                // Escrever dados
                for (int row = 0; row < modelRelatorios.getRowCount(); row++) {
                    for (int col = 0; col < modelRelatorios.getColumnCount(); col++) {
                        Object value = modelRelatorios.getValueAt(row, col);
                        writer.print(value != null ? value.toString().replace(";", ",") : "");
                        if (col < modelRelatorios.getColumnCount() - 1) {
                            writer.print(";");
                        }
                    }
                    writer.println();
                }
                
                JOptionPane.showMessageDialog(this,
                    "Relatório exportado com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Erro ao exportar relatório: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void imprimirRelatorio() {
        try {
            tableRelatorios.print();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Erro ao imprimir: " + e.getMessage(),
                "Erro de Impressão",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}