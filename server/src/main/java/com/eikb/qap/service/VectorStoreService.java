package com.eikb.qap.service;

import com.eikb.qap.dto.ChatDtos.Citation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VectorStoreService {
    private final JdbcTemplate jdbcTemplate;

    public VectorStoreService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insertChunk(Long userId, Long kbId, Long documentId, int index, String content, List<Double> embedding, String metadata) {
        jdbcTemplate.update("""
                INSERT INTO document_chunk (user_id, kb_id, document_id, chunk_index, content, embedding, metadata)
                VALUES (?, ?, ?, ?, ?, CAST(? AS vector), CAST(? AS jsonb))
                """, userId, kbId, documentId, index, content, toVectorLiteral(embedding), metadata);
    }

    public List<Citation> search(Long userId, Long kbId, List<Double> embedding, int topK) {
        return jdbcTemplate.query("""
                        SELECT dc.id AS chunk_id,
                               dc.document_id,
                               d.filename,
                               dc.chunk_index,
                               dc.content,
                               1 - (dc.embedding <=> CAST(? AS vector)) AS score
                        FROM document_chunk dc
                        JOIN document d ON d.id = dc.document_id
                        WHERE dc.user_id = ? AND dc.kb_id = ? AND dc.embedding IS NOT NULL
                        ORDER BY dc.embedding <=> CAST(? AS vector)
                        LIMIT ?
                        """,
                (rs, rowNum) -> new Citation(
                        rs.getLong("chunk_id"),
                        rs.getLong("document_id"),
                        rs.getString("filename"),
                        rs.getInt("chunk_index"),
                        rs.getString("content"),
                        rs.getDouble("score")
                ),
                toVectorLiteral(embedding), userId, kbId, toVectorLiteral(embedding), topK);
    }

    private String toVectorLiteral(List<Double> embedding) {
        return embedding.stream()
                .map(value -> String.format(java.util.Locale.US, "%.8f", value))
                .collect(Collectors.joining(",", "[", "]"));
    }
}
