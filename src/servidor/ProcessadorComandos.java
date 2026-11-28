package servidor;

import modelo.Servico;

import java.util.ArrayList;
import java.util.List;

public class ProcessadorComandos {
    private final RepositorioServicos repositorio;

    public ProcessadorComandos(RepositorioServicos repositorio) {
        this.repositorio = repositorio;
    }

    public List<String> processar(String linha) {
        List<String> resposta = new ArrayList<>();

        String[] partes = linha.trim().split("\\s+", 2);
        String comando = partes[0].toUpperCase();
        String argumento = partes.length > 1 ? partes[1].trim() : "";

        switch (comando) {
            case "LISTAR" -> {
                resposta.add("OK");
                repositorio.listar().forEach(s -> resposta.add(s.resumo()));
            }

            case "BUSCAR" -> {
                if (argumento.isBlank()) {
                    resposta.add("ERRO informe um termo de busca");
                } else {
                    resposta.add("OK");
                    repositorio.buscar(argumento)
                            .forEach(s -> resposta.add(s.resumo()));
                }
            }
            case "DETALHAR" -> {
                try {
                    int id = Integer.parseInt(argumento);
                    Servico servico = repositorio.buscarPorId(id);

                    if (servico == null) {
                        resposta.add("ERRO serviço não encontrado");
                    } else {
                        resposta.add("OK");
                        resposta.add("ID: " + servico.id());
                        resposta.add("Categoria: " + servico.categoria());
                        resposta.add("Nome: " + servico.nome());
                        resposta.add("Documentos exigidos: " + servico.documentosExigidos());
                        resposta.add("Prazo: " + servico.prazo());
                        resposta.add("Modelo: " + servico.modeloDocumento());
                        resposta.add("Descrição: " + servico.descricao());
                    }
                } catch (NumberFormatException e) {
                    resposta.add("ERRO ID inválido");
                }
            }
            case "AJUDA" -> {
                resposta.add("OK");
                resposta.add("LISTAR - Lista todos os serviços");
                resposta.add("BUSCAR <termo> - Pesquisa serviços");
                resposta.add("DETALHAR <id> - Exibe os detalhes de um serviço");
                resposta.add("AJUDA - Exibe os comandos disponíveis");
                resposta.add("SAIR - Encerra a conexão");
            }

            default -> resposta.add("ERRO comando desconhecido: " + comando);
        }
        return resposta;
    }
}
