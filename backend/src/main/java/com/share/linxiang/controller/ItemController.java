package com.share.linxiang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.share.linxiang.common.JwtUtil;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.Item;
import com.share.linxiang.service.FileUploadService;
import com.share.linxiang.service.ItemService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/item")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;
    private final FileUploadService fileUploadService;
    private final JwtUtil jwtUtil;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.getUserId(token);
    }

    @GetMapping("/home")
    public Result<List<Item>> home() {
        return Result.success(itemService.getHomeRecommended(20));
    }

    @GetMapping("/list")
    public Result<IPage<Item>> list(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) Long categoryId) {
        if (categoryId != null) {
            return Result.success(itemService.getByCategory(page, size, categoryId));
        }
        return Result.success(itemService.search(page, size, ""));
    }

    @GetMapping("/search")
    public Result<IPage<Item>> search(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam String keyword) {
        return Result.success(itemService.search(page, size, keyword));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(itemService.getDetail(id));
    }

    @PostMapping
    public Result<Void> publish(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        Long categoryId = Long.valueOf(body.get("categoryId").toString());
        String description = (String) body.get("description");
        String imageUrl = (String) body.get("imageUrl");
        BigDecimal deposit = new BigDecimal(body.get("deposit").toString());
        itemService.publish(getCurrentUserId(request), title, categoryId, description, imageUrl, deposit);
        return Result.success(null);
    }

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        return Result.success(fileUploadService.upload(file));
    }

    @GetMapping("/my-publish")
    public Result<List<Item>> myPublish(HttpServletRequest request,
                                         @RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        return Result.success(itemService.getMyPublish(getCurrentUserId(request), page, size));
    }

    @PutMapping("/{id}")
    public Result<Void> updateItem(HttpServletRequest request, @PathVariable Long id,
                                    @RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        Long categoryId = Long.valueOf(body.get("categoryId").toString());
        String description = (String) body.get("description");
        String imageUrl = (String) body.get("imageUrl");
        BigDecimal deposit = new BigDecimal(body.get("deposit").toString());
        itemService.updateItem(getCurrentUserId(request), id, title, categoryId, description, imageUrl, deposit);
        return Result.success(null);
    }

    @PutMapping("/{id}/off")
    public Result<Void> offShelf(HttpServletRequest request, @PathVariable Long id) {
        itemService.offShelf(getCurrentUserId(request), id);
        return Result.success(null);
    }
}
