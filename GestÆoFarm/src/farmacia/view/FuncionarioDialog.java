package farmacia.view;

import farmacia.model.Funcionario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class FuncionarioDialog extends JDialog {
    private Funcionario funcionario;
    private boolean salvo = false;
    
    // Componentes
    private JTextField txtNome;
    private JTextField txtBi; 
    private JTextField txtTelefone;
    private JTextField txtEmail;
    private JTextField txtCargo;
    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JPasswordField txtConfirmarSenha;
    private JComboBox<String> cmbNivelAcesso;
    private JCheckBox chkAtivo;
    
    public FuncionarioDialog(Frame parent, String titulo) {
        super(parent, titulo, true);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }
    
    public FuncionarioDialog(Frame parent, String titulo, Funcionario funcionario) {
        this(parent, titulo);
        this.funcionario = funcionario;
        carregarDados();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setPreferredSize(new Dimension(500, 500));
        
        // Painel principal
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int linha = 0;
        
        // Título
        gbc.gridx = 0;
        gbc.gridy = linha++;
        gbc.gridwidth = 2;
        JLabel lblTitulo = new JLabel("Cadastro de Funcionário");
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(52, 152, 219));
        panel.add(lblTitulo, gbc);
        
        gbc.gridwidth = 1;
        
        // Nome
        gbc.gridx = 0;
        gbc.gridy = linha;
        panel.add(criarLabel("Nome *:"), gbc);
        
        gbc.gridx = 1;
        txtNome = criarCampo();
        panel.add(txtNome, gbc);
        
        // BI (Bilhete de Identidade)
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("BI *:"), gbc);
        
        gbc.gridx = 1;
        txtBi = criarCampo(); // Alterado de txtCpf para txtBi
        txtBi.setInputVerifier(new BIVerifier()); // Alterado de CPFVerifier para BIVerifier
        panel.add(txtBi, gbc);
        
        // Telefone
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Telefone:"), gbc);
        
        gbc.gridx = 1;
        txtTelefone = criarCampo();
        txtTelefone.setToolTipText("Exemplo: +244 912 345 678");
        panel.add(txtTelefone, gbc);
        
        // Email
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Email:"), gbc);
        
        gbc.gridx = 1;
        txtEmail = criarCampo();
        panel.add(txtEmail, gbc);
        
        // Cargo
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Cargo *:"), gbc);
        
        gbc.gridx = 1;
        txtCargo = criarCampo();
        panel.add(txtCargo, gbc);
        
        // Usuário
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Usuário *:"), gbc);
        
        gbc.gridx = 1;
        txtUsuario = criarCampo();
        panel.add(txtUsuario, gbc);
        
        // Senha
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Senha *:"), gbc);
        
        gbc.gridx = 1;
        txtSenha = criarCampoSenha();
        panel.add(txtSenha, gbc);
        
        // Confirmar Senha
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Confirmar Senha *:"), gbc);
        
        gbc.gridx = 1;
        txtConfirmarSenha = criarCampoSenha();
        panel.add(txtConfirmarSenha, gbc);
        
        // Botão para mostrar/ocultar senha
        gbc.gridx = 2;
        JButton btnMostrarSenha = new JButton("👁️");
        btnMostrarSenha.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        btnMostrarSenha.setMargin(new Insets(2, 5, 2, 5));
        btnMostrarSenha.addActionListener(e -> alternarVisibilidadeSenha());
        panel.add(btnMostrarSenha, gbc);
        
        // Nível de Acesso
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        panel.add(criarLabel("Nível de Acesso *:"), gbc);
        
        gbc.gridx = 1;
        String[] niveis = {"VENDEDOR", "ADMIN"};
        cmbNivelAcesso = new JComboBox<>(niveis);
        cmbNivelAcesso.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        panel.add(cmbNivelAcesso, gbc);
        
        // Ativo
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 2;
        chkAtivo = new JCheckBox("Funcionário ativo");
        chkAtivo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        chkAtivo.setSelected(true);
        panel.add(chkAtivo, gbc);
        
        // Informação sobre senhas
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 2;
        JLabel lblInfoSenha = new JLabel("⚠️ Para alterar senha do vendedor padrão, use a aba de configurações");
        lblInfoSenha.setFont(new Font("Segoe UI Emoji", Font.ITALIC, 10));
        lblInfoSenha.setForeground(new Color(231, 76, 60));
        panel.add(lblInfoSenha, gbc);
        
        // Painel de botões
        gbc.gridx = 0;
        gbc.gridy = ++linha;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnSalvar = criarBotao(" 💾 Salvar ", new Color(46, 204, 113));
        btnSalvar.addActionListener(e -> salvar());
        
        JButton btnCancelar = criarBotao(" ❌ Cancelar ", new Color(231, 76, 60));
        btnCancelar.addActionListener(e -> cancelar());
        
        buttonPanel.add(btnSalvar);
        buttonPanel.add(btnCancelar);
        panel.add(buttonPanel, gbc);
        
        add(panel, BorderLayout.CENTER);
        
        // Configurar atalhos
        getRootPane().registerKeyboardAction(
            e -> salvar(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        getRootPane().registerKeyboardAction(
            e -> cancelar(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }
    
    private JTextField criarCampo() {
        JTextField campo = new JTextField(20);
        campo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return campo;
    }
    
    private JPasswordField criarCampoSenha() {
        JPasswordField campo = new JPasswordField(20);
        campo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        campo.setEchoChar('•');
        return campo;
    }
    
    private JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        return label;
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
    
    private void alternarVisibilidadeSenha() {
        if (txtSenha.getEchoChar() == '•') {
            txtSenha.setEchoChar((char) 0);
            txtConfirmarSenha.setEchoChar((char) 0);
        } else {
            txtSenha.setEchoChar('•');
            txtConfirmarSenha.setEchoChar('•');
        }
    }
    
    private void carregarDados() {
        if (funcionario != null) {
            txtNome.setText(funcionario.getNome());
            txtBi.setText(funcionario.getCpf()); // Note: mantido getCpf() por compatibilidade com modelo
            txtTelefone.setText(funcionario.getTelefone());
            txtEmail.setText(funcionario.getEmail());
            txtCargo.setText(funcionario.getCargo());
            txtUsuario.setText(funcionario.getUsuario());
            
            // Para edição, não carregar senha por segurança
            txtSenha.setText("");
            txtConfirmarSenha.setText("");
            
            // Selecionar nível de acesso
            String nivel = funcionario.getNivelAcesso().toUpperCase();
            if (nivel.equals("ADMIN") || nivel.equals("ADMINISTRADOR")) {
                cmbNivelAcesso.setSelectedItem("ADMIN");
            } else {
                cmbNivelAcesso.setSelectedItem("VENDEDOR");
            }
            
            chkAtivo.setSelected(funcionario.isAtivo());
            
            // Se for o vendedor padrão, desabilitar edição de usuário
            if (funcionario.getUsuario().equals("vendedor")) {
                txtUsuario.setEnabled(false);
                txtUsuario.setToolTipText("Usuário do vendedor padrão não pode ser alterado");
            }
        }
    }
    
    private void salvar() {
        // Validar campos obrigatórios
        if (txtNome.getText().trim().isEmpty()) {
            mostrarErro("Nome é obrigatório!", txtNome);
            return;
        }
        
        if (txtBi.getText().trim().isEmpty()) {
            mostrarErro("BI é obrigatório!", txtBi);
            return;
        }
        
        if (txtCargo.getText().trim().isEmpty()) {
            mostrarErro("Cargo é obrigatório!", txtCargo);
            return;
        }
        
        if (txtUsuario.getText().trim().isEmpty()) {
            mostrarErro("Usuário é obrigatório!", txtUsuario);
            return;
        }
        
        // Validar senha (apenas se for novo funcionário ou se senha foi alterada)
        char[] senhaChars = txtSenha.getPassword();
        char[] confirmarChars = txtConfirmarSenha.getPassword();
        
        // Se for edição e os campos de senha estiverem vazios, manter senha atual
        boolean senhaAlterada = senhaChars.length > 0 || confirmarChars.length > 0;
        
        if (funcionario == null || senhaAlterada) {
            if (senhaChars.length == 0) {
                mostrarErro("Senha é obrigatória!", txtSenha);
                return;
            }
            
            if (confirmarChars.length == 0) {
                mostrarErro("Confirmar senha é obrigatório!", txtConfirmarSenha);
                return;
            }
            
            String senha = new String(senhaChars);
            String confirmarSenha = new String(confirmarChars);
            
            if (!senha.equals(confirmarSenha)) {
                JOptionPane.showMessageDialog(this, 
                    "⚠️ As senhas não coincidem!",
                    "Validação", 
                    JOptionPane.ERROR_MESSAGE);
                txtSenha.requestFocus();
                return;
            }
            
            if (senha.length() < 4) {
                JOptionPane.showMessageDialog(this,
                    "⚠️ A senha deve ter pelo menos 4 caracteres!",
                    "Senha Inválida",
                    JOptionPane.WARNING_MESSAGE);
                txtSenha.requestFocus();
                return;
            }
        }
        
        // Validar nível de acesso (apenas permitir VENDEDOR para novos funcionários)
        String nivelAcesso = (String) cmbNivelAcesso.getSelectedItem();
        if (funcionario == null && nivelAcesso.equals("ADMIN")) {
            int confirmacao = JOptionPane.showConfirmDialog(this,
                "⚠️ ATENÇÃO: Criar um novo administrador pode dar acesso total ao sistema.\n" +
                "Tem certeza que deseja criar um funcionário com nível ADMIN?",
                "Confirmar Nível de Acesso",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirmacao != JOptionPane.YES_OPTION) {
                cmbNivelAcesso.setSelectedItem("VENDEDOR");
                return;
            }
        }
        
        if (funcionario == null) {
            funcionario = new Funcionario();
        }
        
        funcionario.setNome(txtNome.getText().trim());
        funcionario.setCpf(txtBi.getText().trim()); // Note: mantido setCpf() por compatibilidade com modelo
        funcionario.setTelefone(txtTelefone.getText().trim());
        funcionario.setEmail(txtEmail.getText().trim());
        funcionario.setCargo(txtCargo.getText().trim());
        funcionario.setUsuario(txtUsuario.getText().trim());
        
        // Atualizar senha apenas se foi alterada
        if (senhaAlterada) {
            funcionario.setSenha(new String(senhaChars));
        }
        
        funcionario.setNivelAcesso(nivelAcesso);
        funcionario.setAtivo(chkAtivo.isSelected());
        
        salvo = true;
        dispose();
    }
    
    private void mostrarErro(String mensagem, JComponent componente) {
        JOptionPane.showMessageDialog(this, mensagem, "Validação", JOptionPane.WARNING_MESSAGE);
        componente.requestFocus();
    }
    
    private void cancelar() {
        salvo = false;
        dispose();
    }
    
    public Funcionario getFuncionario() {
        return funcionario;
    }
    
    public boolean isSalvo() {
        return salvo;
    }
    
    // Método para atualizar a senha de um funcionário existente
    public void atualizarSenhaFuncionario(String novaSenha) {
        if (funcionario != null) {
            funcionario.setSenha(novaSenha);
        }
    }
    
    // Classe interna para validação de BI (Bilhete de Identidade)
    class BIVerifier extends InputVerifier { // Renomeado de CPFVerifier para BIVerifier
        @Override
        public boolean verify(JComponent input) {
            JTextField field = (JTextField) input;
            String bi = field.getText().trim();
            
            if (bi.isEmpty()) return true;
            
            // Remover caracteres não numéricos
            bi = bi.replaceAll("[^0-9]", "");
            
            // Validação para BI angolano (geralmente 9 a 14 dígitos)
            if (bi.length() < 9 || bi.length() > 14) {
                field.setToolTipText("BI deve conter entre 9 e 14 dígitos (formato angolano)");
                field.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                return false;
            }
            
            field.setToolTipText(null);
            field.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
            return true;
        }
    }
}