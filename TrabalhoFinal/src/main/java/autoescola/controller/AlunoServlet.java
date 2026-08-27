package autoescola.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import autoescola.dao.AlunoDao;
import autoescola.model.Aluno;

@WebServlet("/alunos")
public class AlunoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private AlunoDao dao = new AlunoDao();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String acao = request.getParameter("acao");

        try {
            Aluno aluno = new Aluno();

            if ("cadastrar".equals(acao) || "alterar".equals(acao)) {
                // Preenche os dados comuns
                aluno.setNome(request.getParameter("nome"));
                aluno.setCpf(request.getParameter("cpf"));
                aluno.setTelefone(request.getParameter("telefone"));
                aluno.setEmail(request.getParameter("email"));
                
                // Conversão de Data (yyyy-MM-dd vem do HTML5)
                String dataNasc = request.getParameter("data_nascimento");
                if (dataNasc != null && !dataNasc.isEmpty()) {
                    aluno.setDataNascimento(LocalDate.parse(dataNasc));
                }

                aluno.setCategoriaDesejada(request.getParameter("categoria_desejada"));
                
                String dataMat = request.getParameter("data_matricula");
                if (dataMat != null && !dataMat.isEmpty()) {
                    aluno.setDataMatricula(LocalDate.parse(dataMat));
                }

                if ("cadastrar".equals(acao)) {
                    dao.inserir(aluno);
                    out.println("<script>alert('Aluno cadastrado!'); window.location='alunos.html';</script>");
                } else {
                    // Para alterar, precisamos do ID
                    aluno.setId(Integer.parseInt(request.getParameter("id")));
                    dao.alterar(aluno);
                    out.println("<script>alert('Aluno alterado!'); window.location='alunos.html';</script>");
                }

            } else if ("remover".equals(acao)) {
                int id = Integer.parseInt(request.getParameter("id_remover"));
                dao.remover(id);
                out.println("<script>alert('Aluno removido!'); window.location='alunos.html';</script>");
            }

        } catch (Exception e) {
            out.println("<h3>Erro ao processar: " + e.getMessage() + "</h3>");
            e.printStackTrace(out); // Útil para debug
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String idStr = request.getParameter("id_consultar");

        if (idStr != null && !idStr.isEmpty()) {
            try {
                Aluno a = dao.buscarPorId(Integer.parseInt(idStr));
                if (a != null) {
                    out.println("<h2>Detalhes do Aluno</h2>");
                    out.println("<p><b>ID:</b> " + a.getId() + "</p>");
                    out.println("<p><b>Nome:</b> " + a.getNome() + "</p>");
                    out.println("<p><b>CPF:</b> " + a.getCpf() + "</p>");
                    out.println("<p><b>Categoria:</b> " + a.getCategoriaDesejada() + "</p>");
                    out.println("<br><a href='alunos.html'>Voltar</a>");
                } else {
                    out.println("<script>alert('Aluno não encontrado!'); window.location='alunos.html';</script>");
                }
            } catch (Exception e) {
                out.println("Erro na consulta: " + e.getMessage());
            }
        }
    }
}