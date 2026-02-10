package farmacia.view;

import farmacia.model.Funcionario;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public class FuncionarioPanel extends JPanel {
    private List<Funcionario> funcionarios;
    private JTable tabela;
    private FuncionarioTableModel tableModel;
    private JTextField txtBusca;
    private JComboBox<String> cmbFiltroStatus;
    private Preferences prefs;
    
    public FuncionarioPanel() {
        prefs = Preferences.userNodeForPackage(FuncionarioPanel.class);
        funcionarios = new ArrayList<>();
        carregarVendedoresPadrao(); // Carrega vendedor padrão das configurações
        initComponents();
        aplicarEstilo();
    }
    
    private void carregarVendedoresPadrao() {
        // Adicionar vendedor padrão das configurações
        String usuarioVendedor = "vendedor";
        String senhaVendedor = prefs.get("senha_vendedor", "vendedor123");
        
        // Verificar se já existe um vendedor padrão na lista
        boolean vendedorExiste = funcionarios.stream()
            .anyMatch(f -> f.getUsuario().equals(usuarioVendedor));
        
        if (!vendedorExiste) {
            Funcionario vendedorPadrao = new Funcionario();
            vendedorPadrao.setId(1);
            vendedorPadrao.setNome("Vendedor Padrão");
            vendedorPadrao.setBi("000000000LA001"); 
            vendedorPadrao.setTelefone("+244 912 345 678");
            vendedorPadrao.setEmail("vendedor@farmacia.ao");
            vendedorPadrao.setCargo("Vendedor");
            vendedorPadrao.setUsuario(usuarioVendedor);
            vendedorPadrao.setSenha(senhaVendedor);
            vendedorPadrao.setNivelAcesso("VENDEDOR");
            vendedorPadrao.setAtivo(true);
            
            funcionarios.add(vendedorPadrao);
        }
    }
    
    // Método para atualizar senha do vendedor quando as configurações mudarem
    public void atualizarSenhaVendedor(String novaSenha) {
        for (Funcionario funcionario : funcionarios) {
            if (funcionario.getNivelAcesso().equalsIgnoreCase("VENDEDOR")) {
                funcionario.setSenha(novaSenha);
                break;
            }
        }
        tableModel.atualizarDados(funcionarios);
    }
    
    // Método para validar login de vendedor
    public boolean validarLoginVendedor(String usuario, String senha) {
        for (Funcionario funcionario : funcionarios) {
            if (funcionario.isAtivo() && 
                funcionario.getNivelAcesso().equalsIgnoreCase("VENDEDOR") &&
                funcionario.getUsuario().equals(usuario) &&
                funcionario.getSenha().equals(senha)) {
                return true;
            }
        }
        return false;
    }
    
    // Método para validar login de administrador (usando configurações)
    public boolean validarLoginAdmin(String usuario, String senha) {
        String senhaAdmin = prefs.get("senha_admin", "admin123");
        return usuario.equals("admin") && senha.equals(senhaAdmin);
    }
    
    // Método para obter vendedores ativos
    public List<Funcionario> getVendedoresAtivos() {
        List<Funcionario> vendedoresAtivos = new ArrayList<>();
        for (Funcionario funcionario : funcionarios) {
            if (funcionario.isAtivo() && 
                funcionario.getNivelAcesso().equalsIgnoreCase("VENDEDOR")) {
                vendedoresAtivos.add(funcionario);
            }
        }
        return vendedoresAtivos;
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(250, 250, 255));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Painel de busca
        JPanel panelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelBusca.setBackground(new Color(250, 250, 255));
        
        JLabel lblBusca = new JLabel("Pesquisar:");
        lblBusca.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        panelBusca.add(lblBusca);
        
        txtBusca = new JTextField(20);
        txtBusca.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        txtBusca.addActionListener(e -> filtrarFuncionarios());
        panelBusca.add(txtBusca);
        
        JButton btnBuscar = criarBotao(" 🔍 Pesquisar", new Color(52, 152, 219));
        btnBuscar.addActionListener(e -> filtrarFuncionarios());
        panelBusca.add(btnBuscar);
        
        JButton btnLimpar = criarBotao(" 🧹 Limpar", new Color(149, 165, 166));
        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            cmbFiltroStatus.setSelectedIndex(0);
            tableModel.atualizarDados(funcionarios);
        });
        panelBusca.add(btnLimpar);
        
        panelBusca.add(Box.createHorizontalStrut(50));
        
        JLabel lblFiltro = new JLabel("Estado:");
        lblFiltro.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        panelBusca.add(lblFiltro);
        
        String[] status = {"Todos", "Activos", "Inactivos"};
        cmbFiltroStatus = new JComboBox<>(status);
        cmbFiltroStatus.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        cmbFiltroStatus.addActionListener(e -> filtrarFuncionarios());
        panelBusca.add(cmbFiltroStatus);
        
        // Painel de botões
        JPanel panelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBotoes.setBackground(new Color(250, 250, 255));
        
        JButton btnNovo = criarBotao(" ➕ Novo Vendedor", new Color(46, 204, 113));
        JButton btnEditar = criarBotao(" ✏️ Editar", new Color(52, 152, 219));
        JButton btnExcluir = criarBotao(" 🗑️ Excluir", new Color(231, 76, 60));
        JButton btnAtivar = criarBotao(" ⚡ Activar/Desactivar", new Color(241, 196, 15));
        
        panelBotoes.add(btnNovo);
        panelBotoes.add(btnEditar);
        panelBotoes.add(btnExcluir);
        panelBotoes.add(btnAtivar);
        
        // Configurar ações dos botões
        btnNovo.addActionListener(e -> novoFuncionario());
        btnEditar.addActionListener(e -> editarFuncionario());
        btnExcluir.addActionListener(e -> excluirFuncionario());
        btnAtivar.addActionListener(e -> alternarStatusFuncionario());
        
        // Tabela
        tableModel = new FuncionarioTableModel();
        tabela = new JTable(tableModel);
        tabela.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        tabela.setRowHeight(25);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(new Color(44, 62, 80));
        tabela.getTableHeader().setForeground(Color.WHITE);
        
        // Centralizar colunas
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // Permitir ordenação
        tabela.setAutoCreateRowSorter(true);
        
        // Adicionar listener para duplo clique
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarFuncionario();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tabela);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        // Painel de estatísticas
        JPanel panelStats = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        panelStats.setBackground(new Color(250, 250, 255));
        panelStats.setBorder(BorderFactory.createTitledBorder("📊 Estatísticas"));
        
        JLabel lblTotal = new JLabel("Total: 0");
        lblTotal.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        panelStats.add(lblTotal);
        
        JLabel lblAtivos = new JLabel("Activos: 0");
        lblAtivos.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblAtivos.setForeground(new Color(46, 204, 113));
        panelStats.add(lblAtivos);
        
        JLabel lblInativos = new JLabel("Inactivos: 0");
        lblInativos.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblInativos.setForeground(new Color(231, 76, 60));
        panelStats.add(lblInativos);
        
        JLabel lblVendedores = new JLabel("Vendedores: 0");
        lblVendedores.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblVendedores.setForeground(new Color(155, 89, 182));
        panelStats.add(lblVendedores);
        
        // Atualizar estatísticas quando a tabela mudar
        tableModel.addTableModelListener(e -> {
            long total = funcionarios.size();
            long ativos = funcionarios.stream().filter(Funcionario::isAtivo).count();
            long inativos = total - ativos;
            long vendedores = funcionarios.stream()
                .filter(f -> f.getNivelAcesso().equalsIgnoreCase("VENDEDOR"))
                .count();
            
            lblTotal.setText("Total: " + total);
            lblAtivos.setText("Activos: " + ativos);
            lblInativos.setText("Inactivos: " + inativos);
            lblVendedores.setText("Vendedores: " + vendedores);
        });
        
        // Layout principal
        add(panelBusca, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Painel inferior com botões e estatísticas
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(new Color(250, 250, 255));
        panelInferior.add(panelBotoes, BorderLayout.NORTH);
        panelInferior.add(panelStats, BorderLayout.SOUTH);
        
        add(panelInferior, BorderLayout.SOUTH);
    }
    
    private JButton criarBotao(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return botao;
    }
    
    private void aplicarEstilo() {
        // Estilo da tabela
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                    isSelected, hasFocus, row, column);
                
                // Alternar cores das linhas
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(240, 240, 240));
                    }
                }
                
                // Destacar funcionários inactivos
                boolean ativo = table.getModel().getValueAt(
                    table.convertRowIndexToModel(row), 8).equals("Sim"); // Coluna "Activo"
                
                if (!ativo) {
                    c.setForeground(Color.GRAY);
                    c.setFont(c.getFont().deriveFont(Font.ITALIC));
                } else {
                    // Colorir por nível de acesso
                    String nivelAcesso = (String) table.getModel().getValueAt(
                        table.convertRowIndexToModel(row), 7); // Coluna "Nível Acesso"
                    
                    if (nivelAcesso.equalsIgnoreCase("ADMIN")) {
                        c.setForeground(new Color(192, 57, 43));
                    } else if (nivelAcesso.equalsIgnoreCase("VENDEDOR")) {
                        c.setForeground(new Color(39, 174, 96));
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                }
                
                return c;
            }
        });
    }
    
    private void filtrarFuncionarios() {
        String busca = txtBusca.getText().toLowerCase();
        String status = (String) cmbFiltroStatus.getSelectedItem();
        
        List<Funcionario> filtrados = new ArrayList<>();
        
        for (Funcionario f : funcionarios) {
            boolean passaBusca = busca.isEmpty() ||
                f.getNome().toLowerCase().contains(busca) ||
                f.getBi().contains(busca) ||
                f.getUsuario().toLowerCase().contains(busca) ||
                f.getCargo().toLowerCase().contains(busca);
            
            boolean passaStatus = status.equals("Todos") ||
                (status.equals("Activos") && f.isAtivo()) ||
                (status.equals("Inactivos") && !f.isAtivo());
            
            if (passaBusca && passaStatus) {
                filtrados.add(f);
            }
        }
        
        tableModel.atualizarDados(filtrados);
    }
    
    void novoFuncionario() {
        // Verificar permissão (apenas admin pode criar novos funcionários)
        if (!temPermissaoAdmin()) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Apenas administradores podem criar novos vendedores!",
                "Permissão Negada",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        FuncionarioDialog dialog = new FuncionarioDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            "Novo Vendedor");
        dialog.setVisible(true);
        
        if (dialog.isSalvo()) {
            Funcionario novo = dialog.getFuncionario();
            
            // Garantir que o nível de acesso seja VENDEDOR
            novo.setNivelAcesso("VENDEDOR");
            
            // Verificar se o usuário já existe
            if (usuarioExiste(novo.getUsuario())) {
                JOptionPane.showMessageDialog(this,
                    "⚠️ Este nome de usuário já está em uso!\n" +
                    "Por favor, escolha outro nome de usuário.",
                    "Usuário Existente",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            novo.setId(funcionarios.size() + 1); // Gerar ID
            funcionarios.add(novo);
            tableModel.atualizarDados(funcionarios);
            JOptionPane.showMessageDialog(this,
                "✅ Vendedor cadastrado com sucesso!",
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private boolean usuarioExiste(String usuario) {
        return funcionarios.stream()
            .anyMatch(f -> f.getUsuario().equalsIgnoreCase(usuario));
    }
    
    private boolean temPermissaoAdmin() {
        // Verificar se o usuário actual tem permissão de administrador
        // Isso pode ser implementado com base na sessão actual do usuário
        // Por enquanto, retornaremos true para testes
        return true;
    }
    
    private void editarFuncionario() {
        int selectedRow = tabela.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Selecione um vendedor para editar!",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = tabela.convertRowIndexToModel(selectedRow);
        Funcionario funcionario = tableModel.getFuncionarioAt(modelRow);
        
        // Verificar se é o vendedor padrão (não pode editar usuário do vendedor padrão)
        if (funcionario.getUsuario().equals("vendedor")) {
            int opcao = JOptionPane.showOptionDialog(this,
                "⚠️ Este é o vendedor padrão do sistema!\n" +
                "Para alterar a senha, use a aba de configurações.\n\n" +
                "Deseja editar apenas as informações pessoais?",
                "Vendedor Padrão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                new String[]{"Editar Informações", "Cancelar"},
                "Cancelar");
            
            if (opcao != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        FuncionarioDialog dialog = new FuncionarioDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            "Editar Vendedor",
            funcionario);
        dialog.setVisible(true);
        
        if (dialog.isSalvo()) {
            Funcionario editado = dialog.getFuncionario();
            
            // Manter o usuário original se for o vendedor padrão
            if (funcionario.getUsuario().equals("vendedor")) {
                editado.setUsuario("vendedor"); // Não permite alterar usuário do vendedor padrão
            }
            
            // Atualizar na lista
            int index = funcionarios.indexOf(funcionario);
            if (index != -1) {
                funcionarios.set(index, editado);
                tableModel.atualizarDados(funcionarios);
                JOptionPane.showMessageDialog(this,
                    "✅ Vendedor actualizado com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void excluirFuncionario() {
        int selectedRow = tabela.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Selecione um vendedor para excluir!",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = tabela.convertRowIndexToModel(selectedRow);
        Funcionario funcionario = tableModel.getFuncionarioAt(modelRow);
        
        // Não permitir excluir o vendedor padrão
        if (funcionario.getUsuario().equals("vendedor")) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Não é possível excluir o vendedor padrão do sistema!",
                "Operação Bloqueada",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "⚠️ Tem certeza que deseja excluir o vendedor:\n" +
            funcionario.getNome() + " (" + funcionario.getBi() + ")?\n\n" +
            "⚠️ Esta ação não pode ser desfeita!",
            "Confirmar Exclusão",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            funcionarios.remove(funcionario);
            tableModel.atualizarDados(funcionarios);
            JOptionPane.showMessageDialog(this,
                "✅ Vendedor excluído com sucesso!",
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void alternarStatusFuncionario() {
        int selectedRow = tabela.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Selecione um vendedor para alterar o estado!",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = tabela.convertRowIndexToModel(selectedRow);
        Funcionario funcionario = tableModel.getFuncionarioAt(modelRow);
        
        // Não permitir desactivar o vendedor padrão
        if (funcionario.getUsuario().equals("vendedor") && funcionario.isAtivo()) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Não é possível desactivar o vendedor padrão do sistema!",
                "Operação Bloqueada",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String acao = funcionario.isAtivo() ? "desactivar" : "activar";
        int confirm = JOptionPane.showConfirmDialog(this,
            "Deseja " + acao + " o vendedor:\n" +
            funcionario.getNome() + " (" + funcionario.getBi() + ")?",
            "Alterar Estado",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            funcionario.setAtivo(!funcionario.isAtivo());
            tableModel.atualizarDados(funcionarios);
            
            String mensagem = funcionario.isAtivo() ? 
                "✅ Vendedor activado com sucesso!" :
                "✅ Vendedor desactivado com sucesso!";
            
            JOptionPane.showMessageDialog(this,
                mensagem,
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // Modelo da tabela
    class FuncionarioTableModel extends AbstractTableModel {
        private List<Funcionario> dados;
        private String[] colunas = {
            "ID", "Nome", "BI", "Telefone", "Email", 
            "Cargo", "Usuário", "Nível Acesso", "Activo"
        };
        
        public FuncionarioTableModel() {
            dados = new ArrayList<>();
        }
        
        public void atualizarDados(List<Funcionario> novosDados) {
            dados = novosDados;
            fireTableDataChanged();
        }
        
        public Funcionario getFuncionarioAt(int rowIndex) {
            return dados.get(rowIndex);
        }
        
        @Override
        public int getRowCount() {
            return dados.size();
        }
        
        @Override
        public int getColumnCount() {
            return colunas.length;
        }
        
        @Override
        public String getColumnName(int column) {
            return colunas[column];
        }
        
        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Funcionario funcionario = dados.get(rowIndex);
            
            switch (columnIndex) {
                case 0: return funcionario.getId();
                case 1: return funcionario.getNome();
                case 2: return formatarBI(funcionario.getBi());
                case 3: return funcionario.getTelefone();
                case 4: return funcionario.getEmail();
                case 5: return funcionario.getCargo();
                case 6: return funcionario.getUsuario();
                case 7: return funcionario.getNivelAcesso().toUpperCase();
                case 8: return funcionario.isAtivo() ? "Sim" : "Não";
                default: return "";
            }
        }
        
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0) return Integer.class;
            if (columnIndex == 8) return String.class;
            return String.class;
        }
        
        private String formatarBI(String bi) {
            if (bi == null || bi.length() < 9) return bi;
            
            // Formatar BI angolano: 123456789LA001 → 123.456.789.LA.001
            String biNumerico = bi.substring(0, Math.min(bi.length(), 9));
            String biLetras = bi.length() > 9 ? bi.substring(9, Math.min(bi.length(), 11)) : "";
            String biFinal = bi.length() > 11 ? bi.substring(11) : "";
            
            StringBuilder formatado = new StringBuilder();
            formatado.append(biNumerico.substring(0, 3))
                     .append(".")
                     .append(biNumerico.substring(3, 6))
                     .append(".")
                     .append(biNumerico.substring(6));
            
            if (!biLetras.isEmpty()) {
                formatado.append(".").append(biLetras);
            }
            
            if (!biFinal.isEmpty()) {
                formatado.append(".").append(biFinal);
            }
            
            return formatado.toString();
        }
    }
    
    // Métodos públicos para integração com o sistema
    public void recarregarSenhas() {
        try {
            prefs.sync(); // Sincroniza as preferências
            String novaSenhaVendedor = prefs.get("senha_vendedor", "vendedor123");
            atualizarSenhaVendedor(novaSenhaVendedor);
        } catch (Exception e) {
            System.err.println("Erro ao recarregar senhas: " + e.getMessage());
        }
    }
    
    public boolean autenticarUsuario(String usuario, String senha) {
        // Primeiro verifica se é administrador
        if (validarLoginAdmin(usuario, senha)) {
            return true;
        }
        
        // Depois verifica se é vendedor
        if (validarLoginVendedor(usuario, senha)) {
            return true;
        }
        
        return false;
    }
    
    public String getNivelAcessoUsuario(String usuario) {
        if (usuario.equals("admin")) {
            return "ADMIN";
        }
        
        for (Funcionario funcionario : funcionarios) {
            if (funcionario.getUsuario().equals(usuario) && funcionario.isAtivo()) {
                return funcionario.getNivelAcesso().toUpperCase();
            }
        }
        
        return null;
    }
    
    // Método para obter informações do vendedor actual
    public Funcionario getVendedorPorUsuario(String usuario) {
        for (Funcionario funcionario : funcionarios) {
            if (funcionario.getUsuario().equals(usuario) && 
                funcionario.getNivelAcesso().equalsIgnoreCase("VENDEDOR")) {
                return funcionario;
            }
        }
        return null;
    }
    
    // Método para actualizar todas as senhas quando as configurações mudarem
    public void atualizarDasConfiguracoes(String senhaAdmin, String senhaVendedor) {
        // Actualizar senha do vendedor padrão
        for (Funcionario funcionario : funcionarios) {
            if (funcionario.getUsuario().equals("vendedor")) {
                funcionario.setSenha(senhaVendedor);
            }
        }
        tableModel.atualizarDados(funcionarios);
        
        // A senha do admin é gerenciada directamente nas preferências
        try {
            prefs.put("senha_admin", senhaAdmin);
            prefs.flush();
        } catch (Exception e) {
            System.err.println("Erro ao actualizar senha do admin: " + e.getMessage());
        }
    }
}