package ifpb.edu.br.main.dao;

public class ErroPersistencia extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ErroPersistencia(String mensagem) {
        super(mensagem);
    }

    public ErroPersistencia(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
