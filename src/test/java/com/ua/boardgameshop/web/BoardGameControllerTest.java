package com.ua.boardgameshop.web;

import com.ua.boardgameshop.exception.BoardGameNotFoundException;
import com.ua.boardgameshop.exception.UnsupportedSortException;
import com.ua.boardgameshop.service.BoardGameService;
import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import com.ua.boardgameshop.web.dto.BoardGameRequest;
import com.ua.boardgameshop.web.dto.CategoryCountDto;
import com.ua.boardgameshop.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Інтеграційні тести веб-шару: @WebMvcTest піднімає контролер і GlobalExceptionHandler,
 * сервіс підмінено через @MockBean.
 */
@WebMvcTest(BoardGameController.class)
class BoardGameControllerTest {

    private static final String VALID_JSON = """
            {
              "name": "Каркассон",
              "publisher": "Plan B Games",
              "price": 1120.00,
              "playersRange": "2–5",
              "playTimeMinutes": 45,
              "thumbnailUrl": "/images/games/carcassonne.jpg",
              "rulesSummary": "Викладайте квадрати місцевості.",
              "category": "Класична гра"
            }
            """;

    private static final String INVALID_JSON = """
            {
              "name": "",
              "publisher": "Plan B Games",
              "price": -5,
              "playersRange": "2–5",
              "playTimeMinutes": 45,
              "category": "Класична гра"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BoardGameService boardGameService;

    private static BoardGameDetailDto carcassonne(Long id) {
        return new BoardGameDetailDto(id, "Каркассон", "Plan B Games", new BigDecimal("1120.00"),
                "2–5", 45, "/images/games/carcassonne.jpg", "Викладайте квадрати місцевості.", "Класична гра");
    }

    // ---------- GET list ----------

    @Test
    void list_returnsCards() throws Exception {
        when(boardGameService.findAll(null)).thenReturn(List.of(
                new BoardGameCardDto(1L, "Колонізатори (Catan)", "Geekach Games",
                        new BigDecimal("1490.00"), "/images/games/catan.jpg"),
                new BoardGameCardDto(2L, "Каркассон", "Plan B Games",
                        new BigDecimal("1120.00"), "/images/games/carcassonne.jpg")));

        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Колонізатори (Catan)"))
                .andExpect(jsonPath("$[1].publisher").value("Plan B Games"));
    }

    @Test
    void list_withCategory_passesFilterToService() throws Exception {
        when(boardGameService.findAll("Класична гра")).thenReturn(List.of(
                new BoardGameCardDto(2L, "Каркассон", "Plan B Games",
                        new BigDecimal("1120.00"), "/images/games/carcassonne.jpg")));

        mockMvc.perform(get("/api/games").param("category", "Класична гра"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(2));
    }

    // ---------- GET one ----------

    @Test
    void getOne_returnsDetail() throws Exception {
        when(boardGameService.findById(2L)).thenReturn(carcassonne(2L));

        mockMvc.perform(get("/api/games/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Каркассон"))
                .andExpect(jsonPath("$.playTimeMinutes").value(45))
                .andExpect(jsonPath("$.category").value("Класична гра"));
    }

    @Test
    void getOne_returns404WithErrorBodyWhenMissing() throws Exception {
        when(boardGameService.findById(999L)).thenThrow(new BoardGameNotFoundException(999L));

        mockMvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Настільну гру з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void getOne_returns400WhenIdIsNotANumber() throws Exception {
        mockMvc.perform(get("/api/games/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    // ---------- POST ----------

    @Test
    void create_valid_returns201() throws Exception {
        when(boardGameService.create(any(BoardGameRequest.class))).thenReturn(carcassonne(6L));

        mockMvc.perform(post("/api/games").contentType(APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.name").value("Каркассон"));
    }

    @Test
    void create_invalid_returns400WithDetails() throws Exception {
        mockMvc.perform(post("/api/games").contentType(APPLICATION_JSON).content(INVALID_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Помилка валідації"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", containsInAnyOrder(
                        "name: назва обов'язкова",
                        "price: ціна має бути додатною")));

        verify(boardGameService, never()).create(any());
    }

    @Test
    void create_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/games").contentType(APPLICATION_JSON).content("{ not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    // ---------- PUT ----------

    @Test
    void update_existing_returns200() throws Exception {
        when(boardGameService.update(eq(2L), any(BoardGameRequest.class))).thenReturn(carcassonne(2L));

        mockMvc.perform(put("/api/games/2").contentType(APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void update_missing_returns404() throws Exception {
        when(boardGameService.update(eq(999L), any(BoardGameRequest.class)))
                .thenThrow(new BoardGameNotFoundException(999L));

        mockMvc.perform(put("/api/games/999").contentType(APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Настільну гру з id=999 не знайдено"));
    }

    @Test
    void update_invalid_returns400() throws Exception {
        mockMvc.perform(put("/api/games/2").contentType(APPLICATION_JSON).content(INVALID_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", hasSize(2)));

        verify(boardGameService, never()).update(any(), any());
    }

    // ---------- DELETE ----------

    @Test
    void delete_existing_returns204() throws Exception {
        doNothing().when(boardGameService).delete(3L);

        mockMvc.perform(delete("/api/games/3"))
                .andExpect(status().isNoContent());

        verify(boardGameService).delete(3L);
    }

    @Test
    void delete_missing_returns404() throws Exception {
        doThrow(new BoardGameNotFoundException(999L)).when(boardGameService).delete(999L);

        mockMvc.perform(delete("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    // ---------- GET /page ----------

    @Test
    void page_buildsPageableFromRequestParams() throws Exception {
        when(boardGameService.findPage(isNull(), isNull(), any(Pageable.class))).thenReturn(new PageDto<>(
                List.of(new BoardGameCardDto(20L, "Ґлумгейвен", "Cephalofair Games",
                        new BigDecimal("2690.00"), "/images/games/jaws-of-the-lion.jpg")),
                1, 2, 23, 12));

        mockMvc.perform(get("/api/games/page")
                        .param("page", "1").param("size", "2").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(20))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(23))
                .andExpect(jsonPath("$.totalPages").value(12));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(boardGameService).findPage(isNull(), isNull(), captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(2);
        assertThat(pageable.getSort().getOrderFor("price").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void page_withoutParams_usesDefaults() throws Exception {
        when(boardGameService.findPage(any(), any(), any(Pageable.class)))
                .thenReturn(new PageDto<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get("/api/games/page"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(boardGameService).findPage(isNull(), isNull(), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isZero();
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().getSort().getOrderFor("id")).isNotNull();
    }

    @Test
    void page_passesFiltersToService() throws Exception {
        when(boardGameService.findPage(eq("Кооперативна"), eq("games"), any(Pageable.class)))
                .thenReturn(new PageDto<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get("/api/games/page").param("category", "Кооперативна").param("publisher", "games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void page_unsupportedSort_returns400() throws Exception {
        when(boardGameService.findPage(any(), any(), any(Pageable.class)))
                .thenThrow(new UnsupportedSortException("foo"));

        mockMvc.perform(get("/api/games/page").param("sort", "foo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Некоректне поле сортування 'foo'"));
    }

    // ---------- view / function ----------

    @Test
    void quick_returnsPageFromView() throws Exception {
        when(boardGameService.findQuickGames(any(Pageable.class))).thenReturn(new PageDto<>(
                List.of(new BoardGameCardDto(7L, "Кодові імена", "Czech Games Edition",
                        new BigDecimal("590.00"), "/images/games/codenames.jpg")),
                0, 10, 1, 1));

        mockMvc.perform(get("/api/games/quick"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Кодові імена"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void countByCategory_returnsFunctionResult() throws Exception {
        when(boardGameService.countByCategory("Кооперативна"))
                .thenReturn(new CategoryCountDto("Кооперативна", 5));

        mockMvc.perform(get("/api/games/stats/count").param("category", "Кооперативна"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Кооперативна"))
                .andExpect(jsonPath("$.count").value(5));
    }

    @Test
    void countByCategory_withoutParam_returns400() throws Exception {
        mockMvc.perform(get("/api/games/stats/count"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
