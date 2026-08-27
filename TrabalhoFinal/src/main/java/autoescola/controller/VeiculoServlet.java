package autoescola.controller;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import autoescola.dao.VeiculoDao;
import autoescola.model.Veiculo;

@WebServlet("/veiculos")
public class VeiculoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private VeiculoDao dao = new VeiculoDao();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String acao = request.getParameter("acao");

        try {
            Veiculo veiculo = new Veiculo();

            if ("cadastrar".equals(acao) || "alterar".equals(acao)) {
                veiculo.setPlaca(request.getParameter("placa"));
                veiculo.setModelo(request.getParameter("modelo"));
                veiculo.setMarca(request.getParameter("marca"));
                
                String anoStr = request.getParameter("ano");
                if (anoStr != null && !anoStr.isEmpty()) {
                    veiculo.setAno(Integer.parseInt(anoStr));
                }
                
                veiculo.setCategoria(request.getParameter("categoria"));
                veiculo.setStatus(request.getParameter("status"));

                if ("cadastrar".equals(acao)) {
                    dao.inserir(veiculo);
                    out.println("<script>alert('Veículo cadastrado!'); window.location='veiculos.html';</script>");
                } else {
                    veiculo.setId(Integer.parseInt(request.getParameter("id")));
                    dao.alterar(veiculo);
                    out.println("<script>alert('Veículo alterado!'); window.location='veiculos.html';</script>");
                }

            } else if ("remover".equals(acao)) {
                int id = Integer.parseInt(request.getParameter("id_remover"));
                dao.remover(id);
                out.println("<script>alert('Veículo removido!'); window.location='veiculos.html';</script>");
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
                Veiculo v = dao.buscarPorId(Integer.parseInt(idStr));
                if (v != null) {
                    out.println("<h2>Detalhes do Veículo</h2>");
                    out.println("<p><b>Placa:</b> " + v.getPlaca() + "</p>");
                    out.println("<p><b>Modelo:</b> " + v.getModelo() + " - " + v.getMarca() + "</p>");
                    out.println("<p><b>Status:</b> " + v.getStatus() + "</p>");
                    out.println("<br><a href='veiculos.html'>Voltar</a>");
                } else {
                    out.println("<script>alert('Veículo não encontrado!'); window.location='veiculos.html';</script>");
                }
            } catch (Exception e) {
                out.println("Erro: " + e.getMessage());
            }
        }
    }
}