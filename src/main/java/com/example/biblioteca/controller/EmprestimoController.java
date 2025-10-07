package com.example.biblioteca.controller;

import com.example.biblioteca.model.Emprestimo;
import com.example.biblioteca.model.Livro;
import com.example.biblioteca.repository.EmprestimoRepository;
import com.example.biblioteca.repository.LivroRepository;
import com.example.biblioteca.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoRepository emprestimoRepo;
    private final LivroRepository livroRepo;
    private final UsuarioRepository usuarioRepo;

    public EmprestimoController(EmprestimoRepository emprestimoRepo, LivroRepository livroRepo, UsuarioRepository usuarioRepo) {
        this.emprestimoRepo = emprestimoRepo;
        this.livroRepo = livroRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("emprestimos", emprestimoRepo.findAll());
        return "emprestimos/list";
    }

    @GetMapping("/ativos")
    public String listarAtivos(Model model) {
        model.addAttribute("emprestimos", emprestimoRepo.findByDataDevolucaoIsNull());
        return "emprestimos/list";
    }

    @GetMapping("/novo")
    public String novoForm(Model model) {
        model.addAttribute("emprestimo", new Emprestimo());
        model.addAttribute("livros", livroRepo.findByStatus(Livro.Status.DISPONIVEL));
        model.addAttribute("usuarios", usuarioRepo.findAll());
        return "emprestimos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid Emprestimo emprestimo, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("livros", livroRepo.findByStatus(Livro.Status.DISPONIVEL));
            model.addAttribute("usuarios", usuarioRepo.findAll());
            return "emprestimos/form";
        }
        // validação: data prevista posterior à retirada
        if (!emprestimo.getDataPrevistaDevolucao().isAfter(emprestimo.getDataRetirada())) {
            br.rejectValue("dataPrevistaDevolucao", "error.emprestimo", "Data prevista deve ser posterior à data de retirada");
            model.addAttribute("livros", livroRepo.findByStatus(Livro.Status.DISPONIVEL));
            model.addAttribute("usuarios", usuarioRepo.findAll());
            return "emprestimos/form";
        }

        // marcar livro como emprestado
        Livro livro = livroRepo.findById(emprestimo.getLivro().getId()).orElseThrow();
        livro.setStatus(Livro.Status.EMPRESTADO);
        livroRepo.save(livro);

        emprestimo.setLivro(livro);
        emprestimoRepo.save(emprestimo);
        return "redirect:/emprestimos";
    }

    @PostMapping("/devolver/{id}")
    public String devolver(@PathVariable Long id) {
        var emp = emprestimoRepo.findById(id).orElseThrow();
        emp.setDataDevolucao(LocalDate.now());
        emprestimoRepo.save(emp);

        Livro livro = emp.getLivro();
        livro.setStatus(Livro.Status.DISPONIVEL);
        livroRepo.save(livro);

        return "redirect:/emprestimos/ativos";
    }
}
