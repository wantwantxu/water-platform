package com.bixww.ss.query;

import lombok.Data;

import java.util.List;

@Data
public class SsTagsQuery {
    private List<Integer> ids;
    private List<String> tagIds;
}
