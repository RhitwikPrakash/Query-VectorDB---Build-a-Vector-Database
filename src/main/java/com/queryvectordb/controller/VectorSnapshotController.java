package com.queryvectordb.controller;

import com.queryvectordb.dto.SnapshotImportResponse;
import com.queryvectordb.dto.VectorSnapshot;
import com.queryvectordb.service.VectorSnapshotService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/snapshots")
public class VectorSnapshotController {

    private final VectorSnapshotService vectorSnapshotService;

    public VectorSnapshotController(
            VectorSnapshotService vectorSnapshotService) {

        this.vectorSnapshotService = vectorSnapshotService;
    }

    @GetMapping
    public VectorSnapshot exportSnapshot() {
        return vectorSnapshotService.exportSnapshot();
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public SnapshotImportResponse importSnapshot(
            @RequestBody VectorSnapshot snapshot) {

        return vectorSnapshotService.importSnapshot(snapshot);
    }
}
