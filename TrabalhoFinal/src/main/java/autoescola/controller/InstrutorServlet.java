package autoescola.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import autoescola.dao.InstrutorDao;
import autoescola.model.Instrutor;

@WebServlet("/instrutores")
public class InstrutorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private InstrutorDao dao = new InstrutorDao();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String acao = request.getParameter("acao");

        try {
            Instrutor instrutor = new Instrutor();

            if ("cadastrar".equals(acao) || "alterar".equals(acao)) {
                instrutor.setNome(request.getParameter("nome"));
                instrutor.setCpf(request.getParameter("cpf"));
                instrutor.setTelefone(request.getParameter("telefone"));
                instrutor.setEspecialidade(request.getParameter("especialidade"));
                
                String dataCont = request.getParameter("data_contratacao");
                if (dataCont != null && !dataCont.isEmpty()) {
                    instrutor.setDataContratacao(LocalDate.parse(dataCont));
                }

                if ("cadastrar".equals(acao)) {
                    dao.inserir(instrutor);
                    out.println("<script>alert('Instrutor cadastrado!'); window.location='instrutores.html';</script>");
                } else {
                    instrutor.setId(Integer.parseInt(request.getParameter("id")));
                    dao.alterar(instrutor);
                    out.println("<script>alert('Instrutor alterado!'); window.location='instrutores.html';</script>");
                }

            } else if ("remover".equals(acao)) {
                int id = Integer.parseInt(request.getParameter("id_remover"));
                dao.remover(id);
                out.println("<script>alert('Instrutor removido!'); window.location='instrutores.html';</script>");
            }

        } catch (Exception e) {
            out.println("<h3>Erro: " + e.getMessage() + "</h3>");
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String idStr = request.getParameter("id_consultar");

        if (idStr != null && !idStr.isEmpty()) {
            try {
                Instrutor i = dao.buscarPorId(Integer.parseInt(idStr));
                if (i != null) {
                    out.println("<h2>Detalhes do Instrutor</h2>");
                    out.println("<p><b>ID:</b> " + i.getId() + "</p>");
                    out.println("<p><b>Nome:</b> " + i.getNome() + "</p>");
                    out.println("<p><b>Especialidade:</b> " + i.getEspecialidade() + "</p>");
                    out.println("<br><a href='instrutores.html'>Voltar</a>");
                } else {
                    out.println("<script>alert('Instrutor não encontrado!'); window.location='instrutores.html';</script>");
                }
            } catch (Exception e) {
                out.println("Erro: " + e.getMessage());
            }
        }
    }
}