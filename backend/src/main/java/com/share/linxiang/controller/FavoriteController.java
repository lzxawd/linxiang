package com.share.linxiang.controller;

import com.share.linxiang.common.JwtUtil;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.Favorite;
import com.share.linxiang.service.FavoriteService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final JwtUtil jwtUtil;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.getUserId(token);
    }

    @PostMapping("/{itemId}")
    public Result<Void> addFavorite(HttpServletRequest request, @PathVariable Long itemId) {
        favoriteService.addFavorite(getCurrentUserId(request), itemId);
        return Result.success(null);
    }

    @DeleteMapping("/{itemId}")
    public Result<Void> removeFavorite(HttpServletRequest request, @PathVariable Long itemId) {
        favoriteService.removeFavorite(getCurrentUserId(request), itemId);
        return Result.success(null);
    }

    @GetMapping
    public Result<List<Favorite>> getFavorites(HttpServletRequest request) {
        return Result.success(favoriteService.getMyFavorites(getCurrentUserId(request)));
    }
}
