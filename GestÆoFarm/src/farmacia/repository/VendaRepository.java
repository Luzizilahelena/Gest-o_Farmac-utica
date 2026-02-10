package farmacia.repository;

import farmacia.model.Venda;
import farmacia.model.ItemVenda;
import farmacia.model.Medicamento;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class VendaRepository {
    private List<Venda> vendas;
    private int proximoId;
    
    public VendaRepository() {
        this.vendas = new ArrayList<>();
        this.proximoId = 1;
        inicializarDados();
    }
    
    private void inicializarDados() {
        LocalDateTime hoje = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        
        // Criar algumas vendas de exemplo
        for (int i = 1; i <= 15; i++) {
            Venda venda = new Venda();
            venda.setId(proximoId++);
            
            // Datas variadas
            if (i <= 5) {
                venda.setDataHora(hoje.minusHours(i * 2));
            } else if (i <= 10) {
                venda.setDataHora(hoje.minusDays(i-4));
            } else {
                venda.setDataHora(hoje.minusDays(15).plusDays(i-10));
            }
            
            venda.setCliente("Cliente " + i);
            venda.setCpf("123456789" + String.format("%02d", i));
            venda.setTelefone("+244 923 456 " + String.format("%03d", i));
            venda.setClienteRecorrente(i % 3 == 0); // 1/3 são recorrentes
            
            // Formas de pagamento
            String[] formas = {"Dinheiro", "Cartão de Crédito", "Cartão de Débito", "Transferência Bancária"};
            venda.setFormaPagamento(formas[i % formas.length]);
            
            // Valores aleatórios entre 50 e 1000
            double valorBase = 50.0 + (i * 60.0);
            venda.setValorTotal(valorBase);
            
            if (venda.getFormaPagamento().equals("Dinheiro")) {
                venda.setValorRecebido(valorBase + 10.0); // Valor recebido maior
                venda.setTroco(10.0);
            } else {
                venda.setValorRecebido(valorBase);
                venda.setTroco(0.0);
            }
            
            // Gerar número de nota fiscal baseado na data
            String dataStr = venda.getDataHora().format(formatter);
            venda.setNumeroNotaFiscal(dataStr + String.format("%04d", i));
            
            vendas.add(venda);
        }
    }
    
    public void adicionar(Venda venda) {
        venda.setId(proximoId++);
        vendas.add(venda);
    }
    
    public boolean remover(Venda venda) {
        return vendas.remove(venda);
    }
    
    public List<Venda> listarTodos() {
        // Ordenar por data (mais recente primeiro)
        return new ArrayList<>(vendas).stream()
            .sorted((v1, v2) -> v2.getDataHora().compareTo(v1.getDataHora()))
            .collect(Collectors.toList());
    }
    
    public List<Venda> listarPorCliente(String nomeCliente) {
        return vendas.stream()
            .filter(v -> v.getCliente().toLowerCase().contains(nomeCliente.toLowerCase()))
            .sorted((v1, v2) -> v2.getDataHora().compareTo(v1.getDataHora()))
            .collect(Collectors.toList());
    }
    
    public List<Venda> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return vendas.stream()
            .filter(v -> {
                LocalDate dataVenda = v.getDataHora().toLocalDate();
                return !dataVenda.isBefore(inicio) && !dataVenda.isAfter(fim);
            })
            .sorted((v1, v2) -> v2.getDataHora().compareTo(v1.getDataHora()))
            .collect(Collectors.toList());
    }
    
    public List<Venda> listarPorFormaPagamento(String formaPagamento) {
        return vendas.stream()
            .filter(v -> v.getFormaPagamento().equalsIgnoreCase(formaPagamento))
            .sorted((v1, v2) -> v2.getDataHora().compareTo(v1.getDataHora()))
            .collect(Collectors.toList());
    }
    
    public List<Venda> listarVendasRecorrentes() {
        return vendas.stream()
            .filter(Venda::isClienteRecorrente)
            .sorted((v1, v2) -> v2.getDataHora().compareTo(v1.getDataHora()))
            .collect(Collectors.toList());
    }
    
    public double getTotalVendas() {
        return vendas.stream()
            .mapToDouble(Venda::getValorTotal)
            .sum();
    }
    
    public double getTotalVendasPeriodo(LocalDate inicio, LocalDate fim) {
        return vendas.stream()
            .filter(v -> {
                LocalDate dataVenda = v.getDataHora().toLocalDate();
                return !dataVenda.isBefore(inicio) && !dataVenda.isAfter(fim);
            })
            .mapToDouble(Venda::getValorTotal)
            .sum();
    }
    
    public int getQuantidadeVendas() {
        return vendas.size();
    }
    
    public int getVendasHoje() {
        LocalDate hoje = LocalDate.now();
        return (int) vendas.stream()
            .filter(v -> v.getDataHora().toLocalDate().equals(hoje))
            .count();
    }
    
    public double getFaturamentoHoje() {
        LocalDate hoje = LocalDate.now();
        return vendas.stream()
            .filter(v -> v.getDataHora().toLocalDate().equals(hoje))
            .mapToDouble(Venda::getValorTotal)
            .sum();
    }
    
    public double getFaturamentoMensal() {
        LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
        LocalDate hoje = LocalDate.now();
        return vendas.stream()
            .filter(v -> {
                LocalDate dataVenda = v.getDataHora().toLocalDate();
                return !dataVenda.isBefore(inicioMes) && !dataVenda.isAfter(hoje);
            })
            .mapToDouble(Venda::getValorTotal)
            .sum();
    }
    
    // MÉTODO ADICIONADO PARA CORRIGIR O ERRO
    public int getTotalClientes() {
        // Conta clientes únicos baseado no nome
        Set<String> clientesUnicos = new HashSet<>();
        for (Venda venda : vendas) {
            if (venda.getCliente() != null && !venda.getCliente().trim().isEmpty()) {
                clientesUnicos.add(venda.getCliente().toLowerCase().trim());
            }
        }
        return clientesUnicos.size();
    }
    
    // MÉTODO ADICIONADO - Alias para listarPorPeriodo
    public List<Venda> getVendasPorPeriodo(LocalDate inicio, LocalDate fim) {
        return listarPorPeriodo(inicio, fim);
    }
    
    public Map<String, Integer> getVendasPorDiaSemana() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String[] dias = {"Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"};
        
        for (String dia : dias) {
            map.put(dia, 0);
        }
        
        for (Venda venda : vendas) {
            int diaSemana = venda.getDataHora().getDayOfWeek().getValue() - 1; // Segunda = 0
            if (diaSemana >= 0 && diaSemana < dias.length) {
                String dia = dias[diaSemana];
                map.put(dia, map.get(dia) + 1);
            }
        }
        
        return map;
    }
    
    public Map<String, Integer> getVendasPorFormaPagamento() {
        Map<String, Integer> map = new HashMap<>();
        
        for (Venda venda : vendas) {
            String forma = venda.getFormaPagamento();
            map.put(forma, map.getOrDefault(forma, 0) + 1);
        }
        
        return map;
    }
    
    public List<Venda> getTopVendas(int quantidade) {
        return vendas.stream()
            .sorted((v1, v2) -> Double.compare(v2.getValorTotal(), v1.getValorTotal()))
            .limit(quantidade)
            .collect(Collectors.toList());
    }
    
    public List<String> getClientesRecorrentes() {
        return vendas.stream()
            .filter(Venda::isClienteRecorrente)
            .map(Venda::getCliente)
            .distinct()
            .collect(Collectors.toList());
    }
    
    public int getQuantidadeClientesRecorrentes() {
        return (int) vendas.stream()
            .filter(Venda::isClienteRecorrente)
            .map(Venda::getCliente)
            .distinct()
            .count();
    }
    
    public double getMediaValorVenda() {
        if (vendas.isEmpty()) return 0.0;
        return getTotalVendas() / vendas.size();
    }
    
    public Venda buscarPorId(int id) {
        return vendas.stream()
            .filter(v -> v.getId() == id)
            .findFirst()
            .orElse(null);
    }
    
    public Venda buscarPorNotaFiscal(String numeroNotaFiscal) {
        return vendas.stream()
            .filter(v -> v.getNumeroNotaFiscal().equals(numeroNotaFiscal))
            .findFirst()
            .orElse(null);
    }
    
    public boolean atualizar(Venda venda) {
        for (int i = 0; i < vendas.size(); i++) {
            if (vendas.get(i).getId() == venda.getId()) {
                vendas.set(i, venda);
                return true;
            }
        }
        return false;
    }
    
    public List<Venda> getUltimasVendas(int quantidade) {
        return vendas.stream()
            .sorted((v1, v2) -> v2.getDataHora().compareTo(v1.getDataHora()))
            .limit(quantidade)
            .collect(Collectors.toList());
    }
    
    public Map<String, Double> getFaturamentoMensalDetalhado() {
        Map<String, Double> map = new TreeMap<>();
        
        for (Venda venda : vendas) {
            String mesAno = venda.getDataHora().getMonthValue() + "/" + venda.getDataHora().getYear();
            map.put(mesAno, map.getOrDefault(mesAno, 0.0) + venda.getValorTotal());
        }
        
        return map;
    }
    
    // Método para gerar relatório em formato texto
    public String gerarRelatorioVendas(LocalDate inicio, LocalDate fim) {
        List<Venda> vendasPeriodo = listarPorPeriodo(inicio, fim);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        StringBuilder relatorio = new StringBuilder();
        relatorio.append("RELATÓRIO DE VENDAS\n");
        relatorio.append("Período: ").append(inicio.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                 .append(" a ").append(fim.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        relatorio.append("=".repeat(50)).append("\n\n");
        
        double totalPeriodo = 0;
        for (Venda venda : vendasPeriodo) {
            relatorio.append(String.format("%s - %s - kz %s - %s\n",
                venda.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                venda.getCliente(),
                df.format(venda.getValorTotal()),
                venda.getFormaPagamento()));
            totalPeriodo += venda.getValorTotal();
        }
        
        relatorio.append("\n").append("=".repeat(50)).append("\n");
        relatorio.append("Total de Vendas: ").append(vendasPeriodo.size()).append("\n");
        relatorio.append("Faturamento Total: kz ").append(df.format(totalPeriodo)).append("\n");
        relatorio.append("=".repeat(50)).append("\n");
        
        return relatorio.toString();
    }
    
    // Método para exportar vendas como CSV
    public String exportarComoCSV() {
        StringBuilder csv = new StringBuilder();
        csv.append("ID;Data/Hora;Cliente;BI;Telefone;Forma Pagamento;Valor Total;Valor Recebido;Troco;Cliente Recorrente;Nº Nota Fiscal\n");
        
        for (Venda venda : vendas) {
            csv.append(venda.getId()).append(";")
               .append(venda.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append(";")
               .append(venda.getCliente()).append(";")
               .append(venda.getCpf() != null ? venda.getCpf() : "").append(";")
               .append(venda.getTelefone() != null ? venda.getTelefone() : "").append(";")
               .append(venda.getFormaPagamento()).append(";")
               .append(String.format("%.2f", venda.getValorTotal())).append(";")
               .append(String.format("%.2f", venda.getValorRecebido())).append(";")
               .append(String.format("%.2f", venda.getTroco())).append(";")
               .append(venda.isClienteRecorrente() ? "Sim" : "Não").append(";")
               .append(venda.getNumeroNotaFiscal()).append("\n");
        }
        
        return csv.toString();
    }
    
    // Método para estatísticas gerais
    public Map<String, Object> getEstatisticas() {
        Map<String, Object> estatisticas = new HashMap<>();
        
        estatisticas.put("totalVendas", getQuantidadeVendas());
        estatisticas.put("faturamentoTotal", getTotalVendas());
        estatisticas.put("faturamentoMensal", getFaturamentoMensal());
        estatisticas.put("vendasHoje", getVendasHoje());
        estatisticas.put("faturamentoHoje", getFaturamentoHoje());
        estatisticas.put("mediaValorVenda", getMediaValorVenda());
        estatisticas.put("clientesRecorrentes", getQuantidadeClientesRecorrentes());
        estatisticas.put("vendasPorPagamento", getVendasPorFormaPagamento());
        estatisticas.put("topVendas", getTopVendas(5));
        estatisticas.put("totalClientes", getTotalClientes()); // Adicionado
        
        return estatisticas;
    }
}