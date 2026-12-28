package com.fitcheck;

import jakarta.persistence.*;

@Entity
@Table(name = "outfits")
public class Outfit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 50)
    private String vibe;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 255)
    private String pieces;

    @Column(nullable = false, length = 100)
    private String colors;

    public Outfit() {}

    public Outfit(String vibe, String title, String pieces, String colors) {
        this.vibe = vibe;
        this.title = title;
        this.pieces = pieces;
        this.colors = colors;
    }

    public int getId() { return id; }
    public String getVibe() { return vibe; }
    public void setVibe(String vibe) { this.vibe = vibe; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPieces() { return pieces; }
    public void setPieces(String pieces) { this.pieces = pieces; }
    public String getColors() { return colors; }
    public void setColors(String colors) { this.colors = colors; }
}