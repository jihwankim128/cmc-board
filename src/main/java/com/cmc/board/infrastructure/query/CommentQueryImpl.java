package com.cmc.board.infrastructure.query;

import com.cmc.board.domain.comment.CommentStatus;
import com.cmc.board.infrastructure.database.jpa.CommentJpaRepository;
import com.cmc.board.infrastructure.database.jpa.entity.CommentEntity;
import com.cmc.board.infrastructure.query.dto.CommentDto;
import com.cmc.user.application.query.UserDto;
import com.cmc.user.application.query.UserQuery;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CommentQueryImpl implements CommentQuery {

    private final UserQuery userQuery;
    private final CommentJpaRepository commentJpaRepository;

    @Override
    public List<CommentDto> getComments(Long postId, Long userId) {
        List<CommentEntity> comments = commentJpaRepository.findAllByPostIdOrderByIdDesc(postId);
        List<Long> authorIds = comments.stream().map(CommentEntity::getAuthorId).toList();
        Map<Long, UserDto> users = userQuery.getUsers(authorIds);
        return comments.stream()
                .map(c -> {
                    if (c.getStatus() == CommentStatus.DELETED) {
                        UserDto user = new UserDto(null, "알 수 없음");
                        return CommentDto.of(c, user, "삭제된 댓글");
                    }
                    return CommentDto.of(c, users.get(c.getAuthorId()), userId);
                })
                .toList();
    }
}
