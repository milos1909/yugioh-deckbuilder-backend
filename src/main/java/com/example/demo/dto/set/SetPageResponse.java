package com.example.demo.dto.set;

import java.util.List;

public record SetPageResponse(
        List<SetSummaryResponse> sets,
        long count,
        int totalPages
) {}
