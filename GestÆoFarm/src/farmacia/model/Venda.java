package farmacia.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

public class Venda {
    private int id;
    private LocalDateTime dataHora;
    private String cliente;
    private String cpf;
    private String telefone;
    private String formaPagamento;
    private List<ItemVenda> itens;
    private double valorTotal;
    private double valorRecebido;
    private double troco;
    private boolean clienteRecorrente;
    private String numeroNotaFiscal;
    
    // Construtor
    public Venda() {
        this.dataHora = LocalDateTime.now();
        this.itens = new ArrayList<>();
        this.valorTotal = 0.0;
        this.valorRecebido = 0.0;
        this.troco = 0.0;
        this.clienteRecorrente = false;
        this.numeroNotaFiscal = gerarNumeroNotaFiscal();
    }
    
    // Getters e Setters
    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }
    
    public LocalDateTime getDataHora() { 
        return dataHora; 
    }
    
    public void setDataHora(LocalDateTime dataHora) { 
        this.dataHora = dataHora; 
    }
    
    public String getDataHoraFormatada() {
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }
    
    public String getDataFormatada() {
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
    
    public String getHoraFormatada() {
        return dataHora.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
    
    public String getCliente() { 
        return cliente != null ? cliente : "CONSUMIDOR NÃO IDENTIFICADO"; 
    }
    
    public void setCliente(String cliente) { 
        this.cliente = cliente; 
    }
    
    public String getCpf() { 
        return cpf; 
    }
    
    public void setCpf(String cpf) { 
        this.cpf = cpf; 
    }
    
    public String getCpfFormatado() {
        if (cpf == null || cpf.isEmpty()) {
            return "";
        }
        
        // Remove caracteres não numéricos
        String cpfNumerico = cpf.replaceAll("[^0-9]", "");
        
        if (cpfNumerico.length() == 11) {
            return cpfNumerico.substring(0, 3) + "." + 
                   cpfNumerico.substring(3, 6) + "." + 
                   cpfNumerico.substring(6, 9) + "-" + 
                   cpfNumerico.substring(9);
        }
        
        return cpf;
    }
    
    public String getTelefone() { 
        return telefone; 
    }
    
    public void setTelefone(String telefone) { 
        this.telefone = telefone; 
    }
    
    public String getTelefoneFormatado() {
        if (telefone == null || telefone.isEmpty()) {
            return "";
        }
        
        // Remove caracteres não numéricos
        String telefoneNumerico = telefone.replaceAll("[^0-9]", "");
        
        if (telefoneNumerico.length() == 11) {
            return "(" + telefoneNumerico.substring(0, 2) + ") " +
                   telefoneNumerico.substring(2, 7) + "-" +
                   telefoneNumerico.substring(7);
        } else if (telefoneNumerico.length() == 10) {
            return "(" + telefoneNumerico.substring(0, 2) + ") " +
                   telefoneNumerico.substring(2, 6) + "-" +
                   telefoneNumerico.substring(6);
        }
        
        return telefone;
    }
    
    public String getFormaPagamento() { 
        return formaPagamento; 
    }
    
    public void setFormaPagamento(String formaPagamento) { 
        this.formaPagamento = formaPagamento; 
    }
    
    public List<ItemVenda> getItens() { 
        return new ArrayList<>(itens); 
    }
    
    public void setItens(List<ItemVenda> itens) { 
        this.itens = new ArrayList<>(itens);
        calcularTotal();
    }
    
    public void adicionarItem(ItemVenda item) {
        this.itens.add(item);
        calcularTotal();
    }
    
    public void removerItem(ItemVenda item) {
        this.itens.remove(item);
        calcularTotal();
    }
    
    public void limparItens() {
        this.itens.clear();
        this.valorTotal = 0.0;
    }
    
    public double getValorTotal() { 
        return valorTotal; 
    }
    
    public void setValorTotal(double valorTotal) { 
        this.valorTotal = valorTotal; 
    }
    
    public String getValorTotalFormatado() {
        return String.format("R$ %.2f", valorTotal);
    }
    
    public double getValorRecebido() { 
        return valorRecebido; 
    }
    
    public void setValorRecebido(double valorRecebido) { 
        this.valorRecebido = valorRecebido; 
        calcularTroco();
    }
    
    public String getValorRecebidoFormatado() {
        return String.format("R$ %.2f", valorRecebido);
    }
    
    public double getTroco() { 
        return troco; 
    }
    
    public void setTroco(double troco) { 
        this.troco = troco; 
    }
    
    public String getTrocoFormatado() {
        return String.format("R$ %.2f", troco);
    }
    
    public boolean isClienteRecorrente() { 
        return clienteRecorrente; 
    }
    
    public void setClienteRecorrente(boolean clienteRecorrente) { 
        this.clienteRecorrente = clienteRecorrente; 
    }
    
    public String getNumeroNotaFiscal() { 
        return numeroNotaFiscal; 
    }
    
    public void setNumeroNotaFiscal(String numeroNotaFiscal) { 
        this.numeroNotaFiscal = numeroNotaFiscal; 
    }
    
    public String getStatusPagamento() {
        if ("Dinheiro".equals(formaPagamento)) {
            if (valorRecebido >= valorTotal) {
                return "PAGO";
            } else {
                return "PENDENTE";
            }
        }
        return "PAGO";
    }
    
    // Métodos auxiliares
    private void calcularTotal() {
        this.valorTotal = itens.stream()
            .mapToDouble(ItemVenda::getSubtotal)
            .sum();
    }
    
    private void calcularTroco() {
        if ("Dinheiro".equals(formaPagamento) && valorRecebido >= valorTotal) {
            this.troco = valorRecebido - valorTotal;
        } else {
            this.troco = 0.0;
        }
    }
    
    public int getTotalItens() {
        return itens.stream()
            .mapToInt(ItemVenda::getQuantidade)
            .sum();
    }
    
    public double getSubtotal() {
        return valorTotal;
    }
    
    public boolean isPagamentoDinheiro() {
        return "Dinheiro".equals(formaPagamento);
    }
    
    public boolean isPagamentoCartao() {
        return formaPagamento != null && 
               (formaPagamento.contains("Cartão") || formaPagamento.contains("Cartao"));
    }
    
    public boolean isPagamentoPIX() {
        return "PIX".equalsIgnoreCase(formaPagamento);
    }
    
    public boolean temCpfInformado() {
        return cpf != null && !cpf.trim().isEmpty();
    }
    
    public boolean temTelefoneInformado() {
        return telefone != null && !telefone.trim().isEmpty();
    }
    
    // Método para gerar número de nota fiscal
    private String gerarNumeroNotaFiscal() {
        String timestamp = String.format("%04d%02d%02d", 
            dataHora.getYear(),
            dataHora.getMonthValue(),
            dataHora.getDayOfMonth());
        int random = (int)(Math.random() * 10000);
        return timestamp + String.format("%04d", random);
    }
    
    // Método para gerar resumo da venda
    public String getResumoVenda() {
        return String.format("Venda #%d - %s - %s - %s", 
            id, 
            getCliente(), 
            getDataHoraFormatada(),
            getValorTotalFormatado());
    }
    
    // Método para obter os nomes dos medicamentos como string
    public String getNomesMedicamentos() {
        StringBuilder nomes = new StringBuilder();
        for (ItemVenda item : itens) {
            if (nomes.length() > 0) {
                nomes.append(", ");
            }
            nomes.append(item.getMedicamento().getNome());
        }
        return nomes.toString();
    }
    
    // Método para validar se a venda pode ser finalizada
    public String validarVenda() {
        if (itens.isEmpty()) {
            return "O carrinho está vazio!";
        }
        
        if (cliente == null || cliente.trim().isEmpty()) {
            return "Informe o nome do cliente!";
        }
        
        if (formaPagamento == null || formaPagamento.trim().isEmpty()) {
            return "Selecione a forma de pagamento!";
        }
        
        if (isPagamentoDinheiro() && valorRecebido < valorTotal) {
            return String.format("Valor recebido insuficiente! Falta R$ %.2f", valorTotal - valorRecebido);
        }
        
        // Verificar estoque dos itens
        for (ItemVenda item : itens) {
            Medicamento medicamento = item.getMedicamento();
            if (medicamento.getQuantidade() < item.getQuantidade()) {
                return String.format("Estoque insuficiente para %s! Disponível: %d, Solicitado: %d",
                    medicamento.getNome(), medicamento.getQuantidade(), item.getQuantidade());
            }
        }
        
        return null; // Venda válida
    }
    
    @Override
    public String toString() {
        return String.format("Venda #%d - %s - %s - %s", 
            id, 
            getCliente(), 
            getDataHoraFormatada(),
            getValorTotalFormatado());
    }
    
    // Método para gerar linha do relatório
    public String toCSV() {
        return String.format("%d;%s;%s;%s;%s;%s;%.2f;%s;%b;%s",
            id,
            getDataHoraFormatada(),
            cliente != null ? cliente : "",
            cpf != null ? cpf : "",
            telefone != null ? telefone : "",
            formaPagamento != null ? formaPagamento : "",
            valorTotal,
            numeroNotaFiscal,
            clienteRecorrente,
            getNomesMedicamentos()
        );
    }
    
    // Método estático para criar header do CSV
    public static String getCSVHeader() {
        return "ID;Data/Hora;Cliente;CPF;Telefone;Forma Pagamento;Valor Total;Nº Nota Fiscal;Cliente Recorrente;Medicamentos";
    }
}