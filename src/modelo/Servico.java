package modelo;

public record Servico(int id, String categoria, String nome, String documentosExigidos, String prazo,
                      String modeloDocumento, String descricao) {
    public String resumo() {
        return id + " | " + categoria + " | " + nome  ;
    }

    public boolean contem(String termo) {
        String t = termo.toLowerCase();
        return categoria.toLowerCase().contains(t)
                || nome.toLowerCase().contains(t)
                || documentosExigidos.toLowerCase().contains(t)
                || prazo.toLowerCase().contains(t)
                || modeloDocumento.toLowerCase().contains(t)
                || descricao.toLowerCase().contains(t);
    }
}