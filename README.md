# FitCheck — Aesthetic Outfit & Capsule Wardrobe Matcher

An Advance Java web application built with **Java Servlets**, **Hibernate 6 ORM**, and **MySQL**. Users can pick an aesthetic vibe to get curated head-to-toe outfit formulas, add custom outfits directly to the database, and bookmark favorites in a session-based Lookbook.

## Features
- **Aesthetic Outfit Curation:** Filters outfits from MySQL using Hibernate HQL (`FROM Outfit WHERE vibe = :vibe`) for *Clean Minimalist*, *Retro Y2K / Street*, *Campus Casual*, and *Evening & Date Night*.
- **Custom Wardrobe Additions:** Add new outfit formulas live via `doPost` and persist them to MySQL with `session.persist()`.
- **Saved Lookbook:** Bookmark favorite outfits across pages using `HttpSession`.

## Tech Stack
- **Frontend:** HTML5, CSS3
- **Backend:** Java Servlet (Jakarta EE), Hibernate 6.6.4 ORM
- **Database:** MySQL (`fitcheck_db` → `outfits` table)
- **Server & IDE:** Apache Tomcat 10.1, Eclipse IDE, Maven

## How to Run Locally
1. Create a MySQL database named `fitcheck_db`.
2. Update your MySQL password in `src/main/java/hibernate.cfg.xml`.
3. Import as a Maven / Dynamic Web Project in Eclipse.
4. Run on **Apache Tomcat v10.1** and open `http://localhost:8080/FitCheck/index.html`.
