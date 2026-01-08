package com.example.PhonaBankTool.UserAccess.RoleManagement.controller;


import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.title.TitleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/titles")
public class TitleController {

    private final TitleService titleService;

    public TitleController(TitleService titleService) {
        this.titleService = titleService;
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> getAllTitles(@RequestParam(name = "page", defaultValue = "0") int page,
                                                    @RequestParam(name = "size", defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<TitleDTO> titleList = titleService.findAllSorted(pageable);
            return ResponseEntity.ok(new ApiResponse(titleList, "Titles fetched successfully", 200));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(null, "Failed to fetch titles", 500));
        }
    }

    @GetMapping("/{titleId}")
    public ResponseEntity<ApiResponse> getTitleById(@PathVariable("titleId") Long titleId) {
        try {
            TitleDTO title = titleService.findById(titleId);
            return ResponseEntity.ok(new ApiResponse(title, "Title fetched successfully", 200));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(null, "Failed to fetch titles", 500));

        }
    }

}
