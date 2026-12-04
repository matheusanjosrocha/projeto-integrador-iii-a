package servidor;

import modelo.Servico;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RepositorioServicos {
    private final List<Servico> servicos = new ArrayList<>();

    public RepositorioServicos(Path csv) throws IOException {
        for (String linha : Files.readAllLines(csv, StandardCharsets.UTF_8)) {
            if (linha.isBlank() || linha.startsWith("#")) continue;
            String[] c = linha.split(";", 7);

            if (c.length != 7) {
                throw new IOException("Linha invalida no CSV");
            }

            servicos.add(new Servico(Integer.parseInt(c[0].trim()),
                    c[1].trim(), c[2].trim(), c[3].trim(), c[4].trim(), c[5].trim(), c[6].trim()));
        }

    }
    public List<Servico> listar() {
        return List.copyOf(servicos);
    }
    public List<Servico> buscar(String termo) {
        return servicos.stream(). filter(s -> s.contem(termo)).toList();
    }
    public Servico buscarPorId(int id) {
        for (Servico s : servicos) {
            if (s.id() == id) {
                return s;
            }
        }
        return null;
    }
}