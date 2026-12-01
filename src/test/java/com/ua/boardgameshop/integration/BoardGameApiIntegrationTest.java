package com.ua.boardgameshop.integration;

import com.ua.boardgameshop.domain.BoardGame;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Повний ланцюжок HTTP → контролер → сервіс → JPA → PostgreSQL (Testcontainers).
 */
class BoardGameApiIntegrationTest extends AbstractPostgresIntegrationTest {

    private static final String NEW_GAME = """
            {
              "name": "Ліхтарі",
              "publisher": "Renegade Game Studios",
              "price": 790.00,
              "playersRange": "2–4",
              "playTimeMinutes": 30,
              "thumbnailUrl": "/images/games/lanterns.jpg",
              "rulesSummary": "Викладайте плитки на озеро.",
              "category": "Сімейна стратегія"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void post_persistsToDatabase() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/games").contentType(APPLICATION_JSON).content(NEW_GAME))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();

        assertThat(jpa.count()).isEqualTo(1);
        BoardGame stored = jpa.findAll().get(0);
        assertThat(stored.getName()).isEqualTo("Ліхтарі");
        assertThat(result.getResponse().getContentAsString()).contains("\"id\":" + stored.getId());

        mockMvc.perform(get("/api/games/" + stored.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publisher").value("Renegade Game Studios"));
    }

    @Test
    void put_updatesRow() throws Exception {
        BoardGame game = saveGame("Стара назва", "X", "100", 30, "Сімейна стратегія");

        mockMvc.perform(put("/api/games/" + game.getId()).contentType(APPLICATION_JSON).content(NEW_GAME))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(game.getId()));

        assertThat(jpa.findById(game.getId()).orElseThrow().getName()).isEqualTo("Ліхтарі");
    }

    @Test
    void delete_removesRow_thenSecondDeleteIs404() throws Exception {
        BoardGame game = saveGame("Тимчасова", "X", "100", 30, "Сімейна стратегія");

        mockMvc.perform(delete("/api/games/" + game.getId())).andExpect(status().isNoContent());
        assertThat(jpa.existsById(game.getId())).isFalse();

        mockMvc.perform(delete("/api/games/" + game.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void page_returnsContentAndMetadata() throws Exception {
        for (int i = 1; i <= 25; i++) {
            saveGame("Гра " + i, "Видавець", String.valueOf(100 + i), 30, "Сімейна стратегія");
        }

        mockMvc.perform(get("/api/games/page").param("page", "0").param("size", "10").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.content[0].name").value("Гра 25"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));

        mockMvc.perform(get("/api/games/page").param("page", "2").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)));
    }

    @Test
    void page_filtersByCategory() throws Exception {
        saveGame("Пандемія", "Z-Man Games", "1390", 45, "Кооперативна");
        saveGame("Азул", "Plan B Games", "1150", 40, "Класична гра");

        mockMvc.perform(get("/api/games/page").param("category", "кооперативна"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Пандемія"));
    }

    @Test
    void page_unknownSortProperty_returns400() throws Exception {
        saveGame("Азул", "Plan B Games", "1150", 40, "Класична гра");

        mockMvc.perform(get("/api/games/page").param("sort", "foo,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void quick_and_count_useViewAndFunction() throws Exception {
        saveGame("Кодові імена", "CGE", "590", 15, "Вечірня / соціальна");
        saveGame("Манчкін", "SJG", "850", 60, "Вечірня / соціальна");

        mockMvc.perform(get("/api/games/quick"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Кодові імена"));

        mockMvc.perform(get("/api/games/stats/count").param("category", "Вечірня / соціальна"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2));
    }
}
