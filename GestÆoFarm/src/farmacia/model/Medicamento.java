package farmacia.model;

import javax.persistence.*; // Importante: use javax.persistence.*
import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "medicamentos")
public class Medicamento implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Mudado para Integer para suportar IDs nulos

    @Column(nullable = false)
    private String nome;
    
    private String fabricante;
    
    @Column(name = "principio_ativo")
    private String principioAtivo;
    
    private double preco;
    private double custo;
    private int quantidade;
    private String categoria;
    
    @Column(name = "receita_obrigatoria")
    private boolean receitaObrigatoria;
    
    @Column(name = "data_validade")
    private LocalDate dataValidade;
    
    private String lote;
    
    @Column(name = "total_vendido")
    private int totalVendido;
    
    @Column(name = "data_cadastro")
    private LocalDate dataCadastro;
    
    @Column(name = "codigo_barras")
    private String codigoBarras;

    // CONSTRUTOR PADRÃO (Obrigatório para o JPA)
    public Medicamento() {
        this.totalVendido = 0;
        this.dataCadastro = LocalDate.now();
        this.custo = 0.0;
    }
    
    // Construtor básico (para compatibilidade)
    public Medicamento(int id, String nome, String fabricante, String principioAtivo, 
                      double preco, int quantidade, String categoria, 
                      boolean receitaObrigatoria, LocalDate dataValidade, String lote) {
        this.id = id;
        this.nome = nome;
        this.fabricante = fabricante;
        this.principioAtivo = principioAtivo;
        this.preco = preco;
        this.custo = calcularCustoPadrao(preco); // Calcula custo baseado no preço
        this.quantidade = quantidade;
        this.categoria = categoria;
        this.receitaObrigatoria = receitaObrigatoria;
        this.dataValidade = dataValidade;
        this.lote = lote;
        this.totalVendido = 0;
        this.dataCadastro = LocalDate.now();
    }
    
    // Construtor completo com todos os campos
    public Medicamento(int id, String nome, String fabricante, String principioAtivo, 
                      double preco, double custo, int quantidade, String categoria, 
                      boolean receitaObrigatoria, LocalDate dataValidade, String lote,
                      int totalVendido, LocalDate dataCadastro, String codigoBarras) {
        this.id = id;
        this.nome = nome;
        this.fabricante = fabricante;
        this.principioAtivo = principioAtivo;
        this.preco = preco;
        this.custo = custo;
        this.quantidade = quantidade;
        this.categoria = categoria;
        this.receitaObrigatoria = receitaObrigatoria;
        this.dataValidade = dataValidade;
        this.lote = lote;
        this.totalVendido = totalVendido;
        this.dataCadastro = dataCadastro != null ? dataCadastro : LocalDate.now();
        this.codigoBarras = codigoBarras;
    }
    
    // Getters e Setters
    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }
    
    public String getNome() { 
        return nome; 
    }
    
    public void setNome(String nome) { 
        this.nome = nome; 
    }
    
    public String getFabricante() { 
        return fabricante; 
    }
    
    public void setFabricante(String fabricante) { 
        this.fabricante = fabricante; 
    }
    
    public String getPrincipioAtivo() { 
        return principioAtivo; 
    }
    
    public void setPrincipioAtivo(String principioAtivo) { 
        this.principioAtivo = principioAtivo; 
    }
    
    public double getPreco() { 
        return preco; 
    }
    
    public void setPreco(double preco) { 
        this.preco = preco; 
    }
    
    // NOVO GETTER E SETTER PARA CUSTO
    public double getCusto() { 
        return custo; 
    }
    
    public void setCusto(double custo) { 
        this.custo = custo; 
    }
    
    public int getQuantidade() { 
        return quantidade; 
    }
    
    public void setQuantidade(int quantidade) { 
        this.quantidade = quantidade; 
    }
    
    public String getCategoria() { 
        return categoria; 
    }
    
    public void setCategoria(String categoria) { 
        this.categoria = categoria; 
    }
    
    public boolean isReceitaObrigatoria() { 
        return receitaObrigatoria; 
    }
    
    public void setReceitaObrigatoria(boolean receitaObrigatoria) { 
        this.receitaObrigatoria = receitaObrigatoria; 
    }
    
    public LocalDate getDataValidade() { 
        return dataValidade; 
    }
    
    public void setDataValidade(LocalDate dataValidade) { 
        this.dataValidade = dataValidade; 
    }
    
    public String getLote() { 
        return lote; 
    }
    
    public void setLote(String lote) { 
        this.lote = lote; 
    }
    
    public int getTotalVendido() { 
        return totalVendido; 
    }
    
    public void setTotalVendido(int totalVendido) { 
        this.totalVendido = totalVendido; 
    }
    
    // NOVOS GETTERS E SETTERS
    public LocalDate getDataCadastro() { 
        return dataCadastro; 
    }
    
    public void setDataCadastro(LocalDate dataCadastro) { 
        this.dataCadastro = dataCadastro; 
    }
    
    public String getCodigoBarras() { 
        return codigoBarras; 
    }
    
    public void setCodigoBarras(String codigoBarras) { 
        this.codigoBarras = codigoBarras; 
    }
    
    // MÉTODO PARA DESCRIÇÃO/PRINCÍPIO ATIVO
    public void setDescricao(String descricao) {
        this.principioAtivo = descricao;
    }
    
    public String getDescricao() {
        return principioAtivo;
    }
    
    // MÉTODOS DE CÁLCULO E VALIDAÇÃO
    
    /**
     * Calcula o custo padrão baseado no preço de venda e uma margem padrão
     * @param precoVenda Preço de venda do medicamento
     * @return Custo calculado
     */
    private double calcularCustoPadrao(double precoVenda) {
        // Margem padrão de 30% - pode ser configurada externamente
        double margemPadrao = 0.30; // 30%
        return precoVenda / (1 + margemPadrao);
    }
    
    /**
     * Calcula o lucro por unidade
     * @return Lucro (preço - custo)
     */
    public double getLucroUnitario() {
        return preco - custo;
    }
    
    /**
     * Calcula a margem de lucro percentual
     * @return Margem de lucro em percentual
     */
    public double getMargemLucroPercentual() {
        if (custo == 0) return 0;
        return ((preco - custo) / custo) * 100;
    }
    
    /**
     * Calcula o valor total em estoque (custo * quantidade)
     * @return Valor total do estoque
     */
    public double getValorEstoqueCusto() {
        return custo * quantidade;
    }
    
    /**
     * Calcula o valor total em estoque (preço * quantidade)
     * @return Valor total do estoque
     */
    public double getValorEstoquePreco() {
        return preco * quantidade;
    }
    
    /**
     * Calcula o lucro potencial total no estoque
     * @return Lucro potencial total
     */
    public double getLucroPotencialTotal() {
        return getLucroUnitario() * quantidade;
    }
    
    /**
     * Calcula os dias restantes para a validade
     * @return Dias restantes, negativo se vencido
     */
    public long getDiasParaValidade() {
        if (dataValidade == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(LocalDate.now(), dataValidade);
    }
    
    /**
     * Verifica se o medicamento está vencido
     * @return true se vencido, false caso contrário
     */
    public boolean isVencido() {
        if (dataValidade == null) return false;
        return dataValidade.isBefore(LocalDate.now());
    }
    
    /**
     * Verifica se o medicamento está próximo da validade (menos de 30 dias)
     * @return true se próximo da validade
     */
    public boolean isProximoValidade() {
        if (dataValidade == null) return false;
        long diasRestantes = getDiasParaValidade();
        return diasRestantes > 0 && diasRestantes <= 30;
    }
    
    /**
     * Verifica se o medicamento está com estoque baixo
     * @param estoqueMinimo Nível mínimo configurado
     * @return true se estoque abaixo do mínimo
     */
    public boolean isEstoqueBaixo(int estoqueMinimo) {
        return quantidade > 0 && quantidade <= estoqueMinimo;
    }
    
    /**
     * Verifica se o medicamento está esgotado
     * @return true se quantidade = 0
     */
    public boolean isEsgotado() {
        return quantidade == 0;
    }
    
    /**
     * Baixa estoque após uma venda
     * @param quantidadeVendida Quantidade vendida
     * @return true se baixa realizada com sucesso, false se estoque insuficiente
     */
    public boolean baixarEstoque(int quantidadeVendida) {
        if (quantidadeVendida <= 0 || quantidadeVendida > quantidade) {
            return false;
        }
        quantidade -= quantidadeVendida;
        totalVendido += quantidadeVendida;
        return true;
    }
    
    /**
     * Repõe estoque
     * @param quantidadeReposta Quantidade a repor
     */
    public void reporEstoque(int quantidadeReposta) {
        if (quantidadeReposta > 0) {
            quantidade += quantidadeReposta;
        }
    }
    
    /**
     * Atualiza preço com base em nova margem de lucro
     * @param margemLucro Nova margem de lucro (ex: 0.30 para 30%)
     */
    public void atualizarPrecoComMargem(double margemLucro) {
        if (margemLucro >= 0) {
            this.preco = this.custo * (1 + margemLucro);
        }
    }
    
    /**
     * Atualiza custo e recalcula preço mantendo margem atual
     * @param novoCusto Novo custo do medicamento
     */
    public void atualizarCusto(double novoCusto) {
        if (novoCusto >= 0) {
            double margemAtual = getMargemLucroPercentual() / 100;
            this.custo = novoCusto;
            this.preco = novoCusto * (1 + margemAtual);
        }
    }
    
    public void adicionarVenda(int quantidade) {
        if (quantidade > 0) {
            this.totalVendido += quantidade;
        }
    }
    
    @Override
    public String toString() {
        return nome + " (" + fabricante + ") - Estoque: " + quantidade + " - Preço: kz " + preco;
    }
    
    /**
     * Retorna informações detalhadas do medicamento
     */
    public String getInfoDetalhada() {
        StringBuilder info = new StringBuilder();
        info.append("ID: ").append(id).append("\n");
        info.append("Nome: ").append(nome).append("\n");
        info.append("Fabricante: ").append(fabricante).append("\n");
        info.append("Princípio Ativo: ").append(principioAtivo).append("\n");
        info.append("Preço: kz ").append(String.format("%.2f", preco)).append("\n");
        info.append("Custo: kz ").append(String.format("%.2f", custo)).append("\n");
        info.append("Lucro por Unidade: kz ").append(String.format("%.2f", getLucroUnitario())).append("\n");
        info.append("Margem de Lucro: ").append(String.format("%.2f", getMargemLucroPercentual())).append("%\n");
        info.append("Quantidade: ").append(quantidade).append("\n");
        info.append("Valor em Estoque: kz ").append(String.format("%.2f", getValorEstoquePreco())).append("\n");
        info.append("Categoria: ").append(categoria).append("\n");
        info.append("Receita Obrigatória: ").append(receitaObrigatoria ? "Sim" : "Não").append("\n");
        info.append("Data de Validade: ").append(dataValidade).append("\n");
        info.append("Dias para Validade: ").append(getDiasParaValidade()).append("\n");
        info.append("Lote: ").append(lote).append("\n");
        info.append("Total Vendido: ").append(totalVendido).append("\n");
        info.append("Data de Cadastro: ").append(dataCadastro).append("\n");
        
        if (codigoBarras != null && !codigoBarras.isEmpty()) {
            info.append("Código de Barras: ").append(codigoBarras).append("\n");
        }
        
        // Status
        if (isVencido()) {
            info.append("Status: ⛔ VENCIDO\n");
        } else if (isProximoValidade()) {
            info.append("Status: ⚠️ PRÓXIMO DA VALIDADE\n");
        } else if (isEsgotado()) {
            info.append("Status: 🔴 ESGOTADO\n");
        } else if (isEstoqueBaixo(10)) { // 10 é o padrão
            info.append("Status: 🟡 ESTOQUE BAIXO\n");
        } else {
            info.append("Status: 🟢 DISPONÍVEL\n");
        }
        
        return info.toString();
    }
    
    /**
     * Retorna um resumo para exibição em tabelas
     */
    public String[] toTableRow() {
        return new String[] {
            String.valueOf(id),
            nome,
            fabricante,
            String.format("kz %.2f", preco),
            String.format("kz %.2f", custo),
            String.valueOf(quantidade),
            categoria,
            dataValidade != null ? dataValidade.toString() : "N/A",
            getStatusVisual()
        };
    }
    
    /**
     * Retorna o status visual com emoji
     */
    private String getStatusVisual() {
        if (isVencido()) return "⛔ VENCIDO";
        if (isEsgotado()) return "🔴 ESGOTADO";
        if (isEstoqueBaixo(10)) return "🟡 BAIXO";
        if (isProximoValidade()) return "⚠️ PRÓXIMO";
        return "🟢 NORMAL";
    }
    
    /**
     * Valida se os dados do medicamento são válidos
     * @return true se válido, false caso contrário
     */
    public boolean isValid() {
        if (nome == null || nome.trim().isEmpty()) return false;
        if (preco <= 0) return false;
        if (quantidade < 0) return false;
        if (custo < 0) return false;
        if (dataValidade != null && dataValidade.isBefore(LocalDate.now())) {
            return false; // Não aceita medicamentos já vencidos no cadastro
        }
        return true;
    }
    
    /**
     * Cria uma cópia do medicamento
     */
    public Medicamento copy() {
        return new Medicamento(
            id, nome, fabricante, principioAtivo, 
            preco, custo, quantidade, categoria,
            receitaObrigatoria, dataValidade, lote,
            totalVendido, dataCadastro, codigoBarras
        );
    }
}