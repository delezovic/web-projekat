package rs.raf.demo.repositories.comment;

import rs.raf.demo.entities.Comment;
import java.util.List;

public interface CommentRepository {
    Comment addComment(Comment comment);
    List<Comment> findCommentsByEvent(Integer eventId, int page);
    void deleteComment(Integer id);
    Comment updateComment(Comment comment);
    Comment findComment(Integer id);
}
