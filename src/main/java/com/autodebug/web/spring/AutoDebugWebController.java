package com.autodebug.web.spring;

import com.autodebug.database.ScanSessionDAO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.SQLException;

@Controller
public class AutoDebugWebController {

    private final ScanSessionDAO sessionDAO = new ScanSessionDAO();

    @GetMapping("/history")
    public String history(Model model) {
        try {
            model.addAttribute("sessions", sessionDAO.getRecentSessions(50));
        } catch (SQLException e) {
            model.addAttribute("errorMessage", "Error loading history: " + e.getMessage());
        }
        return "history";
    }

    @GetMapping("/syllabus")
    public String syllabus() {
        return "syllabus-guide";
    }
}

