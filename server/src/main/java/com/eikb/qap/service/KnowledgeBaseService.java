package com.eikb.qap.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eikb.qap.dto.KnowledgeBaseDtos.KnowledgeBaseRequest;
import com.eikb.qap.dto.KnowledgeBaseDtos.KnowledgeBaseResponse;
import com.eikb.qap.entity.KnowledgeBase;
import com.eikb.qap.mapper.KnowledgeBaseMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class KnowledgeBaseService {
    private final KnowledgeBaseMapper mapper;

    public KnowledgeBaseService(KnowledgeBaseMapper mapper) {
        this.mapper = mapper;
    }

    public List<KnowledgeBaseResponse> list(Long userId) {
        return mapper.selectList(new LambdaQueryWrapper<KnowledgeBase>()
                        .eq(KnowledgeBase::getUserId, userId)
                        .orderByDesc(KnowledgeBase::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public KnowledgeBaseResponse create(Long userId, KnowledgeBaseRequest request) {
        KnowledgeBase kb = new KnowledgeBase();
        kb.setUserId(userId);
        kb.setName(request.name());
        kb.setDescription(request.description());
        mapper.insert(kb);
        return toResponse(kb);
    }

    public KnowledgeBaseResponse update(Long userId, Long kbId, KnowledgeBaseRequest request) {
        KnowledgeBase kb = requireOwned(userId, kbId);
        kb.setName(request.name());
        kb.setDescription(request.description());
        mapper.updateById(kb);
        return toResponse(kb);
    }

    public void delete(Long userId, Long kbId) {
        requireOwned(userId, kbId);
        mapper.deleteById(kbId);
    }

    public KnowledgeBase requireOwned(Long userId, Long kbId) {
        KnowledgeBase kb = mapper.selectOne(new LambdaQueryWrapper<KnowledgeBase>()
                .eq(KnowledgeBase::getId, kbId)
                .eq(KnowledgeBase::getUserId, userId));
        if (kb == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Knowledge base not found");
        }
        return kb;
    }

    private KnowledgeBaseResponse toResponse(KnowledgeBase kb) {
        return new KnowledgeBaseResponse(kb.getId(), kb.getName(), kb.getDescription(), kb.getCreatedAt(), kb.getUpdatedAt());
    }
}
