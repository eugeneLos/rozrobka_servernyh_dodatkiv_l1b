package com.ua.boardgameshop.web;

import com.ua.boardgameshop.service.BoardGameService;
import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import com.ua.boardgameshop.web.dto.BoardGameRequest;
import com.ua.boardgameshop.web.dto.CategoryCountDto;
import com.ua.boardgameshop.web.dto.PageDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class BoardGameController {

    private final BoardGameService boardGameService;

    public BoardGameController(BoardGameService boardGameService) {
        this.boardGameService = boardGameService;
    }

    @GetMapping
    public List<BoardGameCardDto> list(@RequestParam(required = false) String category) {
        return boardGameService.findAll(category);
    }

    /**
     * Пагінований і сортований перелік: {@code ?page=0&size=10&sort=price,desc}
     * плюс необов'язкові фільтри {@code category} і {@code publisher}.
     */
    @GetMapping("/page")
    public PageDto<BoardGameCardDto> page(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String publisher,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return boardGameService.findPage(category, publisher, pageable);
    }

    /** Ігри на швидку партію (до 45 хв) — читаються з SQL-view quick_board_games. */
    @GetMapping("/quick")
    public PageDto<BoardGameCardDto> quick(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return boardGameService.findQuickGames(pageable);
    }

    /** Кількість ігор у категорії — через збережену функцію count_games_by_category. */
    @GetMapping("/stats/count")
    public CategoryCountDto countByCategory(@RequestParam String category) {
        return boardGameService.countByCategory(category);
    }

    @GetMapping("/{id}")
    public BoardGameDetailDto getOne(@PathVariable Long id) {
        return boardGameService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)                       // 201
    public BoardGameDetailDto create(@Valid @RequestBody BoardGameRequest request) {
        return boardGameService.create(request);
    }

    @PutMapping("/{id}")
    public BoardGameDetailDto update(@PathVariable Long id,
                                     @Valid @RequestBody BoardGameRequest request) {
        return boardGameService.update(id, request);           // 200 або 404
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boardGameService.delete(id);
        return ResponseEntity.noContent().build();             // 204
    }
}
