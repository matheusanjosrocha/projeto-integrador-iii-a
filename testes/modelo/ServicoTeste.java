package modelo;

public class ServicoTeste {
    public static void main(String[] args) {
        Servico servico = new Servico( 1, "Secretaria",
                "Transferência", "Requerimento e documento com foto",
                "5 dias úteis", "Declaração de transferência",
                "Procedimento escolar");

        System.out.println(servico);
        System.out.println(servico.resumo());

        System.out.println(servico.contem("SECRETARIA"));
        System.out.println(servico.contem("transferência"));
        System.out.println(servico.contem("foto"));
        System.out.println(servico.contem("5 dias"));
        System.out.println(servico.contem("Declaração"));
        System.out.println(servico.contem("escolar"));
        System.out.println(servico.contem("matrícula"));
    }
}
