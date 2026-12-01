package com.ua.boardgameshop.config;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.repository.BoardGameRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Стартові дані для профілю {@code inmemory}. У PostgreSQL дані створює Liquibase
 * (002/003-seed-*.yaml), тому з JPA-сховищем сидер не запускається.
 */
@Component
@Profile("inmemory")
public class BoardGameSeeder implements ApplicationRunner {

    private final BoardGameRepository repository;

    public BoardGameSeeder(BoardGameRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        repository.save(new BoardGame(
                null,
                "Колонізатори (Catan)",
                "Geekach Games",
                new BigDecimal("1490.00"),
                "3–4",
                90,
                "/images/games/catan.jpg",
                "Збирайте ресурси, будуйте поселення, дороги та міста на острові Катан і торгуйте з іншими гравцями.",
                "Сімейна стратегія"
        ));

        repository.save(new BoardGame(
                null,
                "Каркассон",
                "Plan B Games",
                new BigDecimal("1120.00"),
                "2–5",
                45,
                "/images/games/carcassonne.jpg",
                "Почергово викладайте квадрати місцевості та розміщуйте підданих на дорогах, містах, полях і монастирях.",
                "Класична гра"
        ));

        repository.save(new BoardGame(
                null,
                "Квиток на потяг: Європа",
                "Days of Wonder",
                new BigDecimal("1850.00"),
                "2–5",
                60,
                "/images/games/ticket-europe.jpg",
                "Збирайте карти вагонів і прокладайте залізничні маршрути між європейськими містами для виконання карт цілей.",
                "Дорожня та сімейна"
        ));

        repository.save(new BoardGame(
                null,
                "7 Чудес Дуель",
                "Repos Production",
                new BigDecimal("1240.00"),
                "2",
                30,
                "/images/games/7-wonders-duel.jpg",
                "Змагайтеся у науковому прогресі, військовій перевазі або зведенні чудес світу в динамічній партії для двох.",
                "Дуельна стратегія"
        ));

        repository.save(new BoardGame(
                null,
                "Таємний Гітлер",
                "Secret Hitler",
                new BigDecimal("1380.00"),
                "5–10",
                45,
                "/images/games/secret-hitler.jpg",
                "Соціальна дедукція та політичні інтриги: ліберали шукають таємного лідера, а фашисти намагаються провести свій закон.",
                "Вечірня / соціальна"
        ));
    }
}
