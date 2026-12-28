package com.fitcheck;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

@WebServlet("/style")
public class FitServlet extends HttpServlet {

    private static final Map<String, String> STYLING_TIPS = new HashMap<>();
    private static final Map<String, String> LABELS = new HashMap<>();

    @Override
    public void init() {
        LABELS.put("clean-minimal", "Clean Minimalist");
        LABELS.put("retro-y2k", "Retro Y2K / Street");
        LABELS.put("campus-chic", "Campus Casual");
        LABELS.put("evening-date", "Evening & Date Night");

        STYLING_TIPS.put("clean-minimal", "Stick to 2–3 neutral tones, structured silhouettes, and dainty gold jewelry.");
        STYLING_TIPS.put("retro-y2k", "Play with proportions—fitted baby tees with relaxed denim and vintage accessories.");
        STYLING_TIPS.put("campus-chic", "Prioritize breathable layers, comfy sneakers, and a roomy canvas tote.");
        STYLING_TIPS.put("evening-date", "Elevate simple basics with textured fabrics, statement earrings, and a mini shoulder bag.");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("saved".equals(req.getParameter("action"))) {
            renderSavedLookbook(req, resp);
        } else {
            resp.sendRedirect("index.html");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("add".equals(action)) {
            String title = req.getParameter("title");
            String pieces = req.getParameter("pieces");
            String colors = req.getParameter("colors");
            String vibe = req.getParameter("vibe");

            Transaction tx = null;
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                tx = session.beginTransaction();
                Outfit newOutfit = new Outfit(
                    vibe,
                    title.trim(),
                    pieces.trim(),
                    (colors != null && !colors.isBlank()) ? colors.trim() : "Neutral Mix"
                );
                session.persist(newOutfit);
                tx.commit();
            } catch (Exception e) {
                if (tx != null) tx.rollback();
                e.printStackTrace();
                renderOutfits(resp, vibe, "Database error: " + e.getMessage());
                return;
            }
            renderOutfits(resp, vibe, "Saved \"" + title + "\" to MySQL via Hibernate!");
            return;
        }

        if ("save".equals(action)) {
            String title = req.getParameter("title");
            String pieces = req.getParameter("pieces");
            String vibe = req.getParameter("vibe");

            HttpSession httpSession = req.getSession();
            @SuppressWarnings("unchecked")
            List<String> lookbook = (List<String>) httpSession.getAttribute("lookbook");
            if (lookbook == null) lookbook = new ArrayList<>();
            String entry = title + " (" + pieces + ")";
            if (!lookbook.contains(entry)) lookbook.add(entry);
            httpSession.setAttribute("lookbook", lookbook);

            renderOutfits(resp, vibe, "Saved \"" + title + "\" to your Lookbook!");
            return;
        }

        String vibe = req.getParameter("vibe");
        if (vibe == null || !LABELS.containsKey(vibe)) {
            resp.sendRedirect("index.html");
            return;
        }
        renderOutfits(resp, vibe, null);
    }

    private void renderOutfits(HttpServletResponse resp, String vibe, String toastMsg)
            throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        out.println("<title>FitCheck | " + LABELS.get(vibe) + "</title>");
        out.println("<link rel='stylesheet' href='style.css'></head><body>");
        out.println("<div class='container'><header>");
        out.println("<span class='pill'>Powered by Hibernate ORM</span>");
        out.println("<h1>" + LABELS.get(vibe) + "</h1></header>");

        if (toastMsg != null) {
            out.println("<div class='toast'>" + toastMsg + "</div>");
        }

        out.println("<div class='card'>");
        out.println("<p class='style-note'>Stylist Tip: " + STYLING_TIPS.get(vibe) + "</p>");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Outfit> outfits = session
                .createQuery("FROM Outfit WHERE vibe = :vibe", Outfit.class)
                .setParameter("vibe", vibe)
                .list();

            for (Outfit o : outfits) {
                out.println("<div class='outfit-item'><div>");
                out.println("<div class='outfit-title'>" + o.getTitle() + "</div>");
                out.println("<div class='outfit-pieces'>" + o.getPieces() + "</div>");
                out.println("<span class='outfit-colors'>Palette: " + o.getColors() + "</span>");
                out.println("</div><form action='style' method='post' style='margin:0;'>");
                out.println("<input type='hidden' name='action' value='save'>");
                out.println("<input type='hidden' name='vibe' value='" + vibe + "'>");
                out.println("<input type='hidden' name='title' value='" + o.getTitle() + "'>");
                out.println("<input type='hidden' name='pieces' value='" + o.getPieces() + "'>");
                out.println("<button type='submit' class='btn-save'>+ Save</button></form></div>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<div class='toast'>Could not load outfits: " + e.getMessage() + "</div>");
        }

        out.println("</div><div class='footer-link'>");
        out.println("<a href='index.html'>← Try Another Aesthetic</a> &nbsp;|&nbsp; ");
        out.println("<a href='style?action=saved'>My Lookbook →</a>");
        out.println("</div></div></body></html>");
    }

    private void renderSavedLookbook(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        @SuppressWarnings("unchecked")
        List<String> lookbook = (session != null) ? (List<String>) session.getAttribute("lookbook") : null;

        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        out.println("<title>FitCheck | Saved Lookbook</title>");
        out.println("<link rel='stylesheet' href='style.css'></head><body>");
        out.println("<div class='container'><header><span class='pill'>Session Wardrobe</span>");
        out.println("<h1>Saved <span>Lookbook</span></h1></header><div class='card'>");

        if (lookbook == null || lookbook.isEmpty()) {
            out.println("<p class='subtitle'>Your lookbook is empty. Pick a vibe and hit + Save on any outfit!</p>");
        } else {
            for (String item : lookbook) {
                out.println("<div class='outfit-item'><div class='outfit-title'>" + item + "</div></div>");
            }
        }

        out.println("</div><div class='footer-link'><a href='index.html'>← Back to FitCheck</a></div>");
        out.println("</div></body></html>");
    }
}