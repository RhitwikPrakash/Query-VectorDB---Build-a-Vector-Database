package com.queryvectordb.dto;

import com.queryvectordb.model.SearchResult;

import java.util.ArrayList;
import java.util.List;

public class RagResponse {

    private String answer;
    private List<SearchResult> sources = new ArrayList<>();

    public RagResponse() {
    }

    public RagResponse(String answer, List<SearchResult> sources) {
        this.answer = answer;
        this.sources = sources;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<SearchResult> getSources() {
        return sources;
    }

    public void setSources(List<SearchResult> sources) {
        this.sources = sources;
    }
}
