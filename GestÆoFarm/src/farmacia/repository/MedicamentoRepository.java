package farmacia.repository;

import farmacia.model.Medicamento;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MedicamentoRepository {
    private List<Medicamento> medicamentos;
    private int proximoId;
    
    public MedicamentoRepository() {
        this.medicamentos = new ArrayList<>();
        this.proximoId = 1;
        
    }
    
 
     
    // CRUD Operations
    public void adicionar(Medicamento medicamento) {
        medicamento.setId(proximoId++);
        medicamentos.add(medicamento);
    }
    
    public List<Medicamento> listarTodos() {
        return new ArrayList<>(medicamentos);
    }
    
    public Medicamento buscarPorId(int id) {
        for (Medicamento med : medicamentos) {
            if (med.getId() == id) {
                return med;
            }
        }
        return null;
    }
    
    public boolean atualizar(Medicamento medicamentoAtualizado) {
        for (int i = 0; i < medicamentos.size(); i++) {
            if (medicamentos.get(i).getId() == medicamentoAtualizado.getId()) {
                medicamentos.set(i, medicamentoAtualizado);
                return true;
            }
        }
        return false;
    }
    
    public boolean remover(int id) {
        for (int i = 0; i < medicamentos.size(); i++) {
            if (medicamentos.get(i).getId() == id) {
                medicamentos.remove(i);
                return true;
            }
        }
        return false;
    }
    
    // Buscas
    public List<Medicamento> buscarPorNome(String nome) {
        List<Medicamento> resultado = new ArrayList<>();
        String nomeLower = nome.toLowerCase();
        
        for (Medicamento med : medicamentos) {
            if (med.getNome().toLowerCase().contains(nomeLower)) {
                resultado.add(med);
            }
        }
        return resultado;
    }
    
    public List<Medicamento> buscarPorCategoria(String categoria) {
        List<Medicamento> resultado = new ArrayList<>();
        String categoriaLower = categoria.toLowerCase();
        
        for (Medicamento med : medicamentos) {
            if (med.getCategoria().toLowerCase().equals(categoriaLower)) {
                resultado.add(med);
            }
        }
        return resultado;
    }
    
    public List<String> getCategorias() {
        List<String> categorias = new ArrayList<>();
        for (Medicamento med : medicamentos) {
            String categoria = med.getCategoria();
            if (!categorias.contains(categoria)) {
                categorias.add(categoria);
            }
        }
        return categorias;
    }
    
    // Estatísticas
    public int getTotalMedicamentos() {
        return medicamentos.size();
    }
    
    public double getValorTotalEstoque() {
        double total = 0;
        for (Medicamento med : medicamentos) {
            total += med.getPreco() * med.getQuantidade();
        }
        return total;
    }
    
    public int getTotalUnidades() {
        int total = 0;
        for (Medicamento med : medicamentos) {
            total += med.getQuantidade();
        }
        return total;
    }
    
    public List<Medicamento> getMaisVendidos() {
        // Ordenar por total vendido (decrescente)
        List<Medicamento> copia = new ArrayList<>(medicamentos);
        copia.sort((m1, m2) -> Integer.compare(m2.getTotalVendido(), m1.getTotalVendido()));
        
        // Retornar no máximo 10
        return copia.subList(0, Math.min(copia.size(), 10));
    }
    
    public int getEstoqueBaixo() {
        int limite = 10;
        int count = 0;
        for (Medicamento med : medicamentos) {
            if (med.getQuantidade() <= limite) {
                count++;
            }
        }
        return count;
    }
    
    public List<Medicamento> getMedicamentosEstoqueBaixo() {
        int limite = 10;
        List<Medicamento> resultado = new ArrayList<>();
        
        for (Medicamento med : medicamentos) {
            if (med.getQuantidade() <= limite) {
                resultado.add(med);
            }
        }
        return resultado;
    }
    
    public void registrarVenda(int medicamentoId, int quantidade) {
        Medicamento medicamento = buscarPorId(medicamentoId);
        if (medicamento != null) {
            medicamento.adicionarVenda(quantidade);
        }
    }
}