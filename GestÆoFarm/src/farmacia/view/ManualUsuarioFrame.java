package farmacia.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ManualUsuarioFrame extends JFrame {
    private JTabbedPane tabbedManual;
    
    public ManualUsuarioFrame() {
        initComponents();
        setTitle("Farmácia Plus - Manual do Usuário");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
    }
    
    private void initComponents() {
        // Configurar tabbedPane para o manual
        tabbedManual = new JTabbedPane();
        tabbedManual.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        
        // Adicionar abas do manual
        tabbedManual.addTab("📋 Introdução", criarPainelIntroducao());
        tabbedManual.addTab("💊 Medicamentos", criarPainelMedicamentos());
        tabbedManual.addTab("💰 Vendas", criarPainelVendas());
        tabbedManual.addTab("📊 Relatórios", criarPainelRelatorios());
        tabbedManual.addTab("⚙️ Configurações", criarPainelConfiguracoes());
        tabbedManual.addTab("❓ FAQ", criarPainelFAQ());
        
        // Adicionar botão de fechar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 240, 240));
        
        JButton btnFechar = new JButton("Fechar Manual");
        btnFechar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnFechar.setBackground(new Color(231, 76, 60));
        btnFechar.setForeground(Color.WHITE);
        btnFechar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnFechar.addActionListener(e -> dispose());
        
        buttonPanel.add(btnFechar);
        
        // Layout principal
        setLayout(new BorderLayout());
        add(tabbedManual, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel criarPainelIntroducao() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String texto = """
            <html>
            <div style='font-family: Segoe UI; line-height: 1.6;'>
                <h1 style='color: #3498db; text-align: center;'>📚 Manual do Usuário</h1>
                <h2 style='color: #2c3e50;'>Farmácia Plus v2.0</h2>
                
                <h3>🎯 Objetivo do Sistema</h3>
                <p>O <b>Farmácia Plus</b> é um sistema completo de gestão farmacêutica desenvolvido para:</p>
                <ul>
                    <li>Controle eficiente de medicamentos e estoque</li>
                    <li>Gestão de vendas e atendimento ao cliente</li>
                    <li>Geração de relatórios e estatísticas</li>
                    <li>Automação de processos administrativos</li>
                </ul>
                
                <h3>🏗️ Estrutura do Sistema</h3>
                <p>O sistema é dividido em 4 módulos principais:</p>
                <ol>
                    <li><b>💊 Medicamentos</b> - Cadastro e gestão do estoque</li>
                    <li><b>💰 Vendas</b> - Processamento de vendas e caixa</li>
                    <li><b>📊 Relatórios</b> - Análises e estatísticas</li>
                    <li><b>⚙️ Configurações</b> - Personalização do sistema</li>
                </ol>
                
                <h3>🔐 Segurança e Acesso</h3>
                <p><b>Credenciais padrão:</b></p>
                <ul>
                    <li><b>Usuário:</b> admin</li>
                    <li><b>Senha:</b> admin123</li>
                </ul>
                
                <h3>🆘 Como Usar Este Manual</h3>
                <p>Navegue pelas abas para encontrar informações específicas sobre cada funcionalidade.</p>
                
                <div style='background-color: #f8f9fa; padding: 15px; border-left: 4px solid #3498db; margin-top: 20px;'>
                    <p style='margin: 0;'><b>💡 Dica:</b> Use o atalho <b>F1</b> para abrir este manual rapidamente!</p>
                </div>
            </div>
            </html>
            """;
        
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(label);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel criarPainelMedicamentos() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String texto = """
            <html>
            <div style='font-family: Segoe UI; line-height: 1.6;'>
                <h1 style='color: #3498db; text-align: center;'>💊 Módulo de Medicamentos</h1>
                
                <h2>🎯 Funcionalidades Principais</h2>
                <ul>
                    <li><b>Cadastro completo</b> de medicamentos</li>
                    <li><b>Controle de estoque</b> em tempo real</li>
                    <li><b>Busca avançada</b> por nome, fabricante ou categoria</li>
                    <li><b>Gestão de validade</b> e lote</li>
                    <li><b>Estatísticas</b> de vendas por medicamento</li>
                </ul>
                
                <h2>📝 Como Cadastrar um Novo Medicamento</h2>
                <ol>
                    <li>Clique no botão <b style='color: #27ae60;'>➕ Novo</b></li>
                    <li>Preencha todos os campos obrigatórios (*)</li>
                    <li><b>Nome:</b> Nome comercial do medicamento</li>
                    <li><b>Fabricante:</b> Laboratório farmacêutico</li>
                    <li><b>Preço:</b> Valor de venda (ex: 15.90)</li>
                    <li><b>Quantidade:</b> Unidades em estoque</li>
                    <li><b>Categoria:</b> Tipo do medicamento</li>
                    <li><b>Validade:</b> Data no formato AAAA-MM-DD</li>
                    <li>Clique em <b>Salvar</b> para concluir</li>
                </ol>
                
                <h2>✏️ Como Editar um Medicamento</h2>
                <ol>
                    <li>Selecione o medicamento na tabela</li>
                    <li>Clique no botão <b style='color: #f39c12;'>✏️ Editar</b></li>
                    <li>Faça as alterações necessárias</li>
                    <li>Clique em <b>Salvar</b> para atualizar</li>
                </ol>
                
                <h2>🗑️ Como Excluir um Medicamento</h2>
                <ol>
                    <li>Selecione o medicamento na tabela</li>
                    <li>Clique no botão <b style='color: #e74c3c;'>🗑️ Excluir</b></li>
                    <li>Confirme a exclusão na caixa de diálogo</li>
                </ol>
                
                <h2>🔍 Funcionalidades de Busca</h2>
                <p>Digite no campo de busca para filtrar por:</p>
                <ul>
                    <li><b>Nome</b> do medicamento</li>
                    <li><b>Fabricante</b></li>
                    <li><b>Categoria</b> (Analgésico, Antibiótico, etc.)</li>
                </ul>
                
                <h2>📊 Estatísticas Exibidas</h2>
                <ul>
                    <li><b>Total de Medicamentos:</b> Quantidade cadastrada</li>
                    <li><b>Valor em Estoque:</b> Valor total do estoque</li>
                    <li><b>Unidades:</b> Total de unidades disponíveis</li>
                </ul>
                
                <div style='background-color: #e8f4f8; padding: 15px; border-radius: 5px; margin-top: 20px;'>
                    <h3 style='color: #2980b9; margin-top: 0;'>⚠️ Importante</h3>
                    <ul>
                        <li>Medicamentos com receita obrigatória são marcados com <b>✓</b></li>
                        <li>Medicamentos com estoque baixo (< 10 unidades) aparecem em vermelho</li>
                        <li>A data de validade é verificada automaticamente</li>
                    </ul>
                </div>
            </div>
            </html>
            """;
        
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(label);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel criarPainelVendas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String texto = """
            <html>
            <div style='font-family: Segoe UI; line-height: 1.6;'>
                <h1 style='color: #27ae60; text-align: center;'>💰 Módulo de Vendas</h1>
                
                <h2>🎯 Fluxo de uma Venda</h2>
                <ol>
                    <li><b>Seleção do cliente</b> (opcional)</li>
                    <li><b>Busca e seleção</b> de medicamentos</li>
                    <li><b>Adição ao carrinho</b> com quantidade</li>
                    <li><b>Escolha da forma de pagamento</b></li>
                    <li><b>Finalização</b> e emissão do comprovante</li>
                </ol>
                
                <h2>🛒 Como Adicionar Itens ao Carrinho</h2>
                <ol>
                    <li>Na lista de medicamentos, selecione um produto</li>
                    <li>Clique em <b style='color: #27ae60;'>➕ Adicionar</b></li>
                    <li>Informe a quantidade desejada</li>
                    <li>Ou use <b>duplo clique</b> no medicamento</li>
                </ol>
                
                <h2>👤 Informações do Cliente</h2>
                <p>Preencha os dados do cliente (opcional):</p>
                <ul>
                    <li><b>Nome:</b> Para identificação no comprovante</li>
                    <li><b>CPF:</b> Para controle e relatórios</li>
                </ul>
                
                <h2>💳 Formas de Pagamento</h2>
                <p>Selecione uma das opções disponíveis:</p>
                <ul>
                    <li><b>Dinheiro</b></li>
                    <li><b>Cartão de Crédito</b></li>
                    <li><b>Cartão de Débito</b></li>
                    <li><b>PIX</b></li>
                    <li><b>Convênio</b></li>
                </ul>
                
                <h2>🧾 Finalização da Venda</h2>
                <ol>
                    <li>Verifique os itens do carrinho</li>
                    <li>Confirme o valor total</li>
                    <li>Clique em <b style='color: #27ae60;'>💰 FINALIZAR VENDA</b></li>
                    <li>Sistema emitirá comprovante automático</li>
                    <li>Estoque será atualizado automaticamente</li>
                </ol>
                
                <h2>❌ Cancelamento de Venda</h2>
                <p>Para cancelar uma venda em andamento:</p>
                <ol>
                    <li>Clique em <b style='color: #e74c3c;'>❌ CANCELAR</b></li>
                    <li>Confirme o cancelamento</li>
                    <li>Todos os itens serão removidos do carrinho</li>
                </ol>
                
                <h2>📝 Gerenciamento do Carrinho</h2>
                <ul>
                    <li><b style='color: #e74c3c;'>➖ Remover:</b> Remove item selecionado</li>
                    <li><b style='color: #f39c12;'>🗑️ Limpar:</b> Esvazia todo o carrinho</li>
                    <li><b>Resumo:</b> Mostra quantidade de itens e valor total</li>
                </ul>
                
                <div style='background-color: #e8f6e8; padding: 15px; border-radius: 5px; margin-top: 20px;'>
                    <h3 style='color: #27ae60; margin-top: 0;'>💡 Boas Práticas</h3>
                    <ul>
                        <li>Sempre verifique o estoque antes da venda</li>
                        <li>Registre o CPF do cliente para controle</li>
                        <li>Verifique a validade dos medicamentos vendidos</li>
                        <li>Mantenha backup das vendas realizadas</li>
                    </ul>
                </div>
            </div>
            </html>
            """;
        
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(label);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel criarPainelRelatorios() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String texto = """
            <html>
            <div style='font-family: Segoe UI; line-height: 1.6;'>
                <h1 style='color: #9b59b6; text-align: center;'>📊 Módulo de Relatórios</h1>
                
                <h2>📈 Tipos de Relatórios Disponíveis</h2>
                <ul>
                    <li><b>Vendas por Período</b> - Faturamento diário/semanal/mensal</li>
                    <li><b>Medicamentos Mais Vendidos</b> - Top produtos</li>
                    <li><b>Estoque Baixo</b> - Itens para reposição urgente</li>
                    <li><b>Vendas por Forma de Pagamento</b> - Análise financeira</li>
                    <li><b>Lucro Mensal</b> - Evolução do faturamento</li>
                </ul>
                
                <h2>🔧 Como Gerar um Relatório</h2>
                <ol>
                    <li>Selecione o tipo de relatório desejado</li>
                    <li>Defina o período (data início e fim)</li>
                    <li>Clique em <b style='color: #3498db;'>Gerar Relatório</b></li>
                    <li>Os resultados aparecerão na tabela abaixo</li>
                </ol>
                
                <h2>📥 Exportação de Dados</h2>
                <p>Para exportar relatórios:</p>
                <ol>
                    <li>Gere o relatório desejado</li>
                    <li>Clique em <b style='color: #27ae60;'>📥 Exportar CSV</b></li>
                    <li>Escolha o local para salvar o arquivo</li>
                    <li>O arquivo será salvo em formato CSV (compatível com Excel)</li>
                </ol>
                
                <h2>🖨️ Impressão de Relatórios</h2>
                <ol>
                    <li>Gere o relatório desejado</li>
                    <li>Clique em <b style='color: #f39c12;'>🖨️ Imprimir</b></li>
                    <li>Configure a impressora</li>
                    <li>Imprima o relatório</li>
                </ol>
                
                <h2>📊 Estatísticas em Tempo Real</h2>
                <p>Painel inferior mostra:</p>
                <ul>
                    <li><b>Total de Vendas</b> - Valor acumulado</li>
                    <li><b>Vendas Hoje</b> - Quantidade no dia atual</li>
                    <li><b>Med. Estoque Baixo</b> - Itens críticos</li>
                    <li><b>Clientes Atendidos</b> - Total de clientes únicos</li>
                </ul>
                
                <h2>📅 Filtros Avançados</h2>
                <p>Para relatórios por período:</p>
                <ul>
                    <li>Use o formato <b>dd/mm/aaaa</b> para datas</li>
                    <li>Períodos longos podem gerar muitos dados</li>
                    <li>Exporte para análise detalhada</li>
                </ul>
                
                <div style='background-color: #f3e8ff; padding: 15px; border-radius: 5px; margin-top: 20px;'>
                    <h3 style='color: #9b59b6; margin-top: 0;'>🎯 Dicas de Uso</h3>
                    <ul>
                        <li>Gere relatório de estoque baixo diariamente</li>
                        <li>Analise medicamentos mais vendidos semanalmente</li>
                        <li>Exporte relatórios mensais para backup</li>
                        <li>Use os dados para prever demanda</li>
                    </ul>
                </div>
            </div>
            </html>
            """;
        
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(label);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel criarPainelConfiguracoes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String texto = """
            <html>
            <div style='font-family: Segoe UI; line-height: 1.6;'>
                <h1 style='color: #f39c12; text-align: center;'>⚙️ Módulo de Configurações</h1>
                
                <h2>🏪 Aba Geral</h2>
                <p><b>Configure os dados da sua farmácia:</b></p>
                <ul>
                    <li><b>Nome da Farmácia</b> - Aparece em comprovantes</li>
                    <li><b>CNPJ</b> - Documento da empresa</li>
                    <li><b>Endereço</b> - Localização completa</li>
                    <li><b>Telefone</b> - Contato principal</li>
                    <li><b>Email</b> - E-mail para contato</li>
                    <li><b>Tema</b> - Aparência do sistema</li>
                </ul>
                
                <h2>📦 Aba Estoque</h2>
                <ul>
                    <li><b>Margem de Lucro Padrão</b> - Percentual aplicado</li>
                    <li><b>Notificação de Estoque Baixo</b> - Alertas automáticos</li>
                    <li><b>Limite de Estoque Baixo</b> - Quantidade mínima</li>
                </ul>
                
                <h2>💰 Aba Vendas</h2>
                <ul>
                    <li><b>Impressão Automática</b> - Cupom após venda</li>
                    <li><b>Solicitar CPF</b> - Obrigatoriedade</li>
                    <li><b>Formas de Pagamento</b> - Habilitar/desabilitar</li>
                </ul>
                
                <h2>💾 Aba Backup</h2>
                <p><b>Proteja seus dados importantes:</b></p>
                <ul>
                    <li><b>Backup Automático</b> - Diário em horário programado</li>
                    <li><b>Backup Manual</b> - Faça quando necessário</li>
                    <li><b>Restauração</b> - Recupere dados perdidos</li>
                </ul>
                
                <h2>💾 Como Fazer Backup</h2>
                <ol>
                    <li>Vá para a aba <b>Backup</b></li>
                    <li>Clique em <b style='color: #3498db;'>📂 FAZER BACKUP AGORA</b></li>
                    <li>Escolha o local para salvar</li>
                    <li>Confirme a operação</li>
                </ol>
                
                <h2>🔄 Como Restaurar Dados</h2>
                <ol>
                    <li>Vá para a aba <b>Backup</b></li>
                    <li>Clique em <b style='color: #f39c12;'>🔄 RESTAURAR BACKUP</b></li>
                    <li>Selecione o arquivo de backup</li>
                    <li>Confirme a restauração</li>
                </ol>
                
                <h2>💾 Salvar Configurações</h2>
                <p>Após alterar qualquer configuração:</p>
                <ol>
                    <li>Clique em <b style='color: #27ae60;'>💾 SALVAR CONFIGURAÇÕES</b></li>
                    <li>As alterações serão aplicadas</li>
                    <li>Algumas mudanças exigem reinicialização</li>
                </ol>
                
                <div style='background-color: #fef5e7; padding: 15px; border-radius: 5px; margin-top: 20px;'>
                    <h3 style='color: #f39c12; margin-top: 0;'>⚠️ Recomendações de Segurança</h3>
                    <ul>
                        <li>Faça backup diariamente</li>
                        <li>Armazene backups em local seguro</li>
                        <li>Teste a restauração periodicamente</li>
                        <li>Mantenha o sistema atualizado</li>
                    </ul>
                </div>
            </div>
            </html>
            """;
        
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(label);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel criarPainelFAQ() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String texto = """
            <html>
            <div style='font-family: Segoe UI; line-height: 1.6;'>
                <h1 style='color: #e74c3c; text-align: center;'>❓ Perguntas Frequentes (FAQ)</h1>
                
                <h2>🔐 Acesso e Login</h2>
                
                <h3>❓ Esqueci minha senha, o que fazer?</h3>
                <p><b>Resposta:</b> Use as credenciais padrão:<br>
                <b>Usuário:</b> admin<br>
                <b>Senha:</b> admin123<br>
                Após o login, altere a senha nas configurações.</p>
                
                <h3>❓ Como criar um novo usuário?</h3>
                <p><b>Resposta:</b> No momento, o sistema possui apenas o usuário administrador.
                Novos usuários serão implementados em versões futuras.</p>
                
                <h2>💊 Medicamentos</h2>
                
                <h3>❓ Como cadastrar um medicamento controlado?</h3>
                <p><b>Resposta:</b> Marque a opção <b>"Receita Obrigatória"</b> no formulário de cadastro.
                O sistema registrará que este medicamento necessita de receita médica.</p>
                
                <h3>❓ Medicamento com validade vencida, o que fazer?</h3>
                <p><b>Resposta:</b> Edite o medicamento e altere a quantidade para 0 (zero).
                O sistema automaticamente não mostrará medicamentos sem estoque.</p>
                
                <h2>💰 Vendas</h2>
                
                <h3>❓ Como cancelar uma venda já finalizada?</h3>
                <p><b>Resposta:</b> Vendas finalizadas não podem ser canceladas.
                Para correção, faça uma venda de devolução com valores negativos.</p>
                
                <h3>❓ O sistema não está imprimindo o comprovante, o que fazer?</h3>
                <p><b>Resposta:</b> Verifique:
                1. Se a impressora está ligada e conectada<br>
                2. Se está selecionada como impressora padrão<br>
                3. Nas configurações, desative e reative a impressão automática</p>
                
                <h2>📊 Relatórios</h2>
                
                <h3>❓ Relatório não está mostrando dados, por quê?</h3>
                <p><b>Resposta:</b> Verifique:
                1. Se o período selecionado está correto<br>
                2. Se há dados no período escolhido<br>
                3. Tente atualizar os dados com F5</p>
                
                <h3>❓ Como exportar dados para o Excel?</h3>
                <p><b>Resposta:</b> Use o botão <b>📥 Exportar CSV</b>.
                O arquivo gerado pode ser aberto no Excel normalmente.</p>
                
                <h2>⚙️ Configurações</h2>
                
                <h3>❓ Alterei as configurações mas não surtiram efeito</h3>
                <p><b>Resposta:</b> Algumas configurações exigem reinicialização do sistema.
                Clique em <b>Menu Sistema > Reiniciar Sistema</b>.</p>
                
                <h3>❓ Como restaurar as configurações padrão?</h3>
                <p><b>Resposta:</b> Na aba Configurações, clique em <b>↩️ RESTAURAR PADRÕES</b>.
                Confirme a operação para resetar todas as configurações.</p>
                
                <h2>🔧 Problemas Técnicos</h2>
                
                <h3>❓ Sistema está muito lento, o que fazer?</h3>
                <p><b>Resposta:</b> Tente:
                1. Reiniciar o sistema<br>
                2. Fechar outras aplicações<br>
                3. Limpar o cache do sistema</p>
                
                <h3>❓ Recebo mensagem de erro ao salvar, por quê?</h3>
                <p><b>Resposta:</b> Verifique se todos os campos obrigatórios (*) estão preenchidos.
                Campos como preço e quantidade devem conter apenas números.</p>
                
                <div style='background-color: #fdeaea; padding: 15px; border-radius: 5px; margin-top: 20px;'>
                    <h3 style='color: #e74c3c; margin-top: 0;'>🆘 Ainda com dúvidas?</h3>
                    <p>Entre em contato com nosso suporte técnico:</p>
                    <ul>
                        <li><b>Telefone:</b> (+244) 958384225</li>
                        <li><b>Email:</b> samuelcaloji74@gmail.com</li>
                        <li><b>Horário:</b> Segunda a Sexta, 8h às 18h</li>
                    </ul>
                </div>
            </div>
            </html>
            """;
        
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(label);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
}