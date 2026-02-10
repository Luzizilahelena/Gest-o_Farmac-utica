package farmacia.model;

public class Funcionario {
    private int id;
    private String nome;
    private String bi; // Alterado de cpf para bi (Bilhete de Identidade)
    private String telefone;
    private String email;
    private String cargo;
    private String usuario;
    private String senha;
    private String nivelAcesso; // "admin", "vendedor"
    private boolean ativo;
    
    public Funcionario() {
        this.ativo = true;
    }
    
    public Funcionario(int id, String nome, String bi, String telefone, String email, 
                      String cargo, String usuario, String senha, String nivelAcesso) {
        this.id = id;
        this.nome = nome;
        this.bi = bi;
        this.telefone = telefone;
        this.email = email;
        this.cargo = cargo;
        this.usuario = usuario;
        this.senha = senha;
        this.nivelAcesso = nivelAcesso;
        this.ativo = true;
    }
    
    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getBi() { return bi; }
    public void setBi(String bi) { this.bi = bi; }
    
    // Métodos de compatibilidade (manter temporariamente)
    @Deprecated
    public String getCpf() { 
        System.err.println("ATENÇÃO: Método getCpf() está depreciado. Use getBi() em vez disso.");
        return bi; 
    }
    
    @Deprecated
    public void setCpf(String cpf) { 
        System.err.println("ATENÇÃO: Método setCpf() está depreciado. Use setBi() em vez disso.");
        this.bi = cpf; 
    }
    
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    
    public String getNivelAcesso() { return nivelAcesso; }
    public void setNivelAcesso(String nivelAcesso) { this.nivelAcesso = nivelAcesso; }
    
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    
    // Método para formatar o BI no padrão angolano
    public String getBiFormatado() {
        if (bi == null || bi.isEmpty()) {
            return "";
        }
        
        // Remover caracteres não numéricos/alfabéticos
        String biLimpo = bi.replaceAll("[^a-zA-Z0-9]", "");
        
        if (biLimpo.length() < 9) {
            return bi;
        }
        
        // Formatar: XXX.XXX.XXX.XX.XXX
        // Exemplo: 123456789LA001 -> 123.456.789.LA.001
        StringBuilder formatado = new StringBuilder();
        
        // Primeiros 3 dígitos
        formatado.append(biLimpo.substring(0, 3)).append(".");
        
        // Próximos 3 dígitos
        formatado.append(biLimpo.substring(3, 6)).append(".");
        
        // Próximos 3 dígitos
        formatado.append(biLimpo.substring(6, 9));
        
        // Se houver letras (geralmente após os 9 primeiros dígitos)
        if (biLimpo.length() > 9) {
            formatado.append(".");
            
            // Adicionar letras (máximo 2)
            int letrasInicio = 9;
            int letrasFim = Math.min(biLimpo.length(), 11);
            String letras = biLimpo.substring(letrasInicio, letrasFim);
            formatado.append(letras.toUpperCase());
            
            // Se houver mais dígitos após as letras
            if (biLimpo.length() > 11) {
                formatado.append(".");
                formatado.append(biLimpo.substring(11));
            }
        }
        
        return formatado.toString();
    }
    
    // Método para validar o formato do BI angolano
    public boolean isBiValido() {
        if (bi == null || bi.isEmpty()) {
            return false;
        }
        
        String biLimpo = bi.replaceAll("[^a-zA-Z0-9]", "");
        
        // Mínimo: 9 dígitos (formato antigo)
        // Máximo: 14 caracteres (9 dígitos + 2 letras + 3 dígitos)
        if (biLimpo.length() < 9 || biLimpo.length() > 14) {
            return false;
        }
        
        // Primeiros 9 caracteres devem ser dígitos
        String primeiros9 = biLimpo.substring(0, Math.min(biLimpo.length(), 9));
        if (!primeiros9.matches("\\d{9}")) {
            return false;
        }
        
        // Se houver mais caracteres, os próximos 2 podem ser letras
        if (biLimpo.length() > 9) {
            String letras = biLimpo.substring(9, Math.min(biLimpo.length(), 11));
            if (!letras.matches("[A-Za-z]{0,2}")) {
                return false;
            }
        }
        
        // Se houver ainda mais, devem ser dígitos
        if (biLimpo.length() > 11) {
            String digitosFinais = biLimpo.substring(11);
            if (!digitosFinais.matches("\\d{0,3}")) {
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return "Funcionario{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", bi='" + bi + '\'' +
                ", telefone='" + telefone + '\'' +
                ", email='" + email + '\'' +
                ", cargo='" + cargo + '\'' +
                ", usuario='" + usuario + '\'' +
                ", nivelAcesso='" + nivelAcesso + '\'' +
                ", ativo=" + ativo +
                '}';
    }
}