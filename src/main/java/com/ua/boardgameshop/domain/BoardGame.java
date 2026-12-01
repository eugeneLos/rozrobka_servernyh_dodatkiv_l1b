package com.ua.boardgameshop.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Доменна сутність «настільна гра». JPA-анотації описують відображення на таблицю
 * {@code board_games}; саму таблицю створює Liquibase (001-create-board-games.yaml).
 */
@Entity
@Table(name = "board_games")
public class BoardGame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String publisher;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "players_range", nullable = false, length = 20)
    private String playersRange;

    @Column(name = "play_time_minutes", nullable = false)
    private Integer playTimeMinutes;

    @Column(name = "thumbnail_url", length = 512)
    private String thumbnailUrl;

    @Column(name = "rules_summary", length = 2000)
    private String rulesSummary;

    @Column(nullable = false, length = 100)
    private String category;

    /** Потрібен JPA. */
    public BoardGame() {
    }

    public BoardGame(Long id, String name, String publisher, BigDecimal price,
                     String playersRange, Integer playTimeMinutes, String thumbnailUrl,
                     String rulesSummary, String category) {
        this.id = id;
        this.name = name;
        this.publisher = publisher;
        this.price = price;
        this.playersRange = playersRange;
        this.playTimeMinutes = playTimeMinutes;
        this.thumbnailUrl = thumbnailUrl;
        this.rulesSummary = rulesSummary;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getPlayersRange() {
        return playersRange;
    }

    public void setPlayersRange(String playersRange) {
        this.playersRange = playersRange;
    }

    public Integer getPlayTimeMinutes() {
        return playTimeMinutes;
    }

    public void setPlayTimeMinutes(Integer playTimeMinutes) {
        this.playTimeMinutes = playTimeMinutes;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getRulesSummary() {
        return rulesSummary;
    }

    public void setRulesSummary(String rulesSummary) {
        this.rulesSummary = rulesSummary;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
