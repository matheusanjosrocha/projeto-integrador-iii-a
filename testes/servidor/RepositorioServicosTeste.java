package servidor;

import java.io.IOException;
import java.nio.file.Path;

public class RepositorioServicosTeste {
    public static void main(String[] args) throws IOException {
        RepositorioServicos repositorio = new RepositorioServicos(Path.of("dados/servicos.csv"));
        System.out.println(repositorio.listar().size());
        System.out.println(repositorio.listar());
        System.out.println(repositorio.buscar("foto"));
        System.out.println(repositorio.buscar("hospital"));
        System.out.println(repositorio.buscarPorId(2));
        System.out.println(repositorio.buscarPorId(99));
    }
}
