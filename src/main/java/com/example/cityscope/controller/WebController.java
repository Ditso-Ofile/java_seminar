package com.example.cityscope.controller;

import com.example.cityscope.model.*;
import com.example.cityscope.repository.*;
import com.example.cityscope.service.TownService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class WebController {

    private final CountyRepository counties;
    private final TownRepository towns;
    private final PopulationRepository populations;
    private final ContactMessageRepository messages;
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final TownService townService;

    public WebController(CountyRepository counties, TownRepository towns, PopulationRepository populations,
                         ContactMessageRepository messages, AppUserRepository users, PasswordEncoder encoder,
                         TownService townService) {
        this.counties = counties;
        this.towns = towns;
        this.populations = populations;
        this.messages = messages;
        this.users = users;
        this.encoder = encoder;
        this.townService = townService;
    }

    // ---------- Home ----------

    @GetMapping("/")
    public String home(Model model) {
        Integer year = populations.latestYear();
        List<Population> latest = year == null ? List.of() : populations.findByRyearOrderByTotalDesc(year);
        model.addAttribute("countyCount", counties.count());
        model.addAttribute("townCount", towns.count());
        model.addAttribute("latestYear", year);
        model.addAttribute("totalPopulation", latest.stream().mapToLong(Population::getTotal).sum());
        model.addAttribute("largestTowns", latest.stream().limit(5).toList());
        return "index";
    }

    // ---------- Database page (three related tables) ----------

    @GetMapping("/database")
    public String database(@RequestParam(required = false) Integer county,
                           @RequestParam(required = false) Integer year, Model m) {
        // counties with their number of towns
        Map<String, Long> townsPerCounty = new HashMap<>();
        for (Object[] r : towns.countTownsByCounty()) townsPerCounty.put((String) r[0], (Long) r[1]);
        m.addAttribute("counties", counties.findAllByOrderByCnameAsc());
        m.addAttribute("townsPerCounty", townsPerCounty);

        // towns, optionally filtered by county
        m.addAttribute("selectedCounty", county);
        m.addAttribute("selectedCountyName", county == null ? null
                : counties.findById(county).map(County::getCname).orElse(null));
        m.addAttribute("towns", county == null ? towns.findAllByOrderByTnameAsc()
                : towns.findByCountyIdOrderByTnameAsc(county));

        // populations of one year, largest first
        Integer y = year != null ? year : populations.latestYear();
        m.addAttribute("years", populations.years());
        m.addAttribute("selectedYear", y);
        m.addAttribute("populations", y == null ? List.of() : populations.findByRyearOrderByTotalDesc(y).stream().limit(25).toList());
        return "database";
    }

    @GetMapping("/chart")
    public String chart() {
        return "chart";
    }

    // ---------- Contact & messages ----------

    @GetMapping("/contact")
    public String contact(Model m) {
        m.addAttribute("contactMessage", new ContactMessage());
        return "contact";
    }

    @PostMapping("/contact")
    public String sendContact(@Valid @ModelAttribute ContactMessage contactMessage, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "contact";
        messages.save(contactMessage);
        ra.addFlashAttribute("success", "Thanks! Your message was saved successfully.");
        return "redirect:/contact";
    }

    @GetMapping("/messages")
    public String messages(Model m) {
        m.addAttribute("messages", messages.findAllByOrderBySentAtDesc());
        return "messages";
    }

    // ---------- Login & registration ----------

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username, @RequestParam String password, RedirectAttributes ra, Model model) {
        String u = username == null ? "" : username.trim();
        if (!u.matches("[A-Za-z0-9._-]{3,40}")) {
            model.addAttribute("error", "Username must be 3–40 characters and use letters, numbers, dot, underscore or hyphen.");
            return "register";
        }
        if (password == null || password.length() < 10) {
            model.addAttribute("error", "Password must be at least 10 characters.");
            return "register";
        }
        if (users.existsByUsername(u)) {
            model.addAttribute("error", "That username is already registered.");
            return "register";
        }
        users.save(new AppUser(u, encoder.encode(password), "ROLE_USER"));
        ra.addFlashAttribute("success", "Registration complete. You can now sign in.");
        return "redirect:/login";
    }

    // ---------- CRUD for towns (admin only) ----------

    @GetMapping("/crud")
    public String crud(@RequestParam(required = false) String q, Model m) {
        List<Town> all = towns.findAllByOrderByTnameAsc();
        String query = q == null ? "" : q.trim();
        if (!query.isEmpty()) {
            // accent-insensitive: "szekesfehervar" finds "Székesfehérvár"; also matches the county name or the id
            String needle = plain(query);
            all = all.stream().filter(t -> plain(t.getTname()).contains(needle)
                    || (t.getCounty() != null && plain(t.getCounty().getCname()).contains(needle))
                    || String.valueOf(t.getId()).equals(query)).toList();
        }
        m.addAttribute("towns", all);
        m.addAttribute("q", query);
        return "crud";
    }

    /** Lower case without accents, for searching. */
    private static String plain(String s) {
        return java.text.Normalizer.normalize(s == null ? "" : s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT);
    }

    @GetMapping("/crud/new")
    public String newTown(Model m) {
        m.addAttribute("town", new Town());
        m.addAttribute("counties", counties.findAllByOrderByCnameAsc());
        return "town-form";
    }

    @GetMapping("/crud/edit/{id}")
    public String editTown(@PathVariable Integer id, Model m) {
        m.addAttribute("town", towns.findById(id).orElseThrow());
        m.addAttribute("counties", counties.findAllByOrderByCnameAsc());
        return "town-form";
    }

    @PostMapping("/crud/save")
    public String saveTown(@Valid @ModelAttribute Town town, BindingResult result, Model m, RedirectAttributes ra) {
        boolean isNew = town.getId() == null;
        if (town.getCounty() == null || town.getCounty().getId() == null) {
            result.rejectValue("county", "required", "Please choose a county.");
        }
        if (!result.hasErrors() && (isNew ? towns.existsByTnameIgnoreCase(town.getTname().trim())
                : towns.existsByTnameIgnoreCaseAndIdNot(town.getTname().trim(), town.getId()))) {
            result.rejectValue("tname", "duplicate", "A town with this name already exists.");
        }
        if (result.hasErrors()) {
            m.addAttribute("counties", counties.findAllByOrderByCnameAsc());
            return "town-form";
        }
        if (isNew) townService.create(town);
        else townService.update(town.getId(), town);
        ra.addFlashAttribute("success", "Town \"" + town.getTname().trim() + "\" saved.");
        return "redirect:/crud";
    }

    @PostMapping("/crud/delete/{id}")
    public String deleteTown(@PathVariable Integer id, RedirectAttributes ra) {
        townService.delete(id);
        ra.addFlashAttribute("success", "Town deleted, together with its population records.");
        return "redirect:/crud";
    }
}
