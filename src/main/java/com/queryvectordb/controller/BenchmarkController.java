package com.queryvectordb.controller;

import com.queryvectordb.dto.BenchmarkResult;
import com.queryvectordb.dto.SearchRequest;
import com.queryvectordb.service.BenchmarkService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/benchmark")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @PostMapping
    public List<BenchmarkResult> benchmark(
            @RequestBody SearchRequest request) {

        return benchmarkService.benchmark(request);
    }
}
