package com.ua.boardgameshop.domain;

import java.math.BigDecimal;

public class BoardGame {
    private Long id;
    private String name;
    private String publisher;
    private BigDecimal price;
    private String playersRange;
    private Integer playTimeMinutes;
    private String thumbnailUrl;
    private String rulesSummary;
    private String category;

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
