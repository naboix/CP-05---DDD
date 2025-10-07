package com.example.biblioteca.controller;

import com.example.biblioteca.model.Livro;
import com.example.biblioteca.repository.EmprestimoRepository;
import com.example.biblioteca.repository.LivroRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repo;
    private final EmprestimoRepository emprestimoRepo;

    public LivroController(LivroRepository repo, EmprestimoRepository emprestimoRepo) {
        this.repo = repo;
        this.emprestimoRepo = emprestimoRepo;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("livros", repo.findAll());
        return "livros/list";
    }

    @GetMapping("/disponiveis")
    public String listarDisponiveis(Model model) {
        model.addAttribute("livros", repo.findByStatus(Livro.Status.DISPONIVEL));
        return "livros/list";
    }

    @GetMapping("/novo")
    public String novoForm(Model model) {
        model.addAttribute("livro", new Livro());
        return "livros/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid Livro livro, BindingResult br, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "livros/form";
        }
        repo.save(livro);
        ra.addFlashAttribute("successMessage", "Livro salvo com sucesso.");
        return "redirect:/livros";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        var livro = repo.findById(id).orElseThrow();
        model.addAttribute("livro", livro);
        return "livros/form";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        // verifica se existem empréstimos ativos para o livro
        if (emprestimoRepo.existsByLivro_IdAndDataDevolucaoIsNull(id)) {
            ra.addFlashAttribute("errorMessage", "Não é possível excluir: o livro possui empréstimos ativos.");
            return "redirect:/livros";
        }
        try {
            repo.deleteById(id);
            ra.addFlashAttribute("successMessage", "Livro excluído com sucesso.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Erro ao excluir o livro: " + e.getMessage());
        }
        return "redirect:/livros";
    }
}
