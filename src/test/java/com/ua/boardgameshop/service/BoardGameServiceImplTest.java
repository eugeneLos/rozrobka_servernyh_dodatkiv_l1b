package com.ua.boardgameshop.service;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.exception.BoardGameNotFoundException;
import com.ua.boardgameshop.repository.BoardGameRepository;
import com.ua.boardgameshop.service.mapper.BoardGameMapper;
import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import com.ua.boardgameshop.web.dto.BoardGameRequest;
import com.ua.boardgameshop.web.dto.CategoryCountDto;
import com.ua.boardgameshop.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульні тести сервісу: репозиторій і маппер ізольовані через mock().
 */
class BoardGameServiceImplTest {

    private final BoardGameRepository repository = mock(BoardGameRepository.class);
    private final BoardGameMapper mapper = mock(BoardGameMapper.class);
    private final BoardGameService service = new BoardGameServiceImpl(repository, mapper);

    private static BoardGame catan(Long id) {
        return new BoardGame(id, "Колонізатори (Catan)", "Geekach Games", new BigDecimal("1490.00"),
                "3–4", 90, "/images/games/catan.jpg", "Збирайте ресурси...", "Сімейна стратегія");
    }

    private static BoardGameDetailDto catanDetail(Long id) {
        return new BoardGameDetailDto(id, "Колонізатори (Catan)", "Geekach Games", new BigDecimal("1490.00"),
                "3–4", 90, "/images/games/catan.jpg", "Збирайте ресурси...", "Сімейна стратегія");
    }

    private static BoardGameCardDto catanCard(Long id) {
        return new BoardGameCardDto(id, "Колонізатори (Catan)", "Geekach Games",
                new BigDecimal("1490.00"), "/images/games/catan.jpg");
    }

    private static BoardGameRequest catanRequest() {
        return new BoardGameRequest("Колонізатори (Catan)", "Geekach Games", new BigDecimal("1490.00"),
                "3–4", 90, "/images/games/catan.jpg", "Збирайте ресурси...", "Сімейна стратегія");
    }

    // ---------- findAll ----------

    @Test
    void findAll_withoutCategory_returnsAllCards() {
        BoardGame game = catan(1L);
        when(repository.findAll()).thenReturn(List.of(game));
        when(mapper.toCard(game)).thenReturn(catanCard(1L));

        List<BoardGameCardDto> result = service.findAll(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Колонізатори (Catan)");
        verify(repository, never()).findByCategory(anyString());
    }

    @Test
    void findAll_withBlankCategory_returnsAll() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(service.findAll("   ")).isEmpty();
        verify(repository).findAll();
        verify(repository, never()).findByCategory(anyString());
    }

    @Test
    void findAll_withCategory_usesFilter() {
        BoardGame game = catan(1L);
        when(repository.findByCategory("Сімейна стратегія")).thenReturn(List.of(game));
        when(mapper.toCard(game)).thenReturn(catanCard(1L));

        List<BoardGameCardDto> result = service.findAll("Сімейна стратегія");

        assertThat(result).extracting(BoardGameCardDto::id).containsExactly(1L);
        verify(repository, never()).findAll();
    }

    // ---------- findById ----------

    @Test
    void findById_returnsDetail() {
        BoardGame game = catan(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(game));
        when(mapper.toDetail(game)).thenReturn(catanDetail(1L));

        BoardGameDetailDto dto = service.findById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.category()).isEqualTo("Сімейна стратегія");
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(BoardGameNotFoundException.class)
                .hasMessageContaining("999");
    }

    // ---------- create ----------

    @Test
    void create_savesAndReturnsWithAssignedId() {
        BoardGameRequest request = catanRequest();
        BoardGame mapped = catan(null);
        BoardGame saved = catan(6L);
        when(mapper.toDomain(request)).thenReturn(mapped);
        when(repository.save(mapped)).thenReturn(saved);
        when(mapper.toDetail(saved)).thenReturn(catanDetail(6L));

        BoardGameDetailDto dto = service.create(request);

        assertThat(dto.id()).isEqualTo(6L);
        assertThat(mapped.getId()).isNull();          // id призначає репозиторій, не клієнт
        verify(repository).save(mapped);
    }

    // ---------- update ----------

    @Test
    void update_existing_savesWithSameId() {
        BoardGameRequest request = catanRequest();
        BoardGame mapped = catan(null);
        when(repository.findById(1L)).thenReturn(Optional.of(catan(1L)));
        when(mapper.toDomain(request)).thenReturn(mapped);
        when(repository.save(mapped)).thenReturn(mapped);
        when(mapper.toDetail(mapped)).thenReturn(catanDetail(1L));

        BoardGameDetailDto dto = service.update(1L, request);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(mapped.getId()).isEqualTo(1L);
        verify(repository).save(mapped);
    }

    @Test
    void update_missing_throwsAndDoesNotSave() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, catanRequest()))
                .isInstanceOf(BoardGameNotFoundException.class);
        verify(repository, never()).save(any());
    }

    // ---------- delete ----------

    @Test
    void delete_existing_removesFromRepository() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_missing_throws() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(BoardGameNotFoundException.class);
    }

    // ---------- pagination / view / function ----------

    @Test
    void findPage_mapsSpringPageToPageDto() {
        Pageable pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "price"));
        BoardGame game = catan(3L);
        when(repository.findPage("Сімейна стратегія", null, pageable))
                .thenReturn(new PageImpl<>(List.of(game), pageable, 5));
        when(mapper.toCard(game)).thenReturn(catanCard(3L));

        PageDto<BoardGameCardDto> page = service.findPage("Сімейна стратегія", null, pageable);

        assertThat(page.content()).extracting(BoardGameCardDto::id).containsExactly(3L);
        assertThat(page.page()).isEqualTo(1);
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    @Test
    void findQuickGames_delegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findQuickGames(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        PageDto<BoardGameCardDto> page = service.findQuickGames(pageable);

        assertThat(page.content()).isEmpty();
        assertThat(page.totalElements()).isZero();
        verify(repository).findQuickGames(pageable);
    }

    @Test
    void countByCategory_returnsDto() {
        when(repository.countByCategory("Кооперативна")).thenReturn(4L);

        CategoryCountDto dto = service.countByCategory("Кооперативна");

        assertThat(dto.category()).isEqualTo("Кооперативна");
        assertThat(dto.count()).isEqualTo(4L);
    }
}
