package farmacia.model;

public class ItemVenda {
    private Medicamento medicamento;
    private int quantidade;
    
    public ItemVenda() {}
    
    public ItemVenda(Medicamento medicamento, int quantidade) {
        this.medicamento = medicamento;
        this.quantidade = quantidade;
    }
    
    // Getters e Setters
    public Medicamento getMedicamento() {
        return medicamento;
    }
    
    public void setMedicamento(Medicamento medicamento) {
        this.medicamento = medicamento;
    }
    
    public int getQuantidade() {
        return quantidade;
    }
    
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
    
    public double getSubtotal() {
        if (medicamento != null) {
            return medicamento.getPreco() * quantidade;
        }
        return 0.0;
    }
    
    public String getSubtotalFormatado() {
        return String.format("R$ %.2f", getSubtotal());
    }
    
    public String getPrecoUnitarioFormatado() {
        if (medicamento != null) {
            return String.format("R$ %.2f", medicamento.getPreco());
        }
        return "R$ 0,00";
    }
    
    // Método para validar se o item tem estoque suficiente
    public boolean temEstoqueSuficiente() {
        return medicamento != null && medicamento.getQuantidade() >= quantidade;
    }
    
    // Método para reduzir o estoque
    public void reduzirEstoque() {
        if (medicamento != null) {
            int novoEstoque = medicamento.getQuantidade() - quantidade;
            if (novoEstoque >= 0) {
                medicamento.setQuantidade(novoEstoque);
            }
        }
    }
    
    // Método para restaurar o estoque (em caso de cancelamento)
    public void restaurarEstoque() {
        if (medicamento != null) {
            medicamento.setQuantidade(medicamento.getQuantidade() + quantidade);
        }
    }
    
    @Override
    public String toString() {
        return String.format("%s x%d = %s", 
            medicamento != null ? medicamento.getNome() : "Desconhecido",
            quantidade,
            getSubtotalFormatado());
    }
}