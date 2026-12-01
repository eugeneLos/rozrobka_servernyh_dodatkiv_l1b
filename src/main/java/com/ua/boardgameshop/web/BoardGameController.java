package com.ua.boardgameshop.web;

import com.ua.boardgameshop.service.BoardGameService;
import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import com.ua.boardgameshop.web.dto.BoardGameRequest;
import jakarta.validation.Valid;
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
