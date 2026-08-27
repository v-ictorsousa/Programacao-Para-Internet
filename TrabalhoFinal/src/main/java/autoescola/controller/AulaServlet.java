package autoescola.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import autoescola.dao.AulaDao;
import autoescola.model.Aula;

@WebServlet("/aulas")
public class AulaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private AulaDao dao = new AulaDao();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String acao = request.getParameter("acao");

        try {
            Aula aula = new Aula();

            if ("cadastrar".equals(acao) || "alterar".equals(acao)) {
                // IDs Obrigatórios
                aula.setAlunoId(Integer.parseInt(request.getParameter("aluno_id")));
                aula.setInstrutorId(Integer.parseInt(request.getParameter("instrutor_id")));

                // ID Veículo (Pode ser nulo ou vazio no formulário HTML)
                String veiculoStr = request.getParameter("veiculo_id");
                if (veiculoStr != null && !veiculoStr.trim().isEmpty()) {
                    aula.setVeiculoId(Integer.parseInt(veiculoStr));
                } else {
                    aula.setVeiculoId(null);
                }

                // Data e Hora (input type="datetime-local" retorna yyyy-MM-ddTHH:mm)
                String dataStr = request.getParameter("data_aula");
                if (dataStr != null && !dataStr.isEmpty()) {
                    aula.setDataAula(LocalDateTime.parse(dataStr));
                }

                // Duração
                aula.setDuracaoMinutos(Integer.parseInt(request.getParameter("duracao_minutos")));
                
                // Enums / Strings
                aula.setTipo(request.getParameter("tipo"));
                aula.setStatus(request.getParameter("status"));
                aula.setObservacoes(request.getParameter("observacoes"));

                if ("cadastrar".equals(acao)) {
                    dao.inserir(aula);
                    out.println("<script>alert('Aula agendada com sucesso!'); window.location='aulas.html';</script>");
                } else {
                    aula.setId(Integer.parseInt(request.getParameter("id")));
                    dao.alterar(aula);
                    out.println("<script>alert('Aula atualizada com sucesso!'); window.location='aulas.html';</script>");
                }

            } else if ("remover".equals(acao)) {
                int id = Integer.parseInt(request.getParameter("id_remover"));
                dao.remover(id);
                out.println("<script>alert('Aula cancelada/removida!'); window.location='aulas.html';</script>");
            }

        } catch (Exception e) {
            out.println("<h3>Erro ao processar aula: " + e.getMessage() + "</h3>");
            e.printStackTrace(out);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String idStr = request.getParameter("id_consultar");

        if (idStr != null && !idStr.isEmpty()) {
            try {
                Aula a = dao.buscarPorId(Integer.parseInt(idStr));
                if (a != null) {
                    out.println("<h2>Detalhes da Aula</h2>");
                    out.println("<p><b>ID Aula:</b> " + a.getId() + "</p>");
                    out.println("<p><b>ID Aluno:</b> " + a.getAlunoId() + "</p>");
                    out.println("<p><b>ID Instrutor:</b> " + a.getInstrutorId() + "</p>");
                    out.println("<p><b>Data:</b> " + a.getDataAula() + "</p>");
                    out.println("<p><b>Status:</b> " + a.getStatus() + "</p>");
                    out.println("<br><a href='aulas.html'>Voltar</a>");
                } else {
                    out.println("<script>alert('Aula não encontrada!'); window.location='aulas.html';</script>");
                }
            } catch (Exception e) {
                out.println("Erro: " + e.getMessage());
            }
        }
    }
}