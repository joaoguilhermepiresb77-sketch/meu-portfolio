package br.com.sgcm.view;

import br.com.sgcm.exception.SgcmException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Tela genérica de CRUD (tabela + formulário + botões).
 * Usa o padrão "Template Method": esta classe cuida do fluxo (listar, salvar, excluir)
 * e as subclasses só dizem COMO preencher/ler o formulário de cada entidade.
 *
 * IMPORTANTE: as subclasses devem chamar montar() no FINAL do próprio construtor.
 */
public abstract class CadastroPanel<T> extends PainelModulo {

    private final String titulo;
    private final JTable tabela = new JTable();
    private final JTextField txtBusca = new JTextField(22);
    private final JButton btnNovo = new JButton("Novo");
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnExcluir = new JButton("Excluir");
    private final JButton btnLimpar = new JButton("Limpar");
    private final JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));

    private DefaultTableModel modelo;
    private List<T> itens = new ArrayList<>();
    private T selecionado;

    protected CadastroPanel(String titulo) {
        this.titulo = titulo;
    }

    // ================= pontos de extensão (cada módulo implementa) =================
    protected abstract String[] colunas();
    protected abstract Object[] linha(T objeto);
    protected abstract List<T> listar(String termo);
    protected abstract JPanel criarFormulario();
    protected abstract void preencherFormulario(T objeto);
    protected abstract void limparFormulario();
    /** Lê o formulário e devolve o objeto (lança ValidacaoException se algo estiver errado). */
    protected abstract T lerFormulario(T selecionado);
    protected abstract void gravar(T objeto);
    protected abstract void remover(T objeto);

    /** Ganchos opcionais. */
    protected void antesDeCarregar() { }
    protected void configurarBotoesExtras(JPanel barra) { }

    // ================= montagem da tela =================
    protected final void montar() {
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 22f));

        JButton btnBuscar = new JButton("Buscar");
        JButton btnTodos = new JButton("Listar todos");
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        busca.add(new JLabel("Buscar:"));
        busca.add(txtBusca);
        busca.add(btnBuscar);
        busca.add(btnTodos);

        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        topo.add(lblTitulo, BorderLayout.NORTH);
        topo.add(busca, BorderLayout.CENTER);

        modelo = new DefaultTableModel(colunas(), 0) {
            @Override public boolean isCellEditable(int linha, int coluna) { return false; }
        };
        tabela.setModel(modelo);
        tabela.setRowHeight(26);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        barraAcoes.add(btnNovo);
        barraAcoes.add(btnSalvar);
        configurarBotoesExtras(barraAcoes);
        barraAcoes.add(btnExcluir);
        barraAcoes.add(btnLimpar);

        JPanel sul = new JPanel(new BorderLayout());
        sul.setBorder(BorderFactory.createTitledBorder("Dados"));
        sul.add(criarFormulario(), BorderLayout.CENTER);
        sul.add(barraAcoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);

        // ----- eventos -----
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int linha = tabela.getSelectedRow();
            if (linha >= 0 && linha < itens.size()) {
                selecionado = itens.get(linha);
                preencherFormulario(selecionado);
                btnExcluir.setEnabled(true);
            }
        });
        btnNovo.addActionListener(e -> limpar());
        btnLimpar.addActionListener(e -> limpar());
        btnSalvar.addActionListener(e -> salvarAcao());
        btnExcluir.addActionListener(e -> excluirAcao());
        btnBuscar.addActionListener(e -> carregar(txtBusca.getText()));
        txtBusca.addActionListener(e -> carregar(txtBusca.getText()));
        btnTodos.addActionListener(e -> { txtBusca.setText(""); carregar(""); });

        btnExcluir.setEnabled(false);
    }

    @Override
    public void aoExibir() {
        try {
            antesDeCarregar();
        } catch (SgcmException e) {
            FormUtil.erro(this, e.getMessage());
        }
        limpar();
        carregar(txtBusca.getText());
    }

    // ================= ações =================
    protected final void limpar() {
        tabela.clearSelection();
        selecionado = null;
        limparFormulario();
        btnExcluir.setEnabled(false);
    }

    /** Limpa o formulário e recarrega a tabela mantendo o texto da busca. */
    protected final void recarregar() {
        limpar();
        carregar(txtBusca.getText());
    }

    private void carregar(String termo) {
        try {
            itens = listar(termo);
            modelo.setRowCount(0);
            for (T item : itens) modelo.addRow(linha(item));
            selecionado = null;
            btnExcluir.setEnabled(false);
        } catch (SgcmException e) {
            FormUtil.erro(this, e.getMessage());
        }
    }

    private void salvarAcao() {
        try {
            T objeto = lerFormulario(selecionado);
            gravar(objeto);
            FormUtil.info(this, "Registro salvo com sucesso!");
            recarregar();
        } catch (SgcmException e) {
            FormUtil.aviso(this, e.getMessage());
        } catch (RuntimeException e) {
            FormUtil.erro(this, "Erro inesperado: " + e.getMessage());
        }
    }

    private void excluirAcao() {
        if (selecionado == null) {
            FormUtil.aviso(this, "Selecione um registro na tabela.");
            return;
        }
        if (!FormUtil.confirmar(this, "Deseja realmente excluir o registro selecionado?")) return;
        try {
            remover(selecionado);
            FormUtil.info(this, "Registro excluído com sucesso!");
            recarregar();
        } catch (SgcmException e) {
            FormUtil.aviso(this, e.getMessage());
        } catch (RuntimeException e) {
            FormUtil.erro(this, "Erro inesperado: " + e.getMessage());
        }
    }

    protected final T getSelecionado() { return selecionado; }
    protected final JButton getBtnExcluir() { return btnExcluir; }
}
