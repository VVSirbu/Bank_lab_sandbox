package com.example.fakebank.controller;

import com.example.fakebank.dto.CurrencyInfoResponse;
import com.example.fakebank.dto.ProjectInfoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/project-info")
@Tag(name = "Project info", description = "Public information about the training bank project")
public class ProjectInfoController {

    private final String name;
    private final String shortDescription;
    private final String story;
    private final String version;

    public ProjectInfoController(
            @Value("${app.project.name}") String name,
            @Value("${app.project.short-description}") String shortDescription,
            @Value("${app.project.story}") String story,
            @Value("${app.project.version}") String version
    ) {
        this.name = name;
        this.shortDescription = shortDescription;
        this.story = story;
        this.version = version;
    }

    @GetMapping
    @Operation(summary = "Get project information", description = "Returns public metadata, story, currencies and feature list.")
    public ProjectInfoResponse getProjectInfo() {
        return new ProjectInfoResponse(
                name,
                version,
                shortDescription,
                story,
                List.of(
                        new CurrencyInfoResponse("LUM", "Luma"),
                        new CurrencyInfoResponse("ATHR", "Athenor"),
                        new CurrencyInfoResponse("VLN", "Velion")
                ),
                List.of(
                        "Registration and login through REST API",
                        "JWT Bearer token authentication",
                        "Account creation and account list",
                        "Deposit and withdrawal operations",
                        "Transfers between accounts in the same currency",
                        "Card issuing, blocking and training card payments",
                        "Balance and transaction history"
                ),
                "/swagger-ui.html"
        );
    }
}
