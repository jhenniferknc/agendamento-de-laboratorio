package ifpb.edu.br.main.view;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ModeloTabela<T> extends AbstractTableModel {
    private final String[] colunas;
    private final Function<T, Object[]> conversor;
    private List<T> itens = new ArrayList<>();

    public ModeloTabela(String[] colunas, Function<T, Object[]> conversor) {
        this.colunas = colunas;
        this.conversor = conversor;
    }

    public void setItens(List<T> itens) {
        this.itens = new ArrayList<>(itens);
        fireTableDataChanged();
    }

    public T item(int linha) {
        return itens.get(linha);
    }

    public List<T> itens() {
        return itens;
    }

    @Override
    public int getRowCount() {
        return itens.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        return conversor.apply(itens.get(linha))[coluna];
    }

    public JTable criarTabela(boolean selecaoMultipla) {
        JTable tabela = new JTable(this);
        tabela.setRowHeight(28);
        tabela.setFillsViewportHeight(true);
        tabela.setShowVerticalLines(false);
        tabela.setAutoCreateRowSorter(false);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getTableHeader().setFont(Tema.fonte(Font.BOLD, 12.5f));
        tabela.setSelectionMode(selecaoMultipla ? ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
                : ListSelectionModel.SINGLE_SELECTION);
        return tabela;
    }
}
