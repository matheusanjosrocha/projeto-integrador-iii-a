package servidor;

import java.io.IOException;
import java.nio.file.Path;

public class ProcessadorComandosTeste {
    public static void main(String[] args) throws IOException {

        RepositorioServicos repositorio =
                new RepositorioServicos(Path.of("dados/servicos.csv"));

        ProcessadorComandos processador =
                new ProcessadorComandos(repositorio);

        System.out.println(processador.processar("LISTAR"));
        System.out.println(processador.processar("BUSCAR foto"));
        System.out.println(processador.processar("BUSCAR hospital"));
        System.out.println(processador.processar("BUSCAR"));
        System.out.println(processador.processar("DETALHAR 2"));
        System.out.println(processador.processar("DETALHAR 99"));
        System.out.println(processador.processar("DETALHAR abc"));
        System.out.println(processador.processar("DETALHAR"));
        System.out.println(processador.processar("AJUDA"));
        System.out.println(processador.processar("CADASTRAR"));
    }
}