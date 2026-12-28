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
    private static final Map<String, String> COLOR_HEX = new HashMap<>();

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

        COLOR_HEX.put("ivory", "#FFFFF0");
        COLOR_HEX.put("cream", "#FFFDD0");
        COLOR_HEX.put("white", "#FFFFFF");
        COLOR_HEX.put("crisp white", "#FFFFFF");
        COLOR_HEX.put("beige", "#F5F5DC");
        COLOR_HEX.put("sand", "#C2B280");
        COLOR_HEX.put("tan", "#D2B48C");
        COLOR_HEX.put("taupe", "#483C32");
        COLOR_HEX.put("khaki", "#C3B091");
        COLOR_HEX.put("oatmeal", "#D9D2C5");
        COLOR_HEX.put("espresso", "#4E3524");
        COLOR_HEX.put("charcoal", "#36454F");
        COLOR_HEX.put("black", "#1A1A1A");
        COLOR_HEX.put("grey", "#808080");
        COLOR_HEX.put("heather grey", "#9AA297");
        COLOR_HEX.put("silver", "#C0C0C0");
        COLOR_HEX.put("gold", "#D4AF37");
        COLOR_HEX.put("soft gold", "#E6C200");
        COLOR_HEX.put("pearl", "#EAE0C8");
        COLOR_HEX.put("champagne", "#F7E7CE");
        COLOR_HEX.put("navy", "#000080");
        COLOR_HEX.put("midnight blue", "#191970");
        COLOR_HEX.put("cobalt", "#0047AB");
        COLOR_HEX.put("indigo", "#4B0082");
        COLOR_HEX.put("light blue", "#ADD8E6");
        COLOR_HEX.put("ice blue", "#99FFFF");
        COLOR_HEX.put("denim blue", "#1560BD");
        COLOR_HEX.put("washed blue", "#6F8FAF");
        COLOR_HEX.put("washed denim", "#5F7A95");
        COLOR_HEX.put("light wash", "#A4C2E0");
        COLOR_HEX.put("sage", "#9CAF88");
        COLOR_HEX.put("olive", "#808000");
        COLOR_HEX.put("emerald", "#50C878");
        COLOR_HEX.put("emerald green", "#50C878");
        COLOR_HEX.put("forest green", "#228B22");
        COLOR_HEX.put("burgundy", "#800020");
        COLOR_HEX.put("cherry red", "#D2042D");
        COLOR_HEX.put("rust", "#B7410E");
        COLOR_HEX.put("terracotta", "#E2725B");
        COLOR_HEX.put("mustard", "#FFDB58");
    }

    private String formatLabel(String vibe) {
        if (LABELS.containsKey(vibe)) return LABELS.get(vibe);
        return vibe.replace("-", " ");
    }

    private String resolveColorHex(String colorName) {
        String key = colorName.trim().toLowerCase();
        if (COLOR_HEX.containsKey(key)) return COLOR_HEX.get(key);
        for (Map.Entry<String, String> entry : COLOR_HEX.entrySet()) {
            if (key.contains(entry.getKey())) return entry.getValue();
        }
        return "#9E9E9E";
    }

    private String renderColorSwatches(String colorsStr) {
        if (colorsStr == null || colorsStr.isBlank()) return "";
        StringBuilder sb = new StringBuilder("<div style='display:flex;flex-wrap:wrap;gap:6px;margin-top:6px;align-items:center;'>");
        for (String raw : colorsStr.split(",")) {
            String name = raw.trim();
            if (name.isEmpty()) continue;
            String hex = resolveColorHex(name);
            sb.append("<span class='color-pill'>")
              .append("<span class='color-dot' style='background:").append(hex).append(";'></span>")
              .append(name).append("</span>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String headSnippet(String title) {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'>"
             + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
             + "<title>" + title + "</title>"
             + "<link rel='stylesheet' href='style.css?v=3'>"
             + "<style>"
             + "body.dark{background:#121212 !important;color:#f5f5f4 !important;}"
             + "body.dark h1,body.dark .card h3,body.dark .outfit-title,body.dark .section-label{color:#f5f5f4 !important;}"
             + "body.dark .subtitle,body.dark .outfit-pieces,body.dark .style-note{color:#a8a29e !important;}"
             + "body.dark .card{background:#1e1e1e !important;border-color:#2f2f2f !important;}"
             + "body.dark input[type='text'],body.dark select{background:#181818 !important;border-color:#3a3a3a !important;color:#f5f5f4 !important;}"
             + "body.dark .outfit-item{border-bottom-color:#2c2c2c !important;}"
             + "body.dark .color-pill{background:#2a2a2a !important;border-color:#444 !important;color:#e7e5e4 !important;}"
             + "body.dark .btn-save{background:#1e1e1e !important;color:#4ade80 !important;border-color:#4ade80 !important;}"
             + "body.dark .footer-link a,body.dark h1 span,body.dark .pill{color:#4ade80 !important;}"
             + "</style></head><body>";
    }

    private String themeToggleSnippet() {
        return "<button type='button' id='theme-toggle' onclick='toggleTheme()' "
             + "style='position:fixed !important;top:16px !important;right:16px !important;left:auto !important;bottom:auto !important;"
             + "width:auto !important;height:auto !important;padding:8px 16px !important;border-radius:20px !important;"
             + "border:1px solid #d6d3d1 !important;background:#fff !important;color:#1c1917 !important;"
             + "font-size:13px !important;font-weight:600 !important;cursor:pointer !important;box-shadow:0 2px 8px rgba(0,0,0,0.08) !important;z-index:9999 !important;'>"
             + "Dark Mode</button>"
             + "<script>"
             + "const btn=document.getElementById('theme-toggle');"
             + "function applyTheme(d){document.body.classList.toggle('dark',d);btn.textContent=d?'Light Mode':'Dark Mode';"
             + "btn.style.setProperty('background',d?'#2a2a2a':'#fff','important');"
             + "btn.style.setProperty('color',d?'#f5f5f4':'#1c1917','important');"
             + "btn.style.setProperty('border-color',d?'#444':'#d6d3d1','important');}"
             + "applyTheme(localStorage.getItem('fitcheck-theme')==='dark');"
             + "function toggleTheme(){const d=!document.body.classList.contains('dark');localStorage.setItem('fitcheck-theme',d?'dark':'light');applyTheme(d);}"
             + "</script>";
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("saved".equals(action)) {
            renderSavedLookbook(req, resp);
        } else if ("browse".equals(action)) {
            renderAllCategories(resp);
        } else if ("search".equals(action)) {
            String q = req.getParameter("q");
            renderSearchResults(resp, (q != null) ? q.trim() : "");
        } else if ("edit".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            renderEditForm(resp, id);
        } else if ("remove-saved".equals(action)) {
            String item = req.getParameter("item");
            HttpSession session = req.getSession(false);
            if (session != null && item != null) {
                @SuppressWarnings("unchecked")
                List<String> lookbook = (List<String>) session.getAttribute("lookbook");
                if (lookbook != null) {
                    lookbook.remove(item);
                    session.setAttribute("lookbook", lookbook);
                }
            }
            renderSavedLookbook(req, resp);
        } else if ("clear-saved".equals(action)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.removeAttribute("lookbook");
            }
            renderSavedLookbook(req, resp);
        } else {
            String vibe = req.getParameter("vibe");
            if (vibe != null && !vibe.isBlank()) {
                renderOutfits(resp, vibe, null);
            } else {
                resp.sendRedirect("index.html");
            }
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
            String rawVibe = req.getParameter("vibe");
            String vibe = (rawVibe != null) ? rawVibe.trim().toLowerCase().replaceAll("\\s+", "-") : "custom";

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
            renderOutfits(resp, vibe, "Saved \"" + title + "\" under " + formatLabel(vibe) + " via Hibernate!");
            return;
        }

        if ("update".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            String title = req.getParameter("title");
            String pieces = req.getParameter("pieces");
            String colors = req.getParameter("colors");
            String rawVibe = req.getParameter("vibe");
            String vibe = (rawVibe != null) ? rawVibe.trim().toLowerCase().replaceAll("\\s+", "-") : "custom";

            Transaction tx = null;
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                tx = session.beginTransaction();
                Outfit outfit = session.get(Outfit.class, id);
                if (outfit != null) {
                    outfit.setTitle(title.trim());
                    outfit.setPieces(pieces.trim());
                    outfit.setColors((colors != null && !colors.isBlank()) ? colors.trim() : "Neutral Mix");
                    outfit.setVibe(vibe);
                    session.merge(outfit);
                }
                tx.commit();
            } catch (Exception e) {
                if (tx != null) tx.rollback();
                e.printStackTrace();
                renderOutfits(resp, vibe, "Update error: " + e.getMessage());
                return;
            }
            renderOutfits(resp, vibe, "Updated \"" + title + "\" in MySQL via Hibernate merge()!");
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

        if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            String vibe = req.getParameter("vibe");

            Transaction tx = null;
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                tx = session.beginTransaction();
                Outfit outfit = session.get(Outfit.class, id);
                if (outfit != null) {
                    session.remove(outfit);
                }
                tx.commit();
            } catch (Exception e) {
                if (tx != null) tx.rollback();
                e.printStackTrace();
                renderOutfits(resp, vibe, "Delete error: " + e.getMessage());
                return;
            }

            renderOutfits(resp, vibe, "Outfit deleted from MySQL via Hibernate!");
            return;
        }

        String vibe = req.getParameter("vibe");
        if (vibe == null || vibe.isBlank()) {
            resp.sendRedirect("index.html");
            return;
        }
        renderOutfits(resp, vibe, null);
    }

    private void renderSearchBar(PrintWriter out, String currentQuery) {
        out.println("<form action='style' method='get' style='display:flex;gap:8px;margin-bottom:18px;'>");
        out.println("<input type='hidden' name='action' value='search'>");
        out.println("<input type='text' name='q' value='" + currentQuery + "' placeholder='Search outfits, pieces, or colors (e.g., linen, black, denim)...' style='flex:1;margin:0;'>");
        out.println("<button type='submit' class='btn-save' style='padding:10px 16px;'>Search</button>");
        out.println("</form>");
    }

    private void renderEditForm(HttpServletResponse resp, int id) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println(headSnippet("FitCheck | Edit Outfit"));
        out.println(themeToggleSnippet());
        out.println("<div class='container'><header><span class='pill'>Hibernate Update</span>");
        out.println("<h1>Edit <span>Outfit</span></h1></header><div class='card'>");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Outfit o = session.get(Outfit.class, id);
            if (o == null) {
                out.println("<p class='subtitle'>Outfit not found.</p>");
            } else {
                out.println("<form action='style' method='post'>");
                out.println("<input type='hidden' name='action' value='update'>");
                out.println("<input type='hidden' name='id' value='" + o.getId() + "'>");
                out.println("<label class='section-label'>Outfit Name</label>");
                out.println("<input type='text' name='title' value='" + o.getTitle().replace("'", "&#39;") + "' required style='margin:6px 0 12px;'>");
                out.println("<label class='section-label'>Pieces</label>");
                out.println("<input type='text' name='pieces' value='" + o.getPieces().replace("'", "&#39;") + "' required style='margin:6px 0 12px;'>");
                out.println("<label class='section-label'>Category / Vibe</label>");
                out.println("<input type='text' name='vibe' value='" + formatLabel(o.getVibe()) + "' required style='margin:6px 0 12px;'>");
                out.println("<label class='section-label'>Color Palette</label>");
                out.println("<input type='text' name='colors' value='" + o.getColors().replace("'", "&#39;") + "' style='margin:6px 0 16px;'>");
                out.println("<button type='submit' class='btn-primary'>Save Changes</button>");
                out.println("</form>");
            }
        } catch (Exception e) {
            out.println("<div class='toast'>Error loading outfit: " + e.getMessage() + "</div>");
        }

        out.println("</div><div class='footer-link'><a href='index.html'>← Cancel & Back to FitCheck</a></div>");
        out.println("</div></body></html>");
    }

    private void renderAllCategories(HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println(headSnippet("FitCheck | All Categories"));
        out.println(themeToggleSnippet());
        out.println("<div class='container'><header><span class='pill'>Live from MySQL</span>");
        out.println("<h1>All <span>Categories</span></h1></header><div class='card'>");

        renderSearchBar(out, "");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<String> vibes = session
                .createQuery("SELECT DISTINCT o.vibe FROM Outfit o", String.class)
                .list();

            for (String v : vibes) {
                out.println("<div class='outfit-item'><div class='outfit-title' style='text-transform:capitalize;'>"
                    + formatLabel(v) + "</div>");
                out.println("<a href='style?vibe=" + v + "' class='btn-save' style='text-decoration:none;'>View Outfits →</a></div>");
            }
        } catch (Exception e) {
            out.println("<div class='toast'>Could not load categories: " + e.getMessage() + "</div>");
        }

        out.println("</div><div class='footer-link'><a href='index.html'>← Back to FitCheck</a></div>");
        out.println("</div></body></html>");
    }

    private void renderSearchResults(HttpServletResponse resp, String query) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println(headSnippet("FitCheck | Search: " + query));
        out.println(themeToggleSnippet());
        out.println("<div class='container'><header><span class='pill'>Hibernate HQL Search</span>");
        out.println("<h1>Search <span>Results</span></h1></header><div class='card'>");

        renderSearchBar(out, query);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Outfit> results = session
                .createQuery(
                    "FROM Outfit o WHERE LOWER(o.title) LIKE :q OR LOWER(o.pieces) LIKE :q OR LOWER(o.colors) LIKE :q OR LOWER(o.vibe) LIKE :q",
                    Outfit.class
                )
                .setParameter("q", "%" + query.toLowerCase() + "%")
                .list();

            if (results.isEmpty()) {
                out.println("<p class='subtitle'>No outfits matched \"" + query + "\". Try searching for denim, white, or blazer!</p>");
            } else {
                for (Outfit o : results) {
                    out.println("<div class='outfit-item'><div>");
                    out.println("<div class='outfit-title'>" + o.getTitle() + " <span style='font-size:0.75rem;opacity:0.7;text-transform:capitalize;'>(" + formatLabel(o.getVibe()) + ")</span></div>");
                    out.println("<div class='outfit-pieces'>" + o.getPieces() + "</div>");
                    out.println(renderColorSwatches(o.getColors()));
                    out.println("</div><div style='display:flex;gap:6px;align-items:center;'>");
                    out.println("<a href='style?action=edit&id=" + o.getId() + "' class='btn-save' style='text-decoration:none;'>Edit</a>");
                    out.println("<form action='style' method='post' style='margin:0;'>");
                    out.println("<input type='hidden' name='action' value='save'>");
                    out.println("<input type='hidden' name='vibe' value='" + o.getVibe() + "'>");
                    out.println("<input type='hidden' name='title' value='" + o.getTitle() + "'>");
                    out.println("<input type='hidden' name='pieces' value='" + o.getPieces() + "'>");
                    out.println("<button type='submit' class='btn-save'>+ Save</button></form></div></div>");
                }
            }
        } catch (Exception e) {
            out.println("<div class='toast'>Search error: " + e.getMessage() + "</div>");
        }

        out.println("</div><div class='footer-link'>");
        out.println("<a href='index.html'>← Back to FitCheck</a> &nbsp;|&nbsp; ");
        out.println("<a href='style?action=browse'>All Categories</a> &nbsp;|&nbsp; ");
        out.println("<a href='style?action=saved'>My Lookbook →</a>");
        out.println("</div></div></body></html>");
    }

    private void renderOutfits(HttpServletResponse resp, String vibe, String toastMsg)
            throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String displayLabel = formatLabel(vibe);
        String tip = STYLING_TIPS.getOrDefault(vibe, "Mix complementary textures, balance proportions, and add one statement accessory.");

        out.println(headSnippet("FitCheck | " + displayLabel));
        out.println(themeToggleSnippet());
        out.println("<div class='container'><header>");
        out.println("<span class='pill'>Powered by Hibernate ORM</span>");
        out.println("<h1 style='text-transform:capitalize;'>" + displayLabel + "</h1></header>");

        if (toastMsg != null) {
            out.println("<div class='toast'>" + toastMsg + "</div>");
        }

        out.println("<div class='card'>");
        renderSearchBar(out, "");
        out.println("<p class='style-note'>Stylist Tip: " + tip + "</p>");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Outfit> outfits = session
                .createQuery("FROM Outfit WHERE vibe = :vibe", Outfit.class)
                .setParameter("vibe", vibe)
                .list();

            for (Outfit o : outfits) {
                out.println("<div class='outfit-item'><div>");
                out.println("<div class='outfit-title'>" + o.getTitle() + "</div>");
                out.println("<div class='outfit-pieces'>" + o.getPieces() + "</div>");
                out.println(renderColorSwatches(o.getColors()));
                out.println("</div><div style='display:flex;gap:6px;align-items:center;'>");
                out.println("<a href='style?action=edit&id=" + o.getId() + "' class='btn-save' style='text-decoration:none;'>Edit</a>");
                out.println("<form action='style' method='post' style='margin:0;'>");
                out.println("<input type='hidden' name='action' value='save'>");
                out.println("<input type='hidden' name='vibe' value='" + vibe + "'>");
                out.println("<input type='hidden' name='title' value='" + o.getTitle() + "'>");
                out.println("<input type='hidden' name='pieces' value='" + o.getPieces() + "'>");
                out.println("<button type='submit' class='btn-save'>+ Save</button></form>");
                out.println("<form action='style' method='post' style='margin:0;' onsubmit=\"return confirm('Delete this outfit from MySQL?');\">");
                out.println("<input type='hidden' name='action' value='delete'>");
                out.println("<input type='hidden' name='id' value='" + o.getId() + "'>");
                out.println("<input type='hidden' name='vibe' value='" + vibe + "'>");
                out.println("<button type='submit' class='btn-save' style='border-color:#c62828;color:#c62828;'>Delete</button></form>");
                out.println("</div></div>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<div class='toast'>Could not load outfits: " + e.getMessage() + "</div>");
        }

        out.println("</div><div class='footer-link'>");
        out.println("<a href='index.html'>← Try Another Aesthetic</a> &nbsp;|&nbsp; ");
        out.println("<a href='style?action=browse'>All Categories</a> &nbsp;|&nbsp; ");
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

        out.println(headSnippet("FitCheck | Saved Lookbook"));
        out.println(themeToggleSnippet());
        out.println("<div class='container'><header><span class='pill'>Session Wardrobe</span>");
        out.println("<h1>Saved <span>Lookbook</span></h1></header><div class='card'>");

        if (lookbook == null || lookbook.isEmpty()) {
            out.println("<p class='subtitle'>Your lookbook is empty. Pick a vibe and hit + Save on any outfit!</p>");
        } else {
            for (String item : lookbook) {
                String encoded = java.net.URLEncoder.encode(item, java.nio.charset.StandardCharsets.UTF_8);
                out.println("<div class='outfit-item'><div class='outfit-title'>" + item + "</div>");
                out.println("<a href='style?action=remove-saved&item=" + encoded + "' class='btn-save' style='text-decoration:none;border-color:#c62828;color:#c62828;'>Remove</a></div>");
            }
            out.println("<div style='text-align:right;margin-top:16px;'>");
            out.println("<a href='style?action=clear-saved' class='btn-save' style='text-decoration:none;border-color:#c62828;color:#c62828;'>Clear All Lookbook</a></div>");
        }

        out.println("</div><div class='footer-link'>");
        out.println("<a href='index.html'>← Back to FitCheck</a> &nbsp;|&nbsp; ");
        out.println("<a href='style?action=browse'>All Categories</a>");
        out.println("</div></div></body></html>");
    }
}